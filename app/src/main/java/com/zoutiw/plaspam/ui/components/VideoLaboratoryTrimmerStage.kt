package com.zoutiw.plaspam.ui.components

import android.graphics.Bitmap
import android.net.Uri
import android.view.LayoutInflater
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.zoutiw.plaspam.R
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

@Composable
internal fun VideoLabTopBar(
    onClose: () -> Unit,
    onApply: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .size(40.dp)
                .plaspam3DGlassOrb(elevation = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Fèmen",
                tint = PlaspamGlassTokens.TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = "Koupe Videyo (Cut)",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            ),
            color = Color.White
        )

        Button(
            onClick = onApply,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PlaspamGlassTokens.PrimaryIndigo,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            modifier = Modifier
                .height(38.dp)
                .shadow(6.dp, RoundedCornerShape(14.dp))
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.45f),
                            PlaspamGlassTokens.SecondaryViolet.copy(alpha = 0.55f)
                        )
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
                .testTag("video_trimmer_apply_btn")
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "Aplike",
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp
            )
        }
    }
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
internal fun VideoLabPreviewViewport(
    videoUri: Uri,
    exoPlayer: ExoPlayer?,
    exoRenderedFirstFrame: Boolean,
    recordedPlaybackFrames: List<Bitmap>,
    filmstripFrames: List<Bitmap>,
    currentPositionMs: Long,
    totalDurationMs: Long,
    isPlaying: Boolean,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RectangleShape)
            .background(Color(0xFF050811))
            .testTag("video_trimmer_preview_viewport"),
        contentAlignment = Alignment.Center
    ) {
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
                        player = exoPlayer
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        val activeDisplayFrames = if (recordedPlaybackFrames.isNotEmpty()) {
            recordedPlaybackFrames
        } else {
            filmstripFrames
        }
        val activePreviewBitmap = remember(activeDisplayFrames, currentPositionMs, totalDurationMs) {
            RecordedVideoBundleHelper.frameForPosition(
                frames = activeDisplayFrames,
                positionMs = currentPositionMs,
                startMs = 0L,
                endMs = totalDurationMs
            )
        }
        val cachedPreviewImageBitmap = remember(activePreviewBitmap) {
            activePreviewBitmap?.asImageBitmap()
        }
        val shouldShowFrameOverlay = (!exoRenderedFirstFrame || exoPlayer == null) && cachedPreviewImageBitmap != null
        if (shouldShowFrameOverlay && cachedPreviewImageBitmap != null) {
            Image(
                bitmap = cachedPreviewImageBitmap,
                contentDescription = "Preview videyo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("video_trimmer_active_frame_preview")
            )
        } else if (!exoRenderedFirstFrame && cachedPreviewImageBitmap == null) {
            AsyncImage(
                model = videoUri.toString(),
                contentDescription = "Preview videyo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.78f),
                            Color(0xFF0F172A).copy(alpha = 0.82f)
                        )
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                .clickable(onClick = onTogglePlayPause)
                .testTag("video_trimmer_play_btn"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Poz" else "Jwe",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF0F172A).copy(alpha = 0.78f),
            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = "${formatDurationMs(currentPositionMs)} / ${formatDurationMs(totalDurationMs)}",
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}
