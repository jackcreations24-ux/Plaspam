package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VideoSettings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.zoutiw.plaspam.data.localization.AppStrings
import com.zoutiw.plaspam.data.model.AppLanguage
import com.zoutiw.plaspam.data.model.AppSettings
import com.zoutiw.plaspam.data.model.TextScale
import com.zoutiw.plaspam.data.model.ThemeMode
import com.zoutiw.plaspam.data.model.VideoQuality
import com.zoutiw.plaspam.ui.theme.PlaspamLogoMark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onTextScaleChange: (TextScale) -> Unit,
    onPrivateProfileToggle: (Boolean) -> Unit,
    onDataSaverToggle: (Boolean) -> Unit,
    onVideoQualityChange: (VideoQuality) -> Unit,
    onAutoplayWifiToggle: (Boolean) -> Unit,
    onMuteByDefaultToggle: (Boolean) -> Unit,
    onBackgroundAudioToggle: (Boolean) -> Unit,
    onSoundEffectsToggle: (Boolean) -> Unit,
    onAudioNormalizationToggle: (Boolean) -> Unit,
    isBiometricEnabled: Boolean,
    onToggleBiometric: (Boolean) -> Unit,
    onLockSession: () -> Unit,
    onLogout: () -> Unit,
    verifiedPhoneNumber: String = "",
    discoverableByPhone: Boolean = true,
    showPhoneNumber: Boolean = false,
    onUpdatePhonePrivacy: (Boolean, Boolean) -> Unit = { _, _ -> },
    onOpenPrivacySettings: () -> Unit = {},
    onChangePhoneNumber: () -> Unit = {},
    hasPasswordAuth: Boolean = false,
    onOpenAccountPassword: () -> Unit = {},
    onOpenAccountRecovery: () -> Unit = {},
    personalAutoReplyEnabled: Boolean = false,
    personalAutoReplyMessage: String = "",
    onOpenPersonalAutoReply: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showTextScaleDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showVideoQualityDialog by remember { mutableStateOf(false) }
    var showFaqSheet by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var showAboutSheet by remember { mutableStateOf(false) }
    var showPolicySheet by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }
    var policyTypeToView by remember { mutableStateOf("privacy") }

    val lang = settings.language
    val s: (String) -> String = { key -> AppStrings.get(key, lang) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = s("settings_title"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = s("settings_back"),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SettingsSectionHeader(title = s("section_appearance"))
                SettingsCardGroup {
                    SettingsNavigationItem(
                        icon = Icons.Default.DarkMode,
                        title = s("theme_title"),
                        subtitle = "${settingsThemeTitle(settings.themeMode, lang)} • ${settingsThemeDesc(settings.themeMode, lang)}",
                        onClick = { showThemeDialog = true },
                        testTag = "setting_theme_item"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsNavigationItem(
                        icon = Icons.Default.Language,
                        title = s("language_title"),
                        subtitle = "${settings.language.displayName} (${settings.language.localName})",
                        onClick = { showLanguageDialog = true },
                        testTag = "setting_language_item"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsNavigationItem(
                        icon = Icons.Default.FormatSize,
                        title = s("text_scale_title"),
                        subtitle = "${settingsScaleLabel(settings.textScale, lang)} (${(settings.textScale.scale * 100).toInt()}%) • ${settingsScaleDesc(settings.textScale, lang)}",
                        onClick = { showTextScaleDialog = true },
                        testTag = "setting_text_scale_item"
                    )
                }
            }

            item {
                SettingsSectionHeader(title = s("section_account"))
                SettingsCardGroup {
                    SettingsNavigationItem(
                        icon = Icons.Default.Policy,
                        title = s("privacy_visibility_title"),
                        subtitle = s("privacy_visibility_subtitle"),
                        onClick = onOpenPrivacySettings,
                        testTag = "setting_open_privacy_screen_item"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsSwitchItem(
                        icon = Icons.Default.Visibility,
                        title = s("private_profile_title"),
                        subtitle = if (settings.isPrivateProfile) s("private_profile_on") else s("private_profile_off"),
                        checked = settings.isPrivateProfile,
                        onCheckedChange = { onPrivateProfileToggle(it) },
                        testTag = "setting_private_profile_switch"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsNavigationItem(
                        icon = Icons.Default.Key,
                        title = "Modpas Kont lan",
                        subtitle = if (hasPasswordAuth) "Modpas aktive • Peze pou chanje l" else "Kreye yon modpas pou sekirize kont ou",
                        onClick = onOpenAccountPassword,
                        testTag = "setting_account_password_item"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsNavigationItem(
                        icon = Icons.Default.Security,
                        title = "Rekiperasyon Kont (Imèl & @username)",
                        subtitle = "Jere rekiperasyon kont ou atravè imèl oswa non itilizatè",
                        onClick = onOpenAccountRecovery,
                        testTag = "setting_account_recovery_item"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsSwitchItem(
                        icon = Icons.Default.Fingerprint,
                        title = s("biometric_title"),
                        subtitle = s("biometric_desc"),
                        checked = isBiometricEnabled,
                        onCheckedChange = { onToggleBiometric(it) },
                        testTag = "setting_biometric_switch"
                    )
                }
            }

            item {
                SettingsSectionHeader(title = "Paramèt Mesajri")
                SettingsCardGroup {
                    SettingsNavigationItem(
                        icon = Icons.AutoMirrored.Filled.Reply,
                        title = "Repons otomatik pèsonèl",
                        subtitle = if (personalAutoReplyEnabled && personalAutoReplyMessage.isNotBlank()) {
                            "Aktif • \"${personalAutoReplyMessage.take(46)}\""
                        } else {
                            "Dezaktive (padefo) • Pèsonalize repons otomatik ou"
                        },
                        onClick = onOpenPersonalAutoReply,
                        testTag = "setting_personal_auto_reply_item"
                    )
                }
            }

            item {
                SettingsSectionHeader(title = s("section_data"))
                SettingsCardGroup {
                    SettingsSwitchItem(
                        icon = Icons.Default.DataUsage,
                        title = s("data_saver_title"),
                        subtitle = s("data_saver_desc"),
                        checked = settings.isDataSaverEnabled,
                        onCheckedChange = { onDataSaverToggle(it) },
                        testTag = "setting_data_saver_switch"
                    )
                }
            }

            item {
                SettingsSectionHeader(title = s("section_video"))
                SettingsCardGroup {
                    SettingsNavigationItem(
                        icon = Icons.Default.VideoSettings,
                        title = s("video_quality_title"),
                        subtitle = "${settingsQualityLabel(settings.videoQuality, lang)} • ${settingsQualityDetail(settings.videoQuality, lang)}",
                        onClick = { showVideoQualityDialog = true },
                        testTag = "setting_video_quality_item"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsSwitchItem(
                        icon = Icons.Default.VideoSettings,
                        title = s("autoplay_wifi_title"),
                        subtitle = s("autoplay_wifi_desc"),
                        checked = settings.autoplayWifiOnly,
                        onCheckedChange = { onAutoplayWifiToggle(it) },
                        testTag = "setting_autoplay_wifi_switch"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsSwitchItem(
                        icon = Icons.Default.Audiotrack,
                        title = s("mute_default_title"),
                        subtitle = s("mute_default_desc"),
                        checked = settings.muteByDefault,
                        onCheckedChange = { onMuteByDefaultToggle(it) },
                        testTag = "setting_mute_default_switch"
                    )
                }
            }

            item {
                SettingsSectionHeader(title = s("section_audio"))
                SettingsCardGroup {
                    SettingsSwitchItem(
                        icon = Icons.Default.Audiotrack,
                        title = s("bg_audio_title"),
                        subtitle = s("bg_audio_desc"),
                        checked = settings.backgroundAudioEnabled,
                        onCheckedChange = { onBackgroundAudioToggle(it) },
                        testTag = "setting_bg_audio_switch"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsSwitchItem(
                        icon = Icons.Default.Audiotrack,
                        title = s("sound_effects_title"),
                        subtitle = s("sound_effects_desc"),
                        checked = settings.soundEffectsEnabled,
                        onCheckedChange = { onSoundEffectsToggle(it) },
                        testTag = "setting_sound_effects_switch"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsSwitchItem(
                        icon = Icons.Default.Audiotrack,
                        title = s("audio_norm_title"),
                        subtitle = s("audio_norm_desc"),
                        checked = settings.audioNormalization,
                        onCheckedChange = { onAudioNormalizationToggle(it) },
                        testTag = "setting_audio_norm_switch"
                    )
                }
            }

            item {
                SettingsSectionHeader(title = s("section_support"))
                SettingsCardGroup {
                    SettingsNavigationItem(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        title = s("faq_title"),
                        subtitle = s("faq_subtitle"),
                        onClick = { showFaqSheet = true },
                        testTag = "setting_faq_item"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsNavigationItem(
                        icon = Icons.Default.Feedback,
                        title = s("feedback_title"),
                        subtitle = s("feedback_subtitle"),
                        onClick = { showFeedbackDialog = true },
                        testTag = "setting_feedback_item"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsNavigationItem(
                        icon = Icons.Default.Policy,
                        title = s("privacy_policy_title"),
                        subtitle = s("privacy_policy_subtitle"),
                        onClick = {
                            policyTypeToView = "privacy"
                            showPolicySheet = true
                        },
                        testTag = "setting_privacy_policy_item"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsNavigationItem(
                        icon = Icons.Default.Policy,
                        title = s("terms_title"),
                        subtitle = s("terms_subtitle"),
                        onClick = {
                            policyTypeToView = "terms"
                            showPolicySheet = true
                        },
                        testTag = "setting_terms_item"
                    )
                }
            }

            item {
                SettingsSectionHeader(title = s("section_about"))
                SettingsCardGroup {
                    SettingsNavigationItem(
                        icon = Icons.Default.Info,
                        title = s("about_plaspam_title"),
                        subtitle = s("about_plaspam_subtitle"),
                        onClick = { showAboutSheet = true },
                        testTag = "setting_about_item"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlaspamLogoMark(
                            size = 42.dp,
                            withNeutralBadge = true,
                            contentDescription = "PLASPAM",
                            modifier = Modifier.testTag("settings_brand_logo")
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PLASPAM • ${s("version_number")}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${settings.appVersion} • ${s("version_up_to_date")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = s("version_official"),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            item {
                SettingsSessionActionsCard(
                    lang = lang,
                    onLockSession = onLockSession,
                    onRequestLogout = { showLogoutConfirmDialog = true },
                    onRequestDeleteAccount = { showDeleteAccountDialog = true }
                )
            }
        }
    }

    SettingsDialogsHost(
        context = context,
        settings = settings,
        lang = lang,
        showLogoutConfirmDialog = showLogoutConfirmDialog,
        showDeleteAccountDialog = showDeleteAccountDialog,
        showThemeDialog = showThemeDialog,
        showLanguageDialog = showLanguageDialog,
        showTextScaleDialog = showTextScaleDialog,
        showVideoQualityDialog = showVideoQualityDialog,
        showFaqSheet = showFaqSheet,
        showPolicySheet = showPolicySheet,
        policyTypeToView = policyTypeToView,
        showAboutSheet = showAboutSheet,
        showFeedbackDialog = showFeedbackDialog,
        onDismissLogout = { showLogoutConfirmDialog = false },
        onConfirmLogout = onLogout,
        onDismissDeleteAccount = { showDeleteAccountDialog = false },
        onConfirmDeleteAccount = onDeleteAccount,
        onDismissTheme = { showThemeDialog = false },
        onThemeChange = onThemeChange,
        onDismissLanguage = { showLanguageDialog = false },
        onLanguageChange = onLanguageChange,
        onDismissTextScale = { showTextScaleDialog = false },
        onTextScaleChange = onTextScaleChange,
        onDismissVideoQuality = { showVideoQualityDialog = false },
        onVideoQualityChange = onVideoQualityChange,
        onDismissFaq = { showFaqSheet = false },
        onDismissPolicy = { showPolicySheet = false },
        onDismissAbout = { showAboutSheet = false },
        onDismissFeedback = { showFeedbackDialog = false }
    )
}
