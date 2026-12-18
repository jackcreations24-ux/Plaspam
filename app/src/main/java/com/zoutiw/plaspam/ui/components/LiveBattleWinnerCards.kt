package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
internal fun BattleWinnerSpotlightCard(
    result: BattleWinnerResultData,
    winnerAccent: Color,
    isRobolectricOrPreview: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        winnerAccent.copy(alpha = 0.22f),
                        LiveImperialGold.copy(alpha = 0.16f),
                        LiveObsidianBlack.copy(alpha = 0.92f)
                    )
                )
            )
            .border(
                width = 1.8.dp,
                brush = Brush.linearGradient(
                    listOf(LiveImperialGold, winnerAccent, LiveImperialGold)
                ),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(if (isRobolectricOrPreview) 8.dp else 14.dp)
            .testTag("live_battle_winner_card")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = LiveImperialGold
                    ) {
                        Text(
                            text = "👑 #1 GAYAN",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = result.winnerUser.name,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "@${result.winnerUser.username}",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 11.sp
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${result.winnerGiftScore} 💎",
                        color = LiveImperialGold,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        modifier = Modifier.testTag("live_battle_winner_gift_score")
                    )
                    Text(
                        text = "${result.winnerTotalScore} PTS",
                        color = winnerAccent,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        modifier = Modifier.testTag("live_battle_winner_total_score")
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🎁 Kado: ${result.winnerGiftScore} 💎",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                if (result.isCoHostBattle && result.judges.isNotEmpty()) {
                    val maxJudge = result.judges.size * 10
                    Text(
                        text = "⚖️ Jij: ${result.winnerJudgeScore}/$maxJudge",
                        color = LiveImperialGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
                val winnerMvpText = result.winnerMvp?.let {
                    "🌟 MVP: @${it.user.username} (${it.giftCoinsContributed}💎)"
                } ?: "🌟 Sipò Piblik VIP"
                Text(
                    text = winnerMvpText,
                    color = LiveElectricBlue,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("live_battle_winner_mvp_text")
                )
            }
        }
    }
}

@Composable
internal fun BattleRunnerUpCard(
    result: BattleWinnerResultData,
    runnerUpAccent: Color,
    isRobolectricOrPreview: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(
                width = 1.dp,
                color = runnerUpAccent.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(if (isRobolectricOrPreview) 6.dp else 12.dp)
            .testTag("live_battle_runner_up_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "#2 CHALLENGER",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 9.5.sp,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                AsyncImage(
                    model = result.runnerUpUser.avatarUrl,
                    contentDescription = result.runnerUpUser.username,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, runnerUpAccent, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "@${result.runnerUpUser.username}",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        modifier = Modifier.testTag("live_battle_runner_up_username")
                    )
                    val runnerMvpText = result.runnerUpMvp?.let {
                        "MVP: @${it.user.username} (${it.giftCoinsContributed}💎)"
                    } ?: "Kado Klasman: ${result.runnerUpGiftScore} 💎"
                    Text(
                        text = runnerMvpText,
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${result.runnerUpGiftScore} 💎",
                    color = runnerUpAccent,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    modifier = Modifier.testTag("live_battle_runner_up_gift_score")
                )
                Text(
                    text = "${result.runnerUpTotalScore} PTS",
                    color = Color.White.copy(alpha = 0.78f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier.testTag("live_battle_runner_up_total_score")
                )
            }
        }
    }
}

@Composable
internal fun BattleWinnerLeaderboardSummaryBar(result: BattleWinnerResultData) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LiveObsidianBlack.copy(alpha = 0.88f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
            .padding(12.dp)
            .testTag("live_battle_winner_leaderboard_summary")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📊 REZIME KLASMAN KADO & JIJ",
                    color = LiveImperialGold,
                    fontWeight = FontWeight.Black,
                    fontSize = 10.5.sp
                )
                Text(
                    text = "Total Kado: ${result.giftScoreA + result.giftScoreB} 💎",
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp
                )
            }

            val totalPot = (result.giftScoreA + result.giftScoreB).coerceAtLeast(1)
            val ratioA = (result.giftScoreA.toFloat() / totalPot.toFloat()).coerceIn(0.1f, 0.9f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(LiveNeonPink)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratioA)
                        .height(8.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF2979FF), LiveElectricBlue)
                            )
                        )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "⚡ @${result.contenderA.username}: ${result.giftScoreA} 💎 (${result.totalScoreA} PTS)",
                    color = LiveElectricBlue,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp
                )
                Text(
                    text = "🔥 @${result.contenderB.username}: ${result.giftScoreB} 💎 (${result.totalScoreB} PTS)",
                    color = LiveNeonPink,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp
                )
            }
        }
    }
}
