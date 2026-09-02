package com.example.livraisonia.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livraisonia.data.repository.AuthRepository
import com.example.livraisonia.data.repository.AuthResult
import com.example.livraisonia.data.repository.LoginResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class RegisterStep {
    FORM_INPUT,
    CODE_INPUT
}

data class RegisterUiState(
    val step: RegisterStep = RegisterStep.FORM_INPUT,
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val verificationCode: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isRegisterSuccess: Boolean = false
)

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.value = _uiState.value.copy(name = value, errorMessage = null)
    }

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(email = value, errorMessage = null)
    }

    fun onPhoneChange(value: String) {
        _uiState.value = _uiState.value.copy(phone = value, errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(password = value, errorMessage = null)
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(confirmPassword = value, errorMessage = null)
    }

    fun onCodeChange(value: String) {
        _uiState.value = _uiState.value.copy(verificationCode = value, errorMessage = null)
    }

    /**
     * Valide le formulaire puis crée le compte. En cas de succès, l'API envoie
     * un code par email : on bascule vers l'écran de saisie du code.
     */
    fun register() {
        val state = _uiState.value
        val name = state.name.trim()
        val email = state.email.trim()
        val phone = state.phone.trim()
        val password = state.password
        val confirmPassword = state.confirmPassword

        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = state.copy(errorMessage = "Nom, email et mot de passe requis.")
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.value = state.copy(errorMessage = "Adresse email invalide.")
            return
        }

        if (password.length < 6) {
            _uiState.value = state.copy(errorMessage = "Le mot de passe doit contenir au moins 6 caractères.")
            return
        }

        if (password != confirmPassword) {
            _uiState.value = state.copy(errorMessage = "Les mots de passe ne correspondent pas.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, infoMessage = null)
            val phoneOrNull = phone.ifBlank { null }
            when (val result = authRepository.register(name, email, password, phoneOrNull)) {
                is AuthResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        step = RegisterStep.CODE_INPUT,
                        infoMessage = "Compte créé. Entre le code reçu par email pour l'activer."
                    )
                }
                is AuthResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    /**
     * Vérifie le code reçu par email, puis connecte automatiquement l'utilisateur.
     */
    fun verifyEmailCode() {
        val state = _uiState.value
        val email = state.email.trim()
        val code = state.verificationCode.trim()
        val password = state.password

        if (code.length < 4) {
            _uiState.value = state.copy(errorMessage = "Code invalide.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, infoMessage = null)
            when (val verifyResult = authRepository.verifyEmail(email, code)) {
                is AuthResult.Success -> {
                    when (val loginResult = authRepository.login(email, password)) {
                        is LoginResult.Success -> {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                isRegisterSuccess = true
                            )
                        }
                        else -> {
                            // Email vérifié mais le login auto échoue : on informe l'utilisateur
                            // qu'il peut se reconnecter manuellement depuis l'écran de login.
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                infoMessage = "Compte activé. Connecte-toi.",
                                errorMessage = if (loginResult is LoginResult.Error) loginResult.message else null
                            )
                        }
                    }
                }
                is AuthResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = verifyResult.message
                    )
                }
            }
        }
    }

    fun backToFormInput() {
        _uiState.value = _uiState.value.copy(
            step = RegisterStep.FORM_INPUT,
            verificationCode = "",
            errorMessage = null,
            infoMessage = null
        )
    }
}