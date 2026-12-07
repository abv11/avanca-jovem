package br.edu.ifpe.avancajovem.ui.features.auth

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nome: String = "",
    val isRegisterMode: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isAuthenticated: Boolean = false,
    val showResetPasswordDialog: Boolean = false,
    val resetEmail: String = "",
    val isSendingReset: Boolean = false
)
