package com.zoutiw.plaspam.ui.screens

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.LiveStreamConnectionState
import com.zoutiw.plaspam.data.model.LiveStreamEffect
import com.zoutiw.plaspam.playback.PlaybackViewModel
import com.zoutiw.plaspam.ui.components.LiveDeepViolet
import com.zoutiw.plaspam.ui.components.LiveElectricBlue
import com.zoutiw.plaspam.ui.components.LiveImperialGold
import com.zoutiw.plaspam.ui.components.LiveNeonPink
import com.zoutiw.plaspam.ui.components.LiveObsidianBlack

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
internal fun LiveVideoStageBackground(
    session: LiveRoomSession,
    isHost: Boolean,
    hasCameraPermission: Boolean,
    isFrontCamera: Boolean,
    isHostCameraEnabled: Boolean,
    pkBattleState: LivePKBattleState?,
    connectionState: LiveStreamConnectionState,
    cameraHardwareAvailable: Boolean,
    isInspectionOrTest: Boolean,
    onConnectionStateChanged: (LiveStreamConnectionState) -> Unit,
    onCameraHardwareStatus: (Boolean) -> Unit,
    permissionDeniedNotice: String? = null,
    onRequestPermissions: () -> Unit,
    onRetryConnection: () -> Unit,
    onDoubleOrSingleTapReaction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { onDoubleOrSingleTapReaction() },
                    onTap = { onDoubleOrSingleTapReaction() }
                )
            }
            .testTag("live_video_stage_background")
    ) {
        if (isHost) {
            if (!hasCameraPermission && !isInspectionOrTest) {
                LiveAmbientAnimatedStageBackground(effect = session.activeEffect)
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 32.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(LiveObsidianBlack.copy(alpha = 0.86f))
                        .border(1.dp, LiveElectricBlue.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Videocam,
                        contentDescription = null,
                        tint = LiveElectricBlue,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Camera & Microphone Access",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = permissionDeniedNotice
                            ?: "Grant camera and audio permissions to stream live video from your device.",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onRequestPermissions,
                        colors = ButtonDefaults.buttonColors(containerColor = LiveNeonPink),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("grant_live_permissions_button")
                    ) {
                        Text("Enable Camera & Mic", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            } else if (!isHostCameraEnabled) {
                LiveAmbientAnimatedStageBackground(effect = session.activeEffect)
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(
                        model = session.host.avatarUrl,
                        contentDescription = session.host.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .border(3.dp, LiveElectricBlue, CircleShape)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Host Camera Paused • Audio Live",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            } else if (isInspectionOrTest || !cameraHardwareAvailable) {
                LiveAmbientAnimatedStageBackground(effect = session.activeEffect)
            } else {
                val previewView = remember {
                    PreviewView(context).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                }

                DisposableEffect(lifecycleOwner, isFrontCamera) {
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                    val executor = ContextCompat.getMainExecutor(context)
                    val listener = Runnable {
                        try {
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }
                            val selector = if (isFrontCamera && cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                                CameraSelector.DEFAULT_FRONT_CAMERA
                            } else if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                                CameraSelector.DEFAULT_BACK_CAMERA
                            } else {
                                null
                            }

                            if (selector != null) {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
                                onConnectionStateChanged(LiveStreamConnectionState.LIVE_OPTIMAL)
                            } else {
                                onCameraHardwareStatus(false)
                            }
                        } catch (_: Exception) {
                            onCameraHardwareStatus(false)
                        }
                    }
                    cameraProviderFuture.addListener(listener, executor)

                    onDispose {
                        try {
                            if (cameraProviderFuture.isDone) {
                                cameraProviderFuture.get().unbindAll()
                            }
                        } catch (_: Exception) {
                        }
                    }
                }

                AndroidView(
                    factory = { previewView },
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            LiveAmbientAnimatedStageBackground(effect = session.activeEffect)

            if (!isInspectionOrTest && session.streamUrl.isNotBlank()) {
                val exoPlayer = remember(session.streamUrl) {
                    val resolvedStreamUrl = PlaybackViewModel.resolvePlayableMediaUrl(session.streamUrl)
                    ExoPlayer.Builder(context).build().apply {
                        setMediaItem(MediaItem.fromUri(resolvedStreamUrl))
                        repeatMode = Player.REPEAT_MODE_ALL
                        playWhenReady = true
                        prepare()
                    }
                }

                DisposableEffect(lifecycleOwner, exoPlayer) {
                    val listener = object : Player.Listener {
                        override fun onPlaybackStateChanged(playbackState: Int) {
                            when (playbackState) {
                                Player.STATE_BUFFERING -> onConnectionStateChanged(LiveStreamConnectionState.CONNECTING)
                                Player.STATE_READY -> onConnectionStateChanged(LiveStreamConnectionState.LIVE_OPTIMAL)
                                Player.STATE_ENDED -> onConnectionStateChanged(LiveStreamConnectionState.STREAM_ENDED)
                                else -> Unit
                            }
                        }
                    }
                    exoPlayer.addListener(listener)
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE -> exoPlayer.pause()
                            Lifecycle.Event.ON_RESUME -> exoPlayer.play()
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                        exoPlayer.removeListener(listener)
                        exoPlayer.release()
                    }
                }

                if (pkBattleState != null && pkBattleState.isActive && !pkBattleState.isCoHostBattle) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 135.dp, bottom = 140.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .border(1.dp, LiveElectricBlue.copy(alpha = 0.6f))
                        ) {
                            AndroidView(
                                factory = { ctx ->
                                    PlayerView(ctx).apply {
                                        useController = false
                                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                        player = exoPlayer
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .border(1.dp, LiveNeonPink.copy(alpha = 0.6f))
                        ) {
                            AsyncImage(
                                model = pkBattleState.opponentUser.avatarUrl,
                                contentDescription = pkBattleState.opponentUser.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.25f))
                            )
                        }
                    }
                } else {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                useController = false
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                player = exoPlayer
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        val effectColors = when (session.activeEffect) {
            LiveStreamEffect.NONE -> listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent, Color.Black.copy(alpha = 0.72f))
            LiveStreamEffect.CYBER_VIOLET -> listOf(
                Color(0xFF1A063B).copy(alpha = 0.55f),
                Color(0xFF00E5FF).copy(alpha = 0.08f),
                Color(0xFF070312).copy(alpha = 0.80f)
            )
            LiveStreamEffect.VELVET_GOLD -> listOf(
                Color(0xFF2B1906).copy(alpha = 0.50f),
                Color(0xFFFFD54F).copy(alpha = 0.08f),
                Color(0xFF09040E).copy(alpha = 0.80f)
            )
            LiveStreamEffect.CRYSTAL_FROST -> listOf(
                Color(0xFF041E2B).copy(alpha = 0.50f),
                Color(0xFF80D8FF).copy(alpha = 0.10f),
                Color(0xFF050814).copy(alpha = 0.80f)
            )
            LiveStreamEffect.MIDNIGHT_PULSE -> listOf(
                Color(0xFF310726).copy(alpha = 0.52f),
                Color(0xFFFF1E8A).copy(alpha = 0.10f),
                Color(0xFF06040E).copy(alpha = 0.82f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(effectColors))
        )

        if (connectionState == LiveStreamConnectionState.CONNECTING || connectionState == LiveStreamConnectionState.RECONNECTING) {
            Surface(
                shape = RoundedCornerShape(50),
                color = LiveObsidianBlack.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, LiveElectricBlue),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = LiveElectricBlue,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Syncing Live HD Stream...",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onRetryConnection, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Refresh, contentDescription = "Retry", tint = LiveImperialGold, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun LiveAmbientAnimatedStageBackground(effect: LiveStreamEffect) {
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_stage")
    val glowShift by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow_shift"
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(color = LiveObsidianBlack)
        if (size.minDimension <= 1f) return@Canvas
        val primaryRadius = (size.minDimension * 0.75f).coerceAtLeast(1f)
        val secondaryRadius = (size.minDimension * 0.65f).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LiveNeonPink.copy(alpha = 0.28f),
                    LiveDeepViolet.copy(alpha = 0.45f),
                    Color.Transparent
                ),
                center = Offset(size.width * glowShift, size.height * 0.32f),
                radius = primaryRadius
            ),
            radius = primaryRadius,
            center = Offset(size.width * glowShift, size.height * 0.32f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LiveElectricBlue.copy(alpha = 0.24f),
                    Color.Transparent
                ),
                center = Offset(size.width * (1f - glowShift), size.height * 0.65f),
                radius = secondaryRadius
            ),
            radius = secondaryRadius,
            center = Offset(size.width * (1f - glowShift), size.height * 0.65f)
        )
    }
}
