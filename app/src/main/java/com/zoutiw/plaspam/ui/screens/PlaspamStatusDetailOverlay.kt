package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.ui.components.AnimatedStickerVisual
import com.zoutiw.plaspam.ui.components.POPULAR_ANIMATED_STICKERS
import com.zoutiw.plaspam.ui.components.ResplendentStatusGiftShowcase
import com.zoutiw.plaspam.ui.components.StatusGiftCatalog
import com.zoutiw.plaspam.ui.components.StatusGradientPresets
import com.zoutiw.plaspam.ui.components.buildStatusSmartStyledText
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import com.zoutiw.plaspam.ui.theme.PlaspamRose

@Composable
internal fun PlaspamStatusDetailOverlay(
    status: StatusItem,
    isDetailPlaying: Boolean,
    onToggleDetailPlay: () -> Unit,
    onClose: () -> Unit
) {
    val readingPreset = StatusGradientPresets[
        status.backgroundGradientIndex.coerceIn(0, StatusGradientPresets.lastIndex)
    ]
    val readingGift = remember(status.giftId) {
        status.giftId?.let { id -> StatusGiftCatalog.find { it.id == id } }
    }
    val readingSticker = remember(status.stickerId) {
        status.stickerId?.let { id -> POPULAR_ANIMATED_STICKERS.find { it.id == id } }
    }
    val isReadingAudioOrVoice = status.mediaType == "VOICE" ||
        status.mediaType == "AUDIO" ||
        status.voiceDurationSeconds > 0
    val hasBannerMedia = !isReadingAudioOrVoice &&
        !status.mediaUrl.isNullOrBlank() &&
        !status.mediaUrl.startsWith("BG_PRESET_")
    val durLabel = if (status.durationHours == 168) "7 Jou" else "${status.durationHours}h"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("status_detail_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("status_detail_header"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    AsyncImage(
                        model = status.author.avatarUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = status.author.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                color = PlaspamIndigoPrimary.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("status_detail_badge")
                            ) {
                                Text(
                                    text = "Detay Estati",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = PlaspamIndigoPrimary
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "@${status.author.username} • ${status.privacyAudience}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        .testTag("status_detail_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen Detay",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp)
                    .testTag("status_detail_banner")
            ) {
                if (hasBannerMedia && !status.mediaUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = status.mediaUrl.substringBefore("#"),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(Brush.linearGradient(readingPreset.colors))
                    )
                }

                if (readingGift != null || readingSticker != null) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (readingGift != null) {
                            ResplendentStatusGiftShowcase(
                                gift = readingGift,
                                artworkSize = 64.dp
                            )
                        }
                        if (readingSticker != null) {
                            AnimatedStickerVisual(sticker = readingSticker, size = 36.dp)
                        }
                    }
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "💎 ${status.categoryBadge} • $durLabel",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (status.content.isNotBlank()) {
                val styledDetailText = remember(status.content) {
                    buildStatusSmartStyledText(
                        rawText = status.content,
                        hashtagColor = PlaspamIndigoPrimary,
                        mentionColor = PlaspamRose
                    )
                }
                Text(
                    text = styledDetailText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        lineHeight = 26.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("status_detail_description")
                )
            }

            val readingAudioUri = remember(status) {
                when {
                    isReadingAudioOrVoice -> {
                        status.mediaUrl?.substringBefore("#")
                            ?.takeIf { it.isNotBlank() && !it.startsWith("BG_PRESET_") }
                            ?: status.audioTrackUri?.takeIf { it.isNotBlank() }
                    }
                    !status.audioTrackUri.isNullOrBlank() -> status.audioTrackUri
                    else -> null
                }
            }
            if (isReadingAudioOrVoice || !readingAudioUri.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("status_detail_voice_player")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = PlaspamIndigoPrimary,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable(enabled = !readingAudioUri.isNullOrBlank()) { onToggleDetailPlay() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isDetailPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isDetailPlaying) "Poze odyo" else "Jwe odyo",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = status.audioTrackTitle.ifBlank { "🎙️ Estati Vokal Studio" },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val totalDetailSecs = status.voiceDurationSeconds.coerceAtLeast(0)
                            val detailSubtext = when {
                                isDetailPlaying -> "Ap jwe odyo a..."
                                totalDetailSecs > 0 -> String.format("Dire %02d:%02d • Klike pou koute", totalDetailSecs / 60, totalDetailSecs % 60)
                                else -> "Klike pou koute odyo a"
                            }
                            Text(
                                text = detailSubtext,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (status.audioTrackTitle.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("status_detail_audio_title")
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = status.audioTrackTitle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}
