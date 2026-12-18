package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.localization.AppStrings
import com.zoutiw.plaspam.ui.theme.LocalAppLanguage
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

@Composable
fun PlaspamBottomNav(
    currentDestination: PlaspamDestination,
    onNavigate: (PlaspamDestination) -> Unit,
    onOpenCreateKnowledge: () -> Unit,
    unreadMessagesCount: Int = 0,
    unreadNotificationsCount: Int = 0,
    userAvatarUrl: String? = null,
    isPrivateChatEnabled: Boolean = true,
    isKnowledgeEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val appLanguage = LocalAppLanguage.current
    val dockShape = RoundedCornerShape(30.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("plaspam_bottom_nav")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .plaspamWhiteGlassCard(
                    cornerRadius = 30.dp,
                    elevation = 10.dp,
                    surfaceColor = if (isDark) Color(0xFA0B1120) else Color(0xFAFFFFFF),
                    secondaryColor = if (isDark) Color(0xF5131D31) else Color(0xF5F4F7FB)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xFF312E81).copy(alpha = 0.28f),
                                    Color(0xFF131928).copy(alpha = 0.88f),
                                    Color(0xFF831843).copy(alpha = 0.24f)
                                )
                            } else {
                                listOf(
                                    Color(0xFFE0E7FF).copy(alpha = 0.35f),
                                    Color.White.copy(alpha = 0.85f),
                                    Color(0xFFFCE7F3).copy(alpha = 0.32f)
                                )
                            }
                        ),
                        shape = dockShape
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isFeedSelected = currentDestination == PlaspamDestination.FEED
                BottomNavCustomItem(
                    title = AppStrings.get("nav_feed_label", appLanguage),
                    icon = if (isFeedSelected) PlaspamDestination.FEED.activeIcon else PlaspamDestination.FEED.inactiveIcon,
                    isSelected = isFeedSelected,
                    onClick = { onNavigate(PlaspamDestination.FEED) },
                    testTag = "nav_item_feed",
                    modifier = Modifier.weight(1f)
                )

                if (isPrivateChatEnabled) {
                    val isMsgSelected = currentDestination == PlaspamDestination.MESSAGES
                    BottomNavCustomItem(
                        title = AppStrings.get("messages_title", appLanguage),
                        icon = if (isMsgSelected) PlaspamDestination.MESSAGES.activeIcon else PlaspamDestination.MESSAGES.inactiveIcon,
                        isSelected = isMsgSelected,
                        unreadCount = unreadMessagesCount,
                        onClick = { onNavigate(PlaspamDestination.MESSAGES) },
                        testTag = "nav_item_messages",
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isKnowledgeEnabled) {
                    BottomNavCustomItem(
                        title = AppStrings.get("nav_publish_label", appLanguage),
                        icon = Icons.Default.Add,
                        isSelected = false,
                        onClick = onOpenCreateKnowledge,
                        testTag = "nav_item_publish_knowledge",
                        modifier = Modifier.weight(1f)
                    )
                }

                val isProfileSelected = currentDestination == PlaspamDestination.PROFILE
                BottomNavCustomItem(
                    title = AppStrings.get("profile_title", appLanguage),
                    icon = if (isProfileSelected) PlaspamDestination.PROFILE.activeIcon else PlaspamDestination.PROFILE.inactiveIcon,
                    avatarUrl = userAvatarUrl,
                    isSelected = isProfileSelected,
                    onClick = { onNavigate(PlaspamDestination.PROFILE) },
                    testTag = "nav_item_profile",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavCustomItem(
    title: String,
    icon: ImageVector? = null,
    avatarUrl: String? = null,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    unreadCount: Int = 0
) {
    val isDark = LocalIsDarkTheme.current
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 30.dp)
            ) { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                if (!avatarUrl.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .plaspam3DGlassOrb(elevation = if (isSelected) 6.dp else 4.dp, isActive = isSelected)
                            .border(
                                width = if (isSelected) 2.2.dp else 1.5.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        PlaspamGlassTokens.PrimaryIndigo,
                                        PlaspamGlassTokens.SecondaryViolet,
                                        PlaspamGlassTokens.HighlightPink
                                    )
                                ),
                                shape = CircleShape
                            )
                            .padding(2.5.dp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .then(
                                if (isSelected) {
                                    Modifier.plaspam3DGlossyPill(
                                        cornerRadius = 50.dp,
                                        elevation = 6.dp,
                                        gradient = Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFF6366F1),
                                                Color(0xFF5145E5),
                                                Color(0xFF9333EA)
                                            )
                                        ),
                                        shadowColor = Color(0x555145E5)
                                    )
                                } else {
                                    Modifier.plaspam3DGlassOrb(elevation = 4.dp, isActive = false)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = if (isSelected) Color.White else PlaspamGlassTokens.TextPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(17.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFFFF4B4B), Color(0xFFDC2626))
                                )
                            )
                            .border(1.5.dp, if (isDark) Color(0xFF0B1120) else Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (unreadCount > 99) "99+" else "$unreadCount",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (isSelected) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
