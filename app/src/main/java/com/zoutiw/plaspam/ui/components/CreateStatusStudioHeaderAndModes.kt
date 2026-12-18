package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary

@Composable
internal fun CreateStatusStudioHeader(
    currentUser: User,
    isDark: Boolean,
    audienceOptions: List<String>,
    audienceIndex: Int,
    onCycleAudience: () -> Unit,
    durationOptions: List<Int>,
    durationIndex: Int,
    onCycleDuration: () -> Unit,
    canPublish: Boolean,
    onPublish: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    Brush.sweepGradient(listOf(PlaspamIndigoPrimary, PlaspamCyanAccent, PlaspamEmerald, PlaspamIndigoPrimary)),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = currentUser.avatarUrl,
                contentDescription = currentUser.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(39.dp)
                    .clip(CircleShape)
                    .border(2.dp, if (isDark) Color(0xFF0B1120) else Color.White, CircleShape)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Studio Estati",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(3.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val currentAudience = audienceOptions[audienceIndex]
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onCycleAudience() }
                        .testTag("status_audience_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = when (audienceIndex) {
                                1 -> Icons.Default.Star
                                2 -> Icons.Default.Lock
                                else -> Icons.Default.Public
                            },
                            contentDescription = null,
                            tint = PlaspamEmerald,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = currentAudience,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val currentDuration = durationOptions[durationIndex]
                val durationLabel = if (currentDuration == 168) "7 Jou" else "${currentDuration}h"
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onCycleDuration() }
                        .testTag("status_duration_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = PlaspamCyanAccent,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = durationLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Button(
            onClick = onPublish,
            enabled = canPublish,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = PlaspamIndigoPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .height(38.dp)
                .testTag("status_publish_button")
        ) {
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .background(
                        if (canPublish) {
                            Brush.horizontalGradient(
                                listOf(PlaspamIndigoPrimary, Color(0xFF4F46E5), PlaspamCyanAccent)
                            )
                        } else {
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        },
                        RoundedCornerShape(50)
                    )
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Pibliye",
                        tint = if (canPublish) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Pibliye",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = if (canPublish) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}

@Composable
internal fun CreateStatusModeSelector(
    isDark: Boolean,
    selectedMode: String,
    onSelectMode: (String) -> Unit
) {
    val creationModes = remember {
        listOf(
            Triple("TEXT", "Tèks & Ide", Icons.Default.AutoAwesome),
            Triple("PHOTO", "Foto / Videyo", Icons.Default.PhotoLibrary),
            Triple("VOICE", "Vwa Studio", Icons.Default.Mic)
        )
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isDark) Color(0xFF162032) else Color(0xFFE2E8F0).copy(alpha = 0.7f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            creationModes.forEach { (modeKey, modeLabel, modeIcon) ->
                val isSelected = selectedMode == modeKey ||
                    (modeKey == "PHOTO" && (selectedMode == "PHOTO" || selectedMode == "VIDEO"))
                val tabBgColor by animateColorAsState(
                    targetValue = if (isSelected) PlaspamIndigoPrimary else Color.Transparent,
                    animationSpec = tween(200),
                    label = "mode_tab_bg"
                )
                val tabContentColor = if (isSelected) {
                    Color.White
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(tabBgColor)
                        .clickable { onSelectMode(modeKey) }
                        .padding(vertical = 9.dp, horizontal = 2.dp)
                        .testTag("status_mode_$modeKey"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = modeIcon,
                            contentDescription = modeLabel,
                            tint = tabContentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = modeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.5.sp
                            ),
                            color = tabContentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
