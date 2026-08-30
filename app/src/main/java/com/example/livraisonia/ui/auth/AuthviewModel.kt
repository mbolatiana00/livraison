package com.example.livraisonia.ui.auth


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livraisonia.data.repository.AuthRepository
import com.example.livraisonia.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Étapes du flow de connexion : saisie du numéro, puis saisie du code OTP.
 */
enum class AuthStep {
    PHONE_INPUT,
    OTP_INPUT
}

data class AuthUiState(
    val step: AuthStep = AuthStep.PHONE_INPUT,
    val phone: String = "",
    val otp: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccess: Boolean = false,
    val cooldownSeconds: Int = 0
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onPhoneChange(value: String) {
        _uiState.value = _uiState.value.copy(phone = value, errorMessage = null)
    }

    fun onOtpChange(value: String) {
        _uiState.value = _uiState.value.copy(otp = value, errorMessage = null)
    }

    /**
     * Étape 1 : envoie le code OTP au numéro saisi.
     */
    fun sendOtp() {
        val phone = _uiState.value.phone.trim()
        if (phone.length < 9) {
            _uiState.value = _uiState.value.copy(errorMessage = "Numéro de téléphone invalide.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = authRepository.sendOtp(phone)) {
                is AuthResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        step = AuthStep.OTP_INPUT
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
     * Étape 2 : vérifie le code OTP saisi, sauvegarde la session si valide.
     */
    fun verifyOtp() {
        val phone = _uiState.value.phone.trim()
        val otp = _uiState.value.otp.trim()
        if (otp.length < 4) {
            _uiState.value = _uiState.value.copy(errorMessage = "Code invalide.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = authRepository.verifyOtp(phone, otp)) {
                is AuthResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoginSuccess = true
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
     * Renvoie un code OTP (respecte le cooldown 60s côté backend,
     * le compte à rebours est géré ici côté UI à titre indicatif).
     */
    fun resendOtp() {
        val phone = _uiState.value.phone.trim()
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = authRepository.resendOtp(phone)) {
                is AuthResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        cooldownSeconds = 60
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

    fun backToPhoneInput() {
        _uiState.value = _uiState.value.copy(step = AuthStep.PHONE_INPUT, otp = "", errorMessage = null)
    }
}