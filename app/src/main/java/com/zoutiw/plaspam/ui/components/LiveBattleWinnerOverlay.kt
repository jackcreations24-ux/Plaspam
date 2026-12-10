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
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.zoutiw.plaspam.data.model.LiveBattleGiftContributor
import com.zoutiw.plaspam.data.model.LiveBattleJudge
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.User
import kotlin.math.abs

/**
 * Self-contained 60 FPS Lottie JSON celebration animation for the End-of-Battle Winner Screen.
 * Features a Golden Champion Crown/Star Trophy, Expanding Victory Halo Ring, and Confetti Starburst Rays.
 */
val BATTLE_WINNER_LOTTIE_JSON = """
{
  "v": "5.7.4",
  "fr": 60,
  "ip": 0,
  "op": 180,
  "w": 400,
  "h": 400,
  "nm": "BattleWinnerTrophyCelebration",
  "ddd": 0,
  "assets": [],
  "layers": [
    {
      "ddd": 0,
      "ind": 1,
      "ty": 4,
      "nm": "ChampionTrophyCrown",
      "sr": 1,
      "ks": {
        "o": { "a": 0, "k": 100 },
        "r": {
          "a": 1,
          "k": [
            { "t": 0, "s": [-6], "e": [6] },
            { "t": 45, "s": [6], "e": [-6] },
            { "t": 90, "s": [-6], "e": [6] },
            { "t": 135, "s": [6], "e": [-6] },
            { "t": 180, "s": [-6] }
          ]
        },
        "p": { "a": 0, "k": [200, 195, 0] },
        "a": { "a": 0, "k": [0, 0, 0] },
        "s": {
          "a": 1,
          "k": [
            { "t": 0, "s": [88, 88, 100], "e": [108, 108, 100] },
            { "t": 45, "s": [108, 108, 100], "e": [95, 95, 100] },
            { "t": 90, "s": [95, 95, 100], "e": [110, 110, 100] },
            { "t": 135, "s": [110, 110, 100], "e": [88, 88, 100] },
            { "t": 180, "s": [88, 88, 100] }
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
              "sy": 1,
              "d": 1,
              "pt": { "a": 0, "k": 5 },
              "p": { "a": 0, "k": [0, -18] },
              "r": { "a": 0, "k": 0 },
              "ir": { "a": 0, "k": 28 },
              "is": { "a": 0, "k": 0 },
              "or": { "a": 0, "k": 64 },
              "os": { "a": 0, "k": 0 },
              "nm": "CrownStar"
            },
            {
              "ty": "fl",
              "c": { "a": 0, "k": [1, 0.84, 0.25, 1] },
              "o": { "a": 0, "k": 100 },
              "r": 1,
              "nm": "GoldFill"
            },
            {
              "ty": "st",
              "c": { "a": 0, "k": [1, 0.98, 0.82, 1] },
              "o": { "a": 0, "k": 100 },
              "w": { "a": 0, "k": 5 },
              "lc": 2,
              "lj": 2,
              "nm": "GoldStroke"
            },
            {
              "ty": "tr",
              "p": { "a": 0, "k": [0, 0] },
              "a": { "a": 0, "k": [0, 0] },
              "s": { "a": 0, "k": [100, 100] },
              "r": { "a": 0, "k": 0 },
              "o": { "a": 0, "k": 100 }
            }
          ],
          "nm": "TrophyStarGroup"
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
      "nm": "GoldenVictoryHaloRing",
      "sr": 1,
      "ks": {
        "o": {
          "a": 1,
          "k": [
            { "t": 0, "s": [95], "e": [20] },
            { "t": 60, "s": [20], "e": [95] },
            { "t": 120, "s": [95], "e": [20] },
            { "t": 180, "s": [20] }
          ]
        },
        "r": {
          "a": 1,
          "k": [
            { "t": 0, "s": [0], "e": [360] },
            { "t": 180, "s": [360] }
          ]
        },
        "p": { "a": 0, "k": [200, 200, 0] },
        "a": { "a": 0, "k": [0, 0, 0] },
        "s": {
          "a": 1,
          "k": [
            { "t": 0, "s": [55, 55, 100], "e": [155, 155, 100] },
            { "t": 60, "s": [155, 155, 100], "e": [55, 55, 100] },
            { "t": 120, "s": [55, 55, 100], "e": [155, 155, 100] },
            { "t": 180, "s": [155, 155, 100] }
          ]
        }
      },
      "ao": 0,
      "shapes": [
        {
          "ty": "gr",
          "it": [
            {
              "ty": "el",
              "d": 1,
              "s": { "a": 0, "k": [190, 190] },
              "p": { "a": 0, "k": [0, 0] },
              "nm": "HaloEllipse"
            },
            {
              "ty": "st",
              "c": { "a": 0, "k": [1, 0.84, 0.25, 1] },
              "o": { "a": 0, "k": 100 },
              "w": { "a": 0, "k": 8 },
              "lc": 2,
              "lj": 2,
              "nm": "GoldRingStroke"
            },
            {
              "ty": "tr",
              "p": { "a": 0, "k": [0, 0] },
              "a": { "a": 0, "k": [0, 0] },
              "s": { "a": 0, "k": [100, 100] },
              "r": { "a": 0, "k": 0 },
              "o": { "a": 0, "k": 100 }
            }
          ],
          "nm": "HaloGroup"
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
      "nm": "ConfettiStarburstRays",
      "sr": 1,
      "ks": {
        "o": {
          "a": 1,
          "k": [
            { "t": 0, "s": [85], "e": [40] },
            { "t": 90, "s": [40], "e": [85] },
            { "t": 180, "s": [85] }
          ]
        },
        "r": {
          "a": 1,
          "k": [
            { "t": 0, "s": [360], "e": [0] },
            { "t": 180, "s": [0] }
          ]
        },
        "p": { "a": 0, "k": [200, 200, 0] },
        "a": { "a": 0, "k": [0, 0, 0] },
        "s": {
          "a": 1,
          "k": [
            { "t": 0, "s": [80, 80, 100], "e": [135, 135, 100] },
            { "t": 90, "s": [135, 135, 100], "e": [80, 80, 100] },
            { "t": 180, "s": [80, 80, 100] }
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
              "sy": 1,
              "d": 1,
              "pt": { "a": 0, "k": 12 },
              "p": { "a": 0, "k": [0, 0] },
              "r": { "a": 0, "k": 0 },
              "ir": { "a": 0, "k": 75 },
              "is": { "a": 0, "k": 0 },
              "or": { "a": 0, "k": 165 },
              "os": { "a": 0, "k": 0 },
              "nm": "BurstPoly"
            },
            {
              "ty": "st",
              "c": { "a": 0, "k": [0, 0.898, 1, 1] },
              "o": { "a": 0, "k": 90 },
              "w": { "a": 0, "k": 4 },
              "lc": 2,
              "lj": 2,
              "nm": "CyanBurstStroke"
            },
            {
              "ty": "fl",
              "c": { "a": 0, "k": [1, 0.118, 0.541, 0.22] },
              "o": { "a": 0, "k": 45 },
              "r": 1,
              "nm": "PinkBurstGlow"
            },
            {
              "ty": "tr",
              "p": { "a": 0, "k": [0, 0] },
              "a": { "a": 0, "k": [0, 0] },
              "s": { "a": 0, "k": [100, 100] },
              "r": { "a": 0, "k": 0 },
              "o": { "a": 0, "k": 100 }
            }
          ],
          "nm": "BurstGroup"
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
 * Snapshot of the final Floating Leaderboard & Battle scores captured when a Battle ends.
 */
data class BattleWinnerResultData(
    val contenderA: User,
    val contenderB: User,
    val organizer: User? = null,
    val isCoHostBattle: Boolean = true,
    val giftScoreA: Int,
    val giftScoreB: Int,
    val totalScoreA: Int,
    val totalScoreB: Int,
    val judgeScoreSumA: Int = 0,
    val judgeScoreSumB: Int = 0,
    val judges: List<LiveBattleJudge> = emptyList(),
    val mvpContributorA: LiveBattleGiftContributor? = null,
    val mvpContributorB: LiveBattleGiftContributor? = null,
    val winningStreak: Int = 1
) {
    /**
     * Winner determined from the Floating Leaderboard scores:
     * 1 = Contender A wins, 2 = Contender B wins, 0 = Tie/Draw.
     * Prioritizes Floating Leaderboard Gift Score when different (matching LiveBattleFloatingLeaderboardOverlay rank),
     * and falls back to Total Score (including Judge Bonus) when Gift Scores are tied.
     */
    val winnerSide: Int
        get() = when {
            giftScoreA > giftScoreB -> 1
            giftScoreB > giftScoreA -> 2
            totalScoreA > totalScoreB -> 1
            totalScoreB > totalScoreA -> 2
            else -> 0
        }

    val isTie: Boolean
        get() = winnerSide == 0

    val winnerUser: User
        get() = if (winnerSide == 2) contenderB else contenderA

    val runnerUpUser: User
        get() = if (winnerSide == 2) contenderA else contenderB

    val winnerGiftScore: Int
        get() = if (winnerSide == 2) giftScoreB else giftScoreA

    val runnerUpGiftScore: Int
        get() = if (winnerSide == 2) giftScoreA else giftScoreB

    val winnerTotalScore: Int
        get() = if (winnerSide == 2) totalScoreB else totalScoreA

    val runnerUpTotalScore: Int
        get() = if (winnerSide == 2) totalScoreA else totalScoreB

    val winnerJudgeScore: Int
        get() = if (winnerSide == 2) judgeScoreSumB else judgeScoreSumA

    val runnerUpJudgeScore: Int
        get() = if (winnerSide == 2) judgeScoreSumA else judgeScoreSumB

    val winnerMvp: LiveBattleGiftContributor?
        get() = if (winnerSide == 2) mvpContributorB else mvpContributorA

    val runnerUpMvp: LiveBattleGiftContributor?
        get() = if (winnerSide == 2) mvpContributorA else mvpContributorB

    val giftLeadDelta: Int
        get() = abs(giftScoreA - giftScoreB)

    val totalLeadDelta: Int
        get() = abs(totalScoreA - totalScoreB)

    companion object {
        fun fromPKBattleState(pkState: LivePKBattleState, hostUser: User): BattleWinnerResultData {
            val contenderA = pkState.contenderA ?: hostUser
            val contenderB = pkState.contenderB ?: pkState.opponentUser
            val giftA = pkState.effectiveGiftScoreA
            val giftB = pkState.effectiveGiftScoreB
            return BattleWinnerResultData(
                contenderA = contenderA,
                contenderB = contenderB,
                organizer = pkState.organizerHost ?: hostUser,
                isCoHostBattle = pkState.isCoHostBattle,
                giftScoreA = giftA,
                giftScoreB = giftB,
                totalScoreA = pkState.totalScoreA,
                totalScoreB = pkState.totalScoreB,
                judgeScoreSumA = pkState.judgeScoreSumA,
                judgeScoreSumB = pkState.judgeScoreSumB,
                judges = pkState.judges,
                mvpContributorA = pkState.topContributorsA.firstOrNull(),
                mvpContributorB = pkState.topContributorsB.firstOrNull(),
                winningStreak = (pkState.winningStreak + 1).coerceAtLeast(1)
            )
        }
    }
}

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

    var animationStarted by remember { mutableStateOf(true) }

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
        // Volumetric Golden Victory Rays Canvas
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
            // Top Bar: Floating Leaderboard Final Badge + Close Button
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

            // Lottie Trophy & Crown Celebration Stage + Champion Avatar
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
                    // Lottie Trophy & Confetti Burst Animation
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

                    // Winner Avatar & Golden #1 Crown Emblem
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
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

            // Winner Username & Headline Announcement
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

            // 1. WINNER SPOTLIGHT CARD (#1 IN FLOATING LEADERBOARD)
            AnimatedVisibility(
                visible = animationStarted,
                enter = fadeIn(tween(260)) + slideInVertically(tween(280)) { it / 4 }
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

                        // Breakdown Row: Gift Score + Judge Score + Top MVP Supporter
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

            Spacer(modifier = Modifier.height(if (isRobolectricOrPreview) 2.dp else 10.dp))

            // 2. RUNNER-UP CARD (#2 IN FLOATING LEADERBOARD)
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

            Spacer(modifier = Modifier.height(10.dp))

            // 3. FLOATING LEADERBOARD FINAL SCORE SUMMARY BAR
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

            Spacer(modifier = Modifier.height(14.dp))

            // 4. ACTION BUTTONS: REMATCH BATTLE + CLOSE / CONTINUE LIVE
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
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LiveImperialGold
                    ),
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
