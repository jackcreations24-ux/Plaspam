package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfileIdentityHeaderRow(
    user: User,
    isOnline: Boolean,
    isOwnProfile: Boolean,
    userRole: UserRole,
    privacySettings: UserPrivacySettings,
    userEmail: String,
    isTargetUserBlocked: Boolean,
    onOpenPrivacySettings: (() -> Unit)?,
    onEditProfileClick: () -> Unit,
    onFollowToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            lineHeight = 22.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .testTag("profile_display_name")
                    )
                    if (user.isVerified) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verifye",
                            tint = Color(0xFF1877F2),
                            modifier = Modifier
                                .size(18.dp)
                                .testTag("profile_verified_badge")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(1.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "@${user.username}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = PlaspamGlassTokens.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("profile_username")
                    )

                    if (userRole != UserRole.USER) {
                        val roleLabel = when (userRole) {
                            UserRole.SUPER_ADMIN -> "Super Admin"
                            UserRole.MODERATOR -> "Moderatè"
                            UserRole.FINANCE_MANAGER -> "Finans"
                            UserRole.SUPPORT_AGENT -> "Sipò"
                            UserRole.USER -> ""
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.12f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                .testTag("profile_role_access_badge")
                        ) {
                            Text(
                                text = roleLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = PlaspamGlassTokens.PrimaryIndigo
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (isOwnProfile) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(36.dp)
                        .plaspam3DGlossyPill(
                            cornerRadius = 50.dp,
                            elevation = 5.dp,
                            gradient = PlaspamGlassTokens.GlossyVioletPinkGradient,
                            shadowColor = Color(0x447C3AED)
                        )
                        .clickable { onEditProfileClick() }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("edit_profile_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Pwofil",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(36.dp)
                        .then(
                            if (isTargetUserBlocked) {
                                Modifier.plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 4.dp,
                                    gradient = Brush.horizontalGradient(
                                        colors = listOf(
                                            PlaspamGlassTokens.PrimaryIndigo,
                                            PlaspamGlassTokens.SecondaryViolet
                                        )
                                    )
                                )
                            } else if (user.isFollowing) {
                                Modifier.plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 3.dp)
                            } else {
                                Modifier.plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 5.dp,
                                    gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                                )
                            }
                        )
                        .clickable { onFollowToggle() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("follow_creator_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            isTargetUserBlocked -> "Debloke"
                            user.isFollowing -> "Ap Swiv"
                            else -> "+ Swiv"
                        },
                        color = if (!isTargetUserBlocked && user.isFollowing) {
                            PlaspamGlassTokens.TextPrimary
                        } else {
                            Color.White
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }

        val effectiveEmail = userEmail.trim().ifBlank { if (isOwnProfile) "${user.username.lowercase()}@plaspam.com" else "" }
        val showEmailChip = effectiveEmail.isNotBlank() && privacySettings.isEmailVisibleTo(isOwner = isOwnProfile, isFollower = user.isFollowing)
        val canSeeActivity = privacySettings.isActivityStatusVisibleTo(isOwner = isOwnProfile, isFollower = user.isFollowing)

        if (showEmailChip || (isOnline && canSeeActivity) || (isOwnProfile && onOpenPrivacySettings != null)) {
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isOnline && canSeeActivity) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PlaspamEmerald.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, PlaspamEmerald.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("profile_activity_status_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(PlaspamEmerald)
                            )
                            Text(
                                text = if (privacySettings.showLastSeen) "Anliy kounye a" else "Aktif",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = PlaspamEmerald
                            )
                        }
                    }
                }

                if (showEmailChip) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.25f)),
                        modifier = Modifier.testTag("profile_visible_email_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AlternateEmail,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = effectiveEmail,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = PlaspamGlassTokens.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (isOwnProfile && onOpenPrivacySettings != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PlaspamGlassTokens.SubtleIceSurface,
                        border = BorderStroke(1.dp, PlaspamGlassTokens.CoolBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onOpenPrivacySettings() }
                            .testTag("profile_quick_privacy_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "Konfidansyalite",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = PlaspamGlassTokens.PrimaryIndigo
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ProfileBioAndDetailsSection(
    user: User,
    location: String,
    profession: String,
    isOwnProfile: Boolean,
    privacySettings: UserPrivacySettings
) {
    val canShowDetails = isOwnProfile || privacySettings.showBioAndDetails
    val hasLocation = canShowDetails && location.isNotBlank()
    val hasProfession = canShowDetails && profession.isNotBlank()
    if (hasLocation || hasProfession) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("profile_location_profession_row"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (hasLocation) {
                Row(
                    modifier = if (hasProfession) Modifier.weight(1f, fill = false) else Modifier,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Adrès",
                        tint = PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = location,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = PlaspamGlassTokens.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("profile_location_text")
                    )
                }
            }

            if (hasLocation && hasProfession) {
                Text(
                    text = "|",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
                    color = Color(0xFFCBD5E1)
                )
            }

            if (hasProfession) {
                Row(
                    modifier = if (hasLocation) Modifier.weight(1f, fill = false) else Modifier,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Work,
                        contentDescription = "Pwofesyon",
                        tint = PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = profession,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = PlaspamGlassTokens.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("profile_profession_text")
                    )
                }
            }
        }
    }

    if (user.bio.isNotBlank() && (isOwnProfile || privacySettings.showBioAndDetails)) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = user.bio,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Normal
            ),
            color = PlaspamGlassTokens.TextPrimary.copy(alpha = 0.92f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("profile_bio_text")
        )
    }
}
