package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.User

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
        else -> "⚡ EGALITE • $giftScoreA 💎"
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
                        .background(Brush.horizontalGradient(listOf(Color(0xFF2979FF), LiveElectricBlue)))
                )
            }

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
                BattleLeaderboardMinimizedRow(entryA = entryA, entryB = entryB)
            }
        }
    }
}
