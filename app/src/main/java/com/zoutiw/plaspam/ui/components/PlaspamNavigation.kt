package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.localization.AppStrings
import com.zoutiw.plaspam.ui.theme.LocalAppLanguage
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamBrandWordmark
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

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
                        Row(
                            modifier = Modifier.align(Alignment.CenterStart),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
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
                                                    colors = listOf(Color(0xFFFF4B4B), Color(0xFFDC2626))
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

                        PlaspamBrandWordmark(
                            fontSize = 22.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )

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
                            border = BorderStroke(1.dp, PlaspamGlassTokens.CoolBorder),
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
