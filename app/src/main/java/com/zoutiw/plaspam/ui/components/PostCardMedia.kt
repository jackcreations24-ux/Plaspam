package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary

/**
 * Media display with multiple formats
 * Photo and Video media are edge-to-edge on both sides of the PostCard with no rounded corners on the media itself.
 */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun PostMedia(
    post: Post,
    onOpenWatchMode: (Post) -> Unit,
    onOpenKnowledge: (Post) -> Unit,
    onOpenLiveRoom: (Post) -> Unit = onOpenWatchMode,
    isInlinePlaying: Boolean = false,
    isMuted: Boolean = true,
    currentPositionMs: Long = 0L,
    effectiveDurationMs: Long = post.durationMs,
    onToggleMute: () -> Unit = {},
    onSeekTo: (Long) -> Unit = {},
    onAttachPlayerView: ((PlayerView) -> Unit)? = null,
    onDetachPlayerView: ((PlayerView) -> Unit)? = null
) {
    when (post.type) {
        PostType.LIVE -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clickable { onOpenLiveRoom(post) }
                    .testTag("live_post_media_${post.id}"),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = post.thumbnailUrl.ifBlank { post.author.avatarUrl },
                    contentDescription = post.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x66120524), Color(0xCC06040E))
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFF2D95),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "● AN DIRÈK • LIVE ROOM",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xCC1E1B4B),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Join Live",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Antre nan Sal Live la",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
        PostType.VIDEO -> {
            PostVideoMedia(
                post = post,
                onOpenWatchMode = onOpenWatchMode,
                isInlinePlaying = isInlinePlaying,
                isMuted = isMuted,
                currentPositionMs = currentPositionMs,
                effectiveDurationMs = effectiveDurationMs,
                onToggleMute = onToggleMute,
                onSeekTo = onSeekTo,
                onAttachPlayerView = onAttachPlayerView,
                onDetachPlayerView = onDetachPlayerView
            )
        }
        PostType.IMAGE -> {
            if (post.mediaUrl.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 520.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = post.mediaUrl,
                        contentDescription = post.title.ifBlank { "Imaj piblikasyon" },
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 520.dp)
                    )
                }
            }
        }
        PostType.KNOWLEDGE -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenKnowledge(post) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, PlaspamCyanAccent.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(PlaspamIndigoPrimary, PlaspamCyanAccent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "Konesans",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Konesans Masterclass",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = PlaspamCyanAccent
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (post.isPurchased) Icons.Default.LockOpen else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (post.isPurchased) PlaspamEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                        }

                        Text(
                            text = post.title,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = if (post.isPurchased) "Debloke pou ou" else "$${String.format("%.2f", post.priceUsd)} USD",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (post.isPurchased) PlaspamEmerald else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        PostType.AUDIO -> {
            PlaspamSonicAudioCapsule(
                post = post,
                isExternalPlaying = isInlinePlaying,
                externalPositionMs = currentPositionMs,
                effectiveDurationMs = effectiveDurationMs,
                onSeekTo = onSeekTo,
                onOpenWatchMode = onOpenWatchMode
            )
        }
        PostType.TEXT -> {
            PostColoredTextMedia(post = post)
        }
    }
}
