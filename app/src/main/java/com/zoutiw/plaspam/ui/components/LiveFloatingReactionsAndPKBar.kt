package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.LivePKBattleState
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

// ==================== 4. FLOATING REACTIONS & LIKE COUNTER ====================
@Composable
fun LiveFloatingReactionsColumn(
    particles: List<FloatingReactionParticle>,
    likesCount: Int,
    onTriggerReaction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRobolectric = remember {
        android.os.Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
    }
    val nowMs by produceState(
        initialValue = System.currentTimeMillis(),
        key1 = particles.isNotEmpty()
    ) {
        if (particles.isNotEmpty() && !isRobolectric) {
            while (true) {
                value = System.currentTimeMillis()
                delay(32L)
            }
        }
    }

    Column(
        modifier = modifier.width(76.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(72.dp)
                .height(64.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (size.minDimension <= 1f) return@Canvas
                val w = size.width
                val h = size.height
                particles.forEach { p ->
                    val age = (nowMs - p.createdAtMs).coerceAtLeast(0L)
                    val progress = (age / 2200f).coerceIn(0f, 1f)
                    if (progress < 1f) {
                        val alpha = (1f - progress).coerceIn(0f, 1f)
                        val y = h * (1f - progress)
                        val x = (w * p.startXFraction) + sin(progress * PI * 2f).toFloat() * p.driftAmplitude
                        val radius = (12.dp.toPx() * (0.65f + 0.45f * sin(progress * PI).toFloat()))
                        val c = Color(p.colorHex).copy(alpha = alpha)

                        drawCircle(
                            color = c.copy(alpha = alpha * 0.35f),
                            radius = radius * 1.45f,
                            center = Offset(x, y)
                        )
                        val heartPath = Path().apply {
                            moveTo(x, y + radius * 0.55f)
                            cubicTo(
                                x - radius * 1.1f, y - radius * 0.1f,
                                x - radius * 0.55f, y - radius * 0.95f,
                                x, y - radius * 0.3f
                            )
                            cubicTo(
                                x + radius * 0.55f, y - radius * 0.95f,
                                x + radius * 1.1f, y - radius * 0.1f,
                                x, y + radius * 0.55f
                            )
                            close()
                        }
                        drawPath(path = heartPath, color = c)
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = LiveObsidianBlack.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, LiveNeonPink.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = LiveNeonPink,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = formatCompactNumber(likesCount),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    modifier = Modifier.testTag("live_like_counter_text")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        val scale by animateFloatAsState(
            targetValue = if (particles.isNotEmpty() && (nowMs - particles.last().createdAtMs) < 180L) 1.18f else 1f,
            animationSpec = spring(dampingRatio = 0.45f),
            label = "heart_btn_scale"
        )
        Box(
            modifier = Modifier
                .size(48.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(LiveNeonPink, Color(0xFF7C4DFF))
                    )
                )
                .border(1.5.dp, LiveImperialGold.copy(alpha = 0.8f), CircleShape)
                .clickable { onTriggerReaction() }
                .semantics { contentDescription = "Send Live Heart Reaction" }
                .testTag("live_reaction_heart_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ==================== 5. PK BATTLE SCORE BAR ====================
@Composable
fun LivePKBattleScoreBar(
    pkState: LivePKBattleState,
    hostName: String,
    modifier: Modifier = Modifier
) {
    val leftName = if (pkState.isCoHostBattle) (pkState.contenderA?.username ?: hostName) else hostName
    val rightName = if (pkState.isCoHostBattle) (pkState.contenderB?.username ?: pkState.opponentUser.username) else pkState.opponentUser.username
    val leftScore = pkState.totalScoreA
    val rightScore = pkState.totalScoreB
    val total = (leftScore + rightScore).coerceAtLeast(1)
    val hostRatio by animateFloatAsState(
        targetValue = (leftScore.toFloat() / total.toFloat()).coerceIn(0.15f, 0.85f),
        animationSpec = tween(400),
        label = "pk_ratio"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("live_pk_battle_bar")
            .testTag("live_battle_persistent_scoreboard")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = LiveElectricBlue,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "$leftName • $leftScore",
                    color = LiveElectricBlue,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    modifier = Modifier.testTag("battle_scoreboard_total_a")
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = LiveObsidianBlack.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, LiveImperialGold)
            ) {
                Text(
                    text = if (pkState.isCoHostBattle) {
                        "CO-HOST PK ⚡ ${pkState.remainingSeconds / 60}:${"%02d".format(pkState.remainingSeconds % 60)}"
                    } else {
                        "PK ⚡ ${pkState.remainingSeconds / 60}:${"%02d".format(pkState.remainingSeconds % 60)}"
                    },
                    color = LiveImperialGold,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$rightScore • $rightName",
                    color = LiveNeonPink,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    modifier = Modifier.testTag("battle_scoreboard_total_b")
                )
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = LiveNeonPink,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(LiveNeonPink)
                .testTag("battle_scoreboard_progress_bar")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(hostRatio)
                    .height(10.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF2979FF), LiveElectricBlue)
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("battle_scoreboard_leader_banner"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🎁 ${pkState.effectiveGiftScoreA} + ⚖️ ${pkState.judgeBonusPointsA}",
                color = LiveElectricBlue.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp
            )
            Text(
                text = "👑 ${if (leftScore >= rightScore) leftName else rightName} +${pkState.totalScoreDelta} PTS",
                color = LiveImperialGold,
                fontWeight = FontWeight.Black,
                fontSize = 8.5.sp
            )
            Text(
                text = "⚖️ ${pkState.judgeBonusPointsB} + 🎁 ${pkState.effectiveGiftScoreB}",
                color = LiveNeonPink.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp
            )
        }
    }
}
