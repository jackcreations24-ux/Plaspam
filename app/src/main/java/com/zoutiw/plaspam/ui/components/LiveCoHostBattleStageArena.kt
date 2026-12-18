package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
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
import com.zoutiw.plaspam.data.model.LiveBattleJudge
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.User

// ==================== 8. CO-HOST VS CO-HOST BATTLE ARENA ====================
@Composable
fun LiveCoHostBattleStageArena(
    pkState: LivePKBattleState,
    hostUser: User,
    onGiftContenderA: () -> Unit,
    onGiftContenderB: () -> Unit,
    onOpenJudgeScoring: (LiveBattleJudge?) -> Unit,
    onEndBattle: () -> Unit,
    onReplayVSIntro: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val organizer = pkState.organizerHost ?: hostUser
    val contenderA = pkState.contenderA ?: hostUser
    val contenderB = pkState.contenderB ?: pkState.opponentUser

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .testTag("live_cohost_battle_stage_arena"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // 1. ANWO (TOP): HOST ORGANIZER HEADER BAR
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = LiveObsidianBlack.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, LiveImperialGold.copy(alpha = 0.85f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("live_cohost_battle_organizer_header")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    AsyncImage(
                        model = organizer.avatarUrl,
                        contentDescription = organizer.username,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, LiveImperialGold, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = LiveImperialGold
                            ) {
                                Text(
                                    text = "👑 ÒGANIZATÈ",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 8.sp,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "@${organizer.username}",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "Nòt Jij + Kado Piblik • ${pkState.remainingSeconds / 60}:${"%02d".format(pkState.remainingSeconds % 60)}",
                            color = LiveImperialGold,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = LiveElectricBlue.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, LiveElectricBlue),
                        modifier = Modifier
                            .clickable { onOpenJudgeScoring(pkState.judges.firstOrNull()) }
                            .testTag("live_open_judge_scoring_button")
                    ) {
                        Text(
                            text = "⚖️ Nòt Jij",
                            color = LiveElectricBlue,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = LiveNeonPink.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, LiveNeonPink),
                        modifier = Modifier
                            .clickable { onEndBattle() }
                            .testTag("live_end_cohost_battle_button")
                    ) {
                        Text(
                            text = "Fini",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // 2. NAN MITAN (CENTER): 2 CO-HOSTS FACE-TO-FACE (FAS A FAS)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp)
                .testTag("live_cohost_battle_face_to_face_row")
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CoHostContenderStageCard(
                    contender = contenderA,
                    roleBadge = "CO-HOST 1",
                    totalScore = pkState.totalScoreA,
                    giftScore = pkState.giftScoreA,
                    judgeScoreSum = pkState.judgeScoreSumA,
                    maxJudgeScore = (pkState.judges.size.coerceAtLeast(1)) * 10,
                    accentColor = LiveElectricBlue,
                    isLeading = pkState.totalScoreA >= pkState.totalScoreB,
                    onSendGiftClick = onGiftContenderA,
                    giftButtonTestTag = "live_gift_contender_a_button",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .testTag("live_battle_contender_a_card")
                )

                CoHostContenderStageCard(
                    contender = contenderB,
                    roleBadge = "CO-HOST 2",
                    totalScore = pkState.totalScoreB,
                    giftScore = pkState.giftScoreB,
                    judgeScoreSum = pkState.judgeScoreSumB,
                    maxJudgeScore = (pkState.judges.size.coerceAtLeast(1)) * 10,
                    accentColor = LiveNeonPink,
                    isLeading = pkState.totalScoreB > pkState.totalScoreA,
                    onSendGiftClick = onGiftContenderB,
                    giftButtonTestTag = "live_gift_contender_b_button",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .testTag("live_battle_contender_b_card")
                )
            }

            Surface(
                shape = CircleShape,
                color = LiveObsidianBlack,
                border = BorderStroke(
                    1.5.dp,
                    Brush.linearGradient(listOf(LiveElectricBlue, LiveImperialGold, LiveNeonPink))
                ),
                modifier = Modifier
                    .size(34.dp)
                    .align(Alignment.Center)
                    .clickable(enabled = onReplayVSIntro != null) { onReplayVSIntro?.invoke() }
                    .testTag("live_battle_center_vs_emblem")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "VS",
                        color = LiveImperialGold,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // 3. ANBA (BOTTOM): UP TO 3 JUDGES ROW (3 JIJ ANBA)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("live_cohost_battle_judges_row"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (slotIndex in 0 until 3) {
                val judge = pkState.judges.getOrNull(slotIndex)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LiveObsidianBlack.copy(alpha = 0.86f),
                    border = BorderStroke(
                        1.dp,
                        if (judge != null) Color(0xFFB388FF).copy(alpha = 0.75f) else Color.White.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = judge != null) {
                            onOpenJudgeScoring(judge)
                        }
                        .testTag("live_battle_judge_card_$slotIndex")
                ) {
                    if (judge != null) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = judge.user.avatarUrl,
                                contentDescription = judge.user.username,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, LiveImperialGold, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "⚖️ JIJ #${slotIndex + 1}",
                                    color = LiveImperialGold,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 8.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = "@${judge.user.username}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "A:${judge.scoreForA} | B:${judge.scoreForB}",
                                    color = LiveElectricBlue,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.sp,
                                    modifier = Modifier.testTag("live_judge_score_text_$slotIndex")
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "JIJ #${slotIndex + 1}",
                                color = Color.White.copy(alpha = 0.45f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp
                            )
                            Text(
                                text = "Plas Vid",
                                color = Color.White.copy(alpha = 0.35f),
                                fontSize = 8.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
