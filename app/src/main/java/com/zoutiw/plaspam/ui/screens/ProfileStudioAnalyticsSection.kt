package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.Post
import java.util.Locale

@Composable
fun StudioAnalyticsSection(
    userPosts: List<Post>,
    liveSessions: List<LiveRoomSession> = emptyList(),
    hostUserId: String = ""
) {
    val totalViews = userPosts.sumOf { it.viewsCount.coerceAtLeast(0) }
    val totalEngagement = userPosts.sumOf { (it.likesCount + it.commentsCount).coerceAtLeast(0) }
    val engagementRatePercent = if (totalViews > 0) {
        (totalEngagement * 100.0 / totalViews).coerceAtMost(100.0)
    } else {
        0.0
    }

    val userLives = remember(liveSessions, hostUserId) {
        if (hostUserId.isBlank()) liveSessions else liveSessions.filter { it.host.id == hostUserId }
    }
    val totalLives = userLives.size
    val totalLiveViewers = userLives.sumOf { it.viewerCount.coerceAtLeast(it.peakViewerCount).coerceAtLeast(0) }
    val peakConcurrent = userLives.maxOfOrNull { it.peakViewerCount.coerceAtLeast(0) } ?: 0
    val totalLiveLikes = userLives.sumOf { it.likesCount.coerceAtLeast(0) }
    val nowMs = System.currentTimeMillis()
    val totalLiveHours = userLives.sumOf { session ->
        if (session.startedAtMs > 0L) ((nowMs - session.startedAtMs).coerceAtLeast(0L)) / 3_600_000.0 else 0.0
    }
    val avgWatchMinutes = if (totalLives == 0) 0 else ((totalLiveHours * 60.0) / totalLives).toInt().coerceAtLeast(0)
    val liveEngagementPercent = if (totalLiveViewers > 0) {
        (totalLiveLikes * 100.0 / totalLiveViewers).coerceAtMost(100.0)
    } else {
        0.0
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Live General Performance Card (Pèfomans Live Jeneral)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, Color(0xFFFF1E8A).copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Podcasts, contentDescription = null, tint = Color(0xFFFF1E8A), modifier = Modifier.size(20.dp))
                        Text(text = "Pèfomans Jeneral Live", color = Color(0xFFFF1E8A), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Text(text = "Dènye 30 Jou", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioStatItem(label = "Total Live", value = totalLives.toString(), modifier = Modifier.weight(1f))
                    StudioStatItem(label = "Lè Streaming", value = String.format(Locale.US, "%.1fh", totalLiveHours), modifier = Modifier.weight(1f))
                    StudioStatItem(
                        label = "Total Vizitè",
                        value = when {
                            totalLiveViewers >= 1_000_000 -> String.format(Locale.US, "%.1fM", totalLiveViewers / 1_000_000.0)
                            totalLiveViewers >= 1_000 -> String.format(Locale.US, "%.1fK", totalLiveViewers / 1_000.0)
                            else -> totalLiveViewers.toString()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioStatItem(label = "Peak Concurrent", value = String.format(Locale.US, "%,d", peakConcurrent), modifier = Modifier.weight(1f))
                    StudioStatItem(label = "Mwayèn Tan Gade", value = "$avgWatchMinutes min", modifier = Modifier.weight(1f))
                    StudioStatItem(
                        label = "Angajman Live",
                        value = if (totalLiveViewers == 0) "0%" else String.format(Locale.US, "%.1f%%", liveEngagementPercent),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .weight(1f)
                    .testTag("studio_stat_views_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Total Vyou (Views)",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                    Text(
                        text = String.format(Locale.US, "%,d", totalViews),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp
                    )
                    Text(
                        text = if (userPosts.isEmpty()) "Okenn pòs poko pibliye" else "${userPosts.size} piblikasyon reyèl",
                        color = if (totalViews > 0) Color(0xFF00C853) else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .weight(1f)
                    .testTag("studio_stat_engagement_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Angajman (Engagement)",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                    Text(
                        text = String.format(Locale.US, "%,d", totalEngagement),
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp
                    )
                    Text(
                        text = if (totalViews == 0) "To 0.0% (reyèl)" else String.format(Locale.US, "To %.1f%% reyèl", engagementRatePercent),
                        color = if (totalEngagement > 0) Color(0xFF00C853) else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Rezilta Pèfòmans An Tan Reyèl",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Chak videyo ou pibliye ap swiv pa algoritm Plaspam pou optimize vizibilite yo epi ogmante chans pou w monetize kontni kiltirèl ou yo.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

@Composable
fun StudioStatItem(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = value, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, textAlign = TextAlign.Center)
        }
    }
}
