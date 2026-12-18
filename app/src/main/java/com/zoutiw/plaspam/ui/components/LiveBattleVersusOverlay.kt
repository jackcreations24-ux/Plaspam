package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen energetic Versus (VS) sequence featuring:
 * 1. An animated Lottie vector clash ring with expanding shockwaves
 * 2. Contender A (Left) sliding in with Electric Blue team aura
 * 3. Contender B (Right) sliding in with Neon Pink team aura
 * 4. High-impact glowing 3D "VS" core with pulse heartbeat
 * 5. Auto-dismiss timer (4 seconds) + Skip/Start action buttons
 */
@Composable
fun LiveBattleVersusOverlay(
    vsData: BattleVSContenders,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var animationStarted by remember { mutableStateOf(true) }
    var countdownSeconds by remember { mutableIntStateOf(4) }

    val composition by rememberLottieComposition(
        LottieCompositionSpec.JsonString(BATTLE_VS_LOTTIE_JSON)
    )
    val lottieProgress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever,
        isPlaying = true
    )

    val vsScaleAnim by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 2.6f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "vs_punch_in"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "battle_vs_ambiance")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_glow"
    )
    val shockwaveAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shockwave_angle"
    )

    LaunchedEffect(Unit) {
        animationStarted = true
        while (countdownSeconds > 0) {
            delay(1000L)
            countdownSeconds -= 1
        }
        onDismiss()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.94f))
            .testTag("live_battle_versus_screen"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.minDimension <= 1f) return@Canvas
            val w = size.width
            val h = size.height
            val auraRadius = (w * 0.65f).coerceAtLeast(1f)
            val clashRadius = (w * 0.4f).coerceAtLeast(1f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LiveElectricBlue.copy(alpha = 0.42f * pulseGlow.coerceIn(0.7f, 1.3f)),
                        LiveElectricBlue.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.2f, h * 0.45f),
                    radius = auraRadius
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LiveNeonPink.copy(alpha = 0.42f * pulseGlow.coerceIn(0.7f, 1.3f)),
                        LiveNeonPink.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.8f, h * 0.45f),
                    radius = auraRadius
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LiveImperialGold.copy(alpha = 0.35f * pulseGlow),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.48f),
                    radius = clashRadius
                )
            )

            val numBolts = 6
            for (i in 0 until numBolts) {
                val rad = Math.toRadians((shockwaveAngle + i * (360f / numBolts)).toDouble())
                val startDist = w * 0.16f
                val endDist = w * 0.34f * pulseGlow
                val x1 = (w * 0.5f + cos(rad) * startDist).toFloat()
                val y1 = (h * 0.48f + sin(rad) * startDist).toFloat()
                val x2 = (w * 0.5f + cos(rad) * endDist).toFloat()
                val y2 = (h * 0.48f + sin(rad) * endDist).toFloat()

                drawLine(
                    color = if (i % 2 == 0) LiveElectricBlue.copy(alpha = 0.6f) else LiveNeonPink.copy(alpha = 0.6f),
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 16.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = animationStarted,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn()
            ) {
                LiveBattleVersusHeaderContent(vsData = vsData)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(
                    visible = animationStarted,
                    enter = slideInHorizontally(
                        initialOffsetX = { -it },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ) + fadeIn(),
                    modifier = Modifier.weight(1f)
                ) {
                    VersusContenderProfileCard(
                        contender = vsData.contenderA,
                        cornerLabel = "EKIP BLE",
                        roleTag = "CO-HOST #1",
                        accentColor = LiveElectricBlue,
                        isLeft = true,
                        modifier = Modifier.testTag("live_battle_contender_a_intro")
                    )
                }

                Spacer(modifier = Modifier.width(68.dp))

                AnimatedVisibility(
                    visible = animationStarted,
                    enter = slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ) + fadeIn(),
                    modifier = Modifier.weight(1f)
                ) {
                    VersusContenderProfileCard(
                        contender = vsData.contenderB,
                        cornerLabel = "EKIP WÒZ",
                        roleTag = "CO-HOST #2",
                        accentColor = LiveNeonPink,
                        isLeft = false,
                        modifier = Modifier.testTag("live_battle_contender_b_intro")
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(240.dp)
                    .align(Alignment.Center)
                    .testTag("live_battle_vs_emblem_intro"),
                contentAlignment = Alignment.Center
            ) {
                LottieAnimation(
                    composition = composition,
                    progress = { lottieProgress },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("live_battle_vs_lottie_animation")
                )

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0F071D),
                    border = BorderStroke(
                        2.5.dp,
                        Brush.sweepGradient(
                            listOf(
                                LiveElectricBlue,
                                LiveImperialGold,
                                LiveNeonPink,
                                LiveElectricBlue
                            )
                        )
                    ),
                    shadowElevation = 18.dp,
                    modifier = Modifier
                        .size(76.dp)
                        .scale(vsScaleAnim)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color(0xFF2A1654),
                                        Color(0xFF0B0416)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "VS",
                            style = TextStyle(
                                brush = Brush.linearGradient(
                                    listOf(
                                        Color(0xFF00E5FF),
                                        Color(0xFFFFD700),
                                        Color(0xFFFF1744)
                                    )
                                ),
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                shadow = Shadow(
                                    color = Color.Black,
                                    offset = Offset(0f, 3f),
                                    blurRadius = 8f
                                )
                            )
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 20.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = animationStarted,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn()
            ) {
                LiveBattleVersusBottomControls(
                    vsData = vsData,
                    countdownSeconds = countdownSeconds,
                    onDismiss = onDismiss
                )
            }
        }
    }
}
