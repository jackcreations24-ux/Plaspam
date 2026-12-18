package com.zoutiw.plaspam

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.zoutiw.plaspam.auth.AuthUiState
import com.zoutiw.plaspam.auth.AuthViewModel
import com.zoutiw.plaspam.data.model.AppSettings
import com.zoutiw.plaspam.data.model.PersonalAutoReplyConfig
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.ui.screens.AccountPasswordScreen
import com.zoutiw.plaspam.ui.screens.AccountRecoveryScreen
import com.zoutiw.plaspam.ui.screens.PersonalAutoReplyScreen
import com.zoutiw.plaspam.ui.screens.PrivacySettingsScreen
import com.zoutiw.plaspam.ui.screens.SettingsScreen

@Composable
internal fun PlaspamSettingsOverlayRouter(
    activity: FragmentActivity,
    authViewModel: AuthViewModel,
    authState: AuthUiState,
    repository: PlaspamRepository,
    settingsManager: SettingsManager?,
    appSettings: AppSettings,
    currentUser: User,
    personalAutoReplyConfig: PersonalAutoReplyConfig,
    isSettingsOpen: Boolean,
    onSettingsOpenChange: (Boolean) -> Unit,
    isPrivacySettingsOpen: Boolean,
    onPrivacySettingsOpenChange: (Boolean) -> Unit,
    isAccountPasswordOpen: Boolean,
    onAccountPasswordOpenChange: (Boolean) -> Unit,
    isAccountRecoveryOpen: Boolean,
    onAccountRecoveryOpenChange: (Boolean) -> Unit,
    isPersonalAutoReplyOpen: Boolean,
    onPersonalAutoReplyOpenChange: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    when {
        isPersonalAutoReplyOpen -> PersonalAutoReplyScreen(
            config = personalAutoReplyConfig,
            onSave = { enabled, message -> repository.savePersonalAutoReplyConfig(enabled, message) },
            onBack = { onPersonalAutoReplyOpenChange(false) },
            modifier = Modifier.fillMaxSize()
        )
        isAccountPasswordOpen -> AccountPasswordScreen(
            accountEmail = authViewModel.currentAccountEmail().ifBlank { authState.email },
            username = authState.usernameInput.ifBlank { currentUser.username },
            hasPasswordAuth = authState.hasPasswordAuth,
            onCreatePassword = { newPwd, confirmPwd, onResult -> authViewModel.createAccountPassword(newPwd, confirmPwd, onResult) },
            onChangePassword = { currPwd, newPwd, confirmPwd, onResult -> authViewModel.changeAccountPassword(currPwd, newPwd, confirmPwd, onResult) },
            onReauthenticateWithGoogleIdToken = { idToken, onResult -> authViewModel.reauthenticateWithGoogleIdToken(idToken, onResult) },
            onOpenAccountRecovery = { onAccountPasswordOpenChange(false); onAccountRecoveryOpenChange(true) },
            onBack = { onAccountPasswordOpenChange(false) },
            modifier = Modifier.fillMaxSize()
        )
        isAccountRecoveryOpen -> AccountRecoveryScreen(
            isAuthenticatedContext = true,
            authenticatedEmail = authViewModel.currentAccountEmail().ifBlank { authState.email },
            authenticatedUsername = authState.usernameInput.ifBlank { currentUser.username },
            onInitiateRecovery = { identifier, onResult -> authViewModel.initiateAccountRecovery(identifier, onResult) },
            onSendRecoveryEmail = { email, onResult -> authViewModel.sendRecoveryEmail(email, onResult) },
            onSyncRecoveryHandle = { authViewModel.syncRecoveryHandleInBackground() },
            onBack = { onAccountRecoveryOpenChange(false) },
            modifier = Modifier.fillMaxSize()
        )
        isPrivacySettingsOpen -> PrivacySettingsScreen(
            privacySettings = authState.privacySettings,
            isPrivateProfile = appSettings.isPrivateProfile,
            userEmail = authState.email,
            userPhoneNumber = authState.phoneNumberE164,
            username = authState.usernameInput.ifBlank { currentUser.username },
            isBiometricEnabled = authState.isBiometricEnabled,
            onUpdatePrivacySettings = { authViewModel.updateFullPrivacySettings(it) },
            onTogglePrivateProfile = { settingsManager?.setPrivateProfile(it) },
            onToggleBiometric = { authViewModel.toggleBiometricEnabled(it) },
            onSubmitPhoneNumberChange = { oldPhone, newPhone, onResult -> authViewModel.changePhoneNumberAutomatically(oldPhone, newPhone, onResult) },
            onBack = { onPrivacySettingsOpenChange(false) },
            modifier = Modifier.fillMaxSize()
        )
        isSettingsOpen -> SettingsScreen(
            settings = appSettings,
            onBack = { onSettingsOpenChange(false) },
            onThemeChange = { settingsManager?.setThemeMode(it) },
            onLanguageChange = { settingsManager?.setLanguage(it) },
            onTextScaleChange = { settingsManager?.setTextScale(it) },
            onPrivateProfileToggle = { settingsManager?.setPrivateProfile(it) },
            onDataSaverToggle = { settingsManager?.setDataSaver(it) },
            onVideoQualityChange = { settingsManager?.setVideoQuality(it) },
            onAutoplayWifiToggle = { settingsManager?.setAutoplayWifiOnly(it) },
            onMuteByDefaultToggle = { settingsManager?.setMuteByDefault(it) },
            onBackgroundAudioToggle = { settingsManager?.setBackgroundAudio(it) },
            onSoundEffectsToggle = { settingsManager?.setSoundEffects(it) },
            onAudioNormalizationToggle = { settingsManager?.setAudioNormalization(it) },
            isBiometricEnabled = authState.isBiometricEnabled,
            onToggleBiometric = { authViewModel.toggleBiometricEnabled(it) },
            onLockSession = { authViewModel.lockSessionLocally() },
            onLogout = onLogout,
            verifiedPhoneNumber = authState.phoneNumberE164,
            discoverableByPhone = authState.privacySettings.discoverableByPhone,
            showPhoneNumber = authState.privacySettings.showPhoneNumber,
            onUpdatePhonePrivacy = { discoverable, showPhone -> authViewModel.onPrivacyToggleChanged(discoverable, showPhone) },
            onOpenPrivacySettings = { onPrivacySettingsOpenChange(true) },
            hasPasswordAuth = authState.hasPasswordAuth,
            onOpenAccountPassword = {
                authViewModel.refreshPasswordProviderStatus()
                onAccountPasswordOpenChange(true)
            },
            onOpenAccountRecovery = { onAccountRecoveryOpenChange(true) },
            personalAutoReplyEnabled = personalAutoReplyConfig.enabled,
            personalAutoReplyMessage = personalAutoReplyConfig.message,
            onOpenPersonalAutoReply = { onPersonalAutoReplyOpenChange(true) },
            onDeleteAccount = {
                onSettingsOpenChange(false)
                authViewModel.deleteAccount(activity)
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
