package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.zoutiw.plaspam.data.model.LiveBattleJudge
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.User

/**
 * Persistent Scoreboard UI for Battle Mode.
 */
@Composable
fun LiveBattlePersistentScoreboard(
    pkState: LivePKBattleState,
    hostUser: User,
    onGiftContenderA: () -> Unit,
    onGiftContenderB: () -> Unit,
    onOpenJudgeScoring: (LiveBattleJudge?) -> Unit,
    onOpenOrganizerStudio: (() -> Unit)? = null,
    initialExpanded: Boolean = false,
    disableAnimations: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (!pkState.isActive) return

    val isRobo = disableAnimations || LocalInspectionMode.current ||
        android.os.Build.FINGERPRINT.contains("robolectric", ignoreCase = true) ||
        android.os.Build.HARDWARE.contains("robolectric", ignoreCase = true) ||
        android.os.Build.DEVICE.contains("robolectric", ignoreCase = true) ||
        android.os.Build.PRODUCT.contains("robolectric", ignoreCase = true) ||
        (try { Class.forName("org.robolectric.RobolectricTestRunner") != null } catch (_: Throwable) { false }) ||
        (try { Class.forName("org.robolectric.RuntimeEnvironment") != null } catch (_: Throwable) { false })

    var isExpanded by rememberSaveable { mutableStateOf(initialExpanded) }

    val contenderA = pkState.contenderA ?: hostUser
    val contenderB = pkState.contenderB ?: pkState.opponentUser

    val animSpecInt: AnimationSpec<Int> = if (isRobo) snap() else tween(300, easing = FastOutSlowInEasing)
    val animSpecFloat: AnimationSpec<Float> = if (isRobo) snap() else tween(300, easing = FastOutSlowInEasing)

    val totalScoreA by animateIntAsState(targetValue = pkState.totalScoreA, animationSpec = animSpecInt, label = "sb_total_a")
    val totalScoreB by animateIntAsState(targetValue = pkState.totalScoreB, animationSpec = animSpecInt, label = "sb_total_b")
    val giftScoreA by animateIntAsState(targetValue = pkState.effectiveGiftScoreA, animationSpec = animSpecInt, label = "sb_gift_a")
    val giftScoreB by animateIntAsState(targetValue = pkState.effectiveGiftScoreB, animationSpec = animSpecInt, label = "sb_gift_b")
    val judgePointsA by animateIntAsState(targetValue = pkState.judgeBonusPointsA, animationSpec = animSpecInt, label = "sb_judge_pts_a")
    val judgePointsB by animateIntAsState(targetValue = pkState.judgeBonusPointsB, animationSpec = animSpecInt, label = "sb_judge_pts_b")

    val totalPot = (pkState.totalScoreA + pkState.totalScoreB).coerceAtLeast(1)
    val targetRatioA = (pkState.totalScoreA.toFloat() / totalPot.toFloat()).coerceIn(0.12f, 0.88f)
    val animatedRatioA by animateFloatAsState(targetValue = targetRatioA, animationSpec = animSpecFloat, label = "sb_ratio")

    val delta = kotlin.math.abs(pkState.totalScoreA - pkState.totalScoreB)
    val leaderText = when {
        pkState.totalScoreA > pkState.totalScoreB -> "👑 @${contenderA.username} +$delta PTS AVANS"
        pkState.totalScoreB > pkState.totalScoreA -> "👑 @${contenderB.username} +$delta PTS AVANS"
        else -> "⚡ EGALITE PÈFÈ • $totalScoreA PTS"
    }

    val pulseGlowAlpha = if (isRobo) {
        0.85f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "sb_pulse")
        val anim by infiniteTransition.animateFloat(
            initialValue = 0.5f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sb_glow"
        )
        anim
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = LiveObsidianBlack.copy(alpha = 0.94f),
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(
                listOf(
                    LiveElectricBlue.copy(alpha = 0.7f * pulseGlowAlpha),
                    LiveImperialGold.copy(alpha = 0.85f * pulseGlowAlpha),
                    LiveNeonPink.copy(alpha = 0.7f * pulseGlowAlpha)
                )
            )
        ),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_battle_persistent_scoreboard")
            .testTag("live_pk_battle_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            // 1. PERSISTENT REAL-TIME SCOREBOARD ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box {
                        AsyncImage(
                            model = contenderA.avatarUrl,
                            contentDescription = contenderA.username,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .border(1.dp, LiveElectricBlue, CircleShape)
                        )
                        if (pkState.totalScoreA >= pkState.totalScoreB) {
                            Surface(
                                shape = CircleShape,
                                color = LiveImperialGold,
                                modifier = Modifier
                                    .size(10.dp)
                                    .align(Alignment.TopEnd)
                            ) {
                                Box(contentAlignment = Alignment.Center) { Text("👑", fontSize = 6.sp) }
                            }
                        }
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "@${contenderA.username}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "%,d PTS".format(totalScoreA),
                                color = LiveElectricBlue,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.5.sp,
                                modifier = Modifier.testTag("battle_scoreboard_total_a")
                            )
                        }
                        Text(
                            text = "🎁$giftScoreA + ⚖️$judgePointsA",
                            color = LiveElectricBlue.copy(alpha = 0.85f),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 8.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier
                        .clickable { isExpanded = !isExpanded }
                        .testTag("battle_scoreboard_expand_toggle")
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.75f),
                        border = BorderStroke(0.8.dp, LiveImperialGold)
                    ) {
                        Text(
                            text = "⚡ ${pkState.remainingSeconds / 60}:${"%02d".format(pkState.remainingSeconds % 60)}",
                            color = LiveImperialGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Detay",
                        tint = LiveImperialGold,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "%,d PTS".format(totalScoreB),
                                color = LiveNeonPink,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.5.sp,
                                modifier = Modifier.testTag("battle_scoreboard_total_b")
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "@${contenderB.username}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "⚖️$judgePointsB + 🎁$giftScoreB",
                            color = LiveNeonPink.copy(alpha = 0.85f),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 8.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Box {
                        AsyncImage(
                            model = contenderB.avatarUrl,
                            contentDescription = contenderB.username,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .border(1.dp, LiveNeonPink, CircleShape)
                        )
                        if (pkState.totalScoreB > pkState.totalScoreA) {
                            Surface(
                                shape = CircleShape,
                                color = LiveImperialGold,
                                modifier = Modifier
                                    .size(10.dp)
                                    .align(Alignment.TopEnd)
                            ) {
                                Box(contentAlignment = Alignment.Center) { Text("👑", fontSize = 6.sp) }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // 2. TUG-OF-WAR AGGREGATED PROGRESS BAR
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(LiveNeonPink)
                    .testTag("battle_scoreboard_progress_bar")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedRatioA)
                        .height(6.dp)
                        .background(Brush.horizontalGradient(listOf(Color(0xFF2979FF), LiveElectricBlue)))
                )
            }

            // 3. LEADER BANNER CHIP
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("battle_scoreboard_leader_banner"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = leaderText,
                    color = LiveImperialGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 8.sp,
                    maxLines = 1
                )
            }

            // 4. EXPANDABLE BREAKDOWN DETAILS
            AnimatedVisibility(
                visible = isExpanded,
                enter = if (isRobo) androidx.compose.animation.EnterTransition.None else (expandVertically() + fadeIn()),
                exit = if (isRobo) androidx.compose.animation.ExitTransition.None else (shrinkVertically() + fadeOut())
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.White.copy(alpha = 0.12f))
                    )

                    PublicGiftsScoreboardSection(
                        giftScoreA = giftScoreA,
                        giftScoreB = giftScoreB,
                        giftsCountA = pkState.giftsCountA,
                        giftsCountB = pkState.giftsCountB,
                        onGiftContenderA = onGiftContenderA,
                        onGiftContenderB = onGiftContenderB
                    )

                    SelectedJudgesScoreboardSection(
                        judges = pkState.judges,
                        pointsPerScoreUnit = pkState.judgePointsPerScoreUnit,
                        judgePointsA = judgePointsA,
                        judgePointsB = judgePointsB,
                        judgeSumA = pkState.judgeScoreSumA,
                        judgeSumB = pkState.judgeScoreSumB,
                        onOpenJudgeScoring = onOpenJudgeScoring
                    )

                    if (onOpenOrganizerStudio != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.15f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenOrganizerStudio() }
                                .testTag("battle_scoreboard_organizer_btn")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("📊", fontSize = 10.sp)
                                    Text(
                                        text = "Wè analiz & rapò ofisyèl jiri a nan Estidyo Òganizatè",
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = LiveImperialGold,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
