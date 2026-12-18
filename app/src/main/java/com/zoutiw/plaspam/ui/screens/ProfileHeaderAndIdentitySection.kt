package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.util.ProfilePhotoManager

@Composable
internal fun ProfileHeaderAndIdentitySection(
    user: User,
    coverUrl: String,
    location: String,
    profession: String,
    isOnline: Boolean,
    isOwnProfile: Boolean,
    userRole: UserRole = UserRole.USER,
    privacySettings: UserPrivacySettings = UserPrivacySettings(),
    userEmail: String = "",
    userPhone: String = "",
    isTargetUserBlocked: Boolean = false,
    blockedUsersCount: Int = 0,
    onBack: (() -> Unit)?,
    showOverflowMenu: Boolean,
    onToggleOverflowMenu: (Boolean) -> Unit,
    onOpenSettings: (() -> Unit)?,
    onOpenPrivacySettings: (() -> Unit)? = null,
    onLockSession: () -> Unit,
    onLogout: () -> Unit,
    onChangeCoverClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onAvatarCameraClick: () -> Unit = {},
    onEditProfileClick: () -> Unit,
    onFollowToggle: () -> Unit,
    onOpenStudioBoard: () -> Unit,
    onBlockUserClick: () -> Unit = {},
    onReportUserClick: () -> Unit = {},
    onOpenBlockedUsersList: () -> Unit = {}
) {
    val coverBannerShape = RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 0.dp,
        bottomStart = 22.dp,
        bottomEnd = 22.dp
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PlaspamGlassTokens.PrimaryBackground)
            .statusBarsPadding()
    ) {
        val isDarkHeader = LocalIsDarkTheme.current
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(234.dp)
                    .clip(coverBannerShape)
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = if (isDarkHeader) {
                                listOf(
                                    Color(0xFF334155),
                                    Color(0xFF312E81),
                                    Color(0xFF4C1D95)
                                )
                            } else {
                                listOf(
                                    Color(0xFFFFFFFF).copy(alpha = 0.7f),
                                    Color(0xFFC7D2FE),
                                    Color(0xFFE9D5FF)
                                )
                            }
                        ),
                        shape = coverBannerShape
                    )
                    .background(PlaspamGlassTokens.SubtleIceSurface)
                    .testTag("profile_cover_image")
            ) {
                ProfileDefaultChatStyleCoverBackground(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("profile_default_chat_cover_bg")
                )

                if (coverUrl.isNotBlank()) {
                    AsyncImage(
                        model = coverUrl,
                        contentDescription = "Foto kouvèti pwofil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                ProfileTopAppBar(
                    onBack = onBack,
                    showOverflowMenu = showOverflowMenu,
                    onToggleOverflowMenu = onToggleOverflowMenu,
                    onOpenSettings = onOpenSettings,
                    onOpenPrivacySettings = onOpenPrivacySettings,
                    onLockSession = onLockSession,
                    onLogout = onLogout,
                    isOwnProfile = isOwnProfile,
                    targetUsername = user.username,
                    isTargetUserBlocked = isTargetUserBlocked,
                    blockedUsersCount = blockedUsersCount,
                    onBlockUserClick = onBlockUserClick,
                    onReportUserClick = onReportUserClick,
                    onOpenBlockedUsersList = onOpenBlockedUsersList,
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                if (isOwnProfile) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 5.dp,
                                    gradient = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFFFDE047),
                                            Color(0xFFF59E0B),
                                            Color(0xFFD97706)
                                        )
                                    ),
                                    shadowColor = Color(0x55F59E0B)
                                )
                                .clickable { onOpenStudioBoard() }
                                .testTag("profile_open_studio_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = "Ouvri Studio Board",
                                tint = Color(0xFF1E293B),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 5.dp,
                                    gradient = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xCC3B82F6),
                                            Color(0xCC1D4ED8)
                                        )
                                    ),
                                    shadowColor = Color(0x441D4ED8)
                                )
                                .clickable { onChangeCoverClick() }
                                .testTag("profile_cover_camera_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Chanje foto kouvèti",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            ProfileIdentityHeaderRow(
                user = user,
                isOnline = isOnline,
                isOwnProfile = isOwnProfile,
                userRole = userRole,
                privacySettings = privacySettings,
                userEmail = userEmail,
                isTargetUserBlocked = isTargetUserBlocked,
                onOpenPrivacySettings = onOpenPrivacySettings,
                onEditProfileClick = onEditProfileClick,
                onFollowToggle = onFollowToggle,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 242.dp, start = 136.dp, end = 16.dp)
            )

            val canSeeOnlineDot = privacySettings.isActivityStatusVisibleTo(
                isOwner = isOwnProfile,
                isFollower = user.isFollowing
            )
            Box(
                modifier = Modifier
                    .padding(start = 18.dp, top = 174.dp)
                    .size(110.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .plaspam3DGlassOrb(elevation = 8.dp, isActive = true)
                        .border(
                            width = 3.5.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White,
                                    Color(0xFFA5B4FC),
                                    Color(0xFFC084FC),
                                    Color.White
                                )
                            ),
                            shape = CircleShape
                        )
                        .padding(4.dp)
                        .clip(CircleShape)
                        .clickable { onAvatarClick() }
                        .testTag("profile_avatar_image")
                ) {
                    AsyncImage(
                        model = ProfilePhotoManager.resolveDisplayAvatar(user.avatarUrl),
                        contentDescription = "Foto pwofil ${user.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (isOwnProfile) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 2.dp, bottom = 2.dp)
                            .size(30.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 50.dp,
                                elevation = 4.dp,
                                gradient = PlaspamGlassTokens.GlossyVioletPinkGradient,
                                shadowColor = Color(0x447C3AED)
                            )
                            .border(2.dp, PlaspamGlassTokens.PrimaryBackground, CircleShape)
                            .clickable { onAvatarCameraClick() }
                            .testTag("profile_avatar_camera_badge"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Konfigire Foto Pwofil",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                } else if (isOnline && canSeeOnlineDot) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 4.dp, bottom = 4.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(PlaspamGlassTokens.PrimaryBackground)
                            .padding(2.5.dp)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFF34D399), PlaspamEmerald)
                                ),
                                shape = CircleShape
                            )
                            .testTag("profile_online_indicator")
                    )
                }
            }
        }

        ProfileBioAndDetailsSection(
            user = user,
            location = location,
            profession = profession,
            isOwnProfile = isOwnProfile,
            privacySettings = privacySettings
        )
    }
}
