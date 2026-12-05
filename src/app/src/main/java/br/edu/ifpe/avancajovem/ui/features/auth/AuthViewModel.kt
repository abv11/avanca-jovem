package br.edu.ifpe.avancajovem.ui.features.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.edu.ifpe.avancajovem.data.auth.AuthRepository
import br.edu.ifpe.avancajovem.data.auth.AuthStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {
    val status: StateFlow<AuthStatus> = authRepository.status

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _isSigningIn = MutableStateFlow(false)
    val isSigningIn: StateFlow<Boolean> = _isSigningIn.asStateFlow()

    fun signIn(context: Context) {
        viewModelScope.launch {
            _isSigningIn.value = true
            _actionError.value = null
            authRepository.signInWithGoogle(context)
                .onSuccess { _actionError.value = null }
                .onFailure { error ->
                    _actionError.value = if (
                        error is AuthRepository.SignInCancelledException
                    ) {
                        null
                    } else {
                        "Não foi possível entrar com sua conta Google. Tente novamente."
                    }
                }
            _isSigningIn.value = false
        }
    }

    fun signOut() {
        authRepository.signOut()
    }

    fun clearError() {
        _actionError.value = null
    }

    fun importLegacyData() {
        viewModelScope.launch {
            authRepository.importLegacyData()
                .onFailure {
                    _actionError.value =
                        "Não foi possível salvar seu progresso. Tente novamente."
                }
        }
    }

    fun declineLegacyImport() {
        viewModelScope.launch {
            authRepository.declineLegacyImport()
                .onFailure {
                    _actionError.value =
                        "Não foi possível concluir a escolha. Tente novamente."
                }
        }
    }

    class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(authRepository) as T
        }
    }
}
