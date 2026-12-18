package com.zoutiw.plaspam.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.ActivityStatusAudience
import com.zoutiw.plaspam.data.model.ProfileVisibilityAudience
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

@Composable
internal fun ProfileInfoVisibilitySection(
    privacySettings: UserPrivacySettings,
    effectiveEmailDisplay: String,
    onUpdatePrivacySettings: (UserPrivacySettings) -> Unit
) {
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

            PrivacyToggleRow(
                icon = Icons.Default.Info,
                title = "Montre Biyografi, Kote w ye & Pwofesyon",
                subtitle = "Pèmèt vizitè yo wè biyografi ak enfòmasyon pwofesyonèl ou sou pwofil la",
                checked = privacySettings.showBioAndDetails,
                onCheckedChange = { enabled ->
                    onUpdatePrivacySettings(privacySettings.copy(showBioAndDetails = enabled))
                },
                testTag = "privacy_show_bio_details_switch"
            )
        }
    }
}

@Composable
internal fun ActivityStatusSection(
    privacySettings: UserPrivacySettings,
    onUpdatePrivacySettings: (UserPrivacySettings) -> Unit
) {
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
