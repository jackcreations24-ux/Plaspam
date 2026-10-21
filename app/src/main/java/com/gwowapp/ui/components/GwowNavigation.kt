package com.gwowapp.ui.components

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
import com.gwowapp.ui.theme.GwowCyanAccent
import com.gwowapp.ui.theme.GwowIndigoPrimary

enum class GwowDestination(
    val route: String,
    val title: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    FEED("feed", "Aktyalite", Icons.Filled.Explore, Icons.Outlined.Explore),
    KNOWLEDGE("knowledge", "Konesans", Icons.Filled.School, Icons.Outlined.School),
    MESSAGES("messages", "Chats", Icons.Filled.ChatBubbleOutline, Icons.Outlined.ChatBubbleOutline),
    NOTIFICATIONS("notifications", "Notifikasyon", Icons.Filled.Notifications, Icons.Outlined.Notifications),
    PROFILE("profile", "Profil", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun GwowTopBar(
    unreadNotificationsCount: Int = 0,
    onOpenNotifications: () -> Unit = {},
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    isSearchActive: Boolean = false,
    onSearchActiveChange: (Boolean) -> Unit = {},
    onVoiceSearchClick: () -> Unit = {},
    currentDestination: GwowDestination = GwowDestination.FEED,
    isDarkTheme: Boolean = false,
    onToggleDarkTheme: (() -> Unit)? = null,
    onLockSession: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "top_bar_glow")
    val animOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "top_bar_flow"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.20f,
        targetValue = 0.38f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "top_bar_pulse"
    )
    val lightingBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF3B82F6), // Blue
            Color(0xFF8B5CF6), // Violet
            Color(0xFFEC4899), // Pink
            Color(0xFF3B82F6)  // Blue loop
        ),
        start = Offset(animOffset * 900f, 0f),
        end = Offset((animOffset + 1f) * 900f, 250f)
    )

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        // 1. Subtle Multi-Color Animated Glow BEHIND the header (covers whole header and status bar)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .matchParentSize()
                .blur(radius = 24.dp)
                .graphicsLayer { alpha = glowPulse }
                .background(
                    brush = lightingBrush,
                    shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                )
        )

        // 2. Frosted Glass Container with Higher Opacity & Rich Blur
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            // High-Opacity Translucent Base (Frosted Glass extending from physical top y=0 behind status bar)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(radius = 25.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            // Subtle Glass Highlight Sheen
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.16f),
                                Color.White.copy(alpha = 0.03f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Subtle Multi-Color Animated Bottom Border Line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .align(Alignment.BottomCenter)
                    .background(lightingBrush)
            )

            // 3. Header Action / Search Content (Padded with statusBars to sit comfortably beneath status bar icons)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                if (!isSearchActive) {
            // Default Header: Bell on Left, YouTube Search next to Bell, App Name & Logo on Right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Bell Notification Button on Left (in place of former logo and name)
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("header_notification_bell_btn")
                ) {
                    if (unreadNotificationsCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ) {
                                    Text(
                                        text = if (unreadNotificationsCount > 99) "99+" else "$unreadNotificationsCount",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifikasyon",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifikasyon",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                // 2. Small Search Icon Button
                IconButton(
                    onClick = { onSearchActiveChange(true) },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("header_search_icon_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Rechèch",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // 3. App Name and Logo on the Right of the Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .testTag("header_brand_right")
                ) {
                    Text(
                        text = "Gwow",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "G",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp
                        )
                    }
                }
            }
        } else {
            // YouTube Search Active Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back Button to exit search
                IconButton(
                    onClick = {
                        onSearchActiveChange(false)
                        onSearchQueryChange("")
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("header_search_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Retounen",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                // YouTube Search Input Box
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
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
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { }),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("header_search_text_input"),
                            decorationBox = { innerTextField ->
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Chèche videyo, konesans, kreyatè...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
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
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Efase rechèch",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Voice Search Action in active search
                IconButton(
                    onClick = onVoiceSearchClick,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .testTag("header_search_voice_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Rechèch ak vwa",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
}
}

@Composable
fun GwowBottomNav(
    currentDestination: GwowDestination,
    onNavigate: (GwowDestination) -> Unit,
    onOpenCreateKnowledge: () -> Unit,
    unreadMessagesCount: Int = 0,
    unreadNotificationsCount: Int = 0,
    userAvatarUrl: String? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bottom_dock_lighting")
    val animOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dock_border_lighting"
    )

    // Animated multi-color lighting border (Blue, Violet, Pink) that flows around the entire menu dock
    val lightingBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF3B82F6), // Blue
            Color(0xFF8B5CF6), // Violet
            Color(0xFFEC4899), // Pink
            Color(0xFF3B82F6)  // Blue loop
        ),
        start = Offset(animOffset * 900f, 0f),
        end = Offset((animOffset + 1f) * 900f, 400f)
    )

    val dockShape = RoundedCornerShape(26.dp)
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.50f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dock_glow_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .background(Color.Transparent)
    ) {
        // 0. Ambient Subtle Multi-Color Animated Glow BEHIND the Bottom Dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 4.dp)
                .blur(radius = 24.dp)
                .graphicsLayer { alpha = glowPulse }
                .background(
                    brush = lightingBrush,
                    shape = RoundedCornerShape(28.dp)
                )
        )

        // Frosted Glass Dock Container with Blur & Glassmorphism (High Opacity)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(dockShape)
        ) {
            // 1. Frosted Glass Blur & High-Opacity Translucent Base
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .blur(radius = 25.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                            )
                        )
                    )
            )

            // 2. Glass Sheen & Reflection
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.20f),
                                Color.White.copy(alpha = 0.04f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // 3. Animated multi-color lighting border (Blue, Violet, Pink)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.5.dp,
                        brush = lightingBrush,
                        shape = dockShape
                    )
            )

            // 4. Menu Items (Crisp and unblurred)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Aktyalite (Feed)
                val isFeedSelected = currentDestination == GwowDestination.FEED
                BottomNavCustomItem(
                    title = GwowDestination.FEED.title,
                    icon = if (isFeedSelected) GwowDestination.FEED.activeIcon else GwowDestination.FEED.inactiveIcon,
                    isSelected = isFeedSelected,
                    onClick = { onNavigate(GwowDestination.FEED) },
                    testTag = "nav_item_feed",
                    modifier = Modifier.weight(1f)
                )

                // 2. Chats (Messages)
                val isMsgSelected = currentDestination == GwowDestination.MESSAGES
                BottomNavCustomItem(
                    title = GwowDestination.MESSAGES.title,
                    icon = if (isMsgSelected) GwowDestination.MESSAGES.activeIcon else GwowDestination.MESSAGES.inactiveIcon,
                    isSelected = isMsgSelected,
                    unreadCount = unreadMessagesCount,
                    onClick = { onNavigate(GwowDestination.MESSAGES) },
                    testTag = "nav_item_messages",
                    modifier = Modifier.weight(1f)
                )

                // 3. Pibliye (Knowledge Create) - Placed directly to the right of Chats
                BottomNavCustomItem(
                    title = "Pibliye",
                    icon = Icons.Default.Add,
                    isSelected = false,
                    onClick = onOpenCreateKnowledge,
                    testTag = "nav_item_publish_knowledge",
                    modifier = Modifier.weight(1f)
                )

                // 4. Profil (Showing user avatar instead of generic profile icon)
                val isProfileSelected = currentDestination == GwowDestination.PROFILE
                BottomNavCustomItem(
                    title = GwowDestination.PROFILE.title,
                    icon = if (isProfileSelected) GwowDestination.PROFILE.activeIcon else GwowDestination.PROFILE.inactiveIcon,
                    avatarUrl = userAvatarUrl,
                    isSelected = isProfileSelected,
                    onClick = { onNavigate(GwowDestination.PROFILE) },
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
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 28.dp)
            ) { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val itemIconContent: @Composable () -> Unit = {
                if (!avatarUrl.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(25.dp)
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .border(
                                            width = 2.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = CircleShape
                                        )
                                        .padding(1.5.dp)
                                } else {
                                    Modifier
                                        .border(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                            shape = CircleShape
                                        )
                                }
                            )
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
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
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            if (unreadCount > 0) {
                BadgedBox(
                    badge = {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ) {
                            Text(
                                text = if (unreadCount > 99) "99+" else "$unreadCount",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                ) {
                    itemIconContent()
                }
            } else {
                itemIconContent()
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
