package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

/**
 * End-of-Battle Winner Screen overlay that uses Lottie to announce the winner based on the score
 * in the Floating Leaderboard.
 */
@Composable
fun LiveBattleWinnerOverlay(
    result: BattleWinnerResultData,
    onRematchBattle: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRobolectricOrPreview = LocalInspectionMode.current ||
        android.os.Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

    val animationStarted by remember { mutableStateOf(true) }

    val lottieComposition by rememberLottieComposition(
        LottieCompositionSpec.JsonString(BATTLE_WINNER_LOTTIE_JSON)
    )
    val lottieProgress by animateLottieCompositionAsState(
        composition = lottieComposition,
        iterations = LottieConstants.IterateForever,
        speed = 1.15f,
        isPlaying = true
    )

    val rayRotation = if (isRobolectricOrPreview) {
        18f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "winner_god_rays")
        val rot by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
            label = "winner_ray_rot"
        )
        rot
    }

    val crownPulse = if (isRobolectricOrPreview) {
        1.0f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "winner_crown_pulse")
        val pulse by infiniteTransition.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "winner_scale_pulse"
        )
        pulse
    }

    val winnerAccent = when (result.winnerSide) {
        1 -> LiveElectricBlue
        2 -> LiveNeonPink
        else -> LiveImperialGold
    }
    val runnerUpAccent = if (result.winnerSide == 2) LiveElectricBlue else LiveNeonPink

    val announcementHeadline = if (result.isTie) {
        "⚡ EGALITE NAN KLASMAN AN"
    } else {
        "🏆 GAYAN KLASMAN BATTLE LA"
    }

    val winnerBannerText = if (result.isTie) {
        "EGALITE • @${result.contenderA.username} & @${result.contenderB.username}"
    } else {
        "👑 @${result.winnerUser.username} GENYEN BATTLE LA!"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xF5090418),
                        Color(0xFA12072B),
                        Color(0xFC070312)
                    )
                )
            )
            .testTag("live_battle_winner_screen")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.minDimension <= 1f) return@Canvas
            val cx = size.width / 2f
            val cy = size.height * 0.28f
            val maxR = (minOf(size.width, size.height) * 0.65f).coerceAtLeast(1f)

            rotate(rayRotation, pivot = Offset(cx, cy)) {
                for (i in 0 until 12) {
                    drawArc(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                LiveImperialGold.copy(alpha = 0.26f),
                                winnerAccent.copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = maxR
                        ),
                        startAngle = i * 30f,
                        sweepAngle = 14f,
                        useCenter = true,
                        topLeft = Offset(cx - maxR, cy - maxR),
                        size = Size(maxR * 2f, maxR * 2f)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = if (isRobolectricOrPreview) 0.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = LiveImperialGold.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, LiveImperialGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = if (isRobolectricOrPreview) 2.dp else 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = LiveImperialGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = announcementHeadline,
                            color = LiveImperialGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            modifier = Modifier.testTag("live_battle_winner_announcement_badge")
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .testTag("dismiss_battle_winner_icon_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Battle Winner Screen",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (isRobolectricOrPreview) 0.dp else 6.dp))

            AnimatedVisibility(
                visible = animationStarted,
                enter = fadeIn(tween(240)) + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isRobolectricOrPreview) 32.dp else 188.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isRobolectricOrPreview) 32.dp else 188.dp)
                            .scale(crownPulse)
                            .testTag("live_battle_winner_lottie_animation"),
                        contentAlignment = Alignment.Center
                    ) {
                        LottieAnimation(
                            composition = lottieComposition,
                            progress = { lottieProgress },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LiveImperialGold,
                            border = BorderStroke(1.5.dp, Color.White)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (result.isTie) "EGALITE #1" else "GAYAN #1",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(contentAlignment = Alignment.BottomCenter) {
                            AsyncImage(
                                model = result.winnerUser.avatarUrl,
                                contentDescription = result.winnerUser.username,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(if (isRobolectricOrPreview) 32.dp else 92.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 3.dp,
                                        brush = Brush.linearGradient(
                                            listOf(LiveImperialGold, winnerAccent, Color.White)
                                        ),
                                        shape = CircleShape
                                    )
                            )

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = LiveObsidianBlack.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, LiveImperialGold)
                            ) {
                                Text(
                                    text = "🔥 x${result.winningStreak} STREAK",
                                    color = LiveImperialGold,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 9.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = winnerBannerText,
                color = LiveImperialGold,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("live_battle_winner_banner_text")
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "@${result.winnerUser.username}",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                modifier = Modifier.testTag("live_battle_winner_username")
            )

            Spacer(modifier = Modifier.height(4.dp))

            val leadSummaryText = if (result.isTie) {
                "Klasman Kado Egal: ${result.winnerGiftScore} 💎 • Total: ${result.winnerTotalScore} PTS"
            } else {
                "Avantaj Klasman Kado: +${result.giftLeadDelta} 💎 (+${result.totalLeadDelta} PTS)"
            }
            Text(
                text = leadSummaryText,
                color = winnerAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("live_battle_winner_lead_delta")
            )

            Spacer(modifier = Modifier.height(if (isRobolectricOrPreview) 4.dp else 12.dp))

            AnimatedVisibility(
                visible = animationStarted,
                enter = fadeIn(tween(260)) + slideInVertically(tween(280)) { it / 4 }
            ) {
                BattleWinnerSpotlightCard(
                    result = result,
                    winnerAccent = winnerAccent,
                    isRobolectricOrPreview = isRobolectricOrPreview
                )
            }

            Spacer(modifier = Modifier.height(if (isRobolectricOrPreview) 2.dp else 10.dp))

            BattleRunnerUpCard(
                result = result,
                runnerUpAccent = runnerUpAccent,
                isRobolectricOrPreview = isRobolectricOrPreview
            )

            Spacer(modifier = Modifier.height(10.dp))

            BattleWinnerLeaderboardSummaryBar(result = result)

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("close_battle_winner_screen_button")
                ) {
                    Text(
                        text = "Kontinye Live",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }

                Button(
                    onClick = onRematchBattle,
                    colors = ButtonDefaults.buttonColors(containerColor = LiveImperialGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("live_battle_rematch_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Replay,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Revanch Battle",
                        color = Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
