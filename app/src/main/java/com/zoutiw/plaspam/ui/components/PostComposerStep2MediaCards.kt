package com.zoutiw.plaspam.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Panorama
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary

@Composable
internal fun PostComposerStep2VideoCards(
    attachedMediaUrl: String,
    customVideoThumbnailUrl: String,
    onPickCustomThumbnail: () -> Unit,
    onClearCustomThumbnail: () -> Unit,
    onTrimChanged: (String) -> Unit,
    onOpenFullScreenTrimmer: (Uri) -> Unit
) {
    Spacer(modifier = Modifier.height(10.dp))
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(
            width = 1.dp,
            color = if (customVideoThumbnailUrl.isNotBlank()) {
                PlaspamIndigoPrimary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("step2_video_thumbnail_section")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .height(46.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .border(1.dp, PlaspamIndigoPrimary.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                        .testTag("step2_video_thumbnail_preview")
                ) {
                    SmartVideoThumbnailImage(
                        videoUrl = attachedMediaUrl,
                        customThumbnailUrl = customVideoThumbnailUrl,
                        contentDescription = "Minyati videyo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column {
                    Text(
                        text = "Minyati Videyo",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (customVideoThumbnailUrl.isNotBlank()) {
                            "Minyati pèsonalize enpòte"
                        } else {
                            "Minyati videyo otomatik"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = if (customVideoThumbnailUrl.isNotBlank()) {
                            Color(0xFF10B981)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PlaspamIndigoPrimary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, PlaspamIndigoPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onPickCustomThumbnail)
                        .testTag("step2_custom_thumbnail_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            tint = PlaspamIndigoPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (customVideoThumbnailUrl.isNotBlank()) "Chanje" else "Enpòte minyati",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = PlaspamIndigoPrimary
                        )
                    }
                }

                if (customVideoThumbnailUrl.isNotBlank()) {
                    IconButton(
                        onClick = onClearCustomThumbnail,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("step2_custom_thumbnail_reset_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Retire minyati pèsonalize",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    FeedVideoTrimmerCard(
        videoUrl = attachedMediaUrl,
        customThumbnailUrl = customVideoThumbnailUrl,
        onTrimChanged = { trimmedUri, _, _ -> onTrimChanged(trimmedUri) },
        onOpenFullScreenTrimmer = { onOpenFullScreenTrimmer(Uri.parse(attachedMediaUrl)) }
    )
}

@Composable
internal fun PostComposerStep2AudioCoverCard(
    customVideoThumbnailUrl: String,
    onPickCustomThumbnail: () -> Unit,
    onClearCustomThumbnail: () -> Unit
) {
    Spacer(modifier = Modifier.height(10.dp))
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(
            width = 1.dp,
            color = if (customVideoThumbnailUrl.isNotBlank()) {
                PlaspamIndigoPrimary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("step2_audio_cover_section")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF312E81))
                        )
                    )
                    .border(1.dp, PlaspamIndigoPrimary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onPickCustomThumbnail)
                    .testTag("step2_audio_cover_banner_preview")
            ) {
                if (customVideoThumbnailUrl.isNotBlank()) {
                    AsyncImage(
                        model = customVideoThumbnailUrl,
                        contentDescription = "Kouvèti Odyo Banyè",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Panorama,
                            contentDescription = null,
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Klike pou ajoute yon kouvèti fòma banyè",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kouvèti Odyo (Imaj Banyè)",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (customVideoThumbnailUrl.isNotBlank()) {
                            "Kouvèti banyè pèsonalize enpòte"
                        } else {
                            "Fòma banyè panoramik pou kapsil odyo a"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = if (customVideoThumbnailUrl.isNotBlank()) {
                            Color(0xFF10B981)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PlaspamIndigoPrimary.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, PlaspamIndigoPrimary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onPickCustomThumbnail)
                            .testTag("step2_audio_cover_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Panorama,
                                contentDescription = null,
                                tint = PlaspamIndigoPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (customVideoThumbnailUrl.isNotBlank()) "Chanje Kouvèti" else "Enpòte Kouvèti",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = PlaspamIndigoPrimary
                            )
                        }
                    }

                    if (customVideoThumbnailUrl.isNotBlank()) {
                        IconButton(
                            onClick = onClearCustomThumbnail,
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("step2_audio_cover_reset_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Retire kouvèti banyè",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
