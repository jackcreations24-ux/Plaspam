package com.zoutiw.plaspam.auth

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.fragment.app.FragmentActivity
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.zoutiw.plaspam.R
import com.zoutiw.plaspam.data.remote.GwowFirestoreRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

internal class PlaspamAuthCredentialAndBiometricDelegate(
    private val application: Application,
    private val auth: FirebaseAuth?,
    private val firestoreRepository: GwowFirestoreRepository?,
    private val localPrefs: SharedPreferences,
    private val sessionPersistenceManager: SessionPersistenceManager,
    private val sessionDelegate: PlaspamAuthSessionStorageDelegate,
    private val phoneOtpDelegate: PlaspamAuthPhoneOtpDelegate,
    private val onboardingDelegate: PlaspamAuthOnboardingProfileDelegate,
    private val uiState: MutableStateFlow<AuthUiState>,
    private val scope: CoroutineScope
) {
    fun checkBiometricAvailability() {
        val available = runCatching {
            val biometricManager = BiometricManager.from(application)
            val authenticators = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
            } else {
                BiometricManager.Authenticators.BIOMETRIC_WEAK
            }
            val canAuthenticate = runCatching {
                biometricManager.canAuthenticate(authenticators)
            }.getOrElse {
                biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
            }
            canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS
        }.getOrDefault(false)
        uiState.value = uiState.value.copy(isBiometricAvailable = available)
    }

    fun unlockSessionBiometrically(activity: FragmentActivity, onResult: (Boolean) -> Unit) {
        try {
            val executor = ContextCompat.getMainExecutor(activity)
            val promptBuilder = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Debloke Plaspam")
                .setSubtitle("Sèvi ak biyometrik ou pou jwenn aksè nan sesyon lokal la")
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                promptBuilder.setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
            } else {
                @Suppress("DEPRECATION")
                promptBuilder.setDeviceCredentialAllowed(true)
            }
            val promptInfo = promptBuilder.build()

            val biometricPrompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    uiState.value = uiState.value.copy(isSessionLockedLocally = false)
                    onResult(true)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onResult(false)
                }
            })

            biometricPrompt.authenticate(promptInfo)
        } catch (_: Throwable) {
            uiState.value = uiState.value.copy(isSessionLockedLocally = false)
            onResult(true)
        }
    }

    fun deleteAccount(context: Context? = null) {
        scope.launch {
            uiState.value = uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                if (auth?.currentUser != null) {
                    runCatching { firestoreRepository?.deleteAccountData() }
                    runCatching { auth.currentUser?.delete()?.await() }
                }
                val uid = uiState.value.currentUserId
                if (!uid.isNullOrBlank()) {
                    val uname = localPrefs.getString("user_${uid}_username", null)?.lowercase().orEmpty()
                    localPrefs.edit()
                        .remove("active_phone_uid")
                        .remove("user_${uid}_phone")
                        .remove("user_${uid}_username")
                        .remove("user_${uid}_displayName")
                        .remove("user_${uid}_bio")
                        .remove("user_${uid}_photo")
                        .remove("user_${uid}_onboarding")
                        .remove("uname_owner_$uname")
                        .commit()
                }
                logout(context)
            } catch (_: Exception) {
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Erè pandan sipresyon kont lan."
                )
            }
        }
    }

    fun logout(context: Context? = null) {
        sessionDelegate.cancelIdentityObserver()
        phoneOtpDelegate.cancelCountdown()
        onboardingDelegate.cancelUsernameCheck()
        localPrefs.edit().remove("active_phone_uid").commit()
        sessionPersistenceManager.clearActiveSessionOnExplicitLogout(uiState.value.currentUserId)
        auth?.signOut()
        if (context != null) {
            scope.launch {
                try {
                    val credentialManager = CredentialManager.create(context)
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Throwable) {
                    Log.e("Auth", "Failed to clear credential state", e)
                }
            }
        }
        uiState.value = AuthUiState(
            step = AuthStep.WELCOME,
            currentUserId = null,
            selectedCountry = uiState.value.selectedCountry,
            isBiometricAvailable = uiState.value.isBiometricAvailable,
            isBiometricEnabled = uiState.value.isBiometricEnabled,
            isSessionLockedLocally = false
        )
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (credentialManager == null) {
        onUnauthenticated()
        return
    }
    val auth = try {
        Firebase.auth
    } catch (_: Throwable) {
        onUnauthenticated()
        return
    }
    if (auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (_: Throwable) {
        onUnauthenticated()
        return
    }
    if (clientId.isBlank()) {
        onUnauthenticated()
        return
    }

    val request = try {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()

        GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
    } catch (_: Throwable) {
        onUnauthenticated()
        return
    }

    scope.launch {
        try {
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                auth.signInWithCredential(authCredential).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: Throwable) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    if (credentialManager == null) {
        onAuthError("Google Sign-In pa disponib sou aparèy sa a.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (_: Throwable) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    if (clientId.isBlank()) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id is empty")
        return
    }

    val request = try {
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
    } catch (e: Throwable) {
        onAuthError(e.localizedMessage ?: "Google Sign-In unavailable on this device")
        return
    }

    scope.launch {
        try {
            val activityContext = (context as? Activity) ?: context
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                Firebase.auth.signInWithCredential(authCredential).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Throwable) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed")
        }
    }
}
