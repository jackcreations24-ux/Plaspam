package com.zoutiw.plaspam.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.VideoSettings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.localization.AppStrings
import com.zoutiw.plaspam.data.model.AppLanguage
import com.zoutiw.plaspam.data.model.AppSettings
import com.zoutiw.plaspam.data.model.TextScale
import com.zoutiw.plaspam.data.model.ThemeMode
import com.zoutiw.plaspam.data.model.VideoQuality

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
    onDeleteAccount: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Dialog & BottomSheet state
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
    fun themeTitle(m: ThemeMode): String = when (m) {
        ThemeMode.SYSTEM -> s("theme_system_title")
        ThemeMode.LIGHT -> s("theme_light_title")
        ThemeMode.DARK -> s("theme_dark_title")
    }
    fun themeDesc(m: ThemeMode): String = when (m) {
        ThemeMode.SYSTEM -> s("theme_system_desc")
        ThemeMode.LIGHT -> s("theme_light_desc")
        ThemeMode.DARK -> s("theme_dark_desc")
    }
    fun scaleLabel(ts: TextScale): String = when (ts) {
        TextScale.SMALL -> s("text_scale_small_label")
        TextScale.NORMAL -> s("text_scale_normal_label")
        TextScale.LARGE -> s("text_scale_large_label")
        TextScale.EXTRA_LARGE -> s("text_scale_xl_label")
    }
    fun scaleDesc(ts: TextScale): String = when (ts) {
        TextScale.SMALL -> s("text_scale_small_desc")
        TextScale.NORMAL -> s("text_scale_normal_desc")
        TextScale.LARGE -> s("text_scale_large_desc")
        TextScale.EXTRA_LARGE -> s("text_scale_xl_desc")
    }
    fun qualityLabel(vq: VideoQuality): String = when (vq) {
        VideoQuality.AUTO -> s("video_auto_label")
        else -> vq.label
    }
    fun qualityDetail(vq: VideoQuality): String = when (vq) {
        VideoQuality.AUTO -> s("video_auto_detail")
        VideoQuality.P1080 -> s("video_1080_detail")
        VideoQuality.P720 -> s("video_720_detail")
        VideoQuality.P480 -> s("video_480_detail")
    }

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

            // 1. APARANS & AKSEYIBILITE
            item {
                SettingsSectionHeader(title = s("section_appearance"))
                SettingsCardGroup {
                    SettingsNavigationItem(
                        icon = Icons.Default.DarkMode,
                        title = s("theme_title"),
                        subtitle = "${themeTitle(settings.themeMode)} • ${themeDesc(settings.themeMode)}",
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
                        subtitle = "${scaleLabel(settings.textScale)} (${(settings.textScale.scale * 100).toInt()}%) • ${scaleDesc(settings.textScale)}",
                        onClick = { showTextScaleDialog = true },
                        testTag = "setting_text_scale_item"
                    )
                }
            }

            // 2. KONT & KONFIDANSYALITE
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
                        subtitle = if (settings.isPrivateProfile)
                            s("private_profile_on")
                        else
                            s("private_profile_off"),
                        checked = settings.isPrivateProfile,
                        onCheckedChange = { onPrivateProfileToggle(it) },
                        testTag = "setting_private_profile_switch"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsSwitchItem(
                        icon = Icons.Default.Visibility,
                        title = s("discover_phone_title"),
                        subtitle = s("discover_phone_desc"),
                        checked = discoverableByPhone,
                        onCheckedChange = { onUpdatePhonePrivacy(it, showPhoneNumber) },
                        testTag = "setting_discoverable_by_phone_switch"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsSwitchItem(
                        icon = Icons.Default.Lock,
                        title = s("show_phone_title"),
                        subtitle = s("show_phone_desc"),
                        checked = showPhoneNumber,
                        onCheckedChange = { onUpdatePhonePrivacy(discoverableByPhone, it) },
                        testTag = "setting_show_phone_switch"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsNavigationItem(
                        icon = Icons.Default.Lock,
                        title = s("change_phone_title"),
                        subtitle = if (verifiedPhoneNumber.isNotBlank())
                            s("change_phone_current").replace("%s", verifiedPhoneNumber)
                        else
                            s("change_phone_empty"),
                        onClick = onChangePhoneNumber,
                        testTag = "setting_change_phone_item"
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

            // 3. EKONOMI DONE & REZO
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

            // 4. PREFERANS VIDEYO
            item {
                SettingsSectionHeader(title = s("section_video"))
                SettingsCardGroup {
                    SettingsNavigationItem(
                        icon = Icons.Default.VideoSettings,
                        title = s("video_quality_title"),
                        subtitle = "${qualityLabel(settings.videoQuality)} • ${qualityDetail(settings.videoQuality)}",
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

            // 5. PREFERANS ODYO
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

            // 6. ÈD, SIPÒ & RÈGLEMAN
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

            // 7. KONSÈNAN PLASPAM (ABOUT) & VÈSYON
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s("version_number"),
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

            // 8. AKSYON SESYON
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Lock Session Button
                        OutlinedButton(
                            onClick = onLockSession,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("settings_lock_session_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s("lock_session_btn"), fontWeight = FontWeight.SemiBold)
                        }

                        // Logout Button
                        Button(
                            onClick = { showLogoutConfirmDialog = true },
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("settings_logout_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s("logout_btn"), fontWeight = FontWeight.Bold)
                        }

                        // Delete Account Button
                        TextButton(
                            onClick = { showDeleteAccountDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_delete_account_btn")
                        ) {
                            Text(
                                text = s("delete_account_btn"),
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = s("logout_confirm_title"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = s("logout_confirm_desc"),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmDialog = false
                        onLogout()
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_logout_btn")
                ) {
                    Text(s("logout_confirm_btn"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutConfirmDialog = false },
                    modifier = Modifier.testTag("cancel_logout_btn")
                ) {
                    Text(s("cancel"))
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text(s("delete_account_title"), fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = s("delete_account_desc"),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAccount()
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_delete_account_btn")
                ) {
                    Text(s("delete_account_confirm"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) {
                    Text(s("cancel"))
                }
            }
        )
    }

    // DIALOG: SWITCH TÈM
    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text(s("choose_theme"), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onThemeChange(mode)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (settings.themeMode == mode),
                                onClick = {
                                    onThemeChange(mode)
                                    showThemeDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = themeTitle(mode),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = themeDesc(mode),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text(s("close"))
                }
            }
        )
    }

    // SHEET: CHANJE LANG
    if (showLanguageDialog) {
        LanguagePickerBottomSheet(
            languages = WELCOME_LANGUAGES,
            selectedLanguageCode = settings.language.code,
            onSelectLanguage = { selectedOption ->
                val matched = AppLanguage.entries.find { it.code.equals(selectedOption.code, ignoreCase = true) }
                    ?: AppLanguage.KREYOL
                onLanguageChange(matched)
                showLanguageDialog = false
                Toast.makeText(
                    context,
                    "${AppStrings.get("language_changed_toast", matched)}: ${selectedOption.label}",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    // DIALOG: TAY TÈKS
    if (showTextScaleDialog) {
        AlertDialog(
            onDismissRequest = { showTextScaleDialog = false },
            title = { Text(s("choose_text_scale"), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = s("text_scale_hint"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    TextScale.entries.forEach { scale ->
                        Surface(
                            onClick = {
                                onTextScaleChange(scale)
                                showTextScaleDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (settings.textScale == scale)
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = if (settings.textScale == scale)
                                androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                            else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = (settings.textScale == scale),
                                    onClick = {
                                        onTextScaleChange(scale)
                                        showTextScaleDialog = false
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "${scaleLabel(scale)} (${(scale.scale * 100).toInt()}%)",
                                        fontSize = (14 * scale.scale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = scaleDesc(scale),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTextScaleDialog = false }) {
                    Text(s("close"))
                }
            }
        )
    }

    // DIALOG: VIDEO QUALITY
    if (showVideoQualityDialog) {
        AlertDialog(
            onDismissRequest = { showVideoQualityDialog = false },
            title = { Text(s("video_quality_title"), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    VideoQuality.entries.forEach { q ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onVideoQualityChange(q)
                                    showVideoQualityDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (settings.videoQuality == q),
                                onClick = {
                                    onVideoQualityChange(q)
                                    showVideoQualityDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = qualityLabel(q),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = qualityDetail(q),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVideoQualityDialog = false }) {
                    Text(s("close"))
                }
            }
        )
    }

    // MODAL BOTTOM SHEET: FAQ (FQA)
    if (showFaqSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFaqSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Kesyon yo Poze Souvan (FAQ)",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Jwenn repons pou tout kesyon enpòtan sou itilizasyon platfòm Plaspam la.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                FaqAccordionItem(
                    question = "Kisa Plaspam ye?",
                    answer = "Plaspam se premye platfòm videyo kout ak pataj konesans dijital an Ayiti ak nan dyaspora a. Li pèmèt kreyatè kontni pibliye videyo, vann kou ak atelye dijital, epi touche dirèkteman."
                )
                FaqAccordionItem(
                    question = "Kouman pou mwen vann yon pwodwi konesans?",
                    answer = "Ale nan seksyon 'Konesans' oswa peze bouton '+' sou ba navigasyon an. Chwazi 'Nouvo Pwodwi Konesans', mete tit la, deskripsyon an, pri a nan HTG oswa USD, epi pibliye li pou kominote a ka achte l."
                )
                FaqAccordionItem(
                    question = "Kijan mwen ka retire lajan mwen touche?",
                    answer = "Lajan ou fè sou vant konesans oswa donatè yo estoke nan bous Plaspam ou. Ou ka fè retrè fasilman pa MonCash, Natcash, oswa transfè labank lokal ak entènasyonal."
                )
                FaqAccordionItem(
                    question = "Kijan pou m pwoteje videyo ak konesans mwen?",
                    answer = "Plaspam itilize yon sistèm 'Watermark & Lisans Dijital' dinamik. Lè yon itilizatè achte oswa gade kontni ou, ID li enskri kòm filigram pou anpeche pirataj."
                )
                FaqAccordionItem(
                    question = "Kisa Mòd Pwofil Prive a fè?",
                    answer = "Lè pwofil ou prive, sèlman abòne ou apwouve ki ka gade videyo ou yo ak atelye ou yo. Sa pèmèt ou kenbe kontni ou pou yon sèk patikilye."
                )

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { showFaqSheet = false },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Mwen konprann")
                }
            }
        }
    }

    // MODAL BOTTOM SHEET: POLICIES (Èd ak Règleman)
    if (showPolicySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPolicySheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                val isPrivacy = (policyTypeToView == "privacy")
                Text(
                    text = if (isPrivacy) "Règleman sou Konfidansyalite (Privacy Policy)" else "Kondisyon Itilizasyon & Gid Kominotè",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Dènye mizajou: Septanm 2026",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                )

                if (isPrivacy) {
                    Text(
                        text = "1. Koleksyon Done:\nNou kolekte enfòmasyon debaz ou bay pandan kreyasyon kont la (non, nimewo telefòn/imèl, biyografi). Done sa yo sèvi sèlman pou idantifikasyon ou sou platfòm lan.\n\n" +
                                "2. Pwoteksyon Done:\nTout modpas ak tranzaksyon ou yo pwoteje avèk sekirite solid. Nou pa janm vann done ou bay okenn konpayi deyò.\n\n" +
                                "3. Dwa Itilizatè:\nOu ka mande efase kont ou ak tout enfòmasyon ki asosye ak li nenpòt lè nan paramèt sa yo oswa lè ou kontakte ekip sipò a.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "1. Respekte Kominote a:\nTout kontni ki ankouraje rayisman, diskriminasyon, fo nouvèl, oswa vyolans entèdi sevè sou Plaspam.\n\n" +
                                "2. Dwa Otè (Copyright):\nOu dwe posede oswa gen otorizasyon legal pou tout videyo, mizik, ak dokiman ou pibliye sou platfòm lan.\n\n" +
                                "3. Kalite Kontni:\nPlaspam se yon espas pozitif pou pataj talan, konesans, kreyativite, ak edikasyon. Kontni ki gen karaktè eksplisit oswa eskrokri ap efase imedyatman.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { showPolicySheet = false },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Dakò")
                }
            }
        }
    }

    // MODAL BOTTOM SHEET: ABOUT (Konsènan Plaspam)
    if (showAboutSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAboutSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "P",
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Plaspam",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = settings.appVersion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Misyon nou se bay kreyatè ayisyen ak kreyatè nan tout mond lan yon platfòm teknolojik modèn pou pataje videyo, transmèt konesans, monetize travay yo, epi bati yon kominote djanm.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(20.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Devlope pou kominote kreyatif la", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        Text("Sit Wèb: https://plaspam.app", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        Text("Kontak: support@plaspam.app", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { showAboutSheet = false },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Fèmen")
                }
            }
        }
    }

    // DIALOG: SEND FEEDBACK
    if (showFeedbackDialog) {
        var feedbackRating by remember { mutableIntStateOf(5) }
        var feedbackCategory by remember { mutableStateOf("Sijesyon") }
        var feedbackText by remember { mutableStateOf("") }
        val categories = listOf("Sijesyon", "Bòg/Erè", "Nouvo Karakteristik", "Lòt")

        AlertDialog(
            onDismissRequest = { showFeedbackDialog = false },
            title = { Text("Voye Kòmantè oswa Sijesyon", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Kijan eksperyans ou ye sou Plaspam?",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Star Rating
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { feedbackRating = star }) {
                                Icon(
                                    imageVector = if (star <= feedbackRating) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "Rating $star",
                                    tint = if (star <= feedbackRating) Color(0xFFFFB800) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    // Category
                    Text("Kategori:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        categories.forEach { cat ->
                            Surface(
                                onClick = { feedbackCategory = cat },
                                shape = RoundedCornerShape(16.dp),
                                color = if (feedbackCategory == cat)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (feedbackCategory == cat)
                                            MaterialTheme.colorScheme.onPrimary
                                        else
                                            MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Feedback Input Field
                    OutlinedTextField(
                        value = feedbackText,
                        onValueChange = { feedbackText = it },
                        placeholder = { Text("Ekri fidbak ou an detay isit la...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (feedbackText.isNotBlank()) {
                            showFeedbackDialog = false
                            Toast.makeText(context, "Mèsi anpil pou fidbak ou! Nou resevwa li.", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "Tanpri ekri yon ti mesaj anvan ou voye.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Voye")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFeedbackDialog = false }) {
                    Text("Anile")
                }
            }
        )
    }
}

// ---------------- REUSABLE SETTINGS COMPONENTS ----------------

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 6.dp, top = 6.dp, bottom = 2.dp)
    )
}

@Composable
private fun SettingsCardGroup(content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            content()
        }
    }
}

@Composable
private fun SettingsNavigationItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Surface(
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}

@Composable
private fun FaqAccordionItem(question: String, answer: String) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        onClick = { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = question,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = answer,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}
