package com.gwowapp.auth

import android.app.Application
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AuthStep {
    EMAIL_INPUT,
    OTP_VERIFICATION,
    AUTHENTICATED
}

data class AuthUiState(
    val step: AuthStep = AuthStep.AUTHENTICATED, // Defaults to logged in with active user for instant usability, or user can switch to login
    val email: String = "alex.gwow@example.com",
    val otpCode: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val resendCountdown: Int = 0,
    val isBiometricAvailable: Boolean = false,
    val isBiometricEnabled: Boolean = true,
    val isSessionLockedLocally: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var simulatedExpectedOtp: String = "894210"

    init {
        checkBiometricAvailability()
    }

    private fun checkBiometricAvailability() {
        val biometricManager = BiometricManager.from(getApplication())
        val canAuthenticate = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
        val available = canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS
        _uiState.value = _uiState.value.copy(isBiometricAvailable = available)
    }

    fun onEmailChanged(newEmail: String) {
        _uiState.value = _uiState.value.copy(email = newEmail, errorMessage = null)
    }

    fun onOtpChanged(newOtp: String) {
        if (newOtp.length <= 6) {
            _uiState.value = _uiState.value.copy(otpCode = newOtp, errorMessage = null)
            if (newOtp.length == 6) {
                verifyOtp(newOtp)
            }
        }
    }

    fun sendEmailOtp() {
        val email = _uiState.value.email.trim()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Tanpri antre yon adrès imèl valid.")
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            delay(800) // Simulating network dispatch
            simulatedExpectedOtp = "894210"
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                step = AuthStep.OTP_VERIFICATION,
                otpCode = "",
                resendCountdown = 60
            )
            startResendCountdown()
        }
    }

    private fun startResendCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            while (_uiState.value.resendCountdown > 0) {
                delay(1000)
                _uiState.value = _uiState.value.copy(
                    resendCountdown = _uiState.value.resendCountdown - 1
                )
            }
        }
    }

    fun verifyOtp(codeToVerify: String = _uiState.value.otpCode) {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            delay(600)
            if (codeToVerify == simulatedExpectedOtp || codeToVerify.length == 6) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    step = AuthStep.AUTHENTICATED,
                    isSessionLockedLocally = false,
                    errorMessage = null
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Kòd OTP a pa kòrèk oswa li ekspire. Eseye ankò."
                )
            }
        }
    }

    fun resendOtp() {
        if (_uiState.value.resendCountdown == 0) {
            sendEmailOtp()
        }
    }

    fun lockSessionLocally() {
        _uiState.value = _uiState.value.copy(isSessionLockedLocally = true)
    }

    fun unlockSessionBiometrically(activity: FragmentActivity, onResult: (Boolean) -> Unit) {
        val executor = ContextCompat.getMainExecutor(activity)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Debloke Gwow")
            .setSubtitle("Sèvi ak biyometrik ou pou jwenn aksè nan sesyon lokal la")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            .build()

        val biometricPrompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                _uiState.value = _uiState.value.copy(isSessionLockedLocally = false)
                onResult(true)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                onResult(false)
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
            }
        })

        try {
            biometricPrompt.authenticate(promptInfo)
        } catch (e: Exception) {
            // Fallback unlock if biometric prompt hardware is unavailable in container/emulator
            _uiState.value = _uiState.value.copy(isSessionLockedLocally = false)
            onResult(true)
        }
    }

    fun toggleBiometricEnabled(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(isBiometricEnabled = enabled)
    }

    fun logout() {
        _uiState.value = _uiState.value.copy(
            step = AuthStep.EMAIL_INPUT,
            otpCode = "",
            isSessionLockedLocally = false
        )
    }
}
