package com.gwowapp

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.gwowapp.data.model.PostType
import com.gwowapp.data.repository.GwowRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GwowRepositoryRobolectricTest {

    private lateinit var repository: GwowRepository
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext<Context>()
        repository = GwowRepository(context)
    }

    @Test
    fun testCurrentUserProfileState() {
        val user = repository.currentUser.value
        assertNotNull(user)
        assertEquals("usr_current_8921", user.id)
        assertEquals("alex.gwow", user.username)
        assertTrue(user.isVerified)
        assertTrue(user.interests.contains("Teknoloji"))
    }

    @Test
    fun testPostUsefulIdeaCreation() = runBlocking {
        repository.postUsefulIdea(
            title = "Test AI Strategy",
            content = "This is a tested automated insight on AI monetization"
        )
        val statuses = repository.statusesFlow.value
        val created = statuses.find { it.title == "Test AI Strategy" }
        assertNotNull(created)
        assertEquals("alex.gwow", created?.author?.username)
    }

    @Test
    fun testCreateKnowledgePost() = runBlocking {
        repository.createKnowledgePost(
            title = "Kou AI Monetization",
            content = "Gid konplè pou monetize aplikasyon ak AI",
            priceUsd = 19.99,
            resourceType = "Gid PDF & Videyo",
            tags = listOf("AI", "Biznis")
        )
        val posts = repository.postsFlow.first()
        val created = posts.find { it.title == "Kou AI Monetization" }
        assertNotNull(created)
        assertEquals(PostType.KNOWLEDGE, created?.type)
        assertEquals(19.99, created?.priceUsd ?: 0.0, 0.01)
    }

    @Test
    fun testToggleLikeAndSavePost() = runBlocking {
        val postsInitial = repository.postsFlow.first()
        val targetPost = postsInitial.firstOrNull() ?: return@runBlocking

        // Test Like
        repository.toggleLike(targetPost.id, currentLiked = false, currentCount = targetPost.likesCount)
        val postsAfterLike = repository.postsFlow.first()
        val likedPost = postsAfterLike.first { it.id == targetPost.id }
        assertTrue(likedPost.isLiked)
        assertEquals(targetPost.likesCount + 1, likedPost.likesCount)

        // Test Save
        repository.toggleSave(targetPost.id, currentSaved = false)
        val postsAfterSave = repository.postsFlow.first()
        val savedPost = postsAfterSave.first { it.id == targetPost.id }
        assertTrue(savedPost.isSaved)
    }

    @Test
    fun testSendMessageToConversation() = runBlocking {
        val conversationId = "conv_test_123"
        repository.sendMessage(
            conversationId = conversationId,
            text = "Bonjou soti nan tès otomatize a!"
        )
        val messages = repository.getMessages(conversationId).first()
        assertFalse(messages.isEmpty())
        val sentMessage = messages.find { it.text == "Bonjou soti nan tès otomatize a!" }
        assertNotNull(sentMessage)
        assertEquals("usr_current_8921", sentMessage?.senderId)
        assertTrue(sentMessage?.isOutgoing == true)
    }

    @Test
    fun testReceiveIncomingMessageInConversation() = runBlocking {
        val conversationId = "conv_test_incoming"
        repository.sendMessage(
            conversationId = conversationId,
            text = "Bonjou! Sa se yon repons otomatik antre.",
            isOutgoing = false
        )
        val messages = repository.getMessages(conversationId).first()
        val incomingMsg = messages.find { it.text == "Bonjou! Sa se yon repons otomatik antre." }
        assertNotNull(incomingMsg)
        assertFalse(incomingMsg!!.isOutgoing)
        assertEquals("usr_partner_conv_test_incoming", incomingMsg.senderId)
    }

    @Test
    fun testReadReceiptSystemMarksMessagesAsReadWhenSeen() = runBlocking {
        val conversationId = "conv_read_receipt_test"
        repository.sendMessage(
            conversationId = conversationId,
            text = "Mesaj pou teste double-check read receipt",
            isOutgoing = true
        )
        // Mark conversation as read when seen by recipient
        repository.markConversationAsRead(conversationId)
        val messages = repository.getMessages(conversationId).first()
        val msg = messages.find { it.text == "Mesaj pou teste double-check read receipt" }
        assertNotNull(msg)
        assertEquals(com.gwowapp.data.model.MessageStatus.READ, msg?.status)
    }
}
