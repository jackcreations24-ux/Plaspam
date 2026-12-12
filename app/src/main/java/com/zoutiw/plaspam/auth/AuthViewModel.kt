package com.zoutiw.plaspam.auth

import android.app.Activity
import android.app.Application
import android.content.Context
import android.util.Log
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.zoutiw.plaspam.data.model.CountryDialCode
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val auth: FirebaseAuth? = try {
        Firebase.auth
    } catch (t: Throwable) {
        Log.e("AuthViewModel", "FirebaseAuth initialization failed", t)
        null
    }

    private val firestoreRepository: PlaspamFirestoreRepository? = try {
        PlaspamFirestoreRepository(application.applicationContext)
    } catch (t: Throwable) {
        Log.e("AuthViewModel", "Firestore repository initialization failed", t)
        null
    }

    private val localPrefs = application.applicationContext.getSharedPreferences(
        PLASPAM_VERIFIED_IDENTITY_PREFS,
        Context.MODE_PRIVATE
    )

    val sessionPersistenceManager = SessionPersistenceManager(application.applicationContext)

    private val _uiState: MutableStateFlow<AuthUiState> = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private lateinit var onboardingDelegate: PlaspamAuthOnboardingProfileDelegate

    private val sessionDelegate = PlaspamAuthSessionStorageDelegate(
        auth = auth,
        firestoreRepository = firestoreRepository,
        localPrefs = localPrefs,
        sessionPersistenceManager = sessionPersistenceManager,
        uiState = _uiState,
        scope = viewModelScope,
        onSuggestUsername = { suggested ->
            if (::onboardingDelegate.isInitialized) {
                onboardingDelegate.onUsernameInputChanged(suggested)
            } else {
                _uiState.value = _uiState.value.copy(usernameInput = suggested.trim().removePrefix("@").take(24))
            }
        }
    )

    private val phoneOtpDelegate = PlaspamAuthPhoneOtpDelegate(
        auth = auth,
        firestoreRepository = firestoreRepository,
        localPrefs = localPrefs,
        sessionPersistenceManager = sessionPersistenceManager,
        sessionDelegate = sessionDelegate,
        uiState = _uiState,
        scope = viewModelScope
    )

    private val credentialDelegate: PlaspamAuthCredentialAndBiometricDelegate

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        if (user == null) {
            sessionDelegate.cancelIdentityObserver()
            val state = _uiState.value
            val hasActiveDirectPhoneSession = (state.phoneVerified || state.step == AuthStep.AUTHENTICATED) &&
                !state.currentUserId.isNullOrBlank()
            val isInPhoneFlow = state.step in setOf(
                AuthStep.PHONE_INPUT,
                AuthStep.OTP_VERIFY,
                AuthStep.USERNAME_SETUP,
                AuthStep.PROFILE_SETUP,
                AuthStep.CONTACT_DISCOVERY
            )
            if (!hasActiveDirectPhoneSession && !isInPhoneFlow) {
                val restored = sessionDelegate.restoreDirectPhoneSessionIfPresent()
                if (!restored) {
                    _uiState.value = _uiState.value.copy(
                        step = AuthStep.WELCOME,
                        currentUserId = null,
                        isLoading = false,
                        isChangingPhoneNumber = false
                    )
                }
            }
        } else if (
            _uiState.value.currentUserId != user.uid ||
            _uiState.value.step == AuthStep.LOADING ||
            _uiState.value.step == AuthStep.WELCOME
        ) {
            sessionDelegate.evaluateAuthenticatedUserSession(user)
        }
    }

    init {
        onboardingDelegate = PlaspamAuthOnboardingProfileDelegate(
            auth = auth,
            firestoreRepository = firestoreRepository,
            sessionPersistenceManager = sessionPersistenceManager,
            sessionDelegate = sessionDelegate,
            uiState = _uiState,
            scope = viewModelScope
        )
        credentialDelegate = PlaspamAuthCredentialAndBiometricDelegate(
            application = application,
            auth = auth,
            firestoreRepository = firestoreRepository,
            localPrefs = localPrefs,
            sessionPersistenceManager = sessionPersistenceManager,
            sessionDelegate = sessionDelegate,
            phoneOtpDelegate = phoneOtpDelegate,
            onboardingDelegate = onboardingDelegate,
            uiState = _uiState,
            scope = viewModelScope
        )

        _uiState.value = sessionDelegate.buildInitialAuthUiState()
        credentialDelegate.checkBiometricAvailability()
        val restoredBeforeAuthListener = sessionDelegate.restoreDirectPhoneSessionIfPresent(
            preloadedSnapshot = sessionDelegate.cachedInitialSnapshot
        )
        auth?.addAuthStateListener(authStateListener)
        val initialUser = auth?.currentUser
        if (initialUser != null) {
            sessionDelegate.evaluateAuthenticatedUserSession(initialUser)
        } else if (!restoredBeforeAuthListener && _uiState.value.step == AuthStep.LOADING) {
            _uiState.value = _uiState.value.copy(step = AuthStep.WELCOME, isLoading = false)
        }
        sessionDelegate.cachedInitialSnapshot = null
    }

    fun startPhoneRegistrationFlow() {
        _uiState.value = _uiState.value.copy(
            step = AuthStep.PHONE_INPUT,
            errorMessage = null,
            infoMessage = null
        )
        sessionPersistenceManager.saveFromUiState(_uiState.value, explicitlyLoggedOut = false)
    }

    fun navigateBackInAuthFlow() {
        val current = _uiState.value
        val previous = when (current.step) {
            AuthStep.PHONE_INPUT -> if (current.isChangingPhoneNumber) AuthStep.AUTHENTICATED else AuthStep.WELCOME
            AuthStep.OTP_VERIFY -> AuthStep.PHONE_INPUT
            AuthStep.PROFILE_SETUP -> AuthStep.USERNAME_SETUP
            AuthStep.CONTACT_DISCOVERY -> AuthStep.PROFILE_SETUP
            else -> current.step
        }
        _uiState.value = current.copy(
            step = previous,
            isChangingPhoneNumber = if (previous == AuthStep.AUTHENTICATED) false else current.isChangingPhoneNumber,
            errorMessage = null,
            infoMessage = null
        )
        sessionPersistenceManager.saveFromUiState(_uiState.value)
    }

    fun selectCountry(country: CountryDialCode) = phoneOtpDelegate.selectCountry(country)

    fun onLocalPhoneInputChanged(input: String) = phoneOtpDelegate.onLocalPhoneInputChanged(input)

    fun requestPhoneVerificationCode(activity: Activity, isResend: Boolean = false) =
        phoneOtpDelegate.requestPhoneVerificationCode(activity, isResend)

    fun setAuthLoading(loading: Boolean) {
        _uiState.value = _uiState.value.copy(isLoading = loading)
    }

    fun setGoogleLoading(loading: Boolean) {
        _uiState.value = _uiState.value.copy(isGoogleLoading = loading)
    }

    fun onOtpInputChanged(otp: String) = phoneOtpDelegate.onOtpInputChanged(otp)

    fun verifyOtpCode() = phoneOtpDelegate.verifyOtpCode()

    fun onUsernameInputChanged(raw: String) = onboardingDelegate.onUsernameInputChanged(raw)

    fun submitUniqueUsername() = onboardingDelegate.submitUniqueUsername()

    fun onDisplayNameChanged(name: String) = onboardingDelegate.onDisplayNameChanged(name)

    fun onBioInputChanged(bio: String) = onboardingDelegate.onBioInputChanged(bio)

    fun syncUpdatedProfile(
        displayName: String,
        username: String,
        bio: String,
        photoUrl: String = _uiState.value.photoUrl
    ) = onboardingDelegate.syncUpdatedProfile(displayName, username, bio, photoUrl)

    fun onProfilePhotoSelected(uriString: String) = onboardingDelegate.onProfilePhotoSelected(uriString)

    fun onPrivacyToggleChanged(discoverableByPhone: Boolean, showPhoneNumber: Boolean) =
        onboardingDelegate.onPrivacyToggleChanged(discoverableByPhone, showPhoneNumber)

    fun updateFullPrivacySettings(updated: UserPrivacySettings) =
        onboardingDelegate.updateFullPrivacySettings(updated)

    fun submitProfileSetup() = onboardingDelegate.submitProfileSetup()

    fun runOptionalContactDiscovery(context: Context) = onboardingDelegate.runOptionalContactDiscovery(context)

    fun finishOnboardingToMainApp() = onboardingDelegate.finishOnboardingToMainApp()

    fun startPhoneNumberChangeFlow() = phoneOtpDelegate.startPhoneNumberChangeFlow()

    fun changePhoneNumberAutomatically(
        oldPhoneRaw: String,
        newPhoneRaw: String,
        onResult: (Result<String>) -> Unit
    ) = phoneOtpDelegate.changePhoneNumberAutomatically(oldPhoneRaw, newPhoneRaw, onResult)

    fun deleteAccount(context: Context? = null) = credentialDelegate.deleteAccount(context)

    fun onAuthSuccess() {
        val user = auth?.currentUser
        if (user != null) {
            sessionDelegate.evaluateAuthenticatedUserSession(user)
        } else if (!sessionDelegate.restoreDirectPhoneSessionIfPresent()) {
            _uiState.value = _uiState.value.copy(
                step = AuthStep.WELCOME,
                isLoading = false
            )
        }
    }

    fun onAuthError(message: String) {
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            errorMessage = message
        )
    }

    fun lockSessionLocally() {
        _uiState.value = _uiState.value.copy(isSessionLockedLocally = true)
    }

    fun unlockSessionBiometrically(activity: FragmentActivity, onResult: (Boolean) -> Unit) =
        credentialDelegate.unlockSessionBiometrically(activity, onResult)

    fun toggleBiometricEnabled(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(isBiometricEnabled = enabled)
        sessionPersistenceManager.saveFromUiState(_uiState.value)
    }

    fun setWelcomeLanguageCode(languageCode: String) {
        sessionPersistenceManager.saveWelcomeLanguageCode(languageCode)
    }

    fun getWelcomeLanguageCode(): String = sessionPersistenceManager.getWelcomeLanguageCode()

    fun logout(context: Context? = null) = credentialDelegate.logout(context)

    override fun onCleared() {
        super.onCleared()
        sessionDelegate.cancelIdentityObserver()
        phoneOtpDelegate.cancelCountdown()
        onboardingDelegate.cancelUsernameCheck()
        auth?.removeAuthStateListener(authStateListener)
    }
}
