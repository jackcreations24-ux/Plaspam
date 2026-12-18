package com.zoutiw.plaspam.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.localization.AppStrings
import com.zoutiw.plaspam.data.model.ActivityStatusAudience
import com.zoutiw.plaspam.data.model.PhoneNumberValidator
import com.zoutiw.plaspam.data.model.ProfileVisibilityAudience
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.ui.theme.LocalAppLanguage
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

@Composable
fun PrivacySettingsScreen(
    privacySettings: UserPrivacySettings,
    isPrivateProfile: Boolean,
    userEmail: String,
    userPhoneNumber: String,
    username: String = "",
    isBiometricEnabled: Boolean = false,
    onUpdatePrivacySettings: (UserPrivacySettings) -> Unit,
    onTogglePrivateProfile: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit = {},
    onChangePhoneNumber: () -> Unit = {},
    onSubmitPhoneNumberChange: ((oldPhone: String, newPhone: String, onResult: (Result<String>) -> Unit) -> Unit)? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    var showPrivateConfirmDialog by remember { mutableStateOf(false) }
    var showChangePhoneDialog by remember { mutableStateOf(false) }
    var displayedPhoneNumber by remember(userPhoneNumber) { mutableStateOf(userPhoneNumber) }
    var oldPhoneInput by remember { mutableStateOf("") }
    var newPhoneInput by remember { mutableStateOf("") }
    var phoneChangeError by remember { mutableStateOf<String?>(null) }
    var isUpdatingPhone by remember { mutableStateOf(false) }

    BackHandler(enabled = showChangePhoneDialog && !isUpdatingPhone) {
        showChangePhoneDialog = false
    }

    BackHandler(enabled = !showChangePhoneDialog && showPrivateConfirmDialog) {
        showPrivateConfirmDialog = false
    }

    BackHandler(enabled = !showChangePhoneDialog && !showPrivateConfirmDialog) {
        onBack()
    }

    val effectiveEmailDisplay = userEmail.trim().ifBlank {
        if (username.isNotBlank()) "${username.lowercase()}@plaspam.com" else "itilizate@plaspam.com"
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("privacy_settings_screen"),
        containerColor = PlaspamGlassTokens.PrimaryBackground,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PlaspamGlassTokens.PrimaryBackground)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(42.dp)
                            .plaspam3DGlassOrb(elevation = 4.dp)
                            .clickable { onBack() }
                            .testTag("privacy_settings_back_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = AppStrings.get("settings_back", appLanguage),
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = AppStrings.get("privacy_screen_title", appLanguage),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .plaspam3DGlassOrb(elevation = 3.dp, isActive = true),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PlaspamGlassTokens.PrimaryBackground)
                .padding(innerPadding)
                .navigationBarsPadding()
                .testTag("privacy_settings_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "profile_info_visibility_section") {
                ProfileInfoVisibilitySection(
                    privacySettings = privacySettings,
                    effectiveEmailDisplay = effectiveEmailDisplay,
                    onUpdatePrivacySettings = onUpdatePrivacySettings
                )
            }

            item(key = "activity_status_section") {
                ActivityStatusSection(
                    privacySettings = privacySettings,
                    onUpdatePrivacySettings = onUpdatePrivacySettings
                )
            }

            item(key = "privacy_summary_preview") {
                PrivacySummaryPreviewCard(
                    privacySettings = privacySettings,
                    isPrivateProfile = isPrivateProfile
                )
            }

            item(key = "discovery_and_account_privacy_section") {
                DiscoveryAndAccountPrivacySection(
                    isPrivateProfile = isPrivateProfile,
                    isBiometricEnabled = isBiometricEnabled,
                    onRequestEnablePrivateProfile = { showPrivateConfirmDialog = true },
                    onDisablePrivateProfile = { onTogglePrivateProfile(false) },
                    onToggleBiometric = onToggleBiometric
                )
            }

            item(key = "privacy_bottom_actions") {
                PrivacyBottomActionsSection(
                    appLanguage = appLanguage,
                    onApplyStrictPreset = {
                        val strictPrivacy = UserPrivacySettings(
                            discoverableByPhone = false,
                            showPhoneNumber = false,
                            showEmail = false,
                            emailVisibility = ProfileVisibilityAudience.ONLY_ME,
                            phoneVisibility = ProfileVisibilityAudience.ONLY_ME,
                            showActivityStatus = false,
                            activityStatusVisibility = ActivityStatusAudience.NOBODY,
                            showLastSeen = false,
                            showBioAndDetails = true
                        )
                        onUpdatePrivacySettings(strictPrivacy)
                        Toast.makeText(
                            context,
                            "Maksimòm pwoteksyon konfidansyalite aktive!",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onSaveAndReturn = {
                        Toast.makeText(
                            context,
                            AppStrings.get("privacy_saved_toast", appLanguage),
                            Toast.LENGTH_SHORT
                        ).show()
                        onBack()
                    }
                )
            }
        }
    }

    if (showPrivateConfirmDialog) {
        PrivateModeConfirmDialog(
            onConfirmPrivate = {
                showPrivateConfirmDialog = false
                onTogglePrivateProfile(true)
                Toast.makeText(
                    context,
                    "Kont ou pase an Mòd Prive!",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = { showPrivateConfirmDialog = false }
        )
    }

    if (showChangePhoneDialog) {
        val submitPhoneChangeAction = {
            if (!isUpdatingPhone) {
                isUpdatingPhone = true
                phoneChangeError = null
                val handler = onSubmitPhoneNumberChange
                if (handler != null) {
                    handler(oldPhoneInput, newPhoneInput) { result ->
                        isUpdatingPhone = false
                        result.fold(
                            onSuccess = { updatedE164 ->
                                displayedPhoneNumber = updatedE164
                                showChangePhoneDialog = false
                                Toast.makeText(
                                    context,
                                    "Nimewo telefòn ou chanje an $updatedE164 avèk siksè!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onFailure = { err ->
                                phoneChangeError = err.localizedMessage
                                    ?: "Nou pa t kapab chanje nimewo telefòn lan."
                            }
                        )
                    }
                } else {
                    val localValidation = PhoneNumberValidator.validateAndNormalizePhoneChange(
                        currentPhoneE164 = displayedPhoneNumber,
                        oldPhoneRaw = oldPhoneInput,
                        newPhoneRaw = newPhoneInput
                    )
                    isUpdatingPhone = false
                    localValidation.fold(
                        onSuccess = { updatedE164 ->
                            displayedPhoneNumber = updatedE164
                            showChangePhoneDialog = false
                            Toast.makeText(
                                context,
                                "Nimewo telefòn ou chanje an $updatedE164 avèk siksè!",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onFailure = { err ->
                            phoneChangeError = err.localizedMessage
                                ?: "Nou pa t kapab chanje nimewo telefòn lan."
                        }
                    )
                }
            }
        }

        ChangePhoneNumberDialog(
            currentPhoneNumber = displayedPhoneNumber,
            oldPhoneInput = oldPhoneInput,
            newPhoneInput = newPhoneInput,
            errorMessage = phoneChangeError,
            isUpdating = isUpdatingPhone,
            onOldPhoneChange = {
                oldPhoneInput = it
                phoneChangeError = null
            },
            onNewPhoneChange = {
                newPhoneInput = it
                phoneChangeError = null
            },
            onConfirm = submitPhoneChangeAction,
            onDismiss = {
                if (!isUpdatingPhone) {
                    showChangePhoneDialog = false
                }
            }
        )
    }
}
