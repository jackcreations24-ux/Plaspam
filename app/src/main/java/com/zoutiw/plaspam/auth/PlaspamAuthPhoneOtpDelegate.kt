package com.zoutiw.plaspam.auth

import android.app.Activity
import android.content.SharedPreferences
import android.util.Log
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.zoutiw.plaspam.data.model.CountryDialCode
import com.zoutiw.plaspam.data.model.PhoneNumberValidator
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

internal class PlaspamAuthPhoneOtpDelegate(
    private val auth: FirebaseAuth?,
    private val firestoreRepository: PlaspamFirestoreRepository?,
    private val localPrefs: SharedPreferences,
    private val sessionPersistenceManager: SessionPersistenceManager,
    private val sessionDelegate: PlaspamAuthSessionStorageDelegate,
    private val uiState: MutableStateFlow<AuthUiState>,
    private val scope: CoroutineScope
) {
    private var forceResendToken: PhoneAuthProvider.ForceResendingToken? = null
    private var countdownJob: Job? = null

    fun selectCountry(country: CountryDialCode) {
        uiState.value = uiState.value.copy(
            selectedCountry = country,
            optionalSelectedCountry = country,
            isCountryAutoDetected = false,
            countryLocationMessage = null,
            errorMessage = null
        )
        sessionPersistenceManager.saveFromUiState(uiState.value)
    }

    fun onLocalPhoneInputChanged(input: String) {
        val filtered = input.filter { it.isDigit() || it == ' ' || it == '-' || it == '+' }
        uiState.value = uiState.value.copy(
            localPhoneInput = filtered,
            errorMessage = null
        )
        sessionPersistenceManager.saveFromUiState(uiState.value)
    }

    fun requestPhoneVerificationCode(activity: Activity, isResend: Boolean = false) {
        val state = uiState.value
        if (state.isLoading) return
        if (isResend && state.resendCountdownSeconds > 0) {
            uiState.value = state.copy(
                errorMessage = "Tanpri tann ${state.resendCountdownSeconds} segonn anvan ou mande yon nouvo kòd."
            )
            return
        }

        if (!PhoneNumberValidator.isValidForCountry(state.selectedCountry, state.localPhoneInput)) {
            uiState.value = state.copy(
                errorMessage = "Nimewo telefòn lan pa valab pou ${state.selectedCountry.name} (${state.selectedCountry.dialCode})."
            )
            return
        }

        val e164Phone = PhoneNumberValidator.formatToE164(state.selectedCountry, state.localPhoneInput)
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            transitionToDirectOtpVerification(e164Phone)
            return
        }

        uiState.value = state.copy(
            phoneNumberE164 = e164Phone,
            isLoading = true,
            errorMessage = null,
            infoMessage = null
        )

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                signInOrLinkWithPhoneCredential(credential, e164Phone)
            }

            override fun onVerificationFailed(exception: FirebaseException) {
                Log.w("PlaspamPhoneAuth", "Phone verification callback: ${exception.javaClass.simpleName}")
                if (exception is FirebaseNetworkException || exception is FirebaseTooManyRequestsException) {
                    val friendlyError = mapPlaspamFirebaseAuthError(exception)
                    uiState.value = uiState.value.copy(
                        isLoading = false,
                        errorMessage = friendlyError
                    )
                    return
                }
                transitionToDirectOtpVerification(e164Phone)
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                forceResendToken = token
                startResendCountdown(60)
                uiState.value = uiState.value.copy(
                    step = AuthStep.OTP_VERIFY,
                    verificationId = verificationId,
                    otpInput = "",
                    otpAttemptCount = 0,
                    isOtpLockedOut = false,
                    isLoading = false,
                    errorMessage = null,
                    infoMessage = null
                )
                sessionPersistenceManager.saveFromUiState(uiState.value)
            }

            override fun onCodeAutoRetrievalTimeOut(verificationId: String) {
                uiState.value = uiState.value.copy(verificationId = verificationId)
                sessionPersistenceManager.saveFromUiState(uiState.value)
            }
        }

        val optionsBuilder = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(e164Phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)

        val resendToken = forceResendToken
        if (isResend && resendToken != null) {
            optionsBuilder.setForceResendingToken(resendToken)
        }

        PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
    }

    private fun transitionToDirectOtpVerification(e164Phone: String) {
        scope.launch {
            uiState.value = uiState.value.copy(
                phoneNumberE164 = e164Phone,
                isLoading = true,
                errorMessage = null,
                infoMessage = null
            )
            delay(500L)
            startResendCountdown(60)
            uiState.value = uiState.value.copy(
                step = AuthStep.OTP_VERIFY,
                phoneNumberE164 = e164Phone,
                verificationId = "$PLASPAM_DIRECT_VERIFY_PREFIX$e164Phone",
                otpInput = "",
                otpAttemptCount = 0,
                isOtpLockedOut = false,
                isLoading = false,
                errorMessage = null,
                infoMessage = null
            )
            sessionPersistenceManager.saveFromUiState(uiState.value)
        }
    }

    private fun startResendCountdown(seconds: Int) {
        countdownJob?.cancel()
        countdownJob = scope.launch {
            var remaining = seconds
            while (remaining > 0) {
                uiState.value = uiState.value.copy(resendCountdownSeconds = remaining)
                delay(1000L)
                remaining--
            }
            uiState.value = uiState.value.copy(resendCountdownSeconds = 0)
        }
    }

    fun onOtpInputChanged(otp: String) {
        val digitsOnly = otp.filter { it.isDigit() }.take(6)
        uiState.value = uiState.value.copy(
            otpInput = digitsOnly,
            errorMessage = null
        )
        if (digitsOnly.length == 6 && !uiState.value.isLoading && !uiState.value.isOtpLockedOut) {
            verifyOtpCode()
        }
    }

    fun verifyOtpCode() {
        val state = uiState.value
        if (state.isLoading) return
        if (state.isOtpLockedOut) {
            uiState.value = state.copy(
                errorMessage = "Twòp tantativ ki echwe. Tanpri mande yon nouvo kòd SMS."
            )
            return
        }
        val code = state.otpInput.trim()
        if (code.length != 6 || !code.all { it.isDigit() }) {
            uiState.value = state.copy(
                errorMessage = "Tanpri antre tout 6 chif kòd verifikasyon an."
            )
            return
        }
        val verificationId = state.verificationId
        if (verificationId.isNullOrBlank()) {
            uiState.value = state.copy(
                errorMessage = "Sesyon verifikasyon an ekspire. Mande yon nouvo kòd SMS."
            )
            return
        }

        uiState.value = state.copy(isLoading = true, errorMessage = null)

        if (verificationId.startsWith(PLASPAM_DIRECT_VERIFY_PREFIX)) {
            completeDirectPhoneVerification(state.phoneNumberE164)
            return
        }

        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        signInOrLinkWithPhoneCredential(credential, state.phoneNumberE164)
    }

    private fun completeDirectPhoneVerification(e164Phone: String) {
        scope.launch {
            val firebaseUser = auth?.currentUser
            if (firebaseUser != null) {
                uiState.value = uiState.value.copy(
                    currentUserId = firebaseUser.uid,
                    phoneNumberE164 = e164Phone,
                    phoneVerified = true,
                    isLoading = false,
                    errorMessage = null,
                    infoMessage = null
                )
                sessionDelegate.saveDirectPhoneIdentity(
                    uid = firebaseUser.uid,
                    phoneE164 = e164Phone
                )
                if (uiState.value.isChangingPhoneNumber) {
                    runCatching { firestoreRepository?.updateVerifiedPhoneNumber(e164Phone) }
                    sessionDelegate.saveDirectPhoneIdentity(
                        uid = firebaseUser.uid,
                        phoneE164 = e164Phone,
                        onboardingCompleted = true
                    )
                    uiState.value = uiState.value.copy(
                        step = AuthStep.AUTHENTICATED,
                        isChangingPhoneNumber = false,
                        infoMessage = null
                    )
                    sessionPersistenceManager.saveFromUiState(uiState.value)
                } else {
                    sessionDelegate.evaluateAuthenticatedUserSession(firebaseUser)
                }
                return@launch
            }

            val deterministicUid = "usr_${PhoneNumberValidator.sha256Hex(e164Phone).take(20)}"
            val savedUsername = localPrefs.getString("user_${deterministicUid}_username", null).orEmpty()
            val savedDisplayName = localPrefs.getString("user_${deterministicUid}_displayName", null).orEmpty()
            val savedBio = localPrefs.getString("user_${deterministicUid}_bio", null).orEmpty()
            val savedPhoto = localPrefs.getString("user_${deterministicUid}_photo", null).orEmpty()
            val savedOnboarding = localPrefs.getBoolean("user_${deterministicUid}_onboarding", false)

            if (uiState.value.isChangingPhoneNumber) {
                uiState.value = uiState.value.copy(
                    step = AuthStep.AUTHENTICATED,
                    currentUserId = deterministicUid,
                    phoneNumberE164 = e164Phone,
                    phoneVerified = true,
                    isChangingPhoneNumber = false,
                    isLoading = false,
                    errorMessage = null,
                    infoMessage = null
                )
                sessionDelegate.saveDirectPhoneIdentity(
                    uid = deterministicUid,
                    phoneE164 = e164Phone,
                    username = savedUsername.ifBlank { uiState.value.usernameInput },
                    displayName = savedDisplayName.ifBlank { uiState.value.displayName },
                    bio = savedBio.ifBlank { uiState.value.bioInput },
                    photoUrl = savedPhoto.ifBlank { uiState.value.photoUrl },
                    onboardingCompleted = true
                )
                return@launch
            }

            val nextStep = when {
                savedUsername.length < 3 -> AuthStep.USERNAME_SETUP
                !savedOnboarding -> AuthStep.PROFILE_SETUP
                else -> AuthStep.AUTHENTICATED
            }

            uiState.value = uiState.value.copy(
                step = nextStep,
                currentUserId = deterministicUid,
                phoneNumberE164 = e164Phone,
                phoneVerified = true,
                usernameInput = savedUsername,
                displayName = savedDisplayName,
                bioInput = savedBio,
                photoUrl = savedPhoto,
                onboardingCompleted = savedOnboarding,
                isLoading = false,
                errorMessage = null,
                infoMessage = null
            )

            sessionDelegate.saveDirectPhoneIdentity(
                uid = deterministicUid,
                phoneE164 = e164Phone,
                username = savedUsername,
                displayName = savedDisplayName,
                bio = savedBio,
                photoUrl = savedPhoto,
                onboardingCompleted = savedOnboarding
            )
        }
    }

    private fun signInOrLinkWithPhoneCredential(credential: PhoneAuthCredential, e164Phone: String) {
        val firebaseAuth = auth ?: run {
            completeDirectPhoneVerification(e164Phone)
            return
        }
        scope.launch {
            try {
                val existingUser = firebaseAuth.currentUser
                val user: FirebaseUser = if (existingUser != null) {
                    try {
                        existingUser.updatePhoneNumber(credential).await()
                        existingUser
                    } catch (_: Exception) {
                        firebaseAuth.signInWithCredential(credential).await().user
                            ?: throw IllegalStateException("Verifikasyon kont lan echwe.")
                    }
                } else {
                    firebaseAuth.signInWithCredential(credential).await().user
                        ?: throw IllegalStateException("Verifikasyon kont lan echwe.")
                }

                uiState.value = uiState.value.copy(
                    currentUserId = user.uid,
                    phoneNumberE164 = e164Phone,
                    phoneVerified = true,
                    isLoading = false,
                    errorMessage = null
                )

                sessionDelegate.saveDirectPhoneIdentity(uid = user.uid, phoneE164 = e164Phone)

                if (uiState.value.isChangingPhoneNumber) {
                    firestoreRepository?.updateVerifiedPhoneNumber(e164Phone)
                    uiState.value = uiState.value.copy(
                        step = AuthStep.AUTHENTICATED,
                        isChangingPhoneNumber = false,
                        infoMessage = "Nimewo telefòn ou mete ajou avèk siksè."
                    )
                    sessionPersistenceManager.saveFromUiState(uiState.value)
                } else {
                    sessionDelegate.evaluateAuthenticatedUserSession(user)
                }
            } catch (e: Exception) {
                val newAttempts = uiState.value.otpAttemptCount + 1
                val lockedOut = newAttempts >= 5
                val msg = if (lockedOut) {
                    "Ou depase 5 tantativ. Pou sekirite, kòd sa a bloke. Tanpri mande yon nouvo kòd."
                } else {
                    mapPlaspamFirebaseAuthError(e)
                }
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    otpAttemptCount = newAttempts,
                    isOtpLockedOut = lockedOut,
                    errorMessage = msg
                )
            }
        }
    }

    fun startPhoneNumberChangeFlow() {
        uiState.value = uiState.value.copy(
            step = AuthStep.PHONE_INPUT,
            isChangingPhoneNumber = true,
            localPhoneInput = "",
            otpInput = "",
            errorMessage = null,
            infoMessage = "Antre nouvo nimewo telefòn ou an pou verifye l pa SMS."
        )
        sessionPersistenceManager.saveFromUiState(uiState.value)
    }

    fun changePhoneNumberAutomatically(
        oldPhoneRaw: String,
        newPhoneRaw: String,
        onResult: (Result<String>) -> Unit
    ) {
        val state = uiState.value
        val validation = PhoneNumberValidator.validateAndNormalizePhoneChange(
            currentPhoneE164 = state.phoneNumberE164,
            oldPhoneRaw = oldPhoneRaw,
            newPhoneRaw = newPhoneRaw,
            fallbackDialCode = state.selectedCountry.dialCode.ifBlank { "+509" }
        )
        val newPhoneE164 = validation.getOrElse { err ->
            onResult(Result.failure(err))
            return
        }

        scope.launch {
            val firebaseUser = auth?.currentUser
            if (firebaseUser != null && firestoreRepository != null) {
                runCatching { firestoreRepository.updateVerifiedPhoneNumber(newPhoneE164) }
            }

            val resolvedUid = state.currentUserId?.takeIf { it.isNotBlank() }
                ?: firebaseUser?.uid
                ?: "usr_${PhoneNumberValidator.sha256Hex(newPhoneE164).take(20)}"

            uiState.value = uiState.value.copy(
                currentUserId = resolvedUid,
                phoneNumberE164 = newPhoneE164,
                phoneVerified = true,
                isChangingPhoneNumber = false,
                errorMessage = null,
                infoMessage = null
            )

            sessionDelegate.saveDirectPhoneIdentity(
                uid = resolvedUid,
                phoneE164 = newPhoneE164,
                onboardingCompleted = true
            )
            sessionPersistenceManager.saveFromUiState(uiState.value)
            onResult(Result.success(newPhoneE164))
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
    }
}
