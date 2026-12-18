package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.ui.components.AnimatedSticker
import com.zoutiw.plaspam.ui.components.AnimatedStickerVisual
import com.zoutiw.plaspam.ui.components.InlineRich3DEmojiText
import com.zoutiw.plaspam.ui.components.ParsedStudioTextPostStyle
import com.zoutiw.plaspam.ui.components.ResplendentStatusGiftShowcase
import com.zoutiw.plaspam.ui.components.StatusGiftItem
import com.zoutiw.plaspam.ui.components.StatusGradientPreset
import com.zoutiw.plaspam.ui.components.buildStatusSmartStyledText
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import com.zoutiw.plaspam.ui.theme.PlaspamRose

@Composable
internal fun BoxScope.PlaspamStatusTopHeader(
    stat: StatusItem,
    isOwnStatus: Boolean,
    isFollowed: Boolean,
    ownerMenuExpanded: Boolean,
    onOpenOwnerMenu: () -> Unit,
    onDismissOwnerMenu: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onFollowClick: () -> Unit,
    onCloseClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.TopStart)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        Brush.sweepGradient(listOf(PlaspamIndigoPrimary, PlaspamCyanAccent, PlaspamEmerald)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = stat.author.avatarUrl,
                    contentDescription = stat.author.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stat.author.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Verified",
                        tint = PlaspamCyanAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "@${stat.author.username} • ${stat.privacyAudience}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("status_header_userdata")
                )
            }

            if (isOwnStatus) {
                Box {
                    IconButton(
                        onClick = onOpenOwnerMenu,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("status_owner_more_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Opsyon estati",
                            tint = Color.White
                        )
                    }
                    DropdownMenu(
                        expanded = ownerMenuExpanded,
                        onDismissRequest = onDismissOwnerMenu,
                        modifier = Modifier.testTag("status_owner_menu")
                    ) {
                        DropdownMenuItem(
                            text = { Text("Modifye estati") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = null)
                            },
                            onClick = onEditClick,
                            modifier = Modifier.testTag("status_menu_edit")
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Efase estati",
                                    color = PlaspamRose,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = null,
                                    tint = PlaspamRose
                                )
                            },
                            onClick = onDeleteClick,
                            modifier = Modifier.testTag("status_menu_delete")
                        )
                    }
                }
            } else {
                Button(
                    onClick = onFollowClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFollowed) Color.White.copy(alpha = 0.22f) else PlaspamRose
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("status_follow_btn")
                ) {
                    Text(
                        text = if (isFollowed) "Ap swiv" else "Swiv",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            IconButton(
                onClick = onCloseClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("status_close_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Fèmen",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
internal fun BoxScope.PlaspamStatusCenterContent(
    stat: StatusItem,
    hasVisualMedia: Boolean,
    gradientPreset: StatusGradientPreset,
    matchedGift: StatusGiftItem?,
    matchedSticker: AnimatedSticker?,
    isPlayingVoice: Boolean,
    voiceWavePhase: Float,
    studioTextStyle: ParsedStudioTextPostStyle?,
    resolvedHorizontalAlignment: Alignment.Horizontal,
    resolvedTextAlign: TextAlign,
    resolvedFontFamily: FontFamily,
    resolvedFontStyle: FontStyle,
    onToggleVoicePlay: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.Center)
            .padding(start = 24.dp, end = 76.dp, top = 84.dp, bottom = 140.dp)
            .testTag("status_real_content_canvas"),
        horizontalAlignment = resolvedHorizontalAlignment,
        verticalArrangement = Arrangement.Center
    ) {
        if (matchedGift != null || matchedSticker != null) {
            Row(
                modifier = Modifier.padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (matchedGift != null) {
                    ResplendentStatusGiftShowcase(
                        gift = matchedGift,
                        artworkSize = 80.dp,
                        modifier = Modifier.testTag("status_viewer_gift_badge")
                    )
                }

                if (matchedSticker != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.50f),
                        border = BorderStroke(1.2.dp, gradientPreset.accentColor.copy(alpha = 0.8f)),
                        modifier = Modifier.testTag("status_viewer_sticker_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AnimatedStickerVisual(sticker = matchedSticker, size = 36.dp)
                            Text(
                                text = matchedSticker.name,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        if (stat.mediaType == "VOICE" || stat.voiceDurationSeconds > 0) {
            val totalSecs = stat.voiceDurationSeconds.coerceAtLeast(5)
            val formattedDuration = String.format("%02d:%02d", totalSecs / 60, totalSecs % 60)

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0F172A).copy(alpha = 0.76f),
                border = BorderStroke(1.2.dp, gradientPreset.accentColor.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("status_viewer_voice_player")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = gradientPreset.accentColor,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onToggleVoicePlay() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlayingVoice) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Jwe estati vokal",
                                tint = Color(0xFF0F172A),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            val barWeights = listOf(0.45f, 0.8f, 1f, 0.65f, 0.9f, 0.55f, 0.85f, 1f, 0.7f, 0.5f, 0.8f, 0.6f)
                            barWeights.forEachIndexed { idx, baseWeight ->
                                val factor = if (isPlayingVoice) {
                                    ((baseWeight * voiceWavePhase) + ((idx % 3) * 0.12f)).coerceIn(0.25f, 1f)
                                } else {
                                    baseWeight * 0.5f
                                }
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height((26f * factor).dp)
                                        .clip(CircleShape)
                                        .background(gradientPreset.accentColor)
                                )
                            }
                        }
                        Text(
                            text = if (isPlayingVoice) {
                                "🔊 Ap jwe estati vokal la ($formattedDuration)"
                            } else {
                                "🎙️ Estati Vokal Studio • $formattedDuration"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }

        val isVisualMediaStatus = hasVisualMedia ||
            stat.mediaType == "PHOTO" ||
            stat.mediaType == "IMAGE" ||
            stat.mediaType == "VIDEO"
        val displayStatusContent = if (stat.mediaType == "VIDEO" && stat.content == "📱 Videyo Pòtrè") "" else stat.content
        if (!isVisualMediaStatus && displayStatusContent.isNotBlank()) {
            val dynamicFontSize = when {
                displayStatusContent.length <= 60 -> 28.sp
                displayStatusContent.length <= 140 -> 23.sp
                displayStatusContent.length <= 260 -> 19.sp
                else -> 16.5.sp
            }
            val dynamicLineHeight = when {
                displayStatusContent.length <= 60 -> 36.sp
                displayStatusContent.length <= 140 -> 30.sp
                displayStatusContent.length <= 260 -> 26.sp
                else -> 23.sp
            }

            val styledStatusText = remember(displayStatusContent) {
                buildStatusSmartStyledText(
                    rawText = displayStatusContent,
                    hashtagColor = Color(0xFF7DD3FC),
                    mentionColor = Color(0xFFFEF08A)
                )
            }

            val resolvedTextStyle = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = resolvedFontFamily,
                fontStyle = resolvedFontStyle,
                fontWeight = studioTextStyle?.fontEnum?.fontWeight
                    ?: (if (displayStatusContent.length <= 160) FontWeight.ExtraBold else FontWeight.Bold),
                fontSize = dynamicFontSize,
                lineHeight = dynamicLineHeight,
                color = Color.White,
                textAlign = resolvedTextAlign,
                shadow = if (studioTextStyle == null && stat.fontStyleIndex == 3) {
                    Shadow(color = gradientPreset.accentColor, offset = Offset(0f, 0f), blurRadius = 20f)
                } else {
                    Shadow(color = Color.Black.copy(alpha = 0.45f), offset = Offset(0f, 2f), blurRadius = 8f)
                }
            )

            if (displayStatusContent.contains("[emoji3d:")) {
                InlineRich3DEmojiText(
                    text = displayStatusContent,
                    style = resolvedTextStyle,
                    color = Color.White,
                    inlineEmojiSize = 26.sp,
                    maxLines = 10,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("status_real_content_text")
                )
            } else {
                Text(
                    text = styledStatusText,
                    style = resolvedTextStyle,
                    textAlign = resolvedTextAlign,
                    maxLines = 10,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("status_real_content_text")
                )
            }
        }
    }
}
