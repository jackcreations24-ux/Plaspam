package com.zoutiw.plaspam.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zoutiw.plaspam.data.localization.AppStrings
import com.zoutiw.plaspam.data.model.ActivityStatusAudience
import com.zoutiw.plaspam.data.model.PhoneNumberValidator
import com.zoutiw.plaspam.data.model.ProfileVisibilityAudience
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.LocalAppLanguage
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

@OptIn(ExperimentalLayoutApi::class)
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
    val effectivePhoneDisplay = displayedPhoneNumber.trim().ifBlank { "+509 •••• •••• (Poko verifye)" }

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
            // =========================================================================
            // 1. LIVE PRIVACY SHIELD & PROFILE PREVIEW CARD
            // =========================================================================
            item(key = "privacy_summary_preview") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .plaspamWhiteGlassCard(
                            cornerRadius = 22.dp,
                            elevation = 6.dp,
                            surfaceColor = PlaspamGlassTokens.SubtleIceSurface
                        )
                        .padding(16.dp)
                        .testTag("privacy_summary_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .plaspam3DGlossyPill(
                                            cornerRadius = 50.dp,
                                            elevation = 4.dp,
                                            gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Security,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = " Apèsi sou Vizibilite Pwofil Ou",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        ),
                                        color = PlaspamGlassTokens.TextPrimary
                                    )
                                    Text(
                                        text = " jan lòt itilizatè wè pwofil ou kounye a",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                        color = PlaspamGlassTokens.TextSecondary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 2.dp)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("privacy_account_mode_badge")
                            ) {
                                Text(
                                    text = if (isPrivateProfile) "Kont Prive" else "Kont Piblik",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
                                    ),
                                    color = if (isPrivateProfile) PlaspamGlassTokens.SecondaryViolet else PlaspamEmerald
                                )
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PrivacyStatusPreviewPill(
                                icon = Icons.Default.Email,
                                label = "Imèl: ${
                                    if (privacySettings.showEmail) privacySettings.emailVisibility.title.substringBefore(" ")
                                    else "Kache"
                                }",
                                isVisibleToOthers = privacySettings.showEmail &&
                                    privacySettings.emailVisibility != ProfileVisibilityAudience.ONLY_ME,
                                testTag = "privacy_preview_email_pill"
                            )

                            PrivacyStatusPreviewPill(
                                icon = Icons.Default.Phone,
                                label = "Telefòn: ${
                                    if (privacySettings.showPhoneNumber) privacySettings.phoneVisibility.title.substringBefore(" ")
                                    else "Kache"
                                }",
                                isVisibleToOthers = privacySettings.showPhoneNumber &&
                                    privacySettings.phoneVisibility != ProfileVisibilityAudience.ONLY_ME,
                                testTag = "privacy_preview_phone_pill"
                            )

                            PrivacyStatusPreviewPill(
                                icon = Icons.Default.RadioButtonChecked,
                                label = "Aktivite: ${
                                    if (privacySettings.showActivityStatus) privacySettings.activityStatusVisibility.title
                                    else "Kache"
                                }",
                                isVisibleToOthers = privacySettings.showActivityStatus &&
                                    privacySettings.activityStatusVisibility != ActivityStatusAudience.NOBODY,
                                testTag = "privacy_preview_activity_pill"
                            )
                        }
                    }
                }
            }

            // =========================================================================
            // 2. VIZIBILITE ENFÒMASYON PWOFIL (EMAIL & PHONE VISIBILITY)
            // =========================================================================
            item(key = "profile_info_visibility_section") {
                PrivacySectionHeader(
                    title = "Vizibilite Enfòmasyon Pwofil",
                    subtitle = "Chwazi ki enfòmasyon pèsonèl ki parèt sou pwofil ou"
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .plaspamWhiteGlassCard(cornerRadius = 20.dp, elevation = 5.dp)
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // --- A. EMAIL VISIBILITY ---
                        PrivacyToggleRow(
                            icon = Icons.Default.AlternateEmail,
                            title = "Montre Adrès Imèl sou Pwofil",
                            subtitle = "Adrès aktif: $effectiveEmailDisplay",
                            checked = privacySettings.showEmail,
                            onCheckedChange = { enabled ->
                                val nextAudience = if (enabled) {
                                    if (privacySettings.emailVisibility == ProfileVisibilityAudience.ONLY_ME) {
                                        ProfileVisibilityAudience.EVERYONE
                                    } else {
                                        privacySettings.emailVisibility
                                    }
                                } else {
                                    ProfileVisibilityAudience.ONLY_ME
                                }
                                onUpdatePrivacySettings(
                                    privacySettings.copy(
                                        showEmail = enabled,
                                        emailVisibility = nextAudience
                                    )
                                )
                            },
                            testTag = "privacy_show_email_switch"
                        )

                        // Audience chips for Email Visibility
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(PlaspamGlassTokens.SubtleIceSurface)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Kiyès ki ka wè adrès imèl ou:",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ProfileVisibilityAudience.entries.forEach { audience ->
                                    val isSelected = if (!privacySettings.showEmail) {
                                        audience == ProfileVisibilityAudience.ONLY_ME
                                    } else {
                                        privacySettings.emailVisibility == audience
                                    }
                                    val tag = when (audience) {
                                        ProfileVisibilityAudience.EVERYONE -> "privacy_email_audience_everyone"
                                        ProfileVisibilityAudience.FOLLOWERS -> "privacy_email_audience_followers"
                                        ProfileVisibilityAudience.ONLY_ME -> "privacy_email_audience_only_me"
                                    }
                                    AudienceChoiceChip(
                                        label = when (audience) {
                                            ProfileVisibilityAudience.EVERYONE -> "Tout Moun"
                                            ProfileVisibilityAudience.FOLLOWERS -> "Abòne Yo"
                                            ProfileVisibilityAudience.ONLY_ME -> "Mwen Sèlman"
                                        },
                                        selected = isSelected,
                                        onClick = {
                                            val showEmailFlag = audience != ProfileVisibilityAudience.ONLY_ME
                                            onUpdatePrivacySettings(
                                                privacySettings.copy(
                                                    showEmail = showEmailFlag,
                                                    emailVisibility = audience
                                                )
                                            )
                                        },
                                        testTag = tag,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = PlaspamGlassTokens.CoolBorder)

                        // --- B. PHONE NUMBER VISIBILITY ---
                        PrivacyToggleRow(
                            icon = Icons.Default.Phone,
                            title = "Montre Nimewo Telefòn sou Pwofil",
                            subtitle = "Nimewo aktif: $effectivePhoneDisplay",
                            checked = privacySettings.showPhoneNumber,
                            onCheckedChange = { enabled ->
                                val nextAudience = if (enabled) {
                                    if (privacySettings.phoneVisibility == ProfileVisibilityAudience.ONLY_ME) {
                                        ProfileVisibilityAudience.EVERYONE
                                    } else {
                                        privacySettings.phoneVisibility
                                    }
                                } else {
                                    ProfileVisibilityAudience.ONLY_ME
                                }
                                onUpdatePrivacySettings(
                                    privacySettings.copy(
                                        showPhoneNumber = enabled,
                                        phoneVisibility = nextAudience
                                    )
                                )
                            },
                            testTag = "privacy_show_phone_switch"
                        )

                        // Audience chips for Phone Number Visibility
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(PlaspamGlassTokens.SubtleIceSurface)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Kiyès ki ka wè nimewo telefòn ou:",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ProfileVisibilityAudience.entries.forEach { audience ->
                                    val isSelected = if (!privacySettings.showPhoneNumber) {
                                        audience == ProfileVisibilityAudience.ONLY_ME
                                    } else {
                                        privacySettings.phoneVisibility == audience
                                    }
                                    val tag = when (audience) {
                                        ProfileVisibilityAudience.EVERYONE -> "privacy_phone_audience_everyone"
                                        ProfileVisibilityAudience.FOLLOWERS -> "privacy_phone_audience_followers"
                                        ProfileVisibilityAudience.ONLY_ME -> "privacy_phone_audience_only_me"
                                    }
                                    AudienceChoiceChip(
                                        label = when (audience) {
                                            ProfileVisibilityAudience.EVERYONE -> "Tout Moun"
                                            ProfileVisibilityAudience.FOLLOWERS -> "Abòne Yo"
                                            ProfileVisibilityAudience.ONLY_ME -> "Mwen Sèlman"
                                        },
                                        selected = isSelected,
                                        onClick = {
                                            val showPhoneFlag = audience != ProfileVisibilityAudience.ONLY_ME
                                            onUpdatePrivacySettings(
                                                privacySettings.copy(
                                                    showPhoneNumber = showPhoneFlag,
                                                    phoneVisibility = audience
                                                )
                                            )
                                        },
                                        testTag = tag,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = PlaspamGlassTokens.CoolBorder)

                        // --- C. BIO, LOCATION & PROFESSION VISIBILITY ---
                        PrivacyToggleRow(
                            icon = Icons.Default.Info,
                            title = "Montre Biyografi, Kote w ye & Pwofesyon",
                            subtitle = "Pèmèt vizitè yo wè biyografi ak enfòmasyon pwofesyonèl ou sou pwofil la",
                            checked = privacySettings.showBioAndDetails,
                            onCheckedChange = { enabled ->
                                onUpdatePrivacySettings(
                                    privacySettings.copy(showBioAndDetails = enabled)
                                )
                            },
                            testTag = "privacy_show_bio_details_switch"
                        )
                    }
                }
            }

            // =========================================================================
            // 3. ESTATI AKTIVITE & PREZANS ANLIY (ACTIVITY STATUS MANAGEMENT)
            // =========================================================================
            item(key = "activity_status_section") {
                PrivacySectionHeader(
                    title = "Estati Aktivite & Prezans Anliy",
                    subtitle = "Jere kiyès ki ka wè lè ou konekte oswa aktif sou Plaspam"
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .plaspamWhiteGlassCard(cornerRadius = 20.dp, elevation = 5.dp)
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Master Activity Status Toggle
                        PrivacyToggleRow(
                            icon = Icons.Default.RadioButtonChecked,
                            title = "Montre Estati Aktivite (Anliy)",
                            subtitle = if (privacySettings.showActivityStatus) {
                                "Lòt itilizatè autorize ka wè pwen vèt la lè ou anliy sou Plaspam"
                            } else {
                                "Estati aktivite w kache: pèsonn p'ap wè lè ou anliy"
                            },
                            checked = privacySettings.showActivityStatus,
                            onCheckedChange = { enabled ->
                                val nextAudience = if (enabled) {
                                    if (privacySettings.activityStatusVisibility == ActivityStatusAudience.NOBODY) {
                                        ActivityStatusAudience.EVERYONE
                                    } else {
                                        privacySettings.activityStatusVisibility
                                    }
                                } else {
                                    ActivityStatusAudience.NOBODY
                                }
                                onUpdatePrivacySettings(
                                    privacySettings.copy(
                                        showActivityStatus = enabled,
                                        activityStatusVisibility = nextAudience
                                    )
                                )
                            },
                            testTag = "privacy_show_activity_status_switch"
                        )

                        // Audience Selection Cards for Activity Status
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Kiyès ki ka wè estati aktivite mwen:",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )

                            ActivityStatusAudience.entries.forEach { audience ->
                                val isSelected = if (!privacySettings.showActivityStatus) {
                                    audience == ActivityStatusAudience.NOBODY
                                } else {
                                    privacySettings.activityStatusVisibility == audience
                                }
                                val optionIcon = when (audience) {
                                    ActivityStatusAudience.EVERYONE -> Icons.Default.Public
                                    ActivityStatusAudience.FOLLOWERS -> Icons.Default.Group
                                    ActivityStatusAudience.NOBODY -> Icons.Default.VisibilityOff
                                }
                                val optionTag = when (audience) {
                                    ActivityStatusAudience.EVERYONE -> "privacy_activity_audience_everyone"
                                    ActivityStatusAudience.FOLLOWERS -> "privacy_activity_audience_followers"
                                    ActivityStatusAudience.NOBODY -> "privacy_activity_audience_nobody"
                                }

                                ActivityAudienceOptionCard(
                                    icon = optionIcon,
                                    title = audience.title,
                                    subtitle = audience.subtitle,
                                    selected = isSelected,
                                    onClick = {
                                        val isEnabled = audience != ActivityStatusAudience.NOBODY
                                        onUpdatePrivacySettings(
                                            privacySettings.copy(
                                                showActivityStatus = isEnabled,
                                                activityStatusVisibility = audience
                                            )
                                        )
                                    },
                                    testTag = optionTag
                                )
                            }
                        }

                        HorizontalDivider(color = PlaspamGlassTokens.CoolBorder)

                        // Last Seen Timestamp Toggle
                        AnimatedVisibility(visible = true) {
                            PrivacyToggleRow(
                                icon = Icons.Default.History,
                                title = "Montre Dènye Fwa Mwen Te Anliy (Last Seen)",
                                subtitle = "Pèmèt moun ki ka wè aktivite w yo wè lè ou te konekte dènye fwa a",
                                checked = privacySettings.showLastSeen && privacySettings.showActivityStatus,
                                onCheckedChange = { enabled ->
                                    onUpdatePrivacySettings(
                                        privacySettings.copy(
                                            showLastSeen = enabled,
                                            showActivityStatus = if (enabled) true else privacySettings.showActivityStatus,
                                            activityStatusVisibility = if (enabled && privacySettings.activityStatusVisibility == ActivityStatusAudience.NOBODY) {
                                                ActivityStatusAudience.EVERYONE
                                            } else {
                                                privacySettings.activityStatusVisibility
                                            }
                                        )
                                    )
                                },
                                testTag = "privacy_show_last_seen_switch"
                            )
                        }
                    }
                }
            }

            // =========================================================================
            // 4. DEKOUVÈT KONTAK & MÒD PWOFIL PRIVE
            // =========================================================================
            item(key = "discovery_and_account_privacy_section") {
                PrivacySectionHeader(
                    title = "Dekouvèt Pwofil & Sekirite Kont",
                    subtitle = "Kontwole kijan moun ka chèche w sou Plaspam"
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .plaspamWhiteGlassCard(cornerRadius = 20.dp, elevation = 5.dp)
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        PrivacyToggleRow(
                            icon = Icons.Default.Lock,
                            title = "Mòd Pwofil Prive",
                            subtitle = if (isPrivateProfile) {
                                "Sèlman abòne ou apwouve ka wè videyo, pòs, ak konesans ou"
                            } else {
                                "Tout kominote Plaspam la ka dekouvri piblikasyon ou yo"
                            },
                            checked = isPrivateProfile,
                            onCheckedChange = { enablePrivate ->
                                if (enablePrivate && !isPrivateProfile) {
                                    showPrivateConfirmDialog = true
                                } else {
                                    onTogglePrivateProfile(false)
                                }
                            },
                            testTag = "privacy_private_profile_switch"
                        )

                        HorizontalDivider(color = PlaspamGlassTokens.CoolBorder)

                        PrivacyToggleRow(
                            icon = Icons.Default.PersonSearch,
                            title = "Dekouvèt pa Nimewo Telefòn",
                            subtitle = "Pèmèt zanmi ki gen nimewo telefòn ou nan ajanda yo jwenn ou sou Plaspam (SHA-256 pwoteje)",
                            checked = privacySettings.discoverableByPhone,
                            onCheckedChange = { discoverable ->
                                onUpdatePrivacySettings(
                                    privacySettings.copy(discoverableByPhone = discoverable)
                                )
                            },
                            testTag = "privacy_discoverable_phone_switch"
                        )

                        HorizontalDivider(color = PlaspamGlassTokens.CoolBorder)

                        PrivacyToggleRow(
                            icon = Icons.Default.Fingerprint,
                            title = "Pwoteksyon Sesyon pa Biyometrik",
                            subtitle = "Mande anprent dwèt oswa Face Unlock pou debloke sesyon lokal ou",
                            checked = isBiometricEnabled,
                            onCheckedChange = onToggleBiometric,
                            testTag = "privacy_biometric_switch"
                        )

                        HorizontalDivider(color = PlaspamGlassTokens.CoolBorder)

                        // Change Verified Phone Number Action Row (Opens in-screen Old + New Phone Dialog)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    oldPhoneInput = ""
                                    newPhoneInput = ""
                                    phoneChangeError = null
                                    isUpdatingPhone = false
                                    showChangePhoneDialog = true
                                }
                                .padding(vertical = 6.dp)
                                .testTag("privacy_change_phone_btn"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .plaspam3DGlassOrb(elevation = 3.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContactPhone,
                                        contentDescription = null,
                                        tint = PlaspamGlassTokens.PrimaryIndigo,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Chanje Nimewo Telefòn Verifye",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        ),
                                        color = PlaspamGlassTokens.TextPrimary
                                    )
                                    Text(
                                        text = "Mete ajou nimewo telefòn ki asosye ak kont ou ($effectivePhoneDisplay)",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                        color = PlaspamGlassTokens.TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // 5. BOTTOM ACTION BUTTONS (RESET TO STRICT PRIVACY & SAVE/DONE)
            // =========================================================================
            item(key = "privacy_bottom_actions") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Reset to Maximum Privacy Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 3.dp)
                            .clickable {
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
                            }
                            .testTag("privacy_strict_preset_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Restore,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = AppStrings.get("privacy_strict_preset", appLanguage),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                ),
                                color = PlaspamGlassTokens.PrimaryIndigo
                            )
                        }
                    }

                    // Primary 3D Glossy Confirm & Return Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 16.dp,
                                elevation = 6.dp,
                                gradient = PlaspamGlassTokens.GlossyVioletPinkGradient,
                                shadowColor = Color(0x447C3AED)
                            )
                            .clickable {
                                Toast.makeText(
                                    context,
                                    AppStrings.get("privacy_saved_toast", appLanguage),
                                    Toast.LENGTH_SHORT
                                ).show()
                                onBack()
                            }
                            .testTag("privacy_save_apply_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = AppStrings.get("privacy_save_apply", appLanguage),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Confirmation Popup before switching account to Private mode (prevents accidental toggles)
    if (showPrivateConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showPrivateConfirmDialog = false },
            modifier = Modifier.testTag("privacy_private_confirm_dialog"),
            icon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = PlaspamGlassTokens.PrimaryIndigo,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Pase kont lan an Prive?",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    text = "Lè kont ou pase an Mòd Prive, sèlman abòne ou apwouve yo ki ka wè videyo, pòs, ak konesans ou. Èske ou sèten ou vle aktive Mòd Prive a?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPrivateConfirmDialog = false
                        onTogglePrivateProfile(true)
                        Toast.makeText(
                            context,
                            "Kont ou pase an Mòd Prive!",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PlaspamGlassTokens.PrimaryIndigo,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("privacy_private_confirm_btn")
                ) {
                    Text("Wi, Pase an Prive", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showPrivateConfirmDialog = false },
                    modifier = Modifier.testTag("privacy_private_cancel_btn")
                ) {
                    Text("Anile", fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    // In-screen Automatic Change Phone Number Dialog (requires both Old and New phone numbers)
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

@Composable
private fun ChangePhoneNumberDialog(
    currentPhoneNumber: String,
    oldPhoneInput: String,
    newPhoneInput: String,
    errorMessage: String?,
    isUpdating: Boolean,
    onOldPhoneChange: (String) -> Unit,
    onNewPhoneChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = PlaspamGlassTokens.PrimaryIndigo,
        unfocusedBorderColor = PlaspamGlassTokens.CoolBorder,
        errorBorderColor = MaterialTheme.colorScheme.error,
        focusedLabelColor = PlaspamGlassTokens.PrimaryIndigo,
        unfocusedContainerColor = PlaspamGlassTokens.SubtleIceSurface,
        focusedContainerColor = PlaspamGlassTokens.PrimaryWhite
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .imePadding(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("change_phone_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 4.dp,
                                    gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContactPhone,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Chanje Nimewo Telefòn",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (currentPhoneNumber.isNotBlank()) {
                                Text(
                                    text = "Nimewo aktyèl: ${PhoneNumberValidator.maskPhoneHint(currentPhoneNumber)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = PlaspamGlassTokens.TextSecondary
                                )
                            }
                        }
                    }

                    Text(
                        text = "Antre ansyen nimewo telefòn ou ak nouvo nimewo telefòn ou an pou chanjman an fèt otomatikman.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        ),
                        color = PlaspamGlassTokens.TextSecondary,
                        modifier = Modifier.testTag("change_phone_prompt_text")
                    )

                    OutlinedTextField(
                        value = oldPhoneInput,
                        onValueChange = { raw ->
                            onOldPhoneChange(raw.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' })
                        },
                        label = { Text("Ansyen nimewo telefòn") },
                        placeholder = { Text("Egz: +509 3700 0000") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("change_phone_old_input")
                    )

                    OutlinedTextField(
                        value = newPhoneInput,
                        onValueChange = { raw ->
                            onNewPhoneChange(raw.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' })
                        },
                        label = { Text("Nouvo nimewo telefòn") },
                        placeholder = { Text("Egz: +509 3800 0000") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.ContactPhone,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                onConfirm()
                            }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("change_phone_new_input")
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f))
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("change_phone_error_text"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            enabled = !isUpdating,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("change_phone_cancel_btn")
                        ) {
                            Text("Anile", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                onConfirm()
                            },
                            enabled = !isUpdating && oldPhoneInput.isNotBlank() && newPhoneInput.isNotBlank(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PlaspamGlassTokens.PrimaryIndigo,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("change_phone_confirm_btn")
                        ) {
                            if (isUpdating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text("Chanje Nimewo a", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacySectionHeader(
    title: String,
    subtitle: String
) {
    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            ),
            color = PlaspamGlassTokens.PrimaryIndigo
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = PlaspamGlassTokens.TextSecondary
        )
    }
}

@Composable
private fun PrivacyStatusPreviewPill(
    icon: ImageVector,
    label: String,
    isVisibleToOthers: Boolean,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isVisibleToOthers) {
            PlaspamEmerald.copy(alpha = 0.12f)
        } else {
            PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.08f)
        },
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isVisibleToOthers) PlaspamEmerald.copy(alpha = 0.4f) else PlaspamGlassTokens.CoolBorder
        ),
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isVisibleToOthers) PlaspamEmerald else PlaspamGlassTokens.PrimaryIndigo,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = PlaspamGlassTokens.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PrivacyToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .plaspam3DGlassOrb(elevation = 3.dp, isActive = checked),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = PlaspamGlassTokens.TextSecondary
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PlaspamGlassTokens.PrimaryIndigo,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFCBD5E1)
            )
        )
    }
}

@Composable
private fun AudienceChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(38.dp)
            .then(
                if (selected) {
                    Modifier.plaspam3DGlossyPill(
                        cornerRadius = 50.dp,
                        elevation = 4.dp,
                        gradient = PlaspamGlassTokens.GlossyVioletPinkGradient,
                        shadowColor = Color(0x337C3AED)
                    )
                } else {
                    Modifier.plaspam3DFrostedWhitePill(
                        cornerRadius = 50.dp,
                        elevation = 2.dp
                    )
                }
            )
            .clickable { onClick() }
            .padding(horizontal = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp
            ),
            color = if (selected) Color.White else PlaspamGlassTokens.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActivityAudienceOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.08f)
                else PlaspamGlassTokens.SubtleIceSurface
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.CoolBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        ),
                        color = if (selected) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = PlaspamGlassTokens.TextSecondary
                    )
                }
            }

            if (selected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Chwazi",
                    tint = PlaspamGlassTokens.PrimaryIndigo,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
