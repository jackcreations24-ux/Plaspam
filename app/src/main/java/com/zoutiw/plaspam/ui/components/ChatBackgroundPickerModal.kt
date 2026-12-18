package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

/**
 * 3D Glassmorphism Modal Bottom Sheet allowing the user to customize the Private Chat background:
 * - Live Mini Chat Preview showing incoming & outgoing message bubbles harmonized with the active background
 * - Pick custom image from device gallery ("Chwazi nan Galri")
 * - Reset to classic default ("Reyinisyalize")
 * - Toggle decorative Plaspam doodle motifs ("Motif Plaspam sou fon an")
 * - Apply to all conversations ("Aplike pou tout chat")
 * - 10 curated gradient & solid presets
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatBackgroundPickerModal(
    currentBgSpec: String,
    doodlesEnabled: Boolean,
    participantName: String,
    onSelectPreset: (ChatBackgroundPreset) -> Unit,
    onPickFromGallery: () -> Unit,
    onResetDefault: () -> Unit,
    onToggleDoodles: (Boolean) -> Unit,
    onApplyToAllChats: () -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val activePreset = resolveChatBackgroundPreset(currentBgSpec, isDarkTheme = isDark)
    val customImageUri = extractCustomImageUriFromChatBackground(currentBgSpec)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PlaspamGlassTokens.SheetSurface,
        scrimColor = PlaspamGlassTokens.SheetScrim,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(44.dp)
                    .height(4.5.dp)
                    .clip(CircleShape)
                    .background(PlaspamGlassTokens.SheetDragHandle)
            )
        },
        modifier = Modifier.testTag("chat_bg_picker_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Chanje Background Chat",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                    Text(
                        text = "Pèsonalize konvèsasyon ou ak $participantName",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp
                        ),
                        color = PlaspamGlassTokens.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("chat_bg_picker_close_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .plaspam3DGlassOrb(elevation = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = PlaspamGlassTokens.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 2. Live Mini Conversation Preview Card with Harmonized Incoming & Outgoing Bubbles
            val previewShape = RoundedCornerShape(20.dp)
            val incomingPreviewShape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomEnd = 14.dp, bottomStart = 4.dp)
            val outgoingPreviewShape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 4.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .shadow(6.dp, previewShape)
                    .clip(previewShape)
                    .then(
                        if (customImageUri != null) {
                            Modifier.background(Color(0xFF0F172A), previewShape)
                        } else {
                            Modifier.background(activePreset.brush, previewShape)
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = PlaspamGlassTokens.CoolBorder,
                        shape = previewShape
                    )
                    .testTag("chat_bg_live_preview_card")
            ) {
                if (customImageUri != null) {
                    AsyncImage(
                        model = customImageUri,
                        contentDescription = "Foto background chwazi a",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.25f))
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Simulated Incoming Bubble harmonized with activePreset
                    Box(
                        modifier = Modifier
                            .align(Alignment.Start)
                            .clip(incomingPreviewShape)
                            .background(brush = activePreset.incomingBubbleBrush, shape = incomingPreviewShape)
                            .border(
                                width = 0.8.dp,
                                brush = activePreset.incomingBorderBrush,
                                shape = incomingPreviewShape
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Bonjou! Kijan ou renmen nouvo background sa a? ✨",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = activePreset.incomingTextColor
                        )
                    }

                    // Simulated Outgoing Bubble harmonized with activePreset
                    Box(
                        modifier = Modifier
                            .align(Alignment.End)
                            .clip(outgoingPreviewShape)
                            .background(brush = activePreset.outgoingBubbleBrush, shape = outgoingPreviewShape)
                            .border(
                                width = 0.8.dp,
                                brush = activePreset.outgoingBorderBrush,
                                shape = outgoingPreviewShape
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Boul mesaj yo an amoni ak fon an! 🔥",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.90f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // 3. Action Buttons Row: Gallery Photo Picker & Reset to Default
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .plaspam3DGlossyPill(
                            cornerRadius = 16.dp,
                            elevation = 5.dp,
                            gradient = PlaspamGlassTokens.BrandVioletGradient
                        )
                        .clickable { onPickFromGallery() }
                        .padding(horizontal = 12.dp)
                        .testTag("chat_bg_pick_gallery_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Chwazi nan Galri",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Chwazi nan Galri",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(PlaspamGlassTokens.SubtleIceSurface)
                        .border(
                            width = 1.dp,
                            color = PlaspamGlassTokens.CoolBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onResetDefault() }
                        .padding(horizontal = 14.dp)
                        .testTag("chat_bg_reset_default_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reyinisyalize",
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "Defo",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PlaspamGlassTokens.PrimaryIndigo
                        )
                    }
                }
            }

            // 4. Doodles Motif Toggle + Apply to All Chats Action Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .plaspamWhiteGlassCard(cornerRadius = 16.dp, elevation = 3.dp)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = PlaspamGlassTokens.SecondaryViolet,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "Motif Plaspam sou fon an",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PlaspamGlassTokens.TextPrimary
                        )
                        Text(
                            text = if (doodlesEnabled) "Ikòn filigran yo aktif" else "Fon koulè ini san motif",
                            fontSize = 11.sp,
                            color = PlaspamGlassTokens.TextSecondary
                        )
                    }
                }

                Switch(
                    checked = doodlesEnabled,
                    onCheckedChange = onToggleDoodles,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PlaspamGlassTokens.PrimaryIndigo
                    ),
                    modifier = Modifier.testTag("chat_bg_toggle_doodles_btn")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Aplikasyon Fon an",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary
                )
                TextButton(
                    onClick = onApplyToAllChats,
                    modifier = Modifier.testTag("chat_bg_apply_to_all_btn")
                ) {
                    Text(
                        text = "Aplike pou tout chat",
                        color = PlaspamGlassTokens.PrimaryIndigo,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

