package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.PlaspamRose
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

@Composable
fun ChatLongPressContextualHeader(
    selectedMessage: Message,
    selectedCount: Int = 1,
    isFavorited: Boolean,
    isLocked: Boolean,
    bgPreset: ChatBackgroundPreset,
    onClearSelection: () -> Unit,
    onReplyClick: () -> Unit,
    onToggleFavoriteClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onShareForwardClick: () -> Unit,
    onToggleLockClick: () -> Unit,
    onOpenQrCodeScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSelectionMoreMenu by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("chat_selection_action_header"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onClearSelection,
            modifier = Modifier
                .size(38.dp)
                .plaspam3DGlassOrb(elevation = 4.dp)
                .testTag("chat_selection_close_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Anile seleksyon",
                tint = PlaspamGlassTokens.TextPrimary,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .plaspam3DGlossyPill(
                        cornerRadius = 14.dp,
                        elevation = 4.dp,
                        gradient = Brush.linearGradient(
                            colors = listOf(
                                bgPreset.accentColor,
                                PlaspamGlassTokens.SecondaryViolet
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("chat_selection_count_badge"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$selectedCount",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    ),
                    color = Color.White
                )
            }

            if (isLocked) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFEF3C7),
                    border = BorderStroke(0.8.dp, Color(0xFFF59E0B).copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Kadnase",
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }

        val isDarkTheme = LocalIsDarkTheme.current
        val contextualHarmony = remember(bgPreset, isDarkTheme) {
            bgPreset.toHarmonyPalette(isDarkTheme = isDarkTheme)
        }
        IconButton(
            onClick = onReplyClick,
            modifier = Modifier
                .size(38.dp)
                .plaspam3DGlassOrb(elevation = 4.dp)
                .testTag("chat_action_reply_btn")
        ) {
            CurvedTurnArrowIcon(
                turnLeft = true,
                tint = contextualHarmony.composerIconTint,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        IconButton(
            onClick = onToggleFavoriteClick,
            modifier = Modifier
                .size(38.dp)
                .plaspam3DGlassOrb(elevation = 4.dp, isActive = isFavorited)
                .testTag("chat_action_favorite_btn")
        ) {
            Icon(
                imageVector = if (isFavorited) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = if (isFavorited) "Retire nan favori" else "Ajoute nan favori",
                tint = if (isFavorited) Color(0xFFF59E0B) else PlaspamGlassTokens.TextPrimary,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        IconButton(
            onClick = onDeleteClick,
            modifier = Modifier
                .size(38.dp)
                .plaspam3DGlassOrb(elevation = 4.dp)
                .testTag("chat_action_delete_btn")
        ) {
            Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = "Efase mesaj",
                tint = PlaspamRose,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        IconButton(
            onClick = onShareForwardClick,
            modifier = Modifier
                .size(38.dp)
                .plaspam3DGlassOrb(elevation = 4.dp)
                .testTag("chat_action_forward_share_btn")
        ) {
            CurvedTurnArrowIcon(
                turnLeft = false,
                tint = PlaspamGlassTokens.PrimaryIndigo,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Box {
            IconButton(
                onClick = { showSelectionMoreMenu = true },
                modifier = Modifier
                    .size(38.dp)
                    .plaspam3DGlassOrb(elevation = 4.dp, isActive = showSelectionMoreMenu)
                    .testTag("chat_selection_more_menu_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Plis opsyon mesaj",
                    tint = if (showSelectionMoreMenu) bgPreset.accentColor else PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.size(19.dp)
                )
            }

            val isDark = LocalIsDarkTheme.current
            val menuShape = RoundedCornerShape(22.dp)
            DropdownMenu(
                expanded = showSelectionMoreMenu,
                onDismissRequest = { showSelectionMoreMenu = false },
                shape = menuShape,
                containerColor = if (isDark) Color(0xFF0B1120).copy(alpha = 0.98f) else Color.White.copy(alpha = 0.96f),
                tonalElevation = 0.dp,
                shadowElevation = 14.dp,
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isDark) Color(0xFF1E293B) else Color.White,
                            PlaspamGlassTokens.CoolBorder,
                            bgPreset.accentColor.copy(alpha = 0.45f)
                        )
                    )
                ),
                modifier = Modifier
                    .widthIn(min = 240.dp, max = 285.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                if (isDark) Color(0xFF0B1120).copy(alpha = 0.98f) else Color.White.copy(alpha = 0.97f),
                                if (isDark) Color(0xFF111827).copy(alpha = 0.96f) else PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.93f)
                            )
                        ),
                        shape = menuShape
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    bgPreset.accentColor.copy(alpha = 0.40f),
                                    PlaspamGlassTokens.SecondaryViolet.copy(alpha = 0.40f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                DropdownMenuItem(
                    text = {
                        Text(
                            text = when {
                                selectedCount > 1 && isLocked -> "Dekadnase mesaj yo ($selectedCount)"
                                selectedCount > 1 -> "Kadnase mesaj yo ($selectedCount)"
                                isLocked -> "Dekadnase mesaj la"
                                else -> "Kadnase mesaj (Lock)"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = if (isLocked) Color(0xFFD97706) else PlaspamGlassTokens.TextPrimary
                        )
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .plaspam3DGlassOrb(elevation = 2.dp, isActive = isLocked),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isLocked) Icons.Default.LockOpen else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (isLocked) Color(0xFFD97706) else bgPreset.accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    },
                    onClick = {
                        showSelectionMoreMenu = false
                        onToggleLockClick()
                    },
                    colors = MenuDefaults.itemColors(textColor = PlaspamGlassTokens.TextPrimary),
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("chat_selection_menu_lock_msg")
                )

                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Kòd QR konvèsasyon an",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = PlaspamGlassTokens.PrimaryIndigo
                        )
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .plaspam3DGlassOrb(elevation = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    },
                    onClick = {
                        showSelectionMoreMenu = false
                        onOpenQrCodeScreen()
                    },
                    colors = MenuDefaults.itemColors(textColor = PlaspamGlassTokens.PrimaryIndigo),
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("chat_selection_menu_qr_code")
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    thickness = 0.6.dp,
                    color = PlaspamGlassTokens.CoolBorder.copy(alpha = 0.7f)
                )

                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Pataje nan lis kontak",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .plaspam3DGlassOrb(elevation = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    },
                    onClick = {
                        showSelectionMoreMenu = false
                        onShareForwardClick()
                    },
                    colors = MenuDefaults.itemColors(textColor = PlaspamGlassTokens.TextPrimary),
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("chat_selection_menu_forward_share")
                )
            }
        }
    }
}
