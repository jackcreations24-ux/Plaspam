package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.LiveBattleJudge
import com.zoutiw.plaspam.data.model.LivePKBattleState

// ==================== 10. JUDGE SCORING & BATTLE CONTROL BOTTOM SHEET ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveJudgeScoringBottomSheet(
    pkState: LivePKBattleState,
    initialJudge: LiveBattleJudge?,
    onSubmitJudgeScore: (String, Int, Int) -> Unit,
    onOpenGiftForContender: (Int) -> Unit,
    onEndBattle: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val judges = pkState.judges
    var activeJudge by remember(initialJudge, judges) {
        mutableStateOf(initialJudge ?: judges.firstOrNull())
    }
    var scoreA by remember(activeJudge) {
        mutableIntStateOf(activeJudge?.scoreForA ?: 8)
    }
    var scoreB by remember(activeJudge) {
        mutableIntStateOf(activeJudge?.scoreForB ?: 8)
    }

    val nameA = pkState.contenderA?.username ?: "Co-Host 1"
    val nameB = pkState.contenderB?.username ?: "Co-Host 2"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xF50B061A)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .testTag("live_judge_scoring_sheet")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "⚖️ Tablo Nòt Jij & Kado Piblik",
                        color = LiveImperialGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Òganizatè: @${pkState.organizerHost?.username ?: "host"} • Chak pwen jij = +${pkState.judgePointsPerScoreUnit} PTS",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (judges.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    judges.forEachIndexed { idx, judge ->
                        val isSelected = activeJudge?.user?.id == judge.user.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) LiveImperialGold.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) LiveImperialGold else Color.White.copy(alpha = 0.14f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    activeJudge = judge
                                    scoreA = judge.scoreForA
                                    scoreB = judge.scoreForB
                                }
                                .testTag("live_judge_tab_$idx")
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "JIJ #${idx + 1}",
                                    color = LiveImperialGold,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 9.sp
                                )
                                Text(
                                    text = "@${judge.user.username}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = LiveElectricBlue.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, LiveElectricBlue.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "⚡ @$nameA (Co-Host 1)",
                            color = LiveElectricBlue,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Kado Piblik: ${pkState.giftScoreA} PTS • Nòt Jij: $scoreA/10",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.sp
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { scoreA = (scoreA - 1).coerceIn(0, 10) }
                                .testTag("live_judge_score_a_minus")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("-", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                            }
                        }
                        Text(
                            text = "$scoreA/10",
                            color = LiveElectricBlue,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            modifier = Modifier.testTag("live_judge_score_a_value")
                        )
                        Surface(
                            shape = CircleShape,
                            color = LiveElectricBlue,
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { scoreA = (scoreA + 1).coerceIn(0, 10) }
                                .testTag("live_judge_score_a_plus")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("+", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = LiveNeonPink.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, LiveNeonPink.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "🔥 @$nameB (Co-Host 2)",
                            color = LiveNeonPink,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Kado Piblik: ${pkState.giftScoreB} PTS • Nòt Jij: $scoreB/10",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.sp
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { scoreB = (scoreB - 1).coerceIn(0, 10) }
                                .testTag("live_judge_score_b_minus")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("-", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                            }
                        }
                        Text(
                            text = "$scoreB/10",
                            color = LiveNeonPink,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            modifier = Modifier.testTag("live_judge_score_b_value")
                        )
                        Surface(
                            shape = CircleShape,
                            color = LiveNeonPink,
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { scoreB = (scoreB + 1).coerceIn(0, 10) }
                                .testTag("live_judge_score_b_plus")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("+", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val judgeId = activeJudge?.user?.id
                        if (judgeId != null) {
                            onSubmitJudgeScore(judgeId, scoreA, scoreB)
                        }
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LiveImperialGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("live_submit_judge_score_button")
                ) {
                    Text(
                        text = "Valide Nòt Jij la",
                        color = Color.Black,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Button(
                    onClick = {
                        onEndBattle()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("live_stop_battle_from_sheet_button")
                ) {
                    Text(
                        text = "Fini Battle",
                        color = LiveNeonPink,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
