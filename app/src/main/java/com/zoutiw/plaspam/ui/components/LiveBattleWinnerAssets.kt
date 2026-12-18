package com.zoutiw.plaspam.ui.components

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
    val winnerSide: Int
        get() = when {
            giftScoreA > giftScoreB -> 1
            giftScoreB > giftScoreA -> 2
            totalScoreA > totalScoreB -> 1
            totalScoreB > totalScoreA -> 2
            else -> 0
        }

    val isTie: Boolean get() = winnerSide == 0
    val winnerUser: User get() = if (winnerSide == 2) contenderB else contenderA
    val runnerUpUser: User get() = if (winnerSide == 2) contenderA else contenderB
    val winnerGiftScore: Int get() = if (winnerSide == 2) giftScoreB else giftScoreA
    val runnerUpGiftScore: Int get() = if (winnerSide == 2) giftScoreA else giftScoreB
    val winnerTotalScore: Int get() = if (winnerSide == 2) totalScoreB else totalScoreA
    val runnerUpTotalScore: Int get() = if (winnerSide == 2) totalScoreA else totalScoreB
    val winnerJudgeScore: Int get() = if (winnerSide == 2) judgeScoreSumB else judgeScoreSumA
    val runnerUpJudgeScore: Int get() = if (winnerSide == 2) judgeScoreSumA else judgeScoreSumB
    val winnerMvp: LiveBattleGiftContributor? get() = if (winnerSide == 2) mvpContributorB else mvpContributorA
    val runnerUpMvp: LiveBattleGiftContributor? get() = if (winnerSide == 2) mvpContributorA else mvpContributorB
    val giftLeadDelta: Int get() = abs(giftScoreA - giftScoreB)
    val totalLeadDelta: Int get() = abs(totalScoreA - totalScoreB)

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
