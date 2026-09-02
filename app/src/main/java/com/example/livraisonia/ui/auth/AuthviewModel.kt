package com.example.livraisonia.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livraisonia.data.repository.AuthRepository
import com.example.livraisonia.data.repository.AuthResult
import com.example.livraisonia.data.repository.DriverRepository
import com.example.livraisonia.data.repository.LoginResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


enum class AuthStep {
    LOGIN_INPUT,
    CODE_INPUT
}

data class AuthUiState(
    val step: AuthStep = AuthStep.LOGIN_INPUT,
    val email: String = "",
    val password: String = "",
    val verificationCode: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isLoginSuccess: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    driverRepository: DriverRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(email = value, errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(password = value, errorMessage = null)
    }

    fun onCodeChange(value: String) {
        _uiState.value = _uiState.value.copy(verificationCode = value, errorMessage = null)
    }

    /**
     * Tente la connexion. Si le compte n'est pas encore vérifié (403 côté API),
     * bascule automatiquement vers l'écran de saisie du code envoyé par email.
     */
    fun login() {
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password

        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Email et mot de passe requis.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, infoMessage = null)
            when (val result = authRepository.login(email, password)) {
                is LoginResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoginSuccess = true
                    )
                }
                is LoginResult.EmailNotVerified -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        step = AuthStep.CODE_INPUT,
                        infoMessage = "Ton compte n'est pas encore vérifié. Entre le code reçu par email."
                    )
                }
                is LoginResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    /**
     * Vérifie le code reçu par email, puis relance automatiquement le login
     * pour récupérer le token et terminer la connexion.
     */
    fun verifyEmailCode() {
        val email = _uiState.value.email.trim()
        val code = _uiState.value.verificationCode.trim()
        val password = _uiState.value.password

        if (code.length < 4) {
            _uiState.value = _uiState.value.copy(errorMessage = "Code invalide.")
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
                                isLoginSuccess = true
                            )
                        }
                        else -> {
                            // Email vérifié mais le login auto échoue (ex. mdp changé entre-temps) :
                            // on renvoie l'utilisateur à l'écran de connexion pour retenter manuellement.
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                step = AuthStep.LOGIN_INPUT,
                                infoMessage = "Email vérifié, reconnecte-toi.",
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

    fun backToLoginInput() {
        _uiState.value = _uiState.value.copy(
            step = AuthStep.LOGIN_INPUT,
            verificationCode = "",
            errorMessage = null,
            infoMessage = null
        )
    }
}