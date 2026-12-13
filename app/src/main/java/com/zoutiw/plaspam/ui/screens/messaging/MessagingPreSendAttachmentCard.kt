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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.ui.components.LocalWavAudioPlayer
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import kotlinx.coroutines.delay

/**
 * 3D Glassmorphism Pre-Send Preview Card docked directly above the chat message input bar.
 * Supports:
 * - Listening to Audio before sending (`chat_attachment_audio_play_btn` + animated waveform/progress bar)
 * - Viewing Document details (filename, formatted size, MIME badge)
 * - Viewing Contact details (3D framed avatar/initials, full name, phone number)
 * - Canceling the staged attachment (`chat_attachment_preview_cancel_btn`)
 */
@Composable
fun ChatPreSendAttachmentPreviewCard(
    attachment: PendingChatAttachment,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isPlaying by remember(attachment) { mutableStateOf(false) }
    var progressFraction by remember(attachment) { mutableFloatStateOf(0f) }
    var durationLabel by remember(attachment) { mutableStateOf("0:00") }
    var mediaPlayerRef by remember(attachment) { mutableStateOf<LocalWavAudioPlayer?>(null) }

    DisposableEffect(attachment) {
        onDispose {
            mediaPlayerRef?.release()
            mediaPlayerRef = null
        }
    }

    LaunchedEffect(attachment, isPlaying) {
        if (attachment is PendingChatAttachment.Audio && isPlaying) {
            while (isPlaying) {
                val mp = mediaPlayerRef
                if (mp != null) {
                    val dur = mp.durationMs.coerceAtLeast(1)
                    val pos = mp.currentPositionMs.coerceAtLeast(0)
                    progressFraction = (pos.toFloat() / dur.toFloat()).coerceIn(0.15f, 1f)
                    val displaySecs = if (pos < 500) (dur / 1000).coerceAtLeast(1) else (pos / 1000).coerceAtLeast(0)
                    durationLabel = String.format("%d:%02d", displaySecs / 60, displaySecs % 60)
                    if (!mp.isPlaying && pos >= dur - 80) {
                        isPlaying = false
                        progressFraction = 0f
                    }
                } else {
                    progressFraction = if (progressFraction + 0.1f > 1f) 0.15f else progressFraction + 0.1f
                }
                delay(120)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .plaspamWhiteGlassCard(cornerRadius = 22.dp, elevation = 8.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("chat_attachment_preview_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (attachment) {
                is PendingChatAttachment.Document -> {
                    val extBadge = attachment.mimeType
                        .substringAfterLast('/')
                        .uppercase()
                        .take(5)
                        .ifBlank { "DOC" }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 23.dp,
                                elevation = 5.dp,
                                gradient = Brush.linearGradient(
                                    colors = listOf(Color(0xFF7C3AED), Color(0xFF311B92))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Dokiman",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = attachment.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PlaspamGlassTokens.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("chat_attachment_preview_title")
                        )
                        Text(
                            text = "${attachment.formattedSize} • $extBadge",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PlaspamGlassTokens.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("chat_attachment_preview_details")
                        )
                    }
                }

                is PendingChatAttachment.Audio -> {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 24.dp,
                                elevation = 6.dp,
                                gradient = Brush.linearGradient(
                                    colors = if (isPlaying) {
                                        listOf(Color(0xFFEF4444), Color(0xFFB91C1C))
                                    } else {
                                        listOf(Color(0xFFFF6D00), Color(0xFFE65100))
                                    }
                                )
                            )
                            .clickable {
                                if (isPlaying) {
                                    isPlaying = false
                                    mediaPlayerRef?.pause()
                                } else {
                                    isPlaying = true
                                    progressFraction = 0.25f
                                    durationLabel = "0:03"
                                    val existing = mediaPlayerRef
                                    if (existing != null) {
                                        existing.start()
                                    } else {
                                        val mp = LocalWavAudioPlayer.fromUri(context, attachment.uri, fallbackDurationSec = 3).apply {
                                            start()
                                        }
                                        mediaPlayerRef = mp
                                    }
                                }
                            }
                            .testTag("chat_attachment_audio_play_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Poz odyo" else "Tande odyo",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = attachment.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PlaspamGlassTokens.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("chat_attachment_preview_title")
                        )

                        LinearProgressIndicator(
                            progress = { progressFraction.coerceIn(0.05f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFFFF6D00),
                            trackColor = Color(0xFFFF6D00).copy(alpha = 0.18f)
                        )

                        Text(
                            text = "${attachment.formattedSize} • ${if (isPlaying) "Ap jwe ($durationLabel)" else "Pare pou tande"}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PlaspamGlassTokens.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("chat_attachment_preview_details")
                        )
                    }
                }

                is PendingChatAttachment.Contact -> {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 23.dp,
                                elevation = 5.dp,
                                gradient = PlaspamGlassTokens.BrandVioletGradient
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!attachment.avatarUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = attachment.avatarUrl,
                                contentDescription = attachment.name,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            val initials = attachment.name
                                .trim()
                                .split(" ")
                                .filter { it.isNotBlank() }
                                .take(2)
                                .joinToString("") { it.first().uppercase() }
                                .ifBlank { "👤" }
                            Text(
                                text = initials,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = attachment.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PlaspamGlassTokens.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("chat_attachment_preview_title")
                        )
                        Text(
                            text = attachment.phone.ifBlank { "Kontak Plaspam" },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PlaspamGlassTokens.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("chat_attachment_preview_details")
                        )
                    }
                }
            }

            // 3D Glass Cancel ('X') Button with 48.dp touch target
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEF4444).copy(alpha = 0.12f))
                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.32f), CircleShape)
                    .clickable {
                        try {
                            mediaPlayerRef?.stop()
                        } catch (_: Exception) {}
                        onCancel()
                    }
                    .testTag("chat_attachment_preview_cancel_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Anile fichye",
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
