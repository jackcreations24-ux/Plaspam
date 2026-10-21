package com.gwowapp

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gwowapp.data.model.LiveCoinTransactionResult
import com.gwowapp.data.repository.GwowRepository
import com.gwowapp.ui.screens.LiveStudioRoomScreen
import com.gwowapp.ui.theme.GwowTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LiveStudioRoomTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun viewerLiveRoom_rendersHeaderChatReactionsAndActionBar_andClosingPreservesHostBroadcast() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = GwowRepository(context)
        var roomClosed = false

        composeTestRule.setContent {
            GwowTheme(darkTheme = true) {
                LiveStudioRoomScreen(
                    roomId = "live_room_sarah_102",
                    repository = repository,
                    onCloseRoom = { roomClosed = true },
                    onOpenUserProfile = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify single unified Live Room screen and header elements
        composeTestRule.onNodeWithTag("live_studio_room_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_header_host_username").assertIsDisplayed()
        composeTestRule.onNodeWithText("sarah.tech").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_header_follow_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_header_follow_button").assertTextEquals("+")
        composeTestRule.onNodeWithTag("live_header_follow_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_header_follow_button").assertTextEquals("f")

        // Verify duplicate vertical 3-dots button is removed from top header
        composeTestRule.onNodeWithTag("live_header_more_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("live_header_viewer_count_pill").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_subheader_vip_rank_pill").assertIsDisplayed()

        // Verify bottom action bar buttons: duplicate live_action_guests_button is removed,
        // inline invite co-host button is inside the comment bar, and PK Battle button is shown when co-hosts >= 1
        composeTestRule.onNodeWithTag("live_action_chat_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_inline_invite_cohost_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_action_guests_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("live_action_pk_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_action_gifts_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_action_share_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_action_more_button").assertIsDisplayed()

        // Tap heart reaction button and verify likes increment
        val likesBefore = repository.liveSessionsFlow.value.first { it.id == "live_room_sarah_102" }.likesCount
        composeTestRule.onNodeWithTag("live_reaction_heart_button").performClick()
        composeTestRule.waitForIdle()
        val likesAfter = repository.liveSessionsFlow.value.first { it.id == "live_room_sarah_102" }.likesCount
        assertTrue("Expected likes count to increase on reaction tap", likesAfter > likesBefore)

        // Open chat input: when comment input is empty, verify invite co-host button is displayed
        composeTestRule.onNodeWithTag("live_action_chat_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_chat_invite_cohost_button").assertExists()

        // Type a message, and send button should dynamically appear
        composeTestRule.onNodeWithTag("live_chat_text_input").performTextInput("Bravo Sarah pou sesyon Live sa a!")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_chat_send_button").assertExists()
        composeTestRule.onNodeWithTag("live_chat_send_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Bravo Sarah pou sesyon Live sa a!").assertIsDisplayed()

        // Verify Share Live Room opens the internal SharePostBottomSheet
        composeTestRule.onNodeWithTag("live_action_share_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("share_post_bottom_sheet").assertExists()
        composeTestRule.onNodeWithTag("share_sheet_close_btn").performClick()
        composeTestRule.waitForIdle()

        // Close room as viewer -> must NOT terminate Sarah's live broadcast
        composeTestRule.onNodeWithTag("live_header_close_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue("Room should close for viewer", roomClosed)
        val sarahSession = repository.liveSessionsFlow.value.first { it.id == "live_room_sarah_102" }
        assertTrue("Closing room as viewer must not terminate host broadcast", sarahSession.isLive)
    }

    @Test
    fun coHostBattle_hidesPkButtonWhenNoCoHosts_andLaunches2CoHostsWithHostOrganizerAnd3Judges() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = GwowRepository(context)
        var currentRoomId by mutableStateOf("live_room_david_404")

        composeTestRule.setContent {
            GwowTheme(darkTheme = true) {
                LiveStudioRoomScreen(
                    roomId = currentRoomId,
                    repository = repository,
                    onCloseRoom = {},
                    onOpenUserProfile = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Room live_room_david_404 has 0 co-hosts -> PK Battle button must NOT be displayed
        composeTestRule.onNodeWithTag("live_action_pk_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("live_action_guests_button").assertDoesNotExist()

        // Switch to live_room_sarah_102 which has 2 co-hosts (nadia.d & kyle.chen)
        currentRoomId = "live_room_sarah_102"
        composeTestRule.waitForIdle()

        // PK Battle button is now displayed because there are >= 1 co-hosts
        composeTestRule.onNodeWithTag("live_action_pk_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_action_pk_button").performClick()
        composeTestRule.waitForIdle()

        // Co-Host Battle Setup Sheet opens with Host as Organizer, 2 Co-Hosts, and up to 3 Judges
        composeTestRule.onNodeWithTag("live_cohost_battle_setup_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_start_cohost_battle_button").performClick()
        composeTestRule.waitForIdle()

        // Verify Stage Layout: Host Organizer at top, 2 Co-Hosts face-to-face in center, 3 Judges at bottom
        composeTestRule.onNodeWithTag("live_cohost_battle_stage_arena").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_cohost_battle_organizer_header").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_cohost_battle_face_to_face_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_contender_a_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_contender_b_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_cohost_battle_judges_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_judge_card_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_judge_card_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_judge_card_2").assertIsDisplayed()

        // Verify combined scoring: Judges give scores + Public Gifts count toward contender total
        val pkBefore = repository.livePKBattleByRoom.value["live_room_sarah_102"]!!
        assertEquals(3, pkBefore.judges.size)
        val initialTotalA = pkBefore.totalScoreA
        val initialTotalB = pkBefore.totalScoreB

        // Judge #1 gives 10/10 to Contender A and 6/10 to Contender B
        composeTestRule.onNodeWithTag("live_battle_judge_card_0").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_judge_scoring_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_judge_score_a_plus").performClick()
        composeTestRule.onNodeWithTag("live_judge_score_a_plus").performClick()
        composeTestRule.onNodeWithTag("live_judge_score_b_minus").performClick()
        composeTestRule.onNodeWithTag("live_submit_judge_score_button").performClick()
        composeTestRule.waitForIdle()

        val pkAfterJudge = repository.livePKBattleByRoom.value["live_room_sarah_102"]!!
        assertTrue("Expected Contender A total score to increase from judge score", pkAfterJudge.totalScoreA > initialTotalA)
        assertTrue("Expected Contender B total score to decrease from lower judge score", pkAfterJudge.totalScoreB < initialTotalB)

        // Send a public gift to Contender B (targetContenderSide = 2) and verify Contender B's total score increases
        val scoreBBeforeGift = pkAfterJudge.totalScoreB
        val giftTx = repository.sendLiveGiftVerified(
            roomId = "live_room_sarah_102",
            giftId = "gift_magic_mic",
            comboCount = 2,
            clientRequestId = "cohost_battle_gift_b_01",
            targetContenderSide = 2
        )
        assertTrue(giftTx is LiveCoinTransactionResult.Success)
        val pkAfterGift = repository.livePKBattleByRoom.value["live_room_sarah_102"]!!
        assertEquals(scoreBBeforeGift + (99 * 2), pkAfterGift.totalScoreB)
    }

    @Test
    fun virtualGiftSystem_verifiesTransactionsPreventsDuplicatesAndShowcases3DGift() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = GwowRepository(context)
        val initialCoins = repository.userCoinBalance.value

        // Test duplicate transaction protection & verified coin deduction
        val tx1 = repository.sendLiveGiftVerified(
            roomId = "live_room_sarah_102",
            giftId = "gift_rose",
            comboCount = 5,
            clientRequestId = "unique_req_001"
        )
        assertTrue(tx1 is LiveCoinTransactionResult.Success)
        assertEquals(initialCoins - 50, repository.userCoinBalance.value)

        // Duplicate clientRequestId must be rejected without deducting coins again
        val txDuplicate = repository.sendLiveGiftVerified(
            roomId = "live_room_sarah_102",
            giftId = "gift_rose",
            comboCount = 5,
            clientRequestId = "unique_req_001"
        )
        assertTrue(txDuplicate is LiveCoinTransactionResult.DuplicateOrRejected)
        assertEquals(initialCoins - 50, repository.userCoinBalance.value)

        // Verify UI Gift Panel & 3D Gift Showcase
        composeTestRule.setContent {
            GwowTheme(darkTheme = true) {
                LiveStudioRoomScreen(
                    roomId = "live_room_sarah_102",
                    repository = repository,
                    onCloseRoom = {},
                    onOpenUserProfile = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Open 3D Gift Bottom Sheet
        composeTestRule.onNodeWithTag("live_action_gifts_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_gift_bottom_sheet").assertIsDisplayed()

        // Switch to Crystal category and send Crystal Crown (1200 coins)
        composeTestRule.onNodeWithTag("gift_category_tab_crystal").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_gift_item_gift_crystal_crown").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_send_gift_confirm_button").performClick()
        composeTestRule.waitForIdle()

        // Verify 3D Full-Screen Gift Overlay is displayed
        composeTestRule.onNodeWithTag("live_fullscreen_3d_gift_overlay").assertIsDisplayed()
    }

    @Test
    fun hostLiveBroadcast_startsSessionAndAllowsAuthorizedEndLiveWithSummary() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = GwowRepository(context)
        val hostSession = repository.startHostLiveSession(
            title = "Alex Live Masterclass",
            description = "Kotlin & Compose Live Architecture",
            topicTag = "Android & AI"
        )
        assertNotNull(hostSession)
        assertTrue(hostSession.isHostBroadcast)
        assertTrue(hostSession.isLive)

        var closed = false
        composeTestRule.setContent {
            GwowTheme(darkTheme = true) {
                LiveStudioRoomScreen(
                    roomId = hostSession.id,
                    repository = repository,
                    onCloseRoom = { closed = true },
                    onOpenUserProfile = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Host card shows '+' follow button that toggles to 'f' when clicked, and can open close confirmation dialog
        composeTestRule.onNodeWithTag("live_header_follow_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_header_follow_button").assertTextEquals("+")
        composeTestRule.onNodeWithTag("live_header_follow_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_header_follow_button").assertTextEquals("f")
        composeTestRule.onNodeWithTag("live_header_close_button").performClick()
        composeTestRule.waitForIdle()

        // Confirm ending the live broadcast
        composeTestRule.onNodeWithTag("confirm_end_live_broadcast_button").performClick()
        composeTestRule.waitForIdle()

        val updatedSession = repository.liveSessionsFlow.value.first { it.id == hostSession.id }
        assertFalse("Host broadcast should be marked ended after confirmation", updatedSession.isLive)

        // Dismiss summary modal
        composeTestRule.onNodeWithTag("close_live_summary_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(closed)
    }
}
