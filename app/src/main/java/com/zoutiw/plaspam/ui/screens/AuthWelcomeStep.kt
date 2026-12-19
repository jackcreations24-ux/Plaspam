package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.auth.SessionPersistenceManager
import com.zoutiw.plaspam.data.settings.SettingsManager

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WelcomeStepView(
    isLoading: Boolean = false,
    onContinueToSignIn: () -> Unit,
    settingsManager: SettingsManager? = null
) {
    val context = LocalContext.current
    val sessionPersistence = remember(context) { SessionPersistenceManager(context) }
    val effectiveSettingsManager = settingsManager ?: remember(context) { SettingsManager(context) }

    var moreMenuExpanded by remember { mutableStateOf(false) }
    var selectedLangCode by rememberSaveable { mutableStateOf(sessionPersistence.getWelcomeLanguageCode()) }
    var showLanguageBottomSheet by remember { mutableStateOf(false) }
    var legalDialogType by remember { mutableStateOf<String?>(null) }

    val appSettings by effectiveSettingsManager.settings.collectAsState()
    LaunchedEffect(appSettings.language) {
        val currentCode = effectiveSettingsManager.getLanguageCode()
        if (selectedLangCode != currentCode) {
            selectedLangCode = currentCode
        }
    }

    val currentLang = remember(selectedLangCode) {
        APP_LANGUAGES.firstOrNull { it.code.equals(selectedLangCode, ignoreCase = true) } ?: APP_LANGUAGES.first()
    }

    if (showLanguageBottomSheet) {
        LanguagePickerBottomSheet(
            languages = APP_LANGUAGES,
            selectedLanguageCode = selectedLangCode,
            onSelectLanguage = { lang ->
                selectedLangCode = lang.code
                sessionPersistence.saveWelcomeLanguageCode(lang.code)
                effectiveSettingsManager.setLanguageCode(lang.code)
                showLanguageBottomSheet = false
            },
            onDismiss = { showLanguageBottomSheet = false }
        )
    }

    legalDialogType?.let { type ->
        WelcomeLegalInfoDialog(
            legalDialogType = type,
            onDismiss = { legalDialogType = null }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("welcome_step_view"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Header: vertical overflow menu only
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Box {
                IconButton(
                    onClick = { moreMenuExpanded = true },
                    modifier = Modifier.testTag("welcome_more_menu_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DropdownMenu(
                    expanded = moreMenuExpanded,
                    onDismissRequest = { moreMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Èd & Sipò") },
                        onClick = {
                            moreMenuExpanded = false
                            legalDialogType = "terms"
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Politik ak Konfidansyalite") },
                        onClick = {
                            moreMenuExpanded = false
                            legalDialogType = "privacy"
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Kontinye ak Google") },
                        onClick = {
                            moreMenuExpanded = false
                            onContinueToSignIn()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // 2. Animated Plaspam Hero Illustration
        WelcomeAnimatedIllustration(
            modifier = Modifier
                .size(220.dp)
                .testTag("welcome_animated_illustration")
        )

        Spacer(modifier = Modifier.weight(1f))

        // 3. Bottom section: Welcome title, 3-line legal links, language selector, primary CTA
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = currentLang.welcomeTitle,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("welcome_legal_description_container"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Line 1: Read our [Privacy Policy].
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currentLang.readPrefix,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = currentLang.privacyPolicyLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { legalDialogType = "privacy" }
                            .testTag("privacy_policy_text_btn")
                    )
                    if (currentLang.resolvedLine1Suffix.isNotBlank()) {
                        Text(
                            text = currentLang.resolvedLine1Suffix,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.5.dp))

                // Line 2: Click "Agree and continue"
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currentLang.resolvedLine2Text,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("welcome_accept_instruction_text")
                    )
                }

                Spacer(modifier = Modifier.height(2.5.dp))

                // Line 3: to accept the [Terms of Service.]
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (currentLang.resolvedLine3Prefix.isNotBlank()) {
                        Text(
                            text = currentLang.resolvedLine3Prefix,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = currentLang.termsOfServiceLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { legalDialogType = "terms" }
                            .testTag("terms_of_service_text_btn")
                    )
                    if (currentLang.resolvedLine3Suffix.isNotBlank()) {
                        Text(
                            text = currentLang.resolvedLine3Suffix,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Language selector pill
            TextButton(
                onClick = { showLanguageBottomSheet = true },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.textButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("welcome_language_selector_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = "Lang",
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = currentLang.label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Primary "Asepte epi kontinye" CTA
            Button(
                onClick = onContinueToSignIn,
                enabled = !isLoading,
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = if (isLoading) MaterialTheme.colorScheme.primary.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                    disabledContentColor = if (isLoading) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("welcome_phone_continue_btn")
            ) {
                if (isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(20.dp)
                                .testTag("welcome_continue_loading_spinner"),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.4.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Tanpri tann...",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                } else {
                    Text(
                        text = currentLang.acceptButtonLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

