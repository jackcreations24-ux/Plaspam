package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.LiveBattleGiftContributor
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.User
import kotlin.math.roundToInt

private data class RankedBattleContenderEntry(
    val side: Int, // 1 = Contender A, 2 = Contender B
    val user: User,
    val cornerLabel: String,
    val giftScore: Int,
    val giftsCount: Int,
    val totalScore: Int,
    val lastGiftLabel: String,
    val mvpContributor: LiveBattleGiftContributor?,
    val accentColor: Color,
    val rank: Int,
    val isLeading: Boolean,
    val rowTag: String,
    val rankTag: String,
    val giftScoreTag: String,
    val totalScoreTag: String,
    val mvpTag: String,
    val giftBtnTag: String,
    val onSendGift: () -> Unit
)

/**
 * Real-time Floating Leaderboard UI Overlay for active Battle sessions (Co-Host Battle & PK Battle).
 * Displays live gift scores, dynamic #1 / #2 ranking, gift momentum bar, MVP gift contributors,
 * and one-tap quick gifting for the competing Co-Hosts.
 */
@Composable
fun LiveBattleFloatingLeaderboardOverlay(
    pkState: LivePKBattleState,
    hostUser: User,
    onGiftContenderA: () -> Unit,
    onGiftContenderB: () -> Unit,
    onOpenFullLeaderboard: () -> Unit,
    onAnnounceWinner: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (!pkState.isActive) return

    val isRobolectricOrPreview = LocalInspectionMode.current ||
        android.os.Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

    var isExpanded by rememberSaveable { mutableStateOf(true) }

    val contenderA = pkState.contenderA ?: hostUser
    val contenderB = pkState.contenderB ?: pkState.opponentUser

    val giftScoreA = pkState.effectiveGiftScoreA
    val giftScoreB = pkState.effectiveGiftScoreB
    val totalGiftPot = (giftScoreA + giftScoreB).coerceAtLeast(1)
    val rawGiftRatioA = (giftScoreA.toFloat() / totalGiftPot.toFloat()).coerceIn(0.08f, 0.92f)

    val animatedGiftRatioA by animateFloatAsState(
        targetValue = rawGiftRatioA,
        animationSpec = tween(durationMillis = if (isRobolectricOrPreview) 0 else 320, easing = FastOutSlowInEasing),
        label = "battle_gift_ratio_a"
    )

    val pulseAlpha = if (isRobolectricOrPreview) {
        0.9f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "battle_lb_pulse")
        val anim by infiniteTransition.animateFloat(
            initialValue = 0.55f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "battle_lb_border_glow"
        )
        anim
    }

    val aLeadsByGift = giftScoreA > giftScoreB || (giftScoreA == giftScoreB && pkState.totalScoreA >= pkState.totalScoreB)
    val bLeadsByGift = giftScoreB > giftScoreA || (giftScoreB == giftScoreA && pkState.totalScoreB > pkState.totalScoreA)

    val rankA = if (aLeadsByGift) 1 else 2
    val rankB = if (bLeadsByGift) 1 else 2

    val leaderText = when {
        giftScoreA > giftScoreB -> "👑 @${contenderA.username} +${giftScoreA - giftScoreB} 💎"
        giftScoreB > giftScoreA -> "👑 @${contenderB.username} +${giftScoreB - giftScoreA} 💎"
        pkState.totalScoreA > pkState.totalScoreB -> "👑 @${contenderA.username} +${pkState.totalScoreDelta} PTS"
        pkState.totalScoreB > pkState.totalScoreA -> "👑 @${contenderB.username} +${pkState.totalScoreDelta} PTS"
        else -> "⚡ EGALITE • ${giftScoreA} 💎"
    }

    val entryA = RankedBattleContenderEntry(
        side = 1,
        user = contenderA,
        cornerLabel = "CO-HOST 1",
        giftScore = giftScoreA,
        giftsCount = pkState.giftsCountA,
        totalScore = pkState.totalScoreA,
        lastGiftLabel = pkState.lastGiftLabelA,
        mvpContributor = pkState.topContributorsA.firstOrNull(),
        accentColor = LiveElectricBlue,
        rank = rankA,
        isLeading = rankA == 1,
        rowTag = "live_battle_leaderboard_row_a",
        rankTag = "live_battle_leaderboard_rank_a",
        giftScoreTag = "live_battle_leaderboard_gift_score_a",
        totalScoreTag = "live_battle_leaderboard_total_score_a",
        mvpTag = "live_battle_leaderboard_mvp_a",
        giftBtnTag = "live_battle_leaderboard_gift_btn_a",
        onSendGift = onGiftContenderA
    )

    val entryB = RankedBattleContenderEntry(
        side = 2,
        user = contenderB,
        cornerLabel = "CO-HOST 2",
        giftScore = giftScoreB,
        giftsCount = pkState.giftsCountB,
        totalScore = pkState.totalScoreB,
        lastGiftLabel = pkState.lastGiftLabelB,
        mvpContributor = pkState.topContributorsB.firstOrNull(),
        accentColor = LiveNeonPink,
        rank = rankB,
        isLeading = rankB == 1,
        rowTag = "live_battle_leaderboard_row_b",
        rankTag = "live_battle_leaderboard_rank_b",
        giftScoreTag = "live_battle_leaderboard_gift_score_b",
        totalScoreTag = "live_battle_leaderboard_total_score_b",
        mvpTag = "live_battle_leaderboard_mvp_b",
        giftBtnTag = "live_battle_leaderboard_gift_btn_b",
        onSendGift = onGiftContenderB
    )

    val sortedEntries = remember(entryA, entryB) {
        if (entryB.rank < entryA.rank) listOf(entryB, entryA) else listOf(entryA, entryB)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(LiveObsidianBlack.copy(alpha = 0.90f))
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(
                        LiveElectricBlue.copy(alpha = pulseAlpha),
                        LiveImperialGold.copy(alpha = pulseAlpha),
                        LiveNeonPink.copy(alpha = pulseAlpha)
                    )
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .testTag("live_battle_floating_leaderboard")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // 1. FLOATING LEADERBOARD HEADER BAR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(LiveImperialGold.copy(alpha = 0.22f))
                            .clickable { onOpenFullLeaderboard() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Battle Gift Leaderboard",
                            tint = LiveImperialGold,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "KLASMAN KADO • ${formatCompactNumber(giftScoreA + giftScoreB)} 💎",
                        color = LiveImperialGold,
                        fontWeight = FontWeight.Black,
                        fontSize = 8.5.sp,
                        maxLines = 1
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Real-time Leader Delta Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(LiveImperialGold.copy(alpha = 0.18f))
                            .border(1.dp, LiveImperialGold.copy(alpha = 0.75f), RoundedCornerShape(50))
                            .padding(horizontal = 6.dp, vertical = 1.5.dp)
                    ) {
                        Text(
                            text = leaderText,
                            color = LiveImperialGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("live_battle_leaderboard_leader_badge")
                        )
                    }

                    if (onAnnounceWinner != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(LiveImperialGold)
                                .clickable { onAnnounceWinner() }
                                .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                .testTag("live_battle_leaderboard_announce_winner_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🏆 Gayan",
                                color = Color.Black,
                                fontWeight = FontWeight.Black,
                                fontSize = 8.sp
                            )
                        }
                    }

                    // Expand / Collapse Floating Leaderboard Button
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable { isExpanded = !isExpanded }
                            .testTag("live_battle_leaderboard_toggle_expand"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "Minimize Battle Leaderboard" else "Expand Battle Leaderboard",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // 2. REAL-TIME GIFT MOMENTUM BAR (CO-HOST 1 BLUE VS CO-HOST 2 PINK)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(LiveNeonPink.copy(alpha = 0.85f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedGiftRatioA)
                        .height(4.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF2979FF), LiveElectricBlue)
                            )
                        )
                )
            }

            // 3. EXPANDED VIEW: SIDE-BY-SIDE RANKED CO-HOST CARDS (#1 LEADER LEFT, #2 CHALLENGER RIGHT)
            if (isExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    sortedEntries.forEach { entry ->
                        BattleLeaderboardContenderCard(
                            entry = entry,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                // COMPACT FLOATING PILL SUMMARY WHEN MINIMIZED
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (entryA.isLeading) "👑 #1" else "#2",
                            color = if (entryA.isLeading) LiveImperialGold else Color.White.copy(alpha = 0.75f),
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp,
                            modifier = Modifier.testTag(entryA.rankTag)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "@${entryA.user.username}: ",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                        Text(
                            text = "${entryA.giftScore} 💎",
                            color = LiveElectricBlue,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.5.sp,
                            modifier = Modifier.testTag(entryA.giftScoreTag)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (entryB.isLeading) "👑 #1" else "#2",
                            color = if (entryB.isLeading) LiveImperialGold else Color.White.copy(alpha = 0.75f),
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp,
                            modifier = Modifier.testTag(entryB.rankTag)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "@${entryB.user.username}: ",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                        Text(
                            text = "${entryB.giftScore} 💎",
                            color = LiveNeonPink,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.5.sp,
                            modifier = Modifier.testTag(entryB.giftScoreTag)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BattleLeaderboardContenderCard(
    entry: RankedBattleContenderEntry,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (entry.isLeading) {
                    entry.accentColor.copy(alpha = 0.14f)
                } else {
                    Color.White.copy(alpha = 0.05f)
                }
            )
            .border(
                width = if (entry.isLeading) 1.dp else 0.8.dp,
                color = if (entry.isLeading) entry.accentColor.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(entry.rowTag)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Top Line: Rank Badge + Avatar + @username + Live Gift Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (entry.isLeading) LiveImperialGold else Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (entry.isLeading) "👑 #1" else "#2",
                            color = if (entry.isLeading) Color.Black else Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.sp,
                            modifier = Modifier.testTag(entry.rankTag)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    AsyncImage(
                        model = entry.user.avatarUrl,
                        contentDescription = entry.user.username,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .border(1.dp, entry.accentColor, CircleShape)
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "@${entry.user.username}",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = "${entry.giftScore} 💎",
                    color = entry.accentColor,
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp,
                    modifier = Modifier.testTag(entry.giftScoreTag)
                )
            }

            // Bottom Line: MVP Supporter + Total Score + Quick "+ Kado" Action Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val mvpText = if (entry.mvpContributor != null) {
                    "MVP: @${entry.mvpContributor.user.username}"
                } else {
                    "Kado: ${entry.giftsCount}"
                }

                Text(
                    text = mvpText,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .testTag(entry.mvpTag)
                )

                Text(
                    text = "${entry.totalScore} PTS",
                    color = LiveImperialGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.5.sp,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .testTag(entry.totalScoreTag)
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(entry.accentColor)
                        .clickable { entry.onSendGift() }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .testTag(entry.giftBtnTag),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+ Kado",
                        color = Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = 8.sp
                    )
                }
            }
        }
    }
}
