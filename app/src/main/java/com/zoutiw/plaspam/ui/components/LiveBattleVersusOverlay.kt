package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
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
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.zoutiw.plaspam.data.model.User
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Data payload holding the details of the two battling Co-Hosts and their organizer/judges.
 */
data class BattleVSContenders(
    val contenderA: User,
    val contenderB: User,
    val organizer: User? = null,
    val judgesCount: Int = 0,
    val battleDurationSeconds: Int = 180,
    val battleTitle: String = "BATTLE CO-HOST"
)

/**
 * Self-contained high-energy Lottie JSON vector animation featuring:
 * 1. Expanding shockwave clash rings (Electric Blue & Neon Pink)
 * 2. Rotating dual vortex halos (Imperial Gold & Cyber Violet)
 * 3. Radiant impact lightning spark burst in center
 * 4. Pulsing battle energy core
 * Fully self-contained at 60 FPS without external network dependency.
 */
val BATTLE_VS_LOTTIE_JSON = """
{
  "v": "5.7.4",
  "fr": 60,
  "ip": 0,
  "op": 180,
  "w": 400,
  "h": 400,
  "nm": "BattleVSShockwaveVortex",
  "ddd": 0,
  "assets": [],
  "layers": [
    {
      "ddd": 0,
      "ind": 1,
      "ty": 4,
      "nm": "SparksBurst",
      "sr": 1,
      "ks": {
        "o": {
          "a": 1,
          "k": [
            {"t": 0, "s": [100], "e": [40]},
            {"t": 45, "s": [40], "e": [100]},
            {"t": 90, "s": [100], "e": [30]},
            {"t": 135, "s": [30], "e": [100]},
            {"t": 180, "s": [100]}
          ]
        },
        "r": {
          "a": 1,
          "k": [
            {"t": 0, "s": [0], "e": [360]},
            {"t": 180, "s": [360]}
          ]
        },
        "p": {"a": 0, "k": [200, 200, 0]},
        "a": {"a": 0, "k": [0, 0, 0]},
        "s": {
          "a": 1,
          "k": [
            {"t": 0, "s": [60, 60, 100], "e": [130, 130, 100]},
            {"t": 45, "s": [130, 130, 100], "e": [75, 75, 100]},
            {"t": 90, "s": [75, 75, 100], "e": [140, 140, 100]},
            {"t": 135, "s": [140, 140, 100], "e": [60, 60, 100]},
            {"t": 180, "s": [60, 60, 100]}
          ]
        }
      },
      "ao": 0,
      "shapes": [
        {
          "ty": "gr",
          "it": [
            {
              "ty": "sr",
              "p": {"a": 0, "k": [0, 0]},
              "r": {"a": 0, "k": 0},
              "pt": {"a": 0, "k": 4},
              "ir": {"a": 0, "k": 20},
              "is": {"a": 0, "k": 0},
              "or": {"a": 0, "k": 90},
              "os": {"a": 0, "k": 0},
              "sy": 1,
              "nm": "StarBurst"
            },
            {
              "ty": "st",
              "c": {"a": 0, "k": [1, 0.88, 0.15, 1]},
              "o": {"a": 0, "k": 85},
              "w": {"a": 0, "k": 5},
              "lc": 2,
              "lj": 2,
              "nm": "Stroke"
            },
            {
              "ty": "tr",
              "p": {"a": 0, "k": [0, 0]},
              "a": {"a": 0, "k": [0, 0]},
              "s": {"a": 0, "k": [100, 100]},
              "r": {"a": 0, "k": 0},
              "o": {"a": 0, "k": 100}
            }
          ],
          "nm": "BurstGroup"
        }
      ],
      "ip": 0,
      "op": 180,
      "st": 0,
      "bm": 0
    },
    {
      "ddd": 0,
      "ind": 2,
      "ty": 4,
      "nm": "BlueVortexVSRing",
      "sr": 1,
      "ks": {
        "o": {"a": 0, "k": 90},
        "r": {
          "a": 1,
          "k": [
            {"t": 0, "s": [0], "e": [720]},
            {"t": 180, "s": [720]}
          ]
        },
        "p": {"a": 0, "k": [200, 200, 0]},
        "a": {"a": 0, "k": [0, 0, 0]},
        "s": {
          "a": 1,
          "k": [
            {"t": 0, "s": [85, 85, 100], "e": [115, 115, 100]},
            {"t": 90, "s": [115, 115, 100], "e": [85, 85, 100]},
            {"t": 180, "s": [85, 85, 100]}
          ]
        }
      },
      "ao": 0,
      "shapes": [
        {
          "ty": "gr",
          "it": [
            {
              "d": 1,
              "ty": "el",
              "s": {"a": 0, "k": [170, 170]},
              "p": {"a": 0, "k": [0, 0]},
              "nm": "Ellipse"
            },
            {
              "ty": "st",
              "c": {"a": 0, "k": [0, 0.9, 1, 1]},
              "o": {"a": 0, "k": 90},
              "w": {"a": 0, "k": 7},
              "lc": 2,
              "lj": 2,
              "d": [
                {"n": "d", "nm": "dash", "v": {"a": 0, "k": 26}},
                {"n": "g", "nm": "gap", "v": {"a": 0, "k": 18}}
              ],
              "nm": "Stroke"
            },
            {
              "ty": "tr",
              "p": {"a": 0, "k": [0, 0]},
              "a": {"a": 0, "k": [0, 0]},
              "s": {"a": 0, "k": [100, 100]},
              "r": {"a": 0, "k": 0},
              "o": {"a": 0, "k": 100}
            }
          ],
          "nm": "BlueRingGroup"
        }
      ],
      "ip": 0,
      "op": 180,
      "st": 0,
      "bm": 0
    },
    {
      "ddd": 0,
      "ind": 3,
      "ty": 4,
      "nm": "PinkVortexVSRing",
      "sr": 1,
      "ks": {
        "o": {"a": 0, "k": 90},
        "r": {
          "a": 1,
          "k": [
            {"t": 0, "s": [360], "e": [-360]},
            {"t": 180, "s": [-360]}
          ]
        },
        "p": {"a": 0, "k": [200, 200, 0]},
        "a": {"a": 0, "k": [0, 0, 0]},
        "s": {
          "a": 1,
          "k": [
            {"t": 0, "s": [115, 115, 100], "e": [85, 85, 100]},
            {"t": 90, "s": [85, 85, 100], "e": [115, 115, 100]},
            {"t": 180, "s": [115, 115, 100]}
          ]
        }
      },
      "ao": 0,
      "shapes": [
        {
          "ty": "gr",
          "it": [
            {
              "d": 1,
              "ty": "el",
              "s": {"a": 0, "k": [195, 195]},
              "p": {"a": 0, "k": [0, 0]},
              "nm": "Ellipse"
            },
            {
              "ty": "st",
              "c": {"a": 0, "k": [1, 0.08, 0.58, 1]},
              "o": {"a": 0, "k": 90},
              "w": {"a": 0, "k": 7},
              "lc": 2,
              "lj": 2,
              "d": [
                {"n": "d", "nm": "dash", "v": {"a": 0, "k": 32}},
                {"n": "g", "nm": "gap", "v": {"a": 0, "k": 22}}
              ],
              "nm": "Stroke"
            },
            {
              "ty": "tr",
              "p": {"a": 0, "k": [0, 0]},
              "a": {"a": 0, "k": [0, 0]},
              "s": {"a": 0, "k": [100, 100]},
              "r": {"a": 0, "k": 0},
              "o": {"a": 0, "k": 100}
            }
          ],
          "nm": "PinkRingGroup"
        }
      ],
      "ip": 0,
      "op": 180,
      "st": 0,
      "bm": 0
    },
    {
      "ddd": 0,
      "ind": 4,
      "ty": 4,
      "nm": "ShockwaveExpandingRing",
      "sr": 1,
      "ks": {
        "o": {
          "a": 1,
          "k": [
            {"t": 0, "s": [90], "e": [15]},
            {"t": 60, "s": [15], "e": [90]},
            {"t": 120, "s": [90], "e": [15]},
            {"t": 180, "s": [15]}
          ]
        },
        "r": {"a": 0, "k": 0},
        "p": {"a": 0, "k": [200, 200, 0]},
        "a": {"a": 0, "k": [0, 0, 0]},
        "s": {
          "a": 1,
          "k": [
            {"t": 0, "s": [30, 30, 100], "e": [160, 160, 100]},
            {"t": 60, "s": [30, 30, 100], "e": [160, 160, 100]},
            {"t": 120, "s": [30, 30, 100], "e": [160, 160, 100]},
            {"t": 180, "s": [160, 160, 100]}
          ]
        }
      },
      "ao": 0,
      "shapes": [
        {
          "ty": "gr",
          "it": [
            {
              "d": 1,
              "ty": "el",
              "s": {"a": 0, "k": [220, 220]},
              "p": {"a": 0, "k": [0, 0]},
              "nm": "Ellipse"
            },
            {
              "ty": "st",
              "c": {"a": 0, "k": [1, 0.84, 0, 1]},
              "o": {"a": 0, "k": 95},
              "w": {"a": 0, "k": 6},
              "lc": 2,
              "lj": 2,
              "nm": "Stroke"
            },
            {
              "ty": "tr",
              "p": {"a": 0, "k": [0, 0]},
              "a": {"a": 0, "k": [0, 0]},
              "s": {"a": 0, "k": [100, 100]},
              "r": {"a": 0, "k": 0},
              "o": {"a": 0, "k": 100}
            }
          ],
          "nm": "ShockwaveGroup"
        }
      ],
      "ip": 0,
      "op": 180,
      "st": 0,
      "bm": 0
    }
  ]
}
""".trimIndent()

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

    // Lottie Composition
    val composition by rememberLottieComposition(
        LottieCompositionSpec.JsonString(BATTLE_VS_LOTTIE_JSON)
    )
    val lottieProgress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever,
        isPlaying = true
    )

    // Dynamic Scale for VS text punch-in
    val vsScaleAnim by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 2.6f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "vs_punch_in"
    )

    // Infinite breathing glow transition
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

    // Start sequence and auto-dismiss after 4.5 seconds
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
        // ==================== LAYER 1: AMBIENT ARENA GLOW CANVAS ====================
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.minDimension <= 1f) return@Canvas
            val w = size.width
            val h = size.height
            val auraRadius = (w * 0.65f).coerceAtLeast(1f)
            val clashRadius = (w * 0.4f).coerceAtLeast(1f)

            // Left Contender A Electric Blue radial aura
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

            // Right Contender B Neon Pink radial aura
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

            // Center Clash Gold Flare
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

            // Dynamic lightning lines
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

        // ==================== LAYER 2: TOP HEADER (TITLE & BATTLE RULES) ====================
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
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Top glowing pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.7f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.5.dp,
                            Brush.horizontalGradient(
                                listOf(LiveElectricBlue, LiveImperialGold, LiveNeonPink)
                            )
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                Icons.Default.Bolt,
                                contentDescription = null,
                                tint = LiveImperialGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = vsData.battleTitle.uppercase(),
                                color = LiveImperialGold,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.5.sp,
                                letterSpacing = 1.5.sp
                            )
                        }
                    }

                    // Main Arena Banner
                    Text(
                        text = "FAS A FAS!",
                        style = TextStyle(
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFF00E5FF), Color(0xFFFFD700), Color(0xFFFF1744))
                            ),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            shadow = Shadow(
                                color = Color.Black,
                                offset = Offset(0f, 4f),
                                blurRadius = 12f
                            ),
                            letterSpacing = 2.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "3:00 MINIT • KADO PIBLIK AK NÒT JIJ",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        // ==================== LAYER 3: MAIN VERSUS STAGE (CO-HOST A VS CO-HOST B) ====================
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
                // CONTENDER A (LEFT: ELECTRIC BLUE)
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

                // SPACING FOR CENTER VS EMBLEM
                Spacer(modifier = Modifier.width(68.dp))

                // CONTENDER B (RIGHT: NEON PINK)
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

            // ==================== CENTER VS CLASH (LOTTIE ANIMATION + 3D VS EMBLEM) ====================
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .align(Alignment.Center)
                    .testTag("live_battle_vs_emblem_intro"),
                contentAlignment = Alignment.Center
            ) {
                // 1. LOTTIE ANIMATION SEQUENCE (Shockwave, Ring Vortex & Sparks)
                LottieAnimation(
                    composition = composition,
                    progress = { lottieProgress },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("live_battle_vs_lottie_animation")
                )

                // 2. High-Impact Center VS Badge with Pulsing 3D Scale
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0F071D),
                    border = androidx.compose.foundation.BorderStroke(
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

        // ==================== LAYER 4: BOTTOM ARENA CONTROLS & ORGANIZER DETAILS ====================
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
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Organizer and Judges summary pill
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Black.copy(alpha = 0.65f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = LiveImperialGold
                                ) {
                                    Text(
                                        text = "👑 ÒGANIZATÈ",
                                        color = Color.Black,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 8.5.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "@${vsData.organizer?.username ?: "Host"}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Gavel,
                                    contentDescription = null,
                                    tint = LiveElectricBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${vsData.judgesCount} Jij Ofisyèl",
                                    color = LiveElectricBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Action Launch Button & Skip Timer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LiveNeonPink
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("start_battle_now_button")
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = LiveImperialGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "KÒMANSE BATTLE LA! ($countdownSeconds s)",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            )
                        }

                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("skip_battle_intro_button")
                        ) {
                            Text(
                                text = "Sote",
                                color = Color.White.copy(alpha = 0.75f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Visual card representing a Co-Host contender in the Versus (VS) arena.
 */
@Composable
private fun VersusContenderProfileCard(
    contender: User,
    cornerLabel: String,
    roleTag: String,
    accentColor: Color,
    isLeft: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = if (isLeft) Alignment.Start else Alignment.End
    ) {
        // Corner Badge (EKIP BLE / EKIP WÒZ)
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = accentColor.copy(alpha = 0.22f),
            border = androidx.compose.foundation.BorderStroke(1.dp, accentColor)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Icon(
                    imageVector = if (isLeft) Icons.Default.Bolt else Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = cornerLabel,
                    color = accentColor,
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Large Contender Avatar with Glowing Rim
        Box(
            modifier = Modifier.size(92.dp),
            contentAlignment = Alignment.Center
        ) {
            // Animated Rim Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (size.minDimension <= 1f) return@Canvas
                val radius = (size.minDimension / 2f).coerceAtLeast(1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    ),
                    radius = (radius * 1.25f).coerceAtLeast(1f)
                )
                drawCircle(
                    color = accentColor,
                    radius = radius - 2.dp.toPx(),
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            AsyncImage(
                model = contender.avatarUrl,
                contentDescription = contender.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Contender Name & Handle
        Text(
            text = contender.name,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (isLeft) TextAlign.Start else TextAlign.End
        )

        Text(
            text = "@${contender.username}",
            color = accentColor,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (isLeft) TextAlign.Start else TextAlign.End
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Role tag
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = Color.White.copy(alpha = 0.08f)
        ) {
            Text(
                text = roleTag,
                color = Color.White.copy(alpha = 0.75f),
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.5.sp,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
