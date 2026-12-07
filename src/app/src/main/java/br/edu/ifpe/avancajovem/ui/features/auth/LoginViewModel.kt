package br.edu.ifpe.avancajovem.ui.features.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.edu.ifpe.avancajovem.data.repository.AvancaJovemRepository
import br.edu.ifpe.avancajovem.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val repository: AvancaJovemRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        checkCurrentAuth()
    }

    private fun checkCurrentAuth() {
        val user = authRepository.currentUser
        if (user != null) {
            repository.setActiveOwnerUid(user.uid)
            _uiState.update { it.copy(isAuthenticated = true) }
        }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun onConfirmPasswordChange(confirm: String) {
        _uiState.update { it.copy(confirmPassword = confirm, errorMessage = null) }
    }

    fun onNomeChange(nome: String) {
        _uiState.update { it.copy(nome = nome, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun toggleMode() {
        _uiState.update {
            it.copy(
                isRegisterMode = !it.isRegisterMode,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun openResetPasswordDialog() {
        _uiState.update {
            it.copy(
                showResetPasswordDialog = true,
                resetEmail = it.email,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun closeResetPasswordDialog() {
        _uiState.update { it.copy(showResetPasswordDialog = false) }
    }

    fun onResetEmailChange(email: String) {
        _uiState.update { it.copy(resetEmail = email) }
    }

    fun sendPasswordReset() {
        val resetEmail = _uiState.value.resetEmail.trim()
        if (resetEmail.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Informe o e-mail para envio do link de recuperação.") }
            return
        }

        _uiState.update { it.copy(isSendingReset = true, errorMessage = null) }

        viewModelScope.launch {
            authRepository.sendPasswordResetEmail(resetEmail)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSendingReset = false,
                            showResetPasswordDialog = false,
                            successMessage = "E-mail de recuperação enviado para $resetEmail."
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSendingReset = false,
                            errorMessage = e.localizedMessage ?: "Não foi possível enviar o e-mail de recuperação."
                        )
                    }
                }
        }
    }

    fun submit() {
        if (_uiState.value.isRegisterMode) {
            register()
        } else {
            login()
        }
    }

    fun login() {
        val state = _uiState.value
        val email = state.email.trim()
        val password = state.password.trim()

        if (email.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Informe seu e-mail.") }
            return
        }
        if (password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Informe sua senha.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            authRepository.login(email, password)
                .onSuccess { user ->
                    repository.setActiveOwnerUid(user.uid)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.localizedMessage ?: "Não foi possível realizar o login."
                        )
                    }
                }
        }
    }

    fun register() {
        val state = _uiState.value
        val nome = state.nome.trim()
        val email = state.email.trim()
        val password = state.password.trim()
        val confirm = state.confirmPassword.trim()

        if (nome.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Digite seu nome completo.") }
            return
        }
        if (email.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Digite seu e-mail.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "A senha deve ter pelo menos 6 caracteres.") }
            return
        }
        if (password != confirm) {
            _uiState.update { it.copy(errorMessage = "As senhas não coincidem.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            authRepository.register(nome, email, password)
                .onSuccess { user ->
                    repository.setActiveOwnerUid(user.uid)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.localizedMessage ?: "Não foi possível realizar o cadastro."
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearSuccess() {
        _uiState.update { it.copy(successMessage = null) }
    }

    class Factory(
        private val authRepository: AuthRepository,
        private val repository: AvancaJovemRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LoginViewModel(authRepository, repository) as T
        }
    }
}
