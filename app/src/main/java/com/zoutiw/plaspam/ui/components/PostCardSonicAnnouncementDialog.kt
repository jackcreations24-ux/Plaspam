package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SpatialAudioOff
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
internal fun SonicAudioControlStrip(
    postId: String,
    currentSpeed: Float,
    onCycleSpeed: () -> Unit,
    isSpatialHdEnabled: Boolean,
    onToggleSpatialHd: () -> Unit,
    chapters: List<Pair<String, Float>>,
    activeChapterIndex: Int,
    onSelectChapterFraction: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Playback Speed Cycler (1.0x -> 1.25x -> 1.5x -> 2.0x)
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onCycleSpeed)
                    .testTag("audio_speed_btn_$postId")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = "Vitès Odyo",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${currentSpeed}x",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.5.sp
                        ),
                        color = Color.White
                    )
                }
            }

            // Spatial 3D HD Voice Clarity Toggle
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isSpatialHdEnabled) {
                    Color(0xFF06B6D4).copy(alpha = 0.24f)
                } else {
                    Color.White.copy(alpha = 0.08f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSpatialHdEnabled) Color(0xFF22D3EE) else Color.White.copy(alpha = 0.2f)
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onToggleSpatialHd)
                    .testTag("audio_spatial_btn_$postId")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isSpatialHdEnabled) Icons.Default.SurroundSound else Icons.Default.SpatialAudioOff,
                        contentDescription = "Spatial 3D HD",
                        tint = if (isSpatialHdEnabled) Color(0xFF22D3EE) else Color(0xFF94A3B8),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isSpatialHdEnabled) "Spatial 3D" else "Estereyo",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = if (isSpatialHdEnabled) Color(0xFFE0F2FE) else Color(0xFF94A3B8)
                    )
                }
            }
        }

        // Smart Chapters Row (Entwo, Pwen Kle, Konklizyon)
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            chapters.forEachIndexed { idx, (label, startFraction) ->
                val isChapterSelected = activeChapterIndex == idx
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isChapterSelected) {
                        Color(0xFF8B5CF6).copy(alpha = 0.42f)
                    } else {
                        Color.White.copy(alpha = 0.08f)
                    },
                    border = BorderStroke(
                        width = 0.8.dp,
                        color = if (isChapterSelected) Color(0xFFC4B5FD) else Color.Transparent
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelectChapterFraction(startFraction) }
                        .testTag("audio_chapter_chip_${idx}_$postId")
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isChapterSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 9.5.sp
                        ),
                        color = if (isChapterSelected) Color.White else Color(0xFFCBD5E1),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun SonicDeveloperAnnouncementDialog(
    postId: String,
    isAnnouncementEnabled: Boolean,
    onDismiss: () -> Unit,
    onActivateAndTest: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0F172A),
            border = BorderStroke(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF22D3EE), Color(0xFF8B5CF6), Color(0xFFEC4899))
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("audio_dev_announcement_dialog_$postId")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF06B6D4).copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color(0xFF22D3EE))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                tint = Color(0xFF22D3EE),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ANONS OFISYÈL DEVLOPÈ",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                ),
                                color = Color(0xFFE0F2FE)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("audio_dev_close_dialog_btn_$postId")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Nouvo Fonksyon: Kapsil Odyo Fitiris (Sonic AI 2.0)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    ),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Fonksyon odyo fitiris sa a pare pou devlopè a anonse li kòm gwo mizajou ofisyèl lè platfòm Plaspam la pran nèt.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = Color(0xFFCBD5E1)
                )

                Spacer(modifier = Modifier.height(14.dp))

                val highlights = listOf(
                    "Espektwòm Odyo Live 28-Bann" to "Vizyalizasyon frekans an tan reyèl ak glisman taktil presi sou vag odyo a.",
                    "Son Espasyal 3D HD" to "Amelyorasyon klète vwa otomatik pou podcast, masterclass, ak sesyon konesans.",
                    "Chapit Entelijan & Vitès 1.0x–2.0x" to "Navigasyon imedya nan Entwo, Pwen Kle, ak Konklizyon."
                )
                highlights.forEach { (title, desc) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.06f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "✦ $title",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF38BDF8)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                color = Color(0xFFE2E8F0)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF1E1B4B),
                    border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mòd Anons 'Nouvo Fonksyon'",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Afiche badj ofisyèl la sou tout post odyo yo",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = Color(0xFFCBD5E1)
                            )
                        }
                        Switch(
                            checked = isAnnouncementEnabled,
                            onCheckedChange = { SonicAudioAnnouncementStore.setAnnouncementBannerEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF06B6D4)
                            ),
                            modifier = Modifier.testTag("audio_dev_toggle_banner_switch_$postId")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onActivateAndTest,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("audio_dev_test_launch_btn_$postId")
                ) {
                    Text(
                        text = "Aktive Anons & Teste Kapsil Odyo a",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFF0F172A)
                    )
                }
            }
        }
    }
}
