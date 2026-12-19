package com.zoutiw.plaspam.auth

import com.google.firebase.auth.FirebaseAuth
import com.zoutiw.plaspam.data.remote.PlaspamContactsAndRecoveryRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

internal class AuthAccountRecoveryController(
    auth: FirebaseAuth?,
    recoveryRepository: PlaspamContactsAndRecoveryRepository?,
    private val uiState: MutableStateFlow<AuthUiState>,
    private val scope: CoroutineScope,
    private val onEmailPasswordAuthSuccess: () -> Unit
) {
    private val delegate = PlaspamAccountSecurityDelegate(
        auth = auth,
        recoveryRepository = recoveryRepository
    )

    fun hasPasswordProvider(): Boolean = delegate.hasPasswordProvider()

    fun refreshPasswordProviderStatus(): Boolean {
        val linked = delegate.hasPasswordProvider()
        uiState.value = uiState.value.copy(hasPasswordAuth = linked)
        return linked
    }

    fun currentAccountEmail(): String {
        return delegate.currentEmail().ifBlank { uiState.value.email }
    }

    fun syncRecoveryHandleInBackground(explicitUsername: String? = null) {
        scope.launch {
            val uname = (explicitUsername ?: uiState.value.usernameInput).trim().removePrefix("@")
            if (uname.length >= 3) {
                delegate.syncCurrentUserRecoveryHandle(uname)
            }
        }
    }

    fun createAccountPassword(
        newPassword: String,
        confirmPassword: String,
        onResult: (PasswordActionResult) -> Unit
    ) {
        scope.launch {
            val username = uiState.value.usernameInput
            val result = delegate.createPassword(newPassword, confirmPassword, username)
            if (result is PasswordActionResult.Success) {
                uiState.value = uiState.value.copy(hasPasswordAuth = true)
            }
            onResult(result)
        }
    }

    fun changeAccountPassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onResult: (PasswordActionResult) -> Unit
    ) {
        scope.launch {
            val username = uiState.value.usernameInput
            val result = delegate.changePassword(
                currentPassword = currentPassword,
                newPassword = newPassword,
                confirmPassword = confirmPassword,
                username = username
            )
            if (result is PasswordActionResult.Success) {
                uiState.value = uiState.value.copy(hasPasswordAuth = true)
            }
            onResult(result)
        }
    }

    fun reauthenticateWithGoogleIdToken(
        idToken: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        scope.launch {
            onResult(delegate.reauthenticateWithGoogleIdToken(idToken))
        }
    }

    fun initiateAccountRecovery(
        emailOrUsername: String,
        onResult: (AccountRecoveryLookupResult) -> Unit
    ) {
        scope.launch {
            onResult(delegate.initiateRecoveryByEmailOrUsername(emailOrUsername))
        }
    }

    fun sendRecoveryEmail(
        email: String,
        onResult: (AccountRecoveryLookupResult) -> Unit
    ) {
        scope.launch {
            onResult(delegate.sendRecoveryEmail(email))
        }
    }

    fun signInWithEmailPassword(
        email: String,
        password: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        scope.launch {
            val res = delegate.signInWithEmailAndPassword(email, password)
            if (res.isSuccess) {
                onEmailPasswordAuthSuccess()
            }
            onResult(res)
        }
    }
}
