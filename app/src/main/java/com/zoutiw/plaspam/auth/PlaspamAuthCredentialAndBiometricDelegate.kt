package com.zoutiw.plaspam.auth

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.util.Log
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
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
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.util.RuntimePermissionUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

internal class PlaspamAuthCredentialAndBiometricDelegate(
    private val application: Application,
    private val auth: FirebaseAuth?,
    private val firestoreRepository: PlaspamFirestoreRepository?,
    private val localPrefs: SharedPreferences,
    private val sessionPersistenceManager: SessionPersistenceManager,
    private val sessionDelegate: PlaspamAuthSessionStorageDelegate,
    private val onboardingDelegate: PlaspamAuthOnboardingProfileDelegate,
    private val uiState: MutableStateFlow<AuthUiState>,
    private val scope: CoroutineScope
) {
    private fun queryBiometricStatus(): Int = runCatching {
        val biometricManager = BiometricManager.from(application)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
        } else {
            runCatching {
                @Suppress("DEPRECATION")
                biometricManager.canAuthenticate(
                    BiometricManager.Authenticators.BIOMETRIC_WEAK or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
            }.getOrElse {
                biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
            }
        }
    }.getOrDefault(BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED)

    fun checkBiometricAvailability() {
        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val available = queryBiometricStatus() == BiometricManager.BIOMETRIC_SUCCESS
            uiState.value = uiState.value.copy(isBiometricAvailable = available)
        }
    }

    fun unlockSessionBiometrically(activity: FragmentActivity, onResult: (Boolean) -> Unit) {
        val biometricStatus = queryBiometricStatus()
        if (biometricStatus == BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ||
            biometricStatus == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ||
            biometricStatus == BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED
        ) {
            uiState.value = uiState.value.copy(
                isBiometricAvailable = false,
                isSessionLockedLocally = false
            )
            onResult(true)
            return
        }

        if (activity.isFinishing || activity.isDestroyed) {
            onResult(false)
            return
        }

        fun launchPromptWhenResumed() {
            if (activity.isFinishing || activity.isDestroyed) {
                onResult(false)
                return
            }
            try {
                val executor = ContextCompat.getMainExecutor(activity)
                val promptBuilder = BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Debloke Plaspam")
                    .setSubtitle("Sèvi ak biyometrik ou pou jwenn aksè nan sesyon lokal la")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    promptBuilder.setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG or
                            BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    )
                } else {
                    @Suppress("DEPRECATION")
                    promptBuilder.setDeviceCredentialAllowed(true)
                }
                val promptInfo = promptBuilder.build()

                val biometricPrompt = BiometricPrompt(
                    activity,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                            super.onAuthenticationSucceeded(result)
                            uiState.value = uiState.value.copy(isSessionLockedLocally = false)
                            onResult(true)
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            super.onAuthenticationError(errorCode, errString)
                            onResult(false)
                        }
                    }
                )

                biometricPrompt.authenticate(promptInfo)
            } catch (t: Throwable) {
                Log.e("Auth", "BiometricPrompt failed to launch", t)
                onResult(false)
            }
        }

        if (activity.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) {
            launchPromptWhenResumed()
        } else {
            val observer = object : androidx.lifecycle.LifecycleEventObserver {
                override fun onStateChanged(
                    source: androidx.lifecycle.LifecycleOwner,
                    event: androidx.lifecycle.Lifecycle.Event
                ) {
                    if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                        activity.lifecycle.removeObserver(this)
                        launchPromptWhenResumed()
                    } else if (event == androidx.lifecycle.Lifecycle.Event.ON_DESTROY) {
                        activity.lifecycle.removeObserver(this)
                        onResult(false)
                    }
                }
            }
            activity.lifecycle.addObserver(observer)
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
                    localPrefs.edit {
                        remove("active_plaspam_uid")
                        remove("user_${uid}_phone")
                        remove("user_${uid}_username")
                        remove("user_${uid}_displayName")
                        remove("user_${uid}_bio")
                        remove("user_${uid}_photo")
                        remove("user_${uid}_onboarding")
                        remove("uname_owner_$uname")
                    }
                }
                logout(context)
            } catch (e: CancellationException) {
                throw e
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
        onboardingDelegate.cancelUsernameCheck()
        localPrefs.edit {
            remove("active_plaspam_uid")
        }
        sessionPersistenceManager.clearActiveSessionOnExplicitLogout(uiState.value.currentUserId)
        auth?.signOut()
        if (context != null) {
            val appCtx = context.applicationContext ?: context
            scope.launch {
                try {
                    val credentialManager = CredentialManager.create(appCtx)
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: CancellationException) {
                    throw e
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

    val credentialContext = RuntimePermissionUtils.findActivity(context) ?: context
    scope.launch {
        try {
            val result = credentialManager.getCredential(credentialContext, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                auth.signInWithCredential(authCredential).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: NoCredentialException) {
            onUnauthenticated()
        } catch (_: GetCredentialCancellationException) {
            onUnauthenticated()
        } catch (_: GetCredentialException) {
            onUnauthenticated()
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

    val activityContext = RuntimePermissionUtils.findActivity(context)
    if (activityContext == null) {
        onAuthError("Google Sign-In mande yon ekran aktif. Tanpri eseye ankò.")
        return
    }

    scope.launch {
        try {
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
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google credentials available on device", e)
            onAuthError("Pa gen okenn kont Google ki disponib sou aparèy sa a. Ajoute yon kont Google nan paramèt aparèy la epi eseye ankò.")
        } catch (e: GetCredentialException) {
            Log.e("Auth", "Credential Manager error during Google Sign-In", e)
            onAuthError(e.errorMessage?.toString()?.takeIf { it.isNotBlank() } ?: "Koneksyon Google la echwe. Eseye ankò.")
        } catch (e: Throwable) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed")
        }
    }
}
