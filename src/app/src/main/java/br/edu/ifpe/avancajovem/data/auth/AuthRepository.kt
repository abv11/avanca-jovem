package br.edu.ifpe.avancajovem.data.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import br.edu.ifpe.avancajovem.R
import br.edu.ifpe.avancajovem.data.local.LEGACY_OWNER_UID
import br.edu.ifpe.avancajovem.data.repository.AvancaJovemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.launch
import kotlin.coroutines.resume

sealed interface AuthStatus {
    data object Loading : AuthStatus
    data object Unauthenticated : AuthStatus
    data class Authenticated(
        val user: AccountProfile,
        val needsLegacyMigration: Boolean = false
    ) : AuthStatus
}

data class AccountProfile(
    val uid: String,
    val name: String?,
    val email: String?,
    val photoUrl: String?
)

class AuthRepository(
    private val firebaseAuth: FirebaseAuth,
    private val repository: AvancaJovemRepository
) {
    private val _status = MutableStateFlow<AuthStatus>(AuthStatus.Loading)
    val status: StateFlow<AuthStatus> = _status.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { auth ->
        val user = auth.currentUser
        if (user == null) {
            repository.setActiveOwnerUid(LEGACY_OWNER_UID)
            _status.value = AuthStatus.Unauthenticated
        } else {
            activateUser(user)
        }
    }

    init {
        firebaseAuth.addAuthStateListener(authListener)
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
            repository.setActiveOwnerUid(LEGACY_OWNER_UID)
            _status.value = AuthStatus.Unauthenticated
        } else {
            activateUser(currentUser)
        }
    }

    fun removeListener() {
        firebaseAuth.removeAuthStateListener(authListener)
    }

    suspend fun signInWithGoogle(context: Context): Result<Unit> {
        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(context.getString(R.string.default_web_client_id))
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = CredentialManager.create(context).getCredential(context, request)
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential =
                    GoogleAuthProvider.getCredential(googleCredential.idToken, null)
                val task = firebaseAuth.signInWithCredential(firebaseCredential)

                val firebaseResult = suspendCancellableCoroutine<Result<FirebaseUser?>> { continuation ->
                    task.addOnCompleteListener { completedTask ->
                        if (completedTask.isSuccessful) {
                            continuation.resume(Result.success(completedTask.result.user))
                        } else {
                            continuation.resume(
                                Result.failure(
                                    completedTask.exception
                                        ?: IllegalStateException("Não foi possível autenticar com Google.")
                                )
                            )
                        }
                    }
                }

                firebaseResult.fold(
                    onSuccess = { user ->
                        if (user == null) {
                            Result.failure(IllegalStateException("Não foi possível identificar sua conta."))
                        } else {
                            activateUser(user)
                            Result.success(Unit)
                        }
                    },
                    onFailure = { Result.failure(it) }
                )
            } else {
                Result.failure(IllegalStateException("Seleção de conta Google inválida."))
            }
        } catch (e: GetCredentialCancellationException) {
            Result.failure(SignInCancelledException())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        firebaseAuth.signOut()
        repository.setActiveOwnerUid(LEGACY_OWNER_UID)
        _status.value = AuthStatus.Unauthenticated
    }

    suspend fun importLegacyData(): Result<Unit> {
        val uid = (status.value as? AuthStatus.Authenticated)?.user?.uid
            ?: return Result.failure(IllegalStateException("Nenhuma conta autenticada."))

        return repository.importarDadosLegados(uid).fold(
            onSuccess = {
                refreshMigrationStatus(uid)
                Result.success(Unit)
            },
            onFailure = { Result.failure(it) }
        )
    }

    suspend fun declineLegacyImport(): Result<Unit> {
        val uid = (status.value as? AuthStatus.Authenticated)?.user?.uid
            ?: return Result.failure(IllegalStateException("Nenhuma conta autenticada."))

        return repository.naoImportarDadosLegados(uid).fold(
            onSuccess = {
                refreshMigrationStatus(uid)
                Result.success(Unit)
            },
            onFailure = { Result.failure(it) }
        )
    }

    private fun activateUser(user: FirebaseUser) {
        repository.setActiveOwnerUid(user.uid)
        val profile = AccountProfile(
            uid = user.uid,
            name = user.displayName,
            email = user.email,
            photoUrl = user.photoUrl?.toString()
        )
        _status.value = AuthStatus.Authenticated(profile, needsLegacyMigration = false)

        val authRepository = this
        kotlinx.coroutines.MainScope().launch {
            refreshMigrationStatus(user.uid)
        }
    }

    private suspend fun refreshMigrationStatus(uid: String) {
        val migrationStatus = repository.getLegacyMigrationStatus(uid)
        val profile = (status.value as? AuthStatus.Authenticated)?.user
            ?: return
        _status.value = AuthStatus.Authenticated(
            user = profile,
            needsLegacyMigration = migrationStatus == null
        )
    }

    class SignInCancelledException : IllegalStateException("Seleção da conta Google cancelada.")
}
