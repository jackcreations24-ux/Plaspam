package com.zoutiw.plaspam.ui.components

import android.view.LayoutInflater
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.zoutiw.plaspam.R
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import kotlin.math.roundToInt

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun MiniPlayerFloating(
    visible: Boolean,
    post: Post?,
    isPlaying: Boolean,
    exoPlayer: ExoPlayer?,
    onTogglePlayPause: () -> Unit,
    onClickMiniPlayer: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    progress: Float = 0f,
    onAttachPlayerView: (PlayerView) -> Unit = { view ->
        if (exoPlayer != null && view.player !== exoPlayer) {
            view.player = exoPlayer
        }
    },
    onDetachPlayerView: (PlayerView) -> Unit = { view ->
        if (exoPlayer != null && view.player === exoPlayer) {
            view.player = null
        }
    }
) {
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    AnimatedVisibility(
        visible = visible && post != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier.offset {
            IntOffset(dragOffsetX.roundToInt(), dragOffsetY.roundToInt())
        }
    ) {
        if (post != null) {
            Surface(
                modifier = Modifier
                    .width(332.dp)
                    .height(76.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            dragOffsetX = (dragOffsetX + dragAmount.x).coerceIn(-600f, 100f)
                            dragOffsetY = (dragOffsetY + dragAmount.y).coerceIn(-1200f, 150f)
                        }
                    }
                    .clickable { onClickMiniPlayer() }
                    .testTag("miniplayer_card"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                tonalElevation = 10.dp,
                shadowElevation = 12.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Live PiP Video playback surface (TextureView PlayerView + fallback thumbnail)
                        Box(
                            modifier = Modifier
                                .width(106.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(11.dp))
                                .background(Color.Black)
                                .clickable { onClickMiniPlayer() },
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = post.thumbnailUrl.ifBlank { post.mediaUrl }.substringBefore("#"),
                                contentDescription = "Video preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            if (exoPlayer != null) {
                                AndroidView(
                                    factory = { ctx ->
                                        val playerView = try {
                                            LayoutInflater.from(ctx)
                                                .inflate(R.layout.plaspam_texture_player_view, null) as PlayerView
                                        } catch (_: Exception) {
                                            PlayerView(ctx)
                                        }
                                        playerView.apply {
                                            useController = false
                                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                            setBackgroundColor(android.graphics.Color.TRANSPARENT)
                                            onAttachPlayerView(this)
                                        }
                                    },
                                    update = { view ->
                                        onAttachPlayerView(view)
                                    },
                                onRelease = { view ->
                                    onDetachPlayerView(view)
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                            }

                            // Subtle expand icon in top-left corner of mini video frame
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(4.dp)
                                    .size(18.dp)
                                    .background(Color.Black.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fullscreen,
                                    contentDescription = "Elaji videyo a",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }

                            // Active playback indicator dot
                            if (isPlaying) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981))
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Video title and author
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { onClickMiniPlayer() },
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = post.title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = post.author.name,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Play/Pause button
                        IconButton(
                            onClick = onTogglePlayPause,
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    PlaspamIndigoPrimary.copy(alpha = 0.12f),
                                    CircleShape
                                )
                                .testTag("miniplayer_play_pause")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pòz" else "Jwe",
                                tint = PlaspamIndigoPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(2.dp))

                        // Close button
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("miniplayer_close")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Fèmen miniplayer",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Bottom real-time playback progress bar
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .align(Alignment.BottomCenter),
                        color = PlaspamIndigoPrimary,
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                    )
                }
            }
        }
    }
}

