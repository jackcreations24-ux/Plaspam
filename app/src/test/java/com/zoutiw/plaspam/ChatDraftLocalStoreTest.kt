package com.zoutiw.plaspam

import android.content.Context
import androidx.compose.runtime.snapshots.Snapshot
import androidx.test.core.app.ApplicationProvider
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ChatDraftLocalStoreTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        // Clean any residual test state
        ChatDraftLocalStore.clearDraft(context, "conv_1")
        ChatDraftLocalStore.clearDraft(context, "conv_2")
    }

    @After
    fun tearDown() {
        Snapshot.sendApplyNotifications()
    }

    @Test
    fun testSaveAndRetrieveDraft() {
        val draftText = "Bonjou, m ap voye dokiman an pita!"
        ChatDraftLocalStore.saveDraft(context, "conv_1", draftText)

        assertTrue(ChatDraftLocalStore.hasDraft(context, "conv_1"))
        assertEquals(draftText, ChatDraftLocalStore.getDraft(context, "conv_1"))
    }

    @Test
    fun testDistinctDraftsPerConversation() {
        ChatDraftLocalStore.saveDraft(context, "conv_1", "Mesaj pou Sarah")
        ChatDraftLocalStore.saveDraft(context, "conv_2", "Mesaj pou Alex")

        assertEquals("Mesaj pou Sarah", ChatDraftLocalStore.getDraft(context, "conv_1"))
        assertEquals("Mesaj pou Alex", ChatDraftLocalStore.getDraft(context, "conv_2"))
    }

    @Test
    fun testClearDraftOnSendOrEmpty() {
        ChatDraftLocalStore.saveDraft(context, "conv_1", "Mesaj ki pral voye")
        assertTrue(ChatDraftLocalStore.hasDraft(context, "conv_1"))

        // When message is sent or cleared
        ChatDraftLocalStore.clearDraft(context, "conv_1")

        assertFalse(ChatDraftLocalStore.hasDraft(context, "conv_1"))
        assertEquals("", ChatDraftLocalStore.getDraft(context, "conv_1"))
    }

    @Test
    fun testSavingEmptyTextClearsDraftAutomatically() {
        ChatDraftLocalStore.saveDraft(context, "conv_1", "Tèks tanporè")
        assertTrue(ChatDraftLocalStore.hasDraft(context, "conv_1"))

        ChatDraftLocalStore.saveDraft(context, "conv_1", "")
        assertFalse(ChatDraftLocalStore.hasDraft(context, "conv_1"))
        assertEquals("", ChatDraftLocalStore.getDraft(context, "conv_1"))
    }

    @Test
    fun testSaveAndRetrieveVoiceDraft() {
        val dummyFile = java.io.File(context.cacheDir, "test_voice_1.wav").apply {
            writeBytes(ByteArray(100) { 1 })
        }
        val voiceData = com.zoutiw.plaspam.data.local.VoiceDraftData(
            filePath = dummyFile.absolutePath,
            durationMs = 4500L,
            isViewOnce = true,
            effect = "ECHO",
            waveform = listOf(0.2f, 0.5f, 0.8f, 0.3f)
        )

        ChatDraftLocalStore.saveVoiceDraft(context, "conv_1", voiceData)

        assertTrue(ChatDraftLocalStore.hasVoiceDraft(context, "conv_1"))
        val retrieved = ChatDraftLocalStore.getVoiceDraft(context, "conv_1")
        org.junit.Assert.assertNotNull(retrieved)
        assertEquals(dummyFile.absolutePath, retrieved?.filePath)
        assertEquals(4500L, retrieved?.durationMs)
        assertEquals(true, retrieved?.isViewOnce)
        assertEquals("ECHO", retrieved?.effect)
        assertEquals(listOf(0.2f, 0.5f, 0.8f, 0.3f), retrieved?.waveform)
    }

    @Test
    fun testDistinctVoiceDraftsPerConversation() {
        val dummyFile1 = java.io.File(context.cacheDir, "test_voice_conv1.wav").apply {
            writeBytes(ByteArray(100) { 1 })
        }
        val dummyFile2 = java.io.File(context.cacheDir, "test_voice_conv2.wav").apply {
            writeBytes(ByteArray(100) { 2 })
        }

        ChatDraftLocalStore.saveVoiceDraft(
            context,
            "conv_1",
            com.zoutiw.plaspam.data.local.VoiceDraftData(dummyFile1.absolutePath, 3000L)
        )
        ChatDraftLocalStore.saveVoiceDraft(
            context,
            "conv_2",
            com.zoutiw.plaspam.data.local.VoiceDraftData(dummyFile2.absolutePath, 7000L)
        )

        assertEquals(3000L, ChatDraftLocalStore.getVoiceDraft(context, "conv_1")?.durationMs)
        assertEquals(7000L, ChatDraftLocalStore.getVoiceDraft(context, "conv_2")?.durationMs)
    }

    @Test
    fun testClearVoiceDraftDeletesFileWhenRequested() {
        val dummyFile = java.io.File(context.cacheDir, "test_voice_to_delete.wav").apply {
            writeBytes(ByteArray(100) { 5 })
        }
        assertTrue(dummyFile.exists())

        ChatDraftLocalStore.saveVoiceDraft(
            context,
            "conv_1",
            com.zoutiw.plaspam.data.local.VoiceDraftData(dummyFile.absolutePath, 5000L)
        )
        assertTrue(ChatDraftLocalStore.hasVoiceDraft(context, "conv_1"))

        ChatDraftLocalStore.clearVoiceDraft(context, "conv_1", deleteFile = true)
        assertFalse(ChatDraftLocalStore.hasVoiceDraft(context, "conv_1"))
        assertFalse(dummyFile.exists())
    }
}
