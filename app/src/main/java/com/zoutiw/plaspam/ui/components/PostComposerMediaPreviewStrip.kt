package com.zoutiw.plaspam.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary

@Composable
internal fun PostComposerMediaPreviewStrip(
    attachedMediaUrl: String,
    attachedMediaType: String,
    customVideoThumbnailUrl: String,
    hasColoredBg: Boolean,
    isDark: Boolean,
    onEditImage: (Uri) -> Unit,
    onEditVideo: (Uri) -> Unit,
    onRemoveMedia: () -> Unit,
    onPickCustomThumbnail: () -> Unit,
    onClearCustomThumbnail: () -> Unit
) {
    Row(
        modifier = Modifier.padding(start = 2.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .testTag("post_media_preview_48dp")
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(
                        width = 1.dp,
                        color = if (hasColoredBg) Color.White.copy(alpha = 0.75f) else PlaspamIndigoPrimary.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .background(Color.Black.copy(alpha = 0.2f))
                    .clickable {
                        if (attachedMediaType == "VIDEO") {
                            onEditVideo(Uri.parse(attachedMediaUrl))
                        } else {
                            onEditImage(Uri.parse(attachedMediaUrl))
                        }
                    }
            ) {
                if (attachedMediaType == "VIDEO") {
                    SmartVideoThumbnailImage(
                        videoUrl = attachedMediaUrl,
                        customThumbnailUrl = customVideoThumbnailUrl,
                        contentDescription = "Preview medya",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("post_video_thumbnail_48dp")
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    AsyncImage(
                        model = attachedMediaUrl.substringBefore("#"),
                        contentDescription = "Preview medya",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (attachedMediaType == "VIDEO") Color(0xFFFF1E8A) else PlaspamIndigoPrimary)
                    .border(1.dp, Color.White, CircleShape)
                    .clickable {
                        if (attachedMediaType == "VIDEO") {
                            onEditVideo(Uri.parse(attachedMediaUrl))
                        } else {
                            onEditImage(Uri.parse(attachedMediaUrl))
                        }
                    }
                    .testTag("post_media_edit_badge_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edite kontni sa a nan laboratwa a",
                    tint = Color.White,
                    modifier = Modifier.size(11.dp)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-4).dp, y = (-4).dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF334155))
                    .border(1.dp, Color.White, CircleShape)
                    .clickable(onClick = onRemoveMedia)
                    .testTag("post_media_remove_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Retire medya",
                    tint = Color.White,
                    modifier = Modifier.size(11.dp)
                )
            }
        }

        if (attachedMediaType == "VIDEO") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (customVideoThumbnailUrl.isNotBlank()) {
                        PlaspamIndigoPrimary.copy(alpha = if (isDark) 0.28f else 0.14f)
                    } else {
                        if (isDark) Color(0xFF1E1B4B) else Color(0xFFEEF2FF)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (customVideoThumbnailUrl.isNotBlank()) PlaspamIndigoPrimary else PlaspamGlassTokens.CoolBorder
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onPickCustomThumbnail)
                        .testTag("post_custom_thumbnail_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "Enpòte minyati pèsonalize",
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (customVideoThumbnailUrl.isNotBlank()) "Minyati pèsonalize ✓" else "Minyati+",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = PlaspamGlassTokens.PrimaryIndigo
                        )
                    }
                }

                if (customVideoThumbnailUrl.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0))
                            .clickable(onClick = onClearCustomThumbnail)
                            .testTag("post_custom_thumbnail_reset_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Retire minyati pèsonalize",
                            tint = PlaspamGlassTokens.TextPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                val isSegmentTrimmed = RecordedVideoBundleHelper.hasTrimSegment(attachedMediaUrl)
                val trimRangeText = RecordedVideoBundleHelper.formatTrimSegmentLabel(attachedMediaUrl)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSegmentTrimmed) {
                        Color(0xFFFF1E8A).copy(alpha = if (isDark) 0.28f else 0.14f)
                    } else {
                        if (isDark) Color(0xFF2B1020) else Color(0xFFFDF2F8)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isSegmentTrimmed) Color(0xFFFF1E8A) else if (isDark) Color(0xFF831843) else Color(0xFFFBCFE8)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onEditVideo(Uri.parse(attachedMediaUrl)) }
                        .testTag("post_video_trim_chip_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCut,
                            contentDescription = "Koupe segman videyo",
                            tint = if (isDark) Color(0xFFF472B6) else Color(0xFFFF1E8A),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isSegmentTrimmed) "✂ $trimRangeText" else "Koupe",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = if (isDark) Color(0xFFF472B6) else Color(0xFFFF1E8A)
                        )
                    }
                }
            }
        }
    }
}
