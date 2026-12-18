package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.localization.AppStrings
import com.zoutiw.plaspam.data.model.ActivityStatusAudience
import com.zoutiw.plaspam.data.model.AppLanguage
import com.zoutiw.plaspam.data.model.ProfileVisibilityAudience
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PrivacySummaryPreviewCard(
    privacySettings: UserPrivacySettings,
    isPrivateProfile: Boolean
) {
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Apèsi sou Vizibilite Pwofil Ou",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                    Text(
                        text = "jan lòt itilizatè wè pwofil ou kounye a",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                        color = PlaspamGlassTokens.TextSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .plaspam3DFrostedWhitePill(cornerRadius = 14.dp, elevation = 2.dp)
                    .padding(horizontal = 12.dp, vertical = 9.dp)
                    .testTag("privacy_account_mode_badge")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isPrivateProfile) Icons.Default.Lock else Icons.Default.Public,
                            contentDescription = null,
                            tint = if (isPrivateProfile) PlaspamGlassTokens.SecondaryViolet else PlaspamEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isPrivateProfile) "Mòd Vizibilite: Kont Prive" else "Mòd Vizibilite: Kont Piblik",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    }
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

@Composable
internal fun DiscoveryAndAccountPrivacySection(
    isPrivateProfile: Boolean,
    isBiometricEnabled: Boolean,
    onRequestEnablePrivateProfile: () -> Unit,
    onDisablePrivateProfile: () -> Unit,
    onToggleBiometric: (Boolean) -> Unit
) {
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
                        onRequestEnablePrivateProfile()
                    } else {
                        onDisablePrivateProfile()
                    }
                },
                testTag = "privacy_private_profile_switch"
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
        }
    }
}

@Composable
internal fun PrivacyBottomActionsSection(
    appLanguage: AppLanguage,
    onApplyStrictPreset: () -> Unit,
    onSaveAndReturn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 3.dp)
                .clickable { onApplyStrictPreset() }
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
                .clickable { onSaveAndReturn() }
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
