package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.User
import java.util.Locale

private data class StudioLiveMetricsSummary(
    val totalLives: Int,
    val totalHoursText: String,
    val totalViewersText: String,
    val peakConcurrentText: String,
    val avgWatchText: String,
    val engagementRateText: String,
    val totalDiamonds: Int,
    val liveGiftsUsdText: String,
    val totalLiveUsdText: String
)

private fun computeStudioLiveMetrics(
    currentUserId: String,
    liveSessions: List<LiveRoomSession>
): StudioLiveMetricsSummary {
    val userLives = liveSessions.filter { it.host.id == currentUserId }
    val totalLives = userLives.size
    val totalViewers = userLives.sumOf { it.viewerCount.coerceAtLeast(it.peakViewerCount).coerceAtLeast(0) }
    val peakConcurrent = userLives.maxOfOrNull { it.peakViewerCount.coerceAtLeast(0) } ?: 0
    val totalLikes = userLives.sumOf { it.likesCount.coerceAtLeast(0) }
    val totalDiamonds = userLives.sumOf { it.totalDiamondsEarned.coerceAtLeast(0) }
    val nowMs = System.currentTimeMillis()
    val totalHours = if (userLives.isEmpty()) {
        0.0
    } else {
        userLives.sumOf { session ->
            if (session.startedAtMs > 0L) {
                ((nowMs - session.startedAtMs).coerceAtLeast(0L)) / 3_600_000.0
            } else {
                0.0
            }
        }
    }
    val engagementRate = if (totalViewers > 0) {
        (totalLikes * 100.0 / totalViewers).coerceAtMost(100.0)
    } else {
        0.0
    }
    val diamondUsdRate = 0.125
    val totalLiveUsd = totalDiamonds * diamondUsdRate
    return StudioLiveMetricsSummary(
        totalLives = totalLives,
        totalHoursText = String.format(Locale.US, "%.1fh", totalHours),
        totalViewersText = formatCompactStudioNumber(totalViewers),
        peakConcurrentText = String.format(Locale.US, "%,d", peakConcurrent),
        avgWatchText = if (totalLives == 0) "0 min" else "${((totalHours * 60) / totalLives).toInt().coerceAtLeast(0)} min",
        engagementRateText = if (totalViewers == 0) "0%" else String.format(Locale.US, "%.1f%%", engagementRate),
        totalDiamonds = totalDiamonds,
        liveGiftsUsdText = String.format(Locale.US, "$%,.2f USD", totalLiveUsd),
        totalLiveUsdText = String.format(Locale.US, "$%,.2f USD", totalLiveUsd)
    )
}

private fun formatCompactStudioNumber(count: Int): String = when {
    count >= 1_000_000 -> String.format(Locale.US, "%.1fM", count / 1_000_000.0)
    count >= 1_000 -> String.format(Locale.US, "%.1fK", count / 1_000.0)
    else -> count.toString()
}

/**
 * Studio Board component for the User Profile.
 * Combines Monetization System & Content Control System (visibility, editing, thumbnails, analytics)
 * including Live General Performance metrics and Live Monetization revenue breakdowns.
 */
@Composable
fun ProfileStudioBoard(
    currentUser: User,
    userPosts: List<Post>,
    onEditPost: (Post) -> Unit,
    onDeletePost: (Post) -> Unit,
    onToggleVisibility: (Post) -> Unit,
    onOpenPayouts: () -> Unit,
    modifier: Modifier = Modifier,
    liveSessions: List<LiveRoomSession> = emptyList()
) {
    var selectedStudioTab by remember { mutableStateOf(0) } // 0 = Kontni & Kontwòl, 1 = Monetizasyon
    val liveMetrics = remember(currentUser.id, liveSessions) {
        computeStudioLiveMetrics(currentUser.id, liveSessions)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Studio Board Header Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161026)),
            border = BorderStroke(1.5.dp, LiveImperialGold.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_studio_board_header")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = LiveImperialGold
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Plaspam Studio Board",
                                color = LiveImperialGold,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Jesyon Monè & Kontwòl Kontni Pwofesyonèl",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                // Sub-tabs for Studio Board
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StudioTabButton(
                        text = "Kontni & Pèfomans",
                        selected = selectedStudioTab == 0,
                        onClick = { selectedStudioTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_tab_content_control")
                    )
                    StudioTabButton(
                        text = "Monetizasyon ($)",
                        selected = selectedStudioTab == 1,
                        onClick = { selectedStudioTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_tab_monetization")
                    )
                }
            }
        }

        if (selectedStudioTab == 0) {
            // Content Control System & Live General Performance
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live General Performance Card
                StudioLivePerformanceCard(metrics = liveMetrics)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kontwòl Piblikasyon (${userPosts.size})",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Viziblite • Miniyati • Edite",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp
                    )
                }

                if (userPosts.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF140D22)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Ou poko pibliye okenn kontni. Kreye premye pòs ou pou jere l isit la!",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    userPosts.forEach { post ->
                        StudioContentControlCard(
                            post = post,
                            onEdit = { onEditPost(post) },
                            onDelete = { onDeletePost(post) },
                            onToggleVisibility = { onToggleVisibility(post) }
                        )
                    }
                }
            }
        } else {
            // Monetization System & Detailed Live Revenue Breakdown
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Detailed Live Revenue Breakdown Card
                StudioLiveMonetizationBreakdownCard(metrics = liveMetrics)

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B112D)),
                    border = BorderStroke(1.dp, LiveImperialGold.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("monetization_earnings_card")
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
                            Text(
                                text = "Bilan Salè & Dyamèt Jeneral",
                                color = LiveImperialGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = null,
                                tint = LiveImperialGold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = liveMetrics.totalLiveUsdText,
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 22.sp
                                )
                                Text(
                                    text = "Total Janm Vande & Kado",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 11.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${String.format(Locale.US, "%,d", liveMetrics.totalDiamonds)} 💎",
                                    color = LiveImperialGold,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 22.sp
                                )
                                Text(
                                    text = "Balans Dyamèt Aktif",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Button(
                            onClick = onOpenPayouts,
                            colors = ButtonDefaults.buttonColors(containerColor = LiveImperialGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("request_payout_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachMoney,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Mande Vèsman (Payout) Monè",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // Active Sponsorships & Monetization Tiers
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF140D22)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Sponsor & Pwomosyon Kiltirèl",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Okenn kontra sponsor aktif poko anrejistre sou chèn ou an. Kontinye pibliye kontni reyèl pou debloke patenarya yo.",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioLivePerformanceCard(metrics: StudioLiveMetricsSummary) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF191128)),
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
                Text(text = "Dènye 30 Jou", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatItem(label = "Total Live", value = metrics.totalLives.toString(), modifier = Modifier.weight(1f))
                StatItem(label = "Lè Streaming", value = metrics.totalHoursText, modifier = Modifier.weight(1f))
                StatItem(label = "Total Vizitè", value = metrics.totalViewersText, modifier = Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatItem(label = "Peak Concurrent", value = metrics.peakConcurrentText, modifier = Modifier.weight(1f))
                StatItem(label = "Mwayèn Tan Gade", value = metrics.avgWatchText, modifier = Modifier.weight(1f))
                StatItem(label = "Angajman", value = metrics.engagementRateText, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StudioLiveMonetizationBreakdownCard(metrics: StudioLiveMetricsSummary) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B112D)),
        border = BorderStroke(1.dp, LiveImperialGold.copy(alpha = 0.4f)),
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
                    Icon(imageVector = Icons.Default.Diamond, contentDescription = null, tint = LiveImperialGold, modifier = Modifier.size(20.dp))
                    Text(text = "Detay Revni Live & Dyamèt", color = LiveImperialGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Text(text = "To: 1 💎 = $0.125 USD", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RevenueBreakdownRow(
                    category = "Kado Live & Sòt Kado Vityèl",
                    amountUsd = metrics.liveGiftsUsdText,
                    diamonds = "${String.format(Locale.US, "%,d", metrics.totalDiamonds)} 💎"
                )
                RevenueBreakdownRow(
                    category = "Badj Abòman Live (Subscriber Badges)",
                    amountUsd = "$0.00 USD",
                    diamonds = "0 💎"
                )
                RevenueBreakdownRow(
                    category = "PK Battle Bonus & Jiris Rewards",
                    amountUsd = "$0.00 USD",
                    diamonds = "0 💎"
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Total Revni Live Kimilatif", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    text = "${metrics.totalLiveUsdText} (${String.format(Locale.US, "%,d", metrics.totalDiamonds)} 💎)",
                    color = LiveImperialGold,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF140D22),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(text = label, color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun RevenueBreakdownRow(category: String, amountUsd: String, diamonds: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF140D22), RoundedCornerShape(10.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = category, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 12.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(text = amountUsd, color = LiveImperialGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(text = diamonds, color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
        }
    }
}

@Composable
fun StudioTabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) LiveImperialGold else Color.Transparent,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (selected) Color.Black else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun StudioContentControlCard(
    post: Post,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleVisibility: () -> Unit
) {
    var isPublic by remember { mutableStateOf(true) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF171026)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("studio_content_item_${post.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (post.thumbnailUrl.isNotEmpty() || post.mediaUrl.isNotEmpty()) {
                    AsyncImage(
                        model = if (post.thumbnailUrl.isNotEmpty()) post.thumbnailUrl else post.mediaUrl,
                        contentDescription = post.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = LiveElectricBlue.copy(alpha = 0.2f),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = LiveElectricBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (post.title.isNotEmpty()) post.title else post.content,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${post.viewsCount} Vyou • ${post.likesCount} Reyaksyon",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 10.5.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (isPublic) LiveEmerald.copy(alpha = 0.2f) else Color.Red.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = if (isPublic) "Piblik" else "Prive",
                                color = if (isPublic) LiveEmerald else Color.Red,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            // Quick Actions: Visibility, Edit, Delete
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = {
                        isPublic = !isPublic
                        onToggleVisibility()
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isPublic) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Chanje Viziblite",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edite",
                        tint = LiveImperialGold,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Efase",
                        tint = Color.Red.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private val LiveEmerald = Color(0xFF00C853)


