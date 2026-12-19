package com.zoutiw.plaspam

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.messaging.MessagingViewModel
import java.util.UUID
import android.os.Looper
import androidx.compose.runtime.snapshots.Snapshot
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MessagingViewModelTest {

    private lateinit var app: Application
    private lateinit var viewModel: MessagingViewModel

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext<Context>() as Application
        viewModel = MessagingViewModel(app)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    @After
    fun tearDown() {
        Snapshot.sendApplyNotifications()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    private fun uniqueConvId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().take(8)}"

    @Test
    fun drafts_saveLoadAndClear_updateViewModelAndSnapshot() {
        val convId = uniqueConvId("conv_draft")

        assertEquals("", viewModel.getDraft(convId))
        viewModel.saveDraft(convId, "Bonjou zanmi!")
        assertEquals("Bonjou zanmi!", viewModel.getDraft(convId))
        assertEquals("Bonjou zanmi!", viewModel.draftsMap.value[convId])

        val snapshot = viewModel.loadChatDetailSnapshot(convId, "Nadège", defaultMuted = false)
        assertEquals("Bonjou zanmi!", snapshot.draftText)

        viewModel.clearDraft(convId)
        assertEquals("", viewModel.getDraft(convId))
    }

    @Test
    fun favoritesLocksReactionsAndClearAllKeepLocked_persistAccurately() {
        val convId = uniqueConvId("conv_msgs")
        val allIds = listOf("m1", "m2", "m3")

        val (nowFav, favSet) = viewModel.toggleFavoriteMessages(convId, listOf("m1"))
        assertTrue(nowFav)
        assertEquals(setOf("m1"), favSet)

        val (nowLocked, lockedSet) = viewModel.toggleLockMessages(convId, listOf("m2"))
        assertTrue(nowLocked)
        assertEquals(setOf("m2"), lockedSet)

        val singleReaction = viewModel.toggleMessageReaction(convId, "m1", "🔥")
        assertEquals("🔥", singleReaction["m1"])

        val batchReactions = viewModel.applyReactionToMessages(convId, listOf("m2", "m3"), "❤️")
        assertEquals("❤️", batchReactions["m2"])
        assertEquals("❤️", batchReactions["m3"])

        val deletedIds = viewModel.clearAllConversationMessages(
            conversationId = convId,
            allMessageIds = allIds,
            keepLockedMessages = true
        )
        assertTrue("Unlocked m1 should be deleted", "m1" in deletedIds)
        assertFalse("Locked m2 should remain", "m2" in deletedIds)
        assertTrue("Unlocked m3 should be deleted", "m3" in deletedIds)
    }

    @Test
    fun backgroundCustomInfoAndBlockUnblockEverywhere_syncCleanly() {
        val partnerId = uniqueConvId("usr_partner")
        val convId = "conv_$partnerId"
        val partner = User(
            id = partnerId,
            username = "jean_michel",
            name = "Jean Michel",
            avatarUrl = "",
            bio = ""
        )
        val conversation = Conversation(
            id = convId,
            participant = partner,
            lastMessage = "Alo",
            lastTimestamp = 1_000L,
            unreadCount = 2
        )

        viewModel.saveChatBackground(convId, "preset:aurora", applyToAll = false)
        viewModel.setChatBackgroundDoodlesEnabled(convId, false)
        assertEquals("preset:aurora", viewModel.getChatBackground(convId))
        assertFalse(viewModel.getChatBackgroundDoodlesEnabled(convId))

        val savedInfo = viewModel.saveContactNicknameAndNote(convId, "Ti Jean", "Kòlèg travay")
        assertEquals("Ti Jean", savedInfo.customNickname)
        assertEquals("Kòlèg travay", savedInfo.personalNote)
        assertEquals("Ti Jean", viewModel.getContactCustomInfo(convId).effectiveDisplayName("Jean Michel"))

        val toggledBlock = viewModel.toggleBlockContact(convId)
        assertTrue(toggledBlock.isBlocked)
        viewModel.syncBlockUserToAccount(partner, isNowBlocked = true)

        viewModel.unblockUserEverywhere(partnerId, listOf(conversation))
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertFalse(viewModel.getContactCustomInfo(convId).isBlocked)
    }

    @Test
    fun deleteAndRestoreConversation_andMarkRead_updateState() {
        val convId = uniqueConvId("conv_lifecycle")
        val partner = User(id = uniqueConvId("u"), username = "claire_ht", name = "Claire", avatarUrl = "", bio = "")
        val conv = Conversation(
            id = convId,
            participant = partner,
            lastMessage = "Sak pase",
            lastTimestamp = 2_000L,
            unreadCount = 3
        )

        viewModel.markConversationRead(convId)
        val afterRead = viewModel.applyReadState(listOf(conv))
        assertEquals(0, afterRead.first().unreadCount)

        viewModel.deleteEntireConversation(convId, listOf("m_a"), resetCustomBackground = true)
        assertTrue(convId in ChatDraftLocalStore.getDeletedConversationIds(app))

        viewModel.restoreDeletedConversation(convId)
        assertFalse(convId in ChatDraftLocalStore.getDeletedConversationIds(app))
    }
}
