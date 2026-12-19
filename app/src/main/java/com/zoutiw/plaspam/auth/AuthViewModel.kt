package com.zoutiw.plaspam.auth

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
import com.zoutiw.plaspam.data.remote.PlaspamContactsAndRecoveryRepository
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.util.DeviceCountryDetector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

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

    private val contactsAndRecoveryRepository: PlaspamContactsAndRecoveryRepository? = try {
        PlaspamContactsAndRecoveryRepository(application.applicationContext)
    } catch (t: Throwable) {
        Log.e("AuthViewModel", "Contacts/Recovery repository initialization failed", t)
        null
    }

    private val localPrefs = application.applicationContext.getSharedPreferences(
        PLASPAM_VERIFIED_IDENTITY_PREFS,
        Context.MODE_PRIVATE
    )

    val sessionPersistenceManager = SessionPersistenceManager(application.applicationContext)

    private val _uiState: MutableStateFlow<AuthUiState> = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val recoveryController: AuthAccountRecoveryController by lazy {
        AuthAccountRecoveryController(
            auth = auth,
            recoveryRepository = contactsAndRecoveryRepository,
            uiState = _uiState,
            scope = viewModelScope,
            onEmailPasswordAuthSuccess = ::onAuthSuccess
        )
    }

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

    private val credentialDelegate: PlaspamAuthCredentialAndBiometricDelegate

    @Volatile
    private var initialReconciliationComplete: Boolean = false
    @Volatile
    private var isCleared: Boolean = false

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        if (!initialReconciliationComplete || isCleared) return@AuthStateListener
        val user = firebaseAuth.currentUser
        if (user == null) {
            sessionDelegate.cancelIdentityObserver()
            val state = _uiState.value
            val hasActivePersistedSession = state.step == AuthStep.AUTHENTICATED &&
                !state.currentUserId.isNullOrBlank()
            val isInUnauthenticatedSubFlow = state.step in setOf(
                AuthStep.LOADING,
                AuthStep.WELCOME,
                AuthStep.SIGN_IN,
                AuthStep.ACCOUNT_RECOVERY,
                AuthStep.USERNAME_SETUP,
                AuthStep.PROFILE_SETUP
            )
            if (!hasActivePersistedSession && !isInUnauthenticatedSubFlow) {
                val restored = sessionDelegate.restorePersistedSessionIfPresent()
                if (!restored) {
                    _uiState.value = _uiState.value.copy(
                        step = AuthStep.WELCOME,
                        currentUserId = null,
                        isLoading = false,
                        hasPasswordAuth = false
                    )
                }
            }
        } else if (
            _uiState.value.currentUserId != user.uid ||
            _uiState.value.step == AuthStep.LOADING ||
            _uiState.value.step == AuthStep.WELCOME ||
            _uiState.value.step == AuthStep.SIGN_IN ||
            _uiState.value.step == AuthStep.ACCOUNT_RECOVERY
        ) {
            val hasPassword = recoveryController.hasPasswordProvider()
            if (_uiState.value.hasPasswordAuth != hasPassword) {
                _uiState.value = _uiState.value.copy(hasPasswordAuth = hasPassword)
            }
            sessionDelegate.evaluateAuthenticatedUserSession(user)
            syncRecoveryHandleInBackground()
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
            onboardingDelegate = onboardingDelegate,
            uiState = _uiState,
            scope = viewModelScope
        )

        val cachedUiState = runCatching {
            sessionDelegate.buildInitialAuthUiStateFromCache()
        }.getOrNull()

        if (cachedUiState != null) {
            _uiState.value = cachedUiState
        }

        credentialDelegate.checkBiometricAvailability()

        if (cachedUiState != null) {
            initialReconciliationComplete = true
            runCatching { auth?.addAuthStateListener(authStateListener) }
            val initialUser = runCatching { auth?.currentUser }.getOrNull()
            if (initialUser != null) {
                runCatching { sessionDelegate.evaluateAuthenticatedUserSession(initialUser) }
            }
            sessionDelegate.cachedInitialSnapshot = null
        } else {
            // Reconcile disk/Keystore snapshot asynchronously before attaching authStateListener to avoid startup race
            viewModelScope.launch {
                val reconciledState = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    runCatching { sessionDelegate.buildInitialAuthUiState() }
                        .onFailure { t -> Log.e("AuthViewModel", "Failed to build initial auth state", t) }
                        .getOrDefault(AuthUiState(step = AuthStep.WELCOME, isLoading = false))
                }
                if (isCleared) return@launch
                _uiState.value = reconciledState
                val restored = runCatching {
                    sessionDelegate.restorePersistedSessionIfPresent(
                        preloadedSnapshot = sessionDelegate.cachedInitialSnapshot
                    )
                }.getOrDefault(false)

                if (isCleared) return@launch
                initialReconciliationComplete = true
                runCatching { auth?.addAuthStateListener(authStateListener) }

                val activeUser = runCatching { auth?.currentUser }.getOrNull()
                if (activeUser != null) {
                    runCatching { sessionDelegate.evaluateAuthenticatedUserSession(activeUser) }
                } else if (!restored && _uiState.value.step == AuthStep.LOADING) {
                    _uiState.value = _uiState.value.copy(step = AuthStep.WELCOME, isLoading = false)
                }
                sessionDelegate.cachedInitialSnapshot = null
            }
        }
    }

    fun proceedFromWelcomeToSignIn() {
        _uiState.value = _uiState.value.copy(
            step = AuthStep.SIGN_IN,
            errorMessage = null,
            infoMessage = null
        )
        sessionPersistenceManager.saveFromUiState(_uiState.value)
    }

    fun startAccountRecoveryFlow() {
        _uiState.value = _uiState.value.copy(
            step = AuthStep.ACCOUNT_RECOVERY,
            errorMessage = null,
            infoMessage = null
        )
    }

    fun navigateBackInAuthFlow() {
        val current = _uiState.value
        val previous = when (current.step) {
            AuthStep.SIGN_IN -> AuthStep.WELCOME
            AuthStep.ACCOUNT_RECOVERY -> AuthStep.SIGN_IN
            AuthStep.PROFILE_SETUP -> AuthStep.USERNAME_SETUP
            AuthStep.LOADING -> AuthStep.WELCOME
            else -> current.step
        }
        _uiState.value = current.copy(
            step = previous,
            errorMessage = null,
            infoMessage = null
        )
        sessionPersistenceManager.saveFromUiState(_uiState.value)
    }

    fun selectCountry(country: CountryDialCode) {
        _uiState.value = _uiState.value.copy(
            selectedCountry = country,
            optionalSelectedCountry = country,
            isCountryAutoDetected = false,
            countryLocationMessage = null,
            errorMessage = null
        )
        sessionPersistenceManager.saveFromUiState(_uiState.value)
    }

    fun clearOptionalCountry() {
        _uiState.value = _uiState.value.copy(
            optionalSelectedCountry = null,
            isCountryAutoDetected = false,
            countryLocationMessage = null
        )
    }

    fun detectCountryFromDeviceLocation(context: Context) {
        if (_uiState.value.isDetectingCountry) return
        _uiState.value = _uiState.value.copy(
            isDetectingCountry = true,
            countryLocationMessage = null,
            errorMessage = null
        )
        viewModelScope.launch {
            when (val result = DeviceCountryDetector.detectCountryFromDeviceLocation(context)) {
                is DeviceCountryDetector.DetectionResult.Detected -> {
                    _uiState.value = _uiState.value.copy(
                        selectedCountry = result.country,
                        optionalSelectedCountry = result.country,
                        isCountryAutoDetected = true,
                        isDetectingCountry = false,
                        countryLocationMessage = "Peyi ou detekte otomatikman: ${result.country.flagEmoji} ${result.country.name}"
                    )
                    sessionPersistenceManager.saveFromUiState(_uiState.value)
                }
                DeviceCountryDetector.DetectionResult.PermissionRequired -> {
                    _uiState.value = _uiState.value.copy(
                        isDetectingCountry = false,
                        countryLocationMessage = "Pèmèt lokalizasyon aparèy la pou detekte peyi w otomatikman, oswa chwazi l manyèlman."
                    )
                }
                DeviceCountryDetector.DetectionResult.Unavailable -> {
                    _uiState.value = _uiState.value.copy(
                        isDetectingCountry = false,
                        countryLocationMessage = "Nou pa t ka detekte peyi a otomatikman. Tanpri chwazi peyi ou manyèlman nan lis la."
                    )
                }
            }
        }
    }

    fun onLocationPermissionDenied() {
        _uiState.value = _uiState.value.copy(
            isDetectingCountry = false,
            countryLocationMessage = "Lokalizasyon pa aktive. Ou ka chwazi peyi ou manyèlman nan lis la."
        )
    }

    fun setAuthLoading(loading: Boolean) {
        _uiState.value = _uiState.value.copy(isLoading = loading)
    }

    fun setGoogleLoading(loading: Boolean) {
        _uiState.value = _uiState.value.copy(isGoogleLoading = loading)
    }

    fun onUsernameInputChanged(raw: String) = onboardingDelegate.onUsernameInputChanged(raw)

    fun submitUniqueUsername() = onboardingDelegate.submitUniqueUsername()

    fun onDisplayNameChanged(name: String) = onboardingDelegate.onDisplayNameChanged(name)

    fun onBioInputChanged(bio: String) = onboardingDelegate.onBioInputChanged(bio)

    fun syncUpdatedProfile(
        displayName: String,
        username: String,
        bio: String,
        photoUrl: String = _uiState.value.photoUrl,
        coverUrl: String = _uiState.value.coverUrl
    ) = onboardingDelegate.syncUpdatedProfile(displayName, username, bio, photoUrl, coverUrl)

    fun onProfilePhotoSelected(uriString: String) = onboardingDelegate.onProfilePhotoSelected(uriString)

    fun onCoverPhotoSelected(uriString: String) = onboardingDelegate.onCoverPhotoSelected(uriString)

    fun onPrivacyToggleChanged(discoverableByPhone: Boolean, showPhoneNumber: Boolean) =
        onboardingDelegate.onPrivacyToggleChanged(discoverableByPhone, showPhoneNumber)

    fun updateFullPrivacySettings(updated: UserPrivacySettings) =
        onboardingDelegate.updateFullPrivacySettings(updated)

    fun submitProfileSetup() = onboardingDelegate.submitProfileSetup()

    fun changePhoneNumberAutomatically(
        oldPhoneRaw: String,
        newPhoneRaw: String,
        onResult: (Result<String>) -> Unit
    ) = onboardingDelegate.changePhoneNumberAutomatically(oldPhoneRaw, newPhoneRaw, onResult)

    fun deleteAccount(context: Context? = null) = credentialDelegate.deleteAccount(context)

    fun onAuthSuccess() {
        val user = auth?.currentUser
        val chosenCountry = _uiState.value.optionalSelectedCountry
        if (user != null) {
            if (chosenCountry != null) {
                runCatching {
                    val settings = SettingsManager.getInstance(getApplication())
                    if (settings.getCustomLocation(user.uid).isNullOrBlank()) {
                        settings.setCustomLocation(user.uid, chosenCountry.name)
                    }
                }
            }
            sessionDelegate.evaluateAuthenticatedUserSession(user)
        } else if (!sessionDelegate.restorePersistedSessionIfPresent()) {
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

    fun refreshPasswordProviderStatus(): Boolean = recoveryController.refreshPasswordProviderStatus()

    fun currentAccountEmail(): String = recoveryController.currentAccountEmail()

    fun syncRecoveryHandleInBackground(explicitUsername: String? = null) =
        recoveryController.syncRecoveryHandleInBackground(explicitUsername)

    fun createAccountPassword(
        newPassword: String,
        confirmPassword: String,
        onResult: (PasswordActionResult) -> Unit
    ) = recoveryController.createAccountPassword(newPassword, confirmPassword, onResult)

    fun changeAccountPassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onResult: (PasswordActionResult) -> Unit
    ) = recoveryController.changeAccountPassword(currentPassword, newPassword, confirmPassword, onResult)

    fun reauthenticateWithGoogleIdToken(
        idToken: String,
        onResult: (Result<Unit>) -> Unit
    ) = recoveryController.reauthenticateWithGoogleIdToken(idToken, onResult)

    fun initiateAccountRecovery(
        emailOrUsername: String,
        onResult: (AccountRecoveryLookupResult) -> Unit
    ) = recoveryController.initiateAccountRecovery(emailOrUsername, onResult)

    fun sendRecoveryEmail(
        email: String,
        onResult: (AccountRecoveryLookupResult) -> Unit
    ) = recoveryController.sendRecoveryEmail(email, onResult)

    fun signInWithEmailPassword(
        email: String,
        password: String,
        onResult: (Result<Unit>) -> Unit
    ) = recoveryController.signInWithEmailPassword(email, password, onResult)

    override fun onCleared() {
        super.onCleared()
        isCleared = true
        initialReconciliationComplete = false
        sessionDelegate.cancelIdentityObserver()
        onboardingDelegate.cancelUsernameCheck()
        runCatching { auth?.removeAuthStateListener(authStateListener) }
    }
}
