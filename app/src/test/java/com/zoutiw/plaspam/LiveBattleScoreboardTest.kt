package com.zoutiw.plaspam

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.zoutiw.plaspam.data.model.LiveBattleJudge
import com.zoutiw.plaspam.data.model.LiveCoinTransactionResult
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.ui.components.LiveBattlePersistentScoreboard
import com.zoutiw.plaspam.ui.theme.PlaspamTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class LiveBattleScoreboardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val userHost = User(
        id = "usr_contender_a",
        username = "sarah.tech",
        name = "Sarah Jean-Louis",
        avatarUrl = "https://cdn.plaspam.app/avatars/contender_a.jpg",
        bio = "Live Architect"
    )

    private val userOpponent = User(
        id = "usr_contender_b",
        username = "marcus.saas",
        name = "Marcus Valéry",
        avatarUrl = "https://cdn.plaspam.app/avatars/contender_b.jpg",
        bio = "SaaS Creator"
    )

    private val judge1 = LiveBattleJudge(
        user = User("usr_j1", "jij.pierre", "Pierre Alix", "https://cdn.plaspam.app/avatars/j1.jpg", "VIP"),
        roleLabel = "VIP Jij #1",
        scoreForA = 9,
        scoreForB = 7,
        hasScored = true
    )

    private val judge2 = LiveBattleJudge(
        user = User("usr_j2", "jij.nadine", "Nadine Joseph", "https://cdn.plaspam.app/avatars/j2.jpg", "VIP"),
        roleLabel = "VIP Jij #2",
        scoreForA = 8,
        scoreForB = 8,
        hasScored = true
    )

    private val judge3 = LiveBattleJudge(
        user = User("usr_j3", "jij.jean", "Jean-Baptiste M.", "https://cdn.plaspam.app/avatars/j3.jpg", "VIP"),
        roleLabel = "VIP Jij #3",
        scoreForA = 7,
        scoreForB = 10,
        hasScored = true
    )

    @Test
    fun scoreboard_aggregatesPublicGiftsAnd3SelectedJudgesPoints_inRealTime() {
        val initialPkState = LivePKBattleState(
            isActive = true,
            opponentUser = userOpponent,
            contenderA = userHost,
            contenderB = userOpponent,
            giftScoreA = 1200,
            giftScoreB = 950,
            giftsCountA = 5,
            giftsCountB = 4,
            judgePointsPerScoreUnit = 100,
            judges = listOf(judge1, judge2, judge3)
        )

        // Verify aggregation formula:
        // Judge scores:
        // A = (9 + 8 + 7) = 24 -> 24 * 100 = 2400 PTS
        // B = (7 + 8 + 10) = 25 -> 25 * 100 = 2500 PTS
        // Total A = 1200 (gifts) + 2400 (judges) = 3600 PTS
        // Total B = 950 (gifts) + 2500 (judges) = 3450 PTS
        assertEquals(24, initialPkState.judgeScoreSumA)
        assertEquals(25, initialPkState.judgeScoreSumB)
        assertEquals(2400, initialPkState.judgeBonusPointsA)
        assertEquals(2500, initialPkState.judgeBonusPointsB)
        assertEquals(3600, initialPkState.totalScoreA)
        assertEquals(3450, initialPkState.totalScoreB)

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                LiveBattlePersistentScoreboard(
                    pkState = initialPkState,
                    hostUser = userHost,
                    onGiftContenderA = {},
                    onGiftContenderB = {},
                    onOpenJudgeScoring = {},
                    onOpenOrganizerStudio = {},
                    initialExpanded = true,
                    disableAnimations = true
                )
            }
        }
        composeTestRule.waitForIdle()

        // Verify UI component nodes exist
        composeTestRule.onNodeWithTag("live_battle_persistent_scoreboard").assertIsDisplayed()
        composeTestRule.onNodeWithTag("battle_scoreboard_total_a").assertIsDisplayed()
        composeTestRule.onNodeWithTag("battle_scoreboard_total_b").assertIsDisplayed()
        composeTestRule.onNodeWithTag("battle_scoreboard_progress_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("battle_scoreboard_leader_banner").assertIsDisplayed()

        // Verify 3 Judge cards exist
        composeTestRule.onNodeWithTag("battle_scoreboard_judge_card_0").assertExists()
        composeTestRule.onNodeWithTag("battle_scoreboard_judge_card_1").assertExists()
        composeTestRule.onNodeWithTag("battle_scoreboard_judge_card_2").assertExists()

        // Verify gifts breakdown tags exist
        composeTestRule.onNodeWithTag("battle_scoreboard_gifts_a", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("battle_scoreboard_gifts_b", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("battle_scoreboard_judges_total_a", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("battle_scoreboard_judges_total_b", useUnmergedTree = true).assertExists()
    }

    @Test
    fun scoreboard_updatesInstantlyWhenJudgeSubmitsScore_viaRepository() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = PlaspamRepository(context)
        try {
            val roomId = "live_room_host_102"

            // Start battle with 3 judges
            repository.startCoHostPKBattle(
                roomId = roomId,
                contenderA = userHost,
                contenderB = userOpponent,
                selectedJudges = listOf(judge1.user, judge2.user, judge3.user)
            )
            repository.submitJudgeScoreForBattle(
                roomId = roomId,
                judgeUserId = judge1.user.id,
                scoreForA = 5,
                scoreForB = 8
            )

            var judgeClicked: LiveBattleJudge? = null

            composeTestRule.setContent {
                val battleMap by repository.livePKBattleByRoom.collectAsState()
                val pk = battleMap[roomId]
                if (pk != null && pk.isActive) {
                    PlaspamTheme(darkTheme = true) {
                        LiveBattlePersistentScoreboard(
                            pkState = pk,
                            hostUser = userHost,
                            onGiftContenderA = {},
                            onGiftContenderB = {},
                            onOpenJudgeScoring = { j -> judgeClicked = j },
                            initialExpanded = true,
                            disableAnimations = true
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            val pkInitial = repository.livePKBattleByRoom.value[roomId]
            assertNotNull(pkInitial)
            val initialTotalA = pkInitial!!.totalScoreA
            val initialTotalB = pkInitial.totalScoreB

            // Judge 1 updates score: gives 10/10 to Contender A and 2/10 to Contender B
            repository.submitJudgeScoreForBattle(
                roomId = roomId,
                judgeUserId = judge1.user.id,
                scoreForA = 10,
                scoreForB = 2
            )
            composeTestRule.waitForIdle()

            val pkUpdated = repository.livePKBattleByRoom.value[roomId]!!
            assertTrue(
                "Expected Contender A total score to increase after judge bonus increase",
                pkUpdated.totalScoreA > initialTotalA
            )
            assertTrue(
                "Expected Contender B total score to decrease after judge score dropped",
                pkUpdated.totalScoreB < initialTotalB
            )

            // Test clicking judge card opens scoring callback
            composeTestRule.onNodeWithTag("battle_scoreboard_judge_card_0").performClick()
            assertEquals(judge1.user.id, judgeClicked?.user?.id)
        } finally {
            repository.close()
        }
    }

    @Test
    fun scoreboard_updatesInstantlyWhenPublicGiftSent() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = PlaspamRepository(context)
        try {
            val roomId = "live_room_host_102"

            repository.rechargeCoinWallet(1000)
            repository.startCoHostPKBattle(
                roomId = roomId,
                contenderA = userHost,
                contenderB = userOpponent,
                selectedJudges = listOf(judge1.user, judge2.user, judge3.user)
            )

            composeTestRule.setContent {
                val battleMap by repository.livePKBattleByRoom.collectAsState()
                val pk = battleMap[roomId]
                if (pk != null && pk.isActive) {
                    PlaspamTheme(darkTheme = true) {
                        LiveBattlePersistentScoreboard(
                            pkState = pk,
                            hostUser = userHost,
                            onGiftContenderA = {},
                            onGiftContenderB = {},
                            onOpenJudgeScoring = {},
                            disableAnimations = true
                        )
                    }
                }
            }

            val pkInitial = repository.livePKBattleByRoom.value[roomId]!!
            val giftScoreBBefore = pkInitial.effectiveGiftScoreB
            val totalBBefore = pkInitial.totalScoreB

            // Send gift to Contender B (side = 2)
            val giftResult = repository.sendLiveGiftVerified(
                roomId = roomId,
                giftId = "gift_magic_mic",
                comboCount = 3,
                clientRequestId = "test_gift_scoreboard_b",
                targetContenderSide = 2
            )
            assertTrue(giftResult is LiveCoinTransactionResult.Success)
            composeTestRule.waitForIdle()

            val pkAfter = repository.livePKBattleByRoom.value[roomId]!!
            val expectedAddedCoins = 99 * 3 // gift_magic_mic is 99 coins each
            assertEquals(giftScoreBBefore + expectedAddedCoins, pkAfter.effectiveGiftScoreB)
            assertEquals(totalBBefore + expectedAddedCoins, pkAfter.totalScoreB)
        } finally {
            repository.close()
        }
    }

    @Test
    fun scoreboard_collapsesAndExpandsDetailsWhenToggleClicked() {
        val initialPkState = LivePKBattleState(
            isActive = true,
            opponentUser = userOpponent,
            contenderA = userHost,
            contenderB = userOpponent,
            giftScoreA = 1000,
            giftScoreB = 800,
            judges = listOf(judge1, judge2, judge3)
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                LiveBattlePersistentScoreboard(
                    pkState = initialPkState,
                    hostUser = userHost,
                    onGiftContenderA = {},
                    onGiftContenderB = {},
                    onOpenJudgeScoring = {},
                    initialExpanded = true,
                    disableAnimations = true
                )
            }
        }
        composeTestRule.waitForIdle()

        // Expanded initially
        composeTestRule.onNodeWithTag("battle_scoreboard_gifts_section").assertExists()
        composeTestRule.onNodeWithTag("battle_scoreboard_judges_section").assertExists()

        // Click toggle to collapse
        composeTestRule.onNodeWithTag("battle_scoreboard_expand_toggle").performClick()
        composeTestRule.waitForIdle()

        // Totals and progress bar remain persistently visible even when collapsed
        composeTestRule.onNodeWithTag("live_battle_persistent_scoreboard").assertIsDisplayed()
        composeTestRule.onNodeWithTag("battle_scoreboard_total_a").assertIsDisplayed()
        composeTestRule.onNodeWithTag("battle_scoreboard_total_b").assertIsDisplayed()
        composeTestRule.onNodeWithTag("battle_scoreboard_progress_bar").assertIsDisplayed()

        // Click toggle to expand back
        composeTestRule.onNodeWithTag("battle_scoreboard_expand_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("battle_scoreboard_gifts_section").assertExists()
        composeTestRule.onNodeWithTag("battle_scoreboard_judges_section").assertExists()
    }
}
