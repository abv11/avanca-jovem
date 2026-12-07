package br.edu.ifpe.avancajovem.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    val isUserLoggedIn: Boolean
        get() = auth.currentUser != null

    val currentUserUid: String?
        get() = auth.currentUser?.uid

    val currentUserFlow: Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose {
            auth.removeAuthStateListener(listener)
        }
    }

    fun getUserName(): String {
        val user = currentUser ?: return "Estudante"
        val name: String = user.displayName.orEmpty().trim()
        if (name.isNotEmpty()) {
            return name
        }
        val email: String = user.email.orEmpty().trim()
        if (email.isNotEmpty()) {
            return email.substringBefore("@")
        }
        return "Estudante"
    }

    fun getUserEmail(): String {
        return currentUser?.email ?: ""
    }

    suspend fun login(email: String, pass: String): Result<FirebaseUser> {
        return try {
            val emailTrimmed = email.trim()
            val passTrimmed = pass.trim()

            if (emailTrimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("Informe o seu e-mail."))
            }
            if (passTrimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("Informe a sua senha."))
            }

            val authResult = auth.signInWithEmailAndPassword(emailTrimmed, passTrimmed).await()
            val user = authResult.user
                ?: return Result.failure(IllegalStateException("Não foi possível autenticar o usuário."))

            Result.success(user)
        } catch (e: FirebaseAuthInvalidUserException) {
            Result.failure(Exception("Usuário não encontrado ou conta desativada."))
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("E-mail ou senha incorretos."))
        } catch (e: FirebaseAuthException) {
            Result.failure(Exception(mapFirebaseError(e.errorCode, e.message)))
        } catch (e: Exception) {
            Result.failure(Exception(mapGenericError(e)))
        }
    }

    suspend fun register(nome: String, email: String, pass: String): Result<FirebaseUser> {
        return try {
            val nomeTrimmed = nome.trim()
            val emailTrimmed = email.trim()
            val passTrimmed = pass.trim()

            if (nomeTrimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("Digite seu nome completo ou apelido."))
            }
            if (emailTrimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("Digite um e-mail válido."))
            }
            if (passTrimmed.length < 6) {
                return Result.failure(IllegalArgumentException("A senha deve conter pelo menos 6 caracteres."))
            }

            val authResult = auth.createUserWithEmailAndPassword(emailTrimmed, passTrimmed).await()
            val user = authResult.user
                ?: return Result.failure(IllegalStateException("Falha ao criar conta."))

            // Update display name
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(nomeTrimmed)
                .build()
            user.updateProfile(profileUpdates).await()

            // Save user profile to Firestore
            val userDoc = mapOf(
                "uid" to user.uid,
                "nome" to nomeTrimmed,
                "email" to emailTrimmed,
                "createdAt" to System.currentTimeMillis()
            )
            firestore.collection("users").document(user.uid)
                .set(userDoc, SetOptions.merge())
                .await()

            Result.success(user)
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(Exception("Já existe uma conta cadastrada com este e-mail."))
        } catch (e: FirebaseAuthWeakPasswordException) {
            Result.failure(Exception("A senha deve conter pelo menos 6 caracteres."))
        } catch (e: FirebaseAuthException) {
            Result.failure(Exception(mapFirebaseError(e.errorCode, e.message)))
        } catch (e: Exception) {
            Result.failure(Exception(mapGenericError(e)))
        }
    }

    suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            val emailTrimmed = email.trim()
            if (emailTrimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("Informe seu e-mail para recuperar a senha."))
            }

            auth.sendPasswordResetEmail(emailTrimmed).await()
            Result.success(Unit)
        } catch (e: FirebaseAuthInvalidUserException) {
            Result.failure(Exception("Endereço de e-mail não encontrado."))
        } catch (e: FirebaseAuthException) {
            Result.failure(Exception(mapFirebaseError(e.errorCode, e.message)))
        } catch (e: Exception) {
            Result.failure(Exception(mapGenericError(e)))
        }
    }

    fun logout() {
        auth.signOut()
    }

    private fun mapFirebaseError(errorCode: String, rawMessage: String?): String {
        return when (errorCode) {
            "ERROR_INVALID_EMAIL", "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND", "ERROR_INVALID_CREDENTIAL" ->
                "E-mail ou senha incorretos. Verifique suas credenciais."
            "ERROR_USER_DISABLED" ->
                "Sua conta de usuário foi desativada. Entre em contato com o suporte."
            "ERROR_EMAIL_ALREADY_IN_USE" ->
                "Este e-mail já está em uso por outra conta."
            "ERROR_WEAK_PASSWORD" ->
                "Sua senha é fraca. Crie uma senha com pelo menos 6 caracteres."
            "ERROR_TOO_MANY_REQUESTS" ->
                "Muitas tentativas sem sucesso. Tente novamente mais tarde."
            "ERROR_NETWORK_REQUEST_FAILED" ->
                "Falha na conexão de rede. Verifique sua conexão à internet."
            else -> rawMessage ?: "Não foi possível concluir a autenticação."
        }
    }

    private fun mapGenericError(e: Exception): String {
        val msg = e.localizedMessage ?: ""
        return when {
            msg.contains("network", ignoreCase = true) || msg.contains("connection", ignoreCase = true) ->
                "Sem conexão com a internet. Verifique sua rede e tente novamente."
            msg.contains("password", ignoreCase = true) ->
                "E-mail ou senha inválidos."
            msg.contains("user", ignoreCase = true) ->
                "Usuário não encontrado ou e-mail inválido."
            else -> e.localizedMessage ?: "Ocorreu um erro durante a operação. Tente novamente."
        }
    }
}
