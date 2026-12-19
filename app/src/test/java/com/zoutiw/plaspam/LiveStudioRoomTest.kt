package com.zoutiw.plaspam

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
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.zoutiw.plaspam.data.model.LiveCoinTransactionResult
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.ui.screens.LiveStudioRoomScreen
import com.zoutiw.plaspam.ui.theme.PlaspamTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class LiveStudioRoomTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun createTestLiveRoom(
        repository: PlaspamRepository,
        postId: String = "host_102",
        hostId: String = "usr_host_102",
        hostUsername: String = "sarah.tech",
        hostName: String = "Sarah Jean-Louis",
        withCoHostsAndJudges: Boolean = true
    ): String {
        val hostUser = User(
            id = hostId,
            username = hostUsername,
            name = hostName,
            avatarUrl = "",
            bio = "Plaspam Creator",
            isVerified = true
        )
        val post = Post(
            id = postId,
            author = hostUser,
            type = PostType.LIVE,
            title = "$hostName Live Studio",
            content = "Live broadcast",
            tags = listOf("PlaspamLive")
        )
        val room = repository.getOrCreateLiveRoomForPost(post)
        if (withCoHostsAndJudges) {
            val nadia = User(id = "usr_nadia_cohost", username = "nadia.d", name = "Nadia D", avatarUrl = "", bio = "Co-host")
            val kyle = User(id = "usr_kyle_cohost", username = "kyle.chen", name = "Kyle Chen", avatarUrl = "", bio = "Co-host")
            val judge1 = User(id = "usr_referee_1", username = "jij.pierre", name = "Pierre Alix", avatarUrl = "", bio = "Judge")
            val judge2 = User(id = "usr_referee_2", username = "jij.nadine", name = "Nadine Joseph", avatarUrl = "", bio = "Judge")

            repository.inviteGuestToLiveRoom(room.id, nadia)
            repository.liveInvitationsByRoom.value[room.id]?.firstOrNull { it.targetUser.id == nadia.id }?.let {
                repository.respondToGuestInvitation(room.id, it.id, accept = true)
            }
            repository.inviteGuestToLiveRoom(room.id, kyle)
            repository.liveInvitationsByRoom.value[room.id]?.firstOrNull { it.targetUser.id == kyle.id }?.let {
                repository.respondToGuestInvitation(room.id, it.id, accept = true)
            }
            repository.inviteGuestToLiveRoom(room.id, judge1)
            repository.inviteGuestToLiveRoom(room.id, judge2)
        }
        return room.id
    }

    @Test
    fun viewerLiveRoom_rendersHeaderChatReactionsAndActionBar_andClosingPreservesHostBroadcast() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = PlaspamRepository(context)
        createTestLiveRoom(repository)
        var roomClosed = false

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                LiveStudioRoomScreen(
                    roomId = "live_room_host_102",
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
        composeTestRule.onNodeWithTag("live_inline_invite_cohost_button", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_action_guests_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("live_action_pk_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_action_gifts_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_action_share_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_action_more_button").assertIsDisplayed()

        // Tap heart reaction button and verify likes increment
        val likesBefore = repository.liveSessionsFlow.value.first { it.id == "live_room_host_102" }.likesCount
        composeTestRule.onNodeWithTag("live_reaction_heart_button").performClick()
        composeTestRule.waitForIdle()
        val likesAfter = repository.liveSessionsFlow.value.first { it.id == "live_room_host_102" }.likesCount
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
        val sarahSession = repository.liveSessionsFlow.value.first { it.id == "live_room_host_102" }
        assertTrue("Closing room as viewer must not terminate host broadcast", sarahSession.isLive)
    }

    @Test
    fun coHostBattle_hidesPkButtonWhenNoCoHosts_andLaunches2CoHostsWithHostOrganizerAnd3Judges() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = PlaspamRepository(context)
        createTestLiveRoom(
            repository = repository,
            postId = "david_404",
            hostId = "usr_david_404",
            hostUsername = "david.dev",
            hostName = "David Dev",
            withCoHostsAndJudges = false
        )
        createTestLiveRoom(repository)
        var currentRoomId by mutableStateOf("live_room_david_404")

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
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

        // Switch to live_room_host_102 which has 2 co-hosts (nadia.d & kyle.chen)
        currentRoomId = "live_room_host_102"
        composeTestRule.waitForIdle()

        // PK Battle button is now displayed because there are >= 1 co-hosts
        composeTestRule.onNodeWithTag("live_action_pk_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_action_pk_button").performClick()
        composeTestRule.waitForIdle()

        // Co-Host Battle Setup Sheet opens with Host as Organizer, 2 Co-Hosts, and up to 3 Judges
        composeTestRule.onNodeWithTag("live_cohost_battle_setup_sheet", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("live_start_cohost_battle_button", useUnmergedTree = true)
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        // Verify Stage Layout: Host Organizer at top, 2 Co-Hosts face-to-face in center, 3 Judges at bottom
        composeTestRule.onNodeWithTag("live_cohost_battle_stage_arena").assertExists()
        composeTestRule.onNodeWithTag("live_cohost_battle_organizer_header").assertExists()
        composeTestRule.onNodeWithTag("live_cohost_battle_face_to_face_row").assertExists()
        composeTestRule.onNodeWithTag("live_battle_contender_a_card").assertExists()
        composeTestRule.onNodeWithTag("live_battle_contender_b_card").assertExists()
        composeTestRule.onNodeWithTag("live_cohost_battle_judges_row").assertExists()
        composeTestRule.onNodeWithTag("live_battle_judge_card_0").assertExists()
        composeTestRule.onNodeWithTag("live_battle_judge_card_1").assertExists()
        composeTestRule.onNodeWithTag("live_battle_judge_card_2").assertExists()

        // Verify combined scoring: Judges give scores + Public Gifts count toward contender total
        val pkBefore = repository.livePKBattleByRoom.value["live_room_host_102"]!!
        assertEquals(2, pkBefore.judges.size)
        val judgeId = pkBefore.judges.first().user.id
        repository.submitJudgeScoreForBattle("live_room_host_102", judgeId, 5, 8)
        composeTestRule.waitForIdle()

        val pkBaseline = repository.livePKBattleByRoom.value["live_room_host_102"]!!
        val initialTotalA = pkBaseline.totalScoreA
        val initialTotalB = pkBaseline.totalScoreB

        // Judge #1 gives 10/10 to Contender A and 6/10 to Contender B
        repository.submitJudgeScoreForBattle("live_room_host_102", judgeId, 10, 6)
        composeTestRule.waitForIdle()

        val pkAfterJudge = repository.livePKBattleByRoom.value["live_room_host_102"]!!
        assertTrue("Expected Contender A total score to increase from judge score", pkAfterJudge.totalScoreA > initialTotalA)
        assertTrue("Expected Contender B total score to decrease from lower judge score", pkAfterJudge.totalScoreB < initialTotalB)

        // Recharge coin wallet then send a public gift to Contender B (targetContenderSide = 2)
        repository.rechargeCoinWallet(1000)
        val scoreBBeforeGift = pkAfterJudge.totalScoreB
        val giftTx = repository.sendLiveGiftVerified(
            roomId = "live_room_host_102",
            giftId = "gift_magic_mic",
            comboCount = 2,
            clientRequestId = "cohost_battle_gift_b_01",
            targetContenderSide = 2
        )
        assertTrue(giftTx is LiveCoinTransactionResult.Success)
        val pkAfterGift = repository.livePKBattleByRoom.value["live_room_host_102"]!!
        assertEquals(scoreBBeforeGift + (99 * 2), pkAfterGift.totalScoreB)
    }

    @Test
    fun virtualGiftSystem_verifiesTransactionsPreventsDuplicatesAndShowcases3DGift() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = PlaspamRepository(context)
        createTestLiveRoom(repository)
        repository.rechargeCoinWallet(2000)
        val initialCoins = repository.userCoinBalance.value

        // Test duplicate transaction protection & verified coin deduction
        val tx1 = repository.sendLiveGiftVerified(
            roomId = "live_room_host_102",
            giftId = "gift_rose",
            comboCount = 5,
            clientRequestId = "unique_req_001"
        )
        assertTrue(tx1 is LiveCoinTransactionResult.Success)
        assertEquals(initialCoins - 50, repository.userCoinBalance.value)

        // Duplicate clientRequestId must be rejected without deducting coins again
        val txDuplicate = repository.sendLiveGiftVerified(
            roomId = "live_room_host_102",
            giftId = "gift_rose",
            comboCount = 5,
            clientRequestId = "unique_req_001"
        )
        assertTrue(txDuplicate is LiveCoinTransactionResult.DuplicateOrRejected)
        assertEquals(initialCoins - 50, repository.userCoinBalance.value)

        // Verify UI Gift Panel & 3D Gift Showcase
        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                LiveStudioRoomScreen(
                    roomId = "live_room_host_102",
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
        val repository = PlaspamRepository(context)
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
            PlaspamTheme(darkTheme = true) {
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

    @Test
    fun coHostBattle_triggersVersusScreenWithLottieSequenceBetweenTwoCoHosts() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = PlaspamRepository(context)
        createTestLiveRoom(repository)

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                LiveStudioRoomScreen(
                    roomId = "live_room_host_102",
                    repository = repository,
                    onCloseRoom = {},
                    onOpenUserProfile = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // 1. Open Co-Host Battle Setup Sheet via bottom action PK Battle button
        composeTestRule.onNodeWithTag("live_action_pk_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_cohost_battle_setup_sheet", useUnmergedTree = true).assertExists()

        // 2. Launch Co-Host Battle
        composeTestRule.onNodeWithTag("live_start_cohost_battle_button", useUnmergedTree = true)
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        // 3. Verify Versus (VS) screen appears with Lottie Animation and both Co-Hosts
        composeTestRule.onNodeWithTag("live_battle_versus_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_contender_a_intro").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_contender_b_intro").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_vs_emblem_intro").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_vs_lottie_animation").assertExists()
        composeTestRule.onNodeWithTag("start_battle_now_button").assertIsDisplayed()

        // 4. Click Start Battle Now to dismiss overlay and transition to active battle stage arena
        composeTestRule.onNodeWithTag("start_battle_now_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_battle_versus_screen").assertDoesNotExist()
        composeTestRule.onNodeWithTag("live_cohost_battle_stage_arena").assertIsDisplayed()
    }

    @Test
    fun battleFloatingLeaderboard_displaysRealTimeGiftScoresAndReordersCoHostsOnGifts() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = PlaspamRepository(context)
        createTestLiveRoom(repository)
        repository.rechargeCoinWallet(5000)

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                LiveStudioRoomScreen(
                    roomId = "live_room_host_102",
                    repository = repository,
                    onCloseRoom = {},
                    onOpenUserProfile = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // 1. Launch Co-Host Battle via Setup Sheet
        composeTestRule.onNodeWithTag("live_action_pk_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_start_cohost_battle_button", useUnmergedTree = true)
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        // Dismiss VS Intro overlay to inspect the Battle stage & floating leaderboard
        composeTestRule.onNodeWithTag("start_battle_now_button").performClick()
        composeTestRule.waitForIdle()

        // 2. Verify Floating Battle Leaderboard Overlay is displayed with zero initial gift scores
        composeTestRule.onNodeWithTag("live_battle_floating_leaderboard").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_leaderboard_row_a").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_leaderboard_row_b").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_leaderboard_rank_a").assertTextEquals("👑 #1")
        composeTestRule.onNodeWithTag("live_battle_leaderboard_rank_b").assertTextEquals("#2")
        composeTestRule.onNodeWithTag("live_battle_leaderboard_gift_score_a").assertTextEquals("0 💎")
        composeTestRule.onNodeWithTag("live_battle_leaderboard_gift_score_b").assertTextEquals("0 💎")
        composeTestRule.onNodeWithTag("live_battle_leaderboard_leader_badge").assertTextEquals("⚡ EGALITE • 0 💎")

        // 3. Click quick "+ Kado" button on Contender B's row in the floating leaderboard
        composeTestRule.onNodeWithTag("live_battle_leaderboard_gift_btn_b").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_gift_bottom_sheet").assertIsDisplayed()

        // Select Magic Mic (99 coins) with x5 combo (= 495 coins) and send to Contender B
        composeTestRule.onNodeWithTag("live_gift_item_gift_magic_mic").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_gift_combo_5").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_send_gift_confirm_button").performClick()
        composeTestRule.waitForIdle()

        // 4. Verify Contender B's gift score updated in real-time (0 + 495 = 495) and B overtook #1 rank!
        composeTestRule.onNodeWithTag("live_battle_leaderboard_gift_score_b").assertTextEquals("495 💎")
        composeTestRule.onNodeWithTag("live_battle_leaderboard_gift_score_a").assertTextEquals("0 💎")
        composeTestRule.onNodeWithTag("live_battle_leaderboard_rank_b").assertTextEquals("👑 #1")
        composeTestRule.onNodeWithTag("live_battle_leaderboard_rank_a").assertTextEquals("#2")
        composeTestRule.onNodeWithTag("live_battle_leaderboard_leader_badge").assertTextEquals("👑 @kyle.chen +495 💎")

        // 5. Verify expand/collapse toggle works and preserves live gift scores in compact pill mode
        composeTestRule.onNodeWithTag("live_battle_leaderboard_toggle_expand").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_battle_leaderboard_gift_score_b").assertTextEquals("495 💎")
        composeTestRule.onNodeWithTag("live_battle_leaderboard_gift_score_a").assertTextEquals("0 💎")
    }

    @Test
    fun endOfBattleWinnerScreen_announcesWinnerWithLottieBasedOnFloatingLeaderboardScore() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = PlaspamRepository(context)
        createTestLiveRoom(repository)
        repository.rechargeCoinWallet(5000)

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                LiveStudioRoomScreen(
                    roomId = "live_room_host_102",
                    repository = repository,
                    onCloseRoom = {},
                    onOpenUserProfile = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // 1. Start Co-Host Battle via Setup Sheet
        composeTestRule.onNodeWithTag("live_action_pk_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_start_cohost_battle_button", useUnmergedTree = true)
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        // Dismiss VS Intro overlay
        composeTestRule.onNodeWithTag("start_battle_now_button").performClick()
        composeTestRule.waitForIdle()

        // 2. Send gifts to Contender B (@kyle.chen) via Floating Leaderboard so @kyle.chen leads with 495 💎 vs @nadia.d 0 💎
        composeTestRule.onNodeWithTag("live_battle_leaderboard_gift_btn_b").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_gift_item_gift_magic_mic").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_gift_combo_5").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_send_gift_confirm_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("live_battle_leaderboard_gift_score_b").assertTextEquals("495 💎")
        composeTestRule.onNodeWithTag("live_battle_leaderboard_gift_score_a").assertTextEquals("0 💎")

        // 3. End the Battle via "Fini" button on the Co-Host Battle Stage Arena
        composeTestRule.onNodeWithTag("live_end_cohost_battle_button").performClick()
        composeTestRule.waitForIdle()

        // 4. Verify End-of-Battle Winner Screen appears with Lottie animation and announces @kyle.chen as #1 Winner from Floating Leaderboard
        composeTestRule.onNodeWithTag("live_battle_winner_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_winner_lottie_animation").assertExists()
        composeTestRule.onNodeWithTag("live_battle_winner_announcement_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_winner_banner_text").assertTextEquals("👑 @kyle.chen GENYEN BATTLE LA!")
        composeTestRule.onNodeWithTag("live_battle_winner_username").assertTextEquals("@kyle.chen")
        composeTestRule.onNodeWithTag("live_battle_winner_gift_score").assertTextEquals("495 💎")
        composeTestRule.onNodeWithTag("live_battle_winner_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_runner_up_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_runner_up_username").assertTextEquals("@nadia.d")
        composeTestRule.onNodeWithTag("live_battle_runner_up_gift_score").assertTextEquals("0 💎")
        composeTestRule.onNodeWithTag("live_battle_winner_leaderboard_summary").assertIsDisplayed()

        // 5. Click Rematch ("Revanch Battle") and verify a new battle starts with the VS intro screen
        composeTestRule.onNodeWithTag("live_battle_rematch_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_battle_winner_screen").assertDoesNotExist()
        composeTestRule.onNodeWithTag("live_battle_versus_screen").assertIsDisplayed()

        // Dismiss VS intro, then trigger Winner Screen directly from Floating Leaderboard "🏆 Gayan" pill
        composeTestRule.onNodeWithTag("start_battle_now_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_battle_leaderboard_announce_winner_btn").performClick()
        composeTestRule.waitForIdle()

        // In fresh rematch, @nadia.d leads initial floating leaderboard (0 💎 vs 0 💎)
        composeTestRule.onNodeWithTag("live_battle_winner_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_battle_winner_username").assertTextEquals("@nadia.d")
        composeTestRule.onNodeWithTag("live_battle_winner_gift_score").assertTextEquals("0 💎")

        // 6. Close Winner Screen via "Kontinye Live" button
        composeTestRule.onNodeWithTag("close_battle_winner_screen_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_battle_winner_screen").assertDoesNotExist()
    }
}


