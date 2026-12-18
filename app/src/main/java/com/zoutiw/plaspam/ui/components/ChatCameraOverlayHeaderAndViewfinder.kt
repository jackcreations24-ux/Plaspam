package com.zoutiw.plaspam.ui.components

import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

@Composable
internal fun BoxScope.ChatCameraViewfinderSurface(
    hasCameraPermission: Boolean,
    cameraFallbackMode: Boolean,
    previewView: PreviewView,
    cameraNoticeMessage: String?,
    onRequestCameraPermission: () -> Unit
) {
    // 1. Live CameraX Viewfinder or Clean Studio Surface (Zero test/fallback images)
    if (hasCameraPermission && !cameraFallbackMode) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier
                .fillMaxSize()
                .testTag("chat_camera_preview_view")
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1E1B4B),
                            Color(0xFF0F172A),
                            Color(0xFF090D16)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoCamera,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = cameraNoticeMessage
                        ?: if (!hasCameraPermission) {
                            "Otorize kamera a lè w pare pou pran foto oswa videyo."
                        } else {
                            "Kamera a pa disponib kounye a."
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
                if (!hasCameraPermission) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier
                            .clickable { onRequestCameraPermission() }
                            .testTag("camera_enable_permission_btn")
                    ) {
                        Text(
                            text = "Aktive Kamera",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
    if (hasCameraPermission && !cameraNoticeMessage.isNullOrBlank()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Black.copy(alpha = 0.72f),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = cameraNoticeMessage,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }

    // Top & Bottom subtle gradient scrims for crisp visibility of controls and gallery strip
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .align(Alignment.TopCenter)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.62f),
                        Color.Transparent
                    )
                )
            )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .align(Alignment.BottomCenter)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.70f),
                        Color.Black.copy(alpha = 0.90f)
                    )
                )
            )
    )
}

@Composable
internal fun BoxScope.ChatCameraTopControlsBar(
    isRecordingVideo: Boolean,
    captureMode: InChatCameraCaptureMode,
    recordingElapsedMs: Long,
    recordingSeconds: Long,
    recordedBytesCount: Long,
    activeVideoCodec: HighCompressionVideoCodec,
    flashMode: Int,
    onCloseClick: () -> Unit,
    onCycleFlashMode: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .align(Alignment.TopCenter),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Close button
        Box(
            modifier = Modifier
                .size(44.dp)
                .plaspam3DGlassOrb(elevation = 6.dp)
                .clickable { onCloseClick() }
                .testTag("camera_overlay_close_btn"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Fèmen kamera",
                tint = PlaspamGlassTokens.TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }

        // Real-Time Duration Counter Overlay on Camera UI (shown in VIDEO mode and during active/paused recording)
        if (isRecordingVideo || captureMode == InChatCameraCaptureMode.VIDEO) {
            val effectiveElapsedMs = if (isRecordingVideo) {
                recordingElapsedMs.coerceAtLeast(recordingSeconds * 1000L)
            } else {
                0L
            }
            val infiniteTransition = rememberInfiniteTransition(label = "rec_pulse")
            val dotAlpha by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 0.22f,
                animationSpec = infiniteRepeatable(
                    animation = tween(520),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "rec_dot_alpha"
            )
            val progressFraction = (effectiveElapsedMs.toFloat() / MAX_VIDEO_CUT_DURATION_MS.toFloat())
                .coerceIn(0f, 1f)

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (isRecordingVideo) {
                    Color(0xFFDC2626).copy(alpha = 0.90f)
                } else {
                    Color(0xFF0F172A).copy(alpha = 0.82f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isRecordingVideo) {
                        Color.White.copy(alpha = 0.50f)
                    } else {
                        Color.White.copy(alpha = 0.25f)
                    }
                ),
                modifier = Modifier
                    .shadow(8.dp, RoundedCornerShape(22.dp))
                    .testTag(
                        if (isRecordingVideo) {
                            "camera_video_recording_timer"
                        } else {
                            "camera_video_standby_timer"
                        }
                    )
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("camera_realtime_duration_overlay"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isRecordingVideo) {
                                        Color.White.copy(alpha = dotAlpha)
                                    } else {
                                        Color(0xFFEF4444)
                                    }
                                )
                        )

                        val mmSs = formatCameraRecordingDurationMmSs(effectiveElapsedMs)
                        val tenths = formatCameraRecordingDurationTenths(effectiveElapsedMs)
                        Text(
                            text = mmSs,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            ),
                            color = Color.White,
                            modifier = Modifier.testTag("camera_duration_counter_text")
                        )

                        if (isRecordingVideo) {
                            Text(
                                text = tenths,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.testTag("camera_duration_tenths_text")
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.28f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("camera_video_codec_badge")
                        ) {
                            val sizeLabel = formatCompressedVideoSizeLabel(
                                recordedBytes = recordedBytesCount,
                                elapsedMs = effectiveElapsedMs,
                                codec = activeVideoCodec
                            )
                            Text(
                                text = if (isRecordingVideo) {
                                    "${activeVideoCodec.shortBadge} • $sizeLabel"
                                } else {
                                    activeVideoCodec.shortBadge
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }

                    if (isRecordingVideo) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(128.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.Black.copy(alpha = 0.30f))
                                .testTag("camera_duration_progress_bar")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressFraction.coerceAtLeast(0.04f))
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color.White)
                            )
                        }
                    }
                }
            }
        }

        // Flash Mode Button (Top-Right)
        Box(
            modifier = Modifier
                .size(44.dp)
                .plaspam3DGlassOrb(
                    elevation = 6.dp,
                    isActive = flashMode == ImageCapture.FLASH_MODE_ON
                )
                .clickable { onCycleFlashMode() }
                .testTag("camera_overlay_flash_btn"),
            contentAlignment = Alignment.Center
        ) {
            val flashIcon = when (flashMode) {
                ImageCapture.FLASH_MODE_ON -> Icons.Default.FlashOn
                ImageCapture.FLASH_MODE_OFF -> Icons.Default.FlashOff
                else -> Icons.Default.FlashAuto
            }
            Icon(
                imageVector = flashIcon,
                contentDescription = "Flach",
                tint = if (flashMode == ImageCapture.FLASH_MODE_ON) {
                    Color(0xFFF59E0B)
                } else {
                    PlaspamGlassTokens.TextPrimary
                },
                modifier = Modifier.size(21.dp)
            )
        }
    }
}
