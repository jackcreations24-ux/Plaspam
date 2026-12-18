package com.zoutiw.plaspam.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun BoxScope.ChatCameraBottomDock(
    isRecordingVideo: Boolean,
    isCapturing: Boolean,
    hasCameraPermission: Boolean,
    captureMode: InChatCameraCaptureMode,
    recentGalleryItems: List<RecentDeviceMediaItem>,
    onGalleryItemSelected: (RecentDeviceMediaItem) -> Unit,
    onOpenFullGallery: () -> Unit,
    onSelectPhotoMode: () -> Unit,
    onSelectVideoMode: () -> Unit,
    onShutterClick: () -> Unit,
    onFlipCamera: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Horizontal Strip of Real Device Gallery Images & Videos directly above the Shutter Button
        if (!isRecordingVideo && (hasCameraPermission || recentGalleryItems.isNotEmpty())) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .testTag("camera_recent_gallery_strip"),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(recentGalleryItems) { index, item ->
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .shadow(6.dp, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF1E293B))
                            .border(
                                width = 1.5.dp,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.85f),
                                        Color.White.copy(alpha = 0.35f)
                                    )
                                ),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onGalleryItemSelected(item) }
                            .testTag("camera_recent_gallery_item_$index")
                    ) {
                        DeviceMediaThumbnailView(
                            item = item,
                            contentDescription = "Medya galeri ${index + 1}",
                            modifier = Modifier.fillMaxSize()
                        )

                        if (item.isVideo) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Videyo",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                // Zero-permission Photo Picker quick access tile inside the horizontal gallery strip
                item(key = "camera_strip_photo_picker_tile") {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .shadow(6.dp, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF312E81).copy(alpha = 0.92f),
                                        Color(0xFF1E1B4B).copy(alpha = 0.95f)
                                    )
                                )
                            )
                            .border(
                                width = 1.4.dp,
                                color = Color.White.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onOpenFullGallery() }
                            .testTag("camera_strip_photo_picker_tile"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Tout Galri",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Galri",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        // Minimalist Icon-Only Mode Switcher (Photo vs Video — zero text labels)
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black.copy(alpha = 0.45f))
                .border(0.8.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(20.dp))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (captureMode == InChatCameraCaptureMode.PHOTO && !isRecordingVideo) {
                            PlaspamGlassTokens.PrimaryIndigo
                        } else {
                            Color.Transparent
                        }
                    )
                    .clickable { onSelectPhotoMode() }
                    .testTag("camera_mode_photo_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoCamera,
                    contentDescription = "Mòd Foto",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (captureMode == InChatCameraCaptureMode.VIDEO || isRecordingVideo) {
                            Color(0xFFEF4444)
                        } else {
                            Color.Transparent
                        }
                    )
                    .clickable { onSelectVideoMode() }
                    .testTag("camera_mode_video_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Videocam,
                    contentDescription = "Mòd Videyo",
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom Shutter Row: [Tout Galeri]  —  [SHUTTER (Photo / Video)]  —  [Vire Kamera]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .plaspam3DGlassOrb(elevation = 6.dp)
                    .clickable { onOpenFullGallery() }
                    .testTag("camera_open_full_gallery_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoLibrary,
                    contentDescription = "Tout Galeri",
                    tint = PlaspamGlassTokens.PrimaryIndigo,
                    modifier = Modifier.size(23.dp)
                )
            }

            val shutterScale by animateFloatAsState(
                targetValue = when {
                    isRecordingVideo -> 1.08f
                    isCapturing -> 0.90f
                    else -> 1f
                },
                animationSpec = tween(durationMillis = 140),
                label = "shutter_scale"
            )
            val ringColor = if (captureMode == InChatCameraCaptureMode.VIDEO || isRecordingVideo) {
                Color(0xFFEF4444)
            } else {
                Color.White
            }
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .scale(shutterScale)
                    .clip(CircleShape)
                    .border(4.dp, ringColor, CircleShape)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(
                        brush = if (isRecordingVideo) {
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFEF4444).copy(alpha = 0.35f),
                                    Color(0xFF991B1B).copy(alpha = 0.55f)
                                )
                            )
                        } else if (captureMode == InChatCameraCaptureMode.VIDEO) {
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFEF4444),
                                    Color(0xFFDC2626)
                                )
                            )
                        } else {
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.White,
                                    Color(0xFFE0E7FF)
                                )
                            )
                        },
                        shape = CircleShape
                    )
                    .clickable(enabled = !isCapturing) { onShutterClick() }
                    .testTag("camera_shutter_btn"),
                contentAlignment = Alignment.Center
            ) {
                if (isCapturing) {
                    CircularProgressIndicator(
                        color = PlaspamGlassTokens.PrimaryIndigo,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(28.dp)
                    )
                } else if (isRecordingVideo) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color(0xFFEF4444))
                            .testTag("camera_video_stop_indicator")
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .plaspam3DGlassOrb(elevation = 6.dp)
                    .clickable { onFlipCamera() }
                    .testTag("camera_bottom_flip_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Cameraswitch,
                    contentDescription = "Chanje kamera",
                    tint = PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.size(23.dp)
                )
            }
        }
    }
}

/**
 * Renders a thumbnail for either a device photo or a device video URI.
 */
@Composable
private fun DeviceMediaThumbnailView(
    item: RecentDeviceMediaItem,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    if (item.isVideo) {
        val videoBitmap by produceState<Bitmap?>(initialValue = null, key1 = item.uri) {
            value = withContext(Dispatchers.IO) {
                loadVideoThumbnailBitmap(context, item.uri)
            }
        }
        val bmp = videoBitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        } else {
            AsyncImage(
                model = item.uri,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
    } else {
        AsyncImage(
            model = item.uri,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}
