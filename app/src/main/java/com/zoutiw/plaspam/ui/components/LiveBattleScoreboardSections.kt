package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material3.Icon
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
import com.zoutiw.plaspam.data.model.LiveBattleJudge

@Composable
internal fun PublicGiftsScoreboardSection(
    giftScoreA: Int,
    giftScoreB: Int,
    giftsCountA: Int,
    giftsCountB: Int,
    onGiftContenderA: () -> Unit,
    onGiftContenderB: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF100924).copy(alpha = 0.85f),
        border = BorderStroke(1.dp, Color(0xFF9C27B0).copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("battle_scoreboard_gifts_section")
    ) {
        Column(modifier = Modifier.padding(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Diamond,
                        contentDescription = null,
                        tint = Color(0xFFE040FB),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "KADO PIBLIK (1💎 = 1 PT)",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 8.5.sp,
                        letterSpacing = 0.3.sp
                    )
                }
                Text(
                    text = "Total: %,d 💎".format(giftScoreA + giftScoreB),
                    color = LiveImperialGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.5.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = LiveElectricBlue.copy(alpha = 0.12f),
                    border = BorderStroke(0.8.dp, LiveElectricBlue.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onGiftContenderA() }
                        .testTag("battle_scoreboard_gift_btn_a")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "%,d 💎".format(giftScoreA),
                                color = LiveElectricBlue,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                modifier = Modifier.testTag("battle_scoreboard_gifts_a")
                            )
                            Text(
                                text = "$giftsCountA kado",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 7.5.sp
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(3.dp),
                            color = LiveElectricBlue
                        ) {
                            Text(
                                text = "+ KADO",
                                color = Color.Black,
                                fontWeight = FontWeight.Black,
                                fontSize = 7.sp,
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = LiveNeonPink.copy(alpha = 0.12f),
                    border = BorderStroke(0.8.dp, LiveNeonPink.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onGiftContenderB() }
                        .testTag("battle_scoreboard_gift_btn_b")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "%,d 💎".format(giftScoreB),
                                color = LiveNeonPink,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                modifier = Modifier.testTag("battle_scoreboard_gifts_b")
                            )
                            Text(
                                text = "$giftsCountB kado",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 7.5.sp
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(3.dp),
                            color = LiveNeonPink
                        ) {
                            Text(
                                text = "+ KADO",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 7.sp,
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SelectedJudgesScoreboardSection(
    judges: List<LiveBattleJudge>,
    pointsPerScoreUnit: Int,
    judgePointsA: Int,
    judgePointsB: Int,
    judgeSumA: Int,
    judgeSumB: Int,
    onOpenJudgeScoring: (LiveBattleJudge?) -> Unit
) {
    val totalSlots = 3
    val totalPossiblePerSide = totalSlots * 10

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0F0B1E).copy(alpha = 0.85f),
        border = BorderStroke(1.dp, Color(0xFF7C4DFF).copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("battle_scoreboard_judges_section")
    ) {
        Column(modifier = Modifier.padding(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Gavel,
                        contentDescription = null,
                        tint = LiveImperialGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "3 JIJ SELEKSYONE (${judges.size}/3)",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 8.5.sp,
                        letterSpacing = 0.3.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = LiveImperialGold.copy(alpha = 0.2f),
                    border = BorderStroke(0.8.dp, LiveImperialGold),
                    modifier = Modifier
                        .clickable { onOpenJudgeScoring(judges.firstOrNull()) }
                        .testTag("battle_scoreboard_judge_action_btn")
                ) {
                    Text(
                        text = "⚖️ Nòte",
                        color = LiveImperialGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 8.sp,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "A: %,d PTS (%d/%d)".format(judgePointsA, judgeSumA, totalPossiblePerSide),
                    color = LiveElectricBlue,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp,
                    modifier = Modifier.testTag("battle_scoreboard_judges_total_a")
                )
                Text(
                    text = "1 Nòt = $pointsPerScoreUnit PTS",
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 7.5.sp
                )
                Text(
                    text = "B: %,d PTS (%d/%d)".format(judgePointsB, judgeSumB, totalPossiblePerSide),
                    color = LiveNeonPink,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp,
                    modifier = Modifier.testTag("battle_scoreboard_judges_total_b")
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (slotIndex in 0 until totalSlots) {
                    val judge = judges.getOrNull(slotIndex)
                    JudgeSlotCard(
                        slotIndex = slotIndex,
                        judge = judge,
                        pointsPerScoreUnit = pointsPerScoreUnit,
                        onClick = { onOpenJudgeScoring(judge) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun JudgeSlotCard(
    slotIndex: Int,
    judge: LiveBattleJudge?,
    pointsPerScoreUnit: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (judge != null) Color(0xFF170E30) else Color.White.copy(alpha = 0.04f),
        border = BorderStroke(
            0.8.dp,
            if (judge != null) LiveImperialGold.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.12f)
        ),
        modifier = modifier
            .clickable(enabled = judge != null) { onClick() }
            .testTag("battle_scoreboard_judge_card_$slotIndex")
    ) {
        if (judge != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AsyncImage(
                        model = judge.user.avatarUrl,
                        contentDescription = judge.user.username,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .border(0.8.dp, LiveImperialGold, CircleShape)
                    )
                    Text(
                        text = "JIJ #${slotIndex + 1}",
                        color = LiveImperialGold,
                        fontWeight = FontWeight.Black,
                        fontSize = 7.5.sp,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Surface(
                    shape = RoundedCornerShape(3.dp),
                    color = Color.Black.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 3.dp, vertical = 1.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "${judge.scoreForA}", color = LiveElectricBlue, fontWeight = FontWeight.Black, fontSize = 10.sp)
                        Text(text = ":", color = Color.White.copy(alpha = 0.5f), fontSize = 8.sp)
                        Text(text = "${judge.scoreForB}", color = LiveNeonPink, fontWeight = FontWeight.Black, fontSize = 10.sp)
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "+${judge.scoreForA * pointsPerScoreUnit} | +${judge.scoreForB * pointsPerScoreUnit}",
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 7.sp,
                    modifier = Modifier.testTag("battle_scoreboard_judge_score_$slotIndex")
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = if (judge.hasScored) Icons.Default.CheckCircle else Icons.Default.HourglassEmpty,
                        contentDescription = null,
                        tint = if (judge.hasScored) Color(0xFF00E676) else LiveImperialGold,
                        modifier = Modifier.size(7.dp)
                    )
                    Text(
                        text = if (judge.hasScored) "Valide" else "Atant",
                        color = if (judge.hasScored) Color(0xFF00E676) else LiveImperialGold,
                        fontSize = 6.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "JIJ #${slotIndex + 1}", color = Color.White.copy(alpha = 0.4f), fontWeight = FontWeight.Bold, fontSize = 7.5.sp)
                Text(text = "Plas Vid", color = LiveImperialGold.copy(alpha = 0.6f), fontSize = 7.sp)
                Text(
                    text = "0 PTS",
                    color = Color.White.copy(alpha = 0.3f),
                    fontSize = 7.sp,
                    modifier = Modifier.testTag("battle_scoreboard_judge_score_$slotIndex")
                )
            }
        }
    }
}
