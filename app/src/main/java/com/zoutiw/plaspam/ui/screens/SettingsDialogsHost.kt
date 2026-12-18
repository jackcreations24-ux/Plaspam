package com.zoutiw.plaspam.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.localization.AppStrings
import com.zoutiw.plaspam.data.model.AppLanguage
import com.zoutiw.plaspam.data.model.AppSettings
import com.zoutiw.plaspam.data.model.TextScale
import com.zoutiw.plaspam.data.model.ThemeMode
import com.zoutiw.plaspam.data.model.VideoQuality

@Composable
internal fun SettingsSessionActionsCard(
    lang: AppLanguage,
    onLockSession: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDeleteAccount: () -> Unit
) {
    val s: (String) -> String = { key -> AppStrings.get(key, lang) }
    Spacer(modifier = Modifier.height(6.dp))
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

            Button(
                onClick = onRequestLogout,
                colors = ButtonDefaults.buttonColors(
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

            TextButton(
                onClick = onRequestDeleteAccount,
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

@Composable
internal fun SettingsDialogsHost(
    context: Context,
    settings: AppSettings,
    lang: AppLanguage,
    showLogoutConfirmDialog: Boolean,
    showDeleteAccountDialog: Boolean,
    showThemeDialog: Boolean,
    showLanguageDialog: Boolean,
    showTextScaleDialog: Boolean,
    showVideoQualityDialog: Boolean,
    showFaqSheet: Boolean,
    showPolicySheet: Boolean,
    policyTypeToView: String,
    showAboutSheet: Boolean,
    showFeedbackDialog: Boolean,
    onDismissLogout: () -> Unit,
    onConfirmLogout: () -> Unit,
    onDismissDeleteAccount: () -> Unit,
    onConfirmDeleteAccount: () -> Unit,
    onDismissTheme: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onDismissLanguage: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onDismissTextScale: () -> Unit,
    onTextScaleChange: (TextScale) -> Unit,
    onDismissVideoQuality: () -> Unit,
    onVideoQualityChange: (VideoQuality) -> Unit,
    onDismissFaq: () -> Unit,
    onDismissPolicy: () -> Unit,
    onDismissAbout: () -> Unit,
    onDismissFeedback: () -> Unit
) {
    if (showLogoutConfirmDialog) {
        SettingsLogoutConfirmDialog(
            lang = lang,
            onConfirmLogout = {
                onDismissLogout()
                onConfirmLogout()
            },
            onDismiss = onDismissLogout
        )
    }

    if (showDeleteAccountDialog) {
        SettingsDeleteAccountDialog(
            lang = lang,
            onConfirmDelete = {
                onDismissDeleteAccount()
                onConfirmDeleteAccount()
            },
            onDismiss = onDismissDeleteAccount
        )
    }

    if (showThemeDialog) {
        SettingsThemeDialog(
            currentThemeMode = settings.themeMode,
            lang = lang,
            onThemeChange = onThemeChange,
            onDismiss = onDismissTheme
        )
    }

    if (showLanguageDialog) {
        LanguagePickerBottomSheet(
            languages = APP_LANGUAGES,
            selectedLanguageCode = settings.language.code,
            onSelectLanguage = { selectedOption ->
                val matched = AppLanguage.entries.find { it.code.equals(selectedOption.code, ignoreCase = true) }
                    ?: AppLanguage.KREYOL
                onLanguageChange(matched)
                onDismissLanguage()
                Toast.makeText(
                    context,
                    "${AppStrings.get("language_changed_toast", matched)}: ${selectedOption.label}",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = onDismissLanguage
        )
    }

    if (showTextScaleDialog) {
        SettingsTextScaleDialog(
            currentTextScale = settings.textScale,
            lang = lang,
            onTextScaleChange = onTextScaleChange,
            onDismiss = onDismissTextScale
        )
    }

    if (showVideoQualityDialog) {
        SettingsVideoQualityDialog(
            currentVideoQuality = settings.videoQuality,
            lang = lang,
            onVideoQualityChange = onVideoQualityChange,
            onDismiss = onDismissVideoQuality
        )
    }

    if (showFaqSheet) {
        SettingsFaqBottomSheet(onDismiss = onDismissFaq)
    }

    if (showPolicySheet) {
        SettingsPolicyBottomSheet(
            policyTypeToView = policyTypeToView,
            onDismiss = onDismissPolicy
        )
    }

    if (showAboutSheet) {
        SettingsAboutBottomSheet(
            appVersion = settings.appVersion,
            onDismiss = onDismissAbout
        )
    }

    if (showFeedbackDialog) {
        SettingsFeedbackDialog(onDismiss = onDismissFeedback)
    }
}
