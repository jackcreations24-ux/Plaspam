package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import coil.compose.AsyncImage
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import com.zoutiw.plaspam.data.localization.AppStrings
import com.zoutiw.plaspam.ui.theme.PlaspamBrandWordmark
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.LocalAppLanguage
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

enum class PlaspamDestination(
    val route: String,
    val title: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    FEED("feed", "Aprann", Icons.Filled.Home, Icons.Outlined.Home),
    KNOWLEDGE("knowledge", "Konesans", Icons.Filled.School, Icons.Outlined.School),
    MESSAGES("messages", "Chats", Icons.Filled.ChatBubbleOutline, Icons.Outlined.ChatBubbleOutline),
    NOTIFICATIONS("notifications", "Notifikasyon", Icons.Filled.Notifications, Icons.Outlined.Notifications),
    PROFILE("profile", "Profil", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun PlaspamTopBar(
    unreadNotificationsCount: Int = 0,
    onOpenNotifications: () -> Unit = {},
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    isSearchActive: Boolean = false,
    onSearchActiveChange: (Boolean) -> Unit = {},
    onVoiceSearchClick: () -> Unit = {},
    onOpenLiveRooms: () -> Unit = {},
    currentDestination: PlaspamDestination = PlaspamDestination.FEED,
    isDarkTheme: Boolean = false,
    onToggleDarkTheme: (() -> Unit)? = null,
    onLockSession: (() -> Unit)? = null,
    isLiveRoomsEnabled: Boolean = true,
    isVoiceSearchEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val appLanguage = LocalAppLanguage.current
    val topBarBg = if (isDark) Color(0xFF000000) else PlaspamGlassTokens.PrimaryWhite
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("plaspam_top_bar"),
        color = topBarBg,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(topBarBg)
                    .statusBarsPadding()
            ) {
                if (!isSearchActive) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        // Left: 3D Glass Orbs for Notifications (with 3D red badge) and Search
                        Row(
                            modifier = Modifier.align(Alignment.CenterStart),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // 1. 3D Glass Notification Bell Orb
                            Box(
                                contentAlignment = Alignment.TopEnd
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .plaspam3DGlassOrb(elevation = 4.dp)
                                        .clickable { onOpenNotifications() }
                                        .testTag("header_notification_bell_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = "Notifikasyon",
                                        tint = PlaspamGlassTokens.TextPrimary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }

                                if (unreadNotificationsCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 1.dp, end = 1.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color(0xFFFF4B4B),
                                                        Color(0xFFDC2626)
                                                    )
                                                )
                                            )
                                            .border(1.5.dp, if (isDark) Color(0xFF000000) else Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (unreadNotificationsCount > 99) "99+" else "$unreadNotificationsCount",
                                            color = Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }

                            // 2. 3D Glass Search Orb
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .plaspam3DGlassOrb(elevation = 4.dp)
                                    .clickable { onSearchActiveChange(true) }
                                    .testTag("header_search_icon_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Rechèch",
                                    tint = PlaspamGlassTokens.TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Center: Signature Plaspam Wordmark
                        PlaspamBrandWordmark(
                            fontSize = 22.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )

                        // Right: 3D Glass & Glossy Pink-Purple Live Capsule
                        if (isLiveRoomsEnabled) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = if (isDark) {
                                                listOf(Color(0xFF1E293B), Color(0xFF31102F))
                                            } else {
                                                listOf(Color(0xFFF4F7FB), Color(0xFFFDF2F8))
                                            }
                                        )
                                    )
                                    .border(
                                        width = 1.dp,
                                        brush = Brush.horizontalGradient(
                                            colors = if (isDark) {
                                                listOf(Color(0xFF334155), Color(0xFF831843))
                                            } else {
                                                listOf(Color(0xFFD8E2F2), Color(0xFFFBCFE8))
                                            }
                                        ),
                                        shape = RoundedCornerShape(50)
                                    )
                                    .clickable { onOpenLiveRooms() }
                                    .padding(start = 12.dp, end = 4.dp, top = 3.dp, bottom = 3.dp)
                                    .testTag("header_brand_right")
                            ) {
                                Text(
                                    text = "Live",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp,
                                        letterSpacing = (-0.3).sp
                                    ),
                                    color = PlaspamGlassTokens.TextPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(width = 38.dp, height = 32.dp)
                                        .plaspam3DGlossyPill(
                                            cornerRadius = 50.dp,
                                            elevation = 4.dp,
                                            gradient = PlaspamGlassTokens.GlossyLivePinkGradient,
                                            shadowColor = PlaspamGlassTokens.SoftPinkShadow
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Podcasts,
                                        contentDescription = "Live Rooms",
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Active Search Bar with 3D Glass Pill styling
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .plaspam3DGlassOrb(elevation = 3.dp)
                                .clickable {
                                    onSearchActiveChange(false)
                                    onSearchQueryChange("")
                                }
                                .testTag("header_search_back_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Retounen",
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = PlaspamGlassTokens.SubtleIceSurface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, PlaspamGlassTokens.CoolBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 12.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = PlaspamGlassTokens.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                                        color = PlaspamGlassTokens.TextPrimary
                                    ),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { }),
                                    cursorBrush = SolidColor(PlaspamGlassTokens.PrimaryIndigo),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("header_search_text_input"),
                                    decorationBox = { innerTextField ->
                                        if (searchQuery.isEmpty()) {
                                            Text(
                                                text = AppStrings.get("search_placeholder", appLanguage),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.75f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        innerTextField()
                                    }
                                )
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Efase rechèch",
                                            tint = PlaspamGlassTokens.TextSecondary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (isVoiceSearchEnabled) {
                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .plaspam3DGlassOrb(elevation = 3.dp)
                                    .clickable { onVoiceSearchClick() }
                                    .testTag("header_search_voice_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Rechèch ak vwa",
                                    tint = PlaspamGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Delicate bottom specular glass divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xFF1E293B),
                                    Color(0xFF4F46E5).copy(alpha = 0.45f),
                                    Color(0xFFDB2777).copy(alpha = 0.40f),
                                    Color(0xFF1E293B)
                                )
                            } else {
                                listOf(
                                    Color(0xFFE2E8F0),
                                    Color(0xFFC7D2FE).copy(alpha = 0.65f),
                                    Color(0xFFFBCFE8).copy(alpha = 0.65f),
                                    Color(0xFFE2E8F0)
                                )
                            }
                        )
                    )
            )
        }
    }
}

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
        // Translucent 3D Glass Dock with soft ambient reflections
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
            // Subtle pastel blue-left and pink-right ambient glass reflection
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

            // Crisp Menu Items Row
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Aktyalite (Feed)
                val isFeedSelected = currentDestination == PlaspamDestination.FEED
                BottomNavCustomItem(
                    title = AppStrings.get("nav_feed_label", appLanguage),
                    icon = if (isFeedSelected) PlaspamDestination.FEED.activeIcon else PlaspamDestination.FEED.inactiveIcon,
                    isSelected = isFeedSelected,
                    onClick = { onNavigate(PlaspamDestination.FEED) },
                    testTag = "nav_item_feed",
                    modifier = Modifier.weight(1f)
                )

                // 2. Chats (Messages)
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

                // 3. Pibliye (Knowledge / Post Create)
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

                // 4. Profil (Avatar inside 3D glossy violet-pink ring)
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
                    // 3D Glass Ring Avatar Orb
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
                    // 3D Glossy Orb for Active vs Frosted Glass Orb for Inactive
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
