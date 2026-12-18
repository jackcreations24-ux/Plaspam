package com.zoutiw.plaspam

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.repository.PlaspamRepository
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
@Config(sdk = [34])
class PlaspamRepositoryRobolectricTest {

    private lateinit var repository: PlaspamRepository
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext<Context>()
        repository = PlaspamRepository(context)
    }

    @org.junit.After
    fun tearDown() {
        repository.close()
        runCatching {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
        }
    }

    @Test
    fun testCurrentUserProfileState() {
        val user = repository.currentUser.value
        assertNotNull(user)
        assertEquals("usr_guest", user.id)
        assertEquals("itilizate", user.username)
        assertEquals("Itilizatè Plaspam", user.name)
        assertFalse(user.isVerified)
        assertEquals(0, user.followersCount)
        assertTrue(user.interests.isEmpty())
    }

    @Test
    fun testPostUsefulIdeaCreation() = runBlocking {
        repository.postUsefulIdea(
            title = "Test AI Strategy",
            content = "This is a tested automated insight on AI monetization"
        )
        val statuses = repository.statusesFlow.first { list ->
            list.any { it.title == "Test AI Strategy" }
        }
        val created = statuses.find { it.title == "Test AI Strategy" }
        assertNotNull(created)
        assertEquals("itilizate", created?.author?.username)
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
        val createdPostId = repository.createGeneralPost(
            title = "Pòs Tès Reyèl",
            content = "Kontni kreyatè sou Plaspam san fo done",
            mediaUrl = "",
            type = PostType.TEXT,
            tags = listOf("Plaspam")
        )
        val postsInitial = repository.postsFlow.first { list -> list.any { it.id == createdPostId } }
        val targetPost = postsInitial.first { it.id == createdPostId }

        // Test Like
        repository.toggleLike(targetPost.id, currentLiked = false, currentCount = targetPost.likesCount)
        val postsAfterLike = repository.postsFlow.first { list -> list.any { it.id == targetPost.id && it.isLiked } }
        val likedPost = postsAfterLike.first { it.id == targetPost.id }
        assertTrue(likedPost.isLiked)
        assertEquals(targetPost.likesCount + 1, likedPost.likesCount)

        // Test Save
        repository.toggleSave(targetPost.id, currentSaved = false)
        val postsAfterSave = repository.postsFlow.first { list -> list.any { it.id == targetPost.id && it.isSaved } }
        val savedPost = postsAfterSave.first { it.id == targetPost.id }
        assertTrue(savedPost.isSaved)
    }

    @Test
    fun testColoredBackgroundTextPostStylePersistenceAndStatusSync() = runBlocking {
        val encodedMediaUrl = com.zoutiw.plaspam.ui.components.encodeStudioTextPostMediaUrl(
            presetId = "gold",
            fontIndex = 3,
            isItalic = true,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        val parsed = com.zoutiw.plaspam.ui.components.parseStudioTextPostStyle(encodedMediaUrl)
        assertNotNull(parsed)
        assertTrue(parsed!!.hasColoredBg)
        assertEquals("gold", parsed.preset.id)
        assertEquals(3, parsed.fontIndex)
        assertTrue(parsed.isItalic)
        assertEquals(androidx.compose.ui.text.style.TextAlign.Center, parsed.textAlign)

        val postId = repository.createGeneralPost(
            title = "",
            content = "Bèl panse enstriktif avèk background Royal Gold!",
            mediaUrl = encodedMediaUrl,
            type = PostType.TEXT,
            tags = listOf("Plaspam", "TiPanseEnstriktif")
        )
        val posts = repository.postsFlow.first { list -> list.any { it.id == postId } }
        val createdPost = posts.first { it.id == postId }
        assertEquals(PostType.TEXT, createdPost.type)
        assertEquals(encodedMediaUrl, createdPost.mediaUrl)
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
        assertEquals("usr_guest", sentMessage?.senderId)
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
    fun testMarkConversationAsReadClearsUnreadCountAndTracksTimestamp() = runBlocking {
        val conversationId = "conv_read_receipt_test"
        repository.sendMessage(
            conversationId = conversationId,
            text = "Mesaj pou teste state lekti konvèsasyon an",
            isOutgoing = true
        )
        repository.markConversationAsRead(conversationId)
        assertTrue(conversationId in com.zoutiw.plaspam.data.local.PlaspamChatStateStore.readConversationState)

        // Newer incoming timestamp must re-open unread count instead of keeping stale read suppression
        val readAt = com.zoutiw.plaspam.data.local.PlaspamChatStateStore.readConversationTimestamps[conversationId] ?: 0L
        val olderConv = com.zoutiw.plaspam.data.model.Conversation(
            id = conversationId,
            participant = com.zoutiw.plaspam.data.model.User("u2", "user2", "User 2", "", ""),
            lastMessage = "Ansyen mesaj",
            lastTimestamp = readAt - 100L,
            unreadCount = 2
        )
        val newerConv = olderConv.copy(
            lastMessage = "Nouvo mesaj ki fèk rive",
            lastTimestamp = readAt + 500L,
            unreadCount = 1
        )
        assertEquals(0, com.zoutiw.plaspam.data.local.PlaspamChatStateStore.applyReadState(listOf(olderConv)).first().unreadCount)
        assertEquals(1, com.zoutiw.plaspam.data.local.PlaspamChatStateStore.applyReadState(listOf(newerConv)).first().unreadCount)
    }

    @Test
    fun testPrivateChatChangeBackgroundPersistenceAndPresets() {
        val conv1 = "conv_bg_test_1"
        val conv2 = "conv_bg_test_2"

        // 1. Default background is preset:default with doodles enabled
        repository.resetChatBackground(conv1)
        assertEquals("preset:default", repository.getChatBackground(conv1))
        assertTrue(repository.getChatBackgroundDoodlesEnabled(conv1))

        // 2. Select Royal Gold preset for conv1 and verify harmonized bubble palette
        repository.saveChatBackground(conv1, "preset:royal_gold")
        assertEquals("preset:royal_gold", repository.getChatBackground(conv1))
        val resolvedPreset = com.zoutiw.plaspam.ui.components.resolveChatBackgroundPreset(repository.getChatBackground(conv1))
        assertEquals("royal_gold", resolvedPreset.id)
        assertEquals("Lò Wayal", resolvedPreset.label)
        assertTrue(resolvedPreset.isDark)
        assertTrue(resolvedPreset.outgoingBubbleColors.isNotEmpty())
        assertTrue(resolvedPreset.incomingBubbleColors.isNotEmpty())

        // Verify all presets have harmonized outgoing and incoming bubble palettes
        com.zoutiw.plaspam.ui.components.ChatBackgroundPresets.forEach { preset ->
            assertTrue(preset.outgoingBubbleColors.size >= 2)
            assertTrue(preset.incomingBubbleColors.size >= 2)
            assertTrue(preset.outgoingBorderColors.isNotEmpty())
            assertTrue(preset.incomingBorderColors.isNotEmpty())
        }

        // 3. Toggle doodles off for conv1
        repository.setChatBackgroundDoodlesEnabled(conv1, false)
        assertFalse(repository.getChatBackgroundDoodlesEnabled(conv1))

        // 4. Custom gallery image background spec resolves to harmonized dark-glass bubble palette
        val customImgSpec = "image:file:///data/user/0/com.zoutiw.plaspam/files/chat_bg_custom.jpg"
        repository.saveChatBackground(conv1, customImgSpec)
        assertEquals(customImgSpec, repository.getChatBackground(conv1))
        assertTrue(com.zoutiw.plaspam.ui.components.isCustomImageChatBackground(customImgSpec))
        assertEquals(
            "file:///data/user/0/com.zoutiw.plaspam/files/chat_bg_custom.jpg",
            com.zoutiw.plaspam.ui.components.extractCustomImageUriFromChatBackground(customImgSpec)
        )
        val customResolvedPreset = com.zoutiw.plaspam.ui.components.resolveChatBackgroundPreset(customImgSpec)
        assertTrue(customResolvedPreset.isDark)

        // 5. Apply background to all chats
        repository.saveChatBackground(conv1, "preset:midnight_blue", applyToAllChats = true)
        assertEquals("preset:midnight_blue", repository.getChatBackground(conv1))
        assertEquals("preset:midnight_blue", repository.getChatBackground(conv2))

        // 6. Reset conv1 back to default
        repository.saveChatBackground(conv1, "preset:default", applyToAllChats = true)
        repository.resetChatBackground(conv1)
        assertEquals("preset:default", repository.getChatBackground(conv1))
    }

    @Test
    fun testPrivateChatMessageSearchExtractionAndHighlighting() {
        val textMsg = com.zoutiw.plaspam.data.model.Message(
            id = "msg_search_1",
            conversationId = "conv_1",
            senderId = "usr_1",
            text = "[reply_media:IMAGE|https://example.com/pic.jpg]Wi Sarah! Watch Mode la vrèman pwòp [3d:love_ruby_red_heart_001]",
            timestamp = 1000L,
            isOutgoing = true
        )
        val extractedText = com.zoutiw.plaspam.ui.screens.extractSearchableMessageText(textMsg)
        assertTrue(extractedText.contains("Watch Mode", ignoreCase = true))
        assertFalse(extractedText.contains("reply_media"))
        assertFalse(extractedText.contains("3d:"))

        val docMsg = com.zoutiw.plaspam.data.model.Message(
            id = "msg_search_2",
            conversationId = "conv_1",
            senderId = "usr_1",
            text = "Achitekti_Plaspam.pdf|2.4 MB|application/pdf",
            mediaType = "DOCUMENT",
            timestamp = 2000L,
            isOutgoing = false
        )
        val extractedDoc = com.zoutiw.plaspam.ui.screens.extractSearchableMessageText(docMsg)
        assertTrue(extractedDoc.contains("Achitekti_Plaspam.pdf", ignoreCase = true))

        val highlighted = com.zoutiw.plaspam.ui.screens.buildSearchHighlightedAnnotatedString(
            text = "Wi Sarah! Watch Mode la vrèman pwòp.",
            query = "watch mode"
        )
        assertEquals("Wi Sarah! Watch Mode la vrèman pwòp.", highlighted.text)
        assertTrue(highlighted.spanStyles.isNotEmpty())
        val firstSpan = highlighted.spanStyles.first()
        assertEquals("Watch Mode", highlighted.text.substring(firstSpan.start, firstSpan.end))
    }

    @Test
    fun testLongPressForwardShareReplyFavoriteLockAndDeletePersistence() = runBlocking {
        val convId = "conv_long_press_actions"
        val msgId = "msg_action_001"

        // 1. Test Forwarded Message Prefix Encoding & Extraction (maintaining original text styling, media, and background spec)
        val originalText = "Super! M ap tann kòd sous la avèk enpasyans [3d:love_ruby_red_heart_001]"
        val encodedFwd = com.zoutiw.plaspam.ui.components.encodeForwardedMessagePrefix(
            bgSpec = "preset:royal_gold",
            originalSenderName = "Sarah Jean-Louis",
            text = originalText
        )
        val (fwdMeta, extractedBody) = com.zoutiw.plaspam.ui.components.extractForwardedMessagePrefix(encodedFwd)
        assertNotNull(fwdMeta)
        assertEquals("preset:royal_gold", fwdMeta!!.bgSpec)
        assertEquals("Sarah Jean-Louis", fwdMeta.originalSenderName)
        assertEquals(originalText, extractedBody)

        // Verify search text extraction strips the forward prefix cleanly
        val forwardedMsg = com.zoutiw.plaspam.data.model.Message(
            id = "msg_fwd_1",
            conversationId = convId,
            senderId = "usr_guest",
            text = encodedFwd,
            mediaUrl = "https://cdn.plaspam.app/media/team.jpg",
            mediaType = "IMAGE",
            timestamp = 3000L,
            isOutgoing = true
        )
        val searchableFwd = com.zoutiw.plaspam.ui.screens.extractSearchableMessageText(forwardedMsg)
        assertTrue(searchableFwd.contains("kòd sous", ignoreCase = true))
        assertFalse(searchableFwd.contains("fwd_meta"))

        // 2. Test Quoted Reply Prefix Encoding & Extraction
        val encodedQuote = com.zoutiw.plaspam.ui.components.encodeQuotedReplyPrefix(
            messageId = msgId,
            senderName = "Sarah Jean-Louis",
            snippet = "Mèsi pou fidbak la sou videyo Watch Mode a!",
            text = "Mèsi anpil Sarah!"
        )
        val (quoteMeta, quoteBody) = com.zoutiw.plaspam.ui.components.extractQuotedReplyPrefix(encodedQuote)
        assertNotNull(quoteMeta)
        assertEquals(msgId, quoteMeta!!.messageId)
        assertEquals("Sarah Jean-Louis", quoteMeta.senderName)
        assertEquals("Mèsi pou fidbak la sou videyo Watch Mode a!", quoteMeta.snippet)
        assertEquals("Mèsi anpil Sarah!", quoteBody)

        // 3. Test Favorite, Lock, and Delete Persistence in ChatDraftLocalStore
        val isNowFav = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.toggleFavoriteMessage(context, convId, msgId)
        assertTrue(isNowFav)
        assertTrue(msgId in com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getFavoriteMessageIds(context, convId))

        val isNowUnfav = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.toggleFavoriteMessage(context, convId, msgId)
        assertFalse(isNowUnfav)
        assertFalse(msgId in com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getFavoriteMessageIds(context, convId))

        val isNowLocked = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.toggleLockMessage(context, convId, msgId)
        assertTrue(isNowLocked)
        assertTrue(msgId in com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getLockedMessageIds(context, convId))

        com.zoutiw.plaspam.data.local.ChatDraftLocalStore.markMessageDeleted(context, convId, "msg_deleted_99")
        assertTrue("msg_deleted_99" in com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getDeletedMessageIds(context, convId))
    }

    @Test
    fun testMessageReactionsMultiSelectionAndClearAllConversationMessages() = runBlocking {
        val convId = "conv_reactions_multiselect_clear"
        val msgIds = listOf("msg_r1", "msg_r2", "msg_r3")

        // 1. Test 3D Emoji Library Message Reactions on single & multiple selected messages
        val emojiRepo = com.zoutiw.plaspam.data.repository.EmojiRepository.getInstance(context)
        val resolved3DHeart = com.zoutiw.plaspam.ui.components.resolve3DReactionEmojiItem("love_ruby_red_heart_001", emojiRepo)
        assertTrue(resolved3DHeart.filePath.startsWith("emojis/"))

        val setSingle = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.toggleMessageReaction(
            context = context,
            conversationId = convId,
            messageId = "msg_r1",
            emoji = "love_ruby_red_heart_001"
        )
        assertEquals("love_ruby_red_heart_001", setSingle)
        assertEquals("love_ruby_red_heart_001", com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getMessageReactions(context, convId)["msg_r1"])

        // Toggle same reaction removes it
        val removedSingle = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.toggleMessageReaction(
            context = context,
            conversationId = convId,
            messageId = "msg_r1",
            emoji = "love_ruby_red_heart_001"
        )
        assertEquals(null, removedSingle)
        assertFalse("msg_r1" in com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getMessageReactions(context, convId))

        // Apply 3D reaction to multiple selected messages at once
        val multiReactions = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.applyReactionToMessages(
            context = context,
            conversationId = convId,
            messageIds = listOf("msg_r1", "msg_r2"),
            emoji = "entertainment_blazing_hype_fire_002"
        )
        assertEquals("entertainment_blazing_hype_fire_002", multiReactions["msg_r1"])
        assertEquals("entertainment_blazing_hype_fire_002", multiReactions["msg_r2"])

        // 2. Test Multi-Message Favorite & Lock
        val multiFav = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.toggleFavoriteMessages(
            context = context,
            conversationId = convId,
            messageIds = listOf("msg_r1", "msg_r2")
        )
        assertTrue(multiFav)
        val favSet = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getFavoriteMessageIds(context, convId)
        assertTrue("msg_r1" in favSet && "msg_r2" in favSet)

        // Lock msg_r3 so we can verify Clear All Messages with keepLockedMessages = true & false
        val lockedR3 = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.toggleLockMessages(
            context = context,
            conversationId = convId,
            messageIds = listOf("msg_r3")
        )
        assertTrue(lockedR3)
        assertTrue("msg_r3" in com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getLockedMessageIds(context, convId))

        // 3. Test Clear All Conversation Messages (preserving locked messages first)
        val deletedPreservingLocked = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.clearAllConversationMessages(
            context = context,
            conversationId = convId,
            allMessageIds = msgIds,
            keepLockedMessages = true
        )
        assertTrue("msg_r1" in deletedPreservingLocked)
        assertTrue("msg_r2" in deletedPreservingLocked)
        assertFalse("msg_r3" in deletedPreservingLocked)

        // Clear All Conversation Messages completely (keepLockedMessages = false)
        val deletedAll = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.clearAllConversationMessages(
            context = context,
            conversationId = convId,
            allMessageIds = msgIds,
            keepLockedMessages = false
        )
        assertTrue(msgIds.all { it in deletedAll })
        assertTrue(com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getLockedMessageIds(context, convId).isEmpty())
    }

    @Test
    fun testMuteNotificationsSynchronizedWithPhoneSettings() = runBlocking {
        val convId = "conv_mute_phone_sync_test"
        val partnerName = "Sarah Jean-Louis"

        // 1. Initially unmuted
        val initialConfig = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getConversationMuteConfig(context, convId)
        assertFalse(initialConfig.isCurrentlyActive())

        // 2. Mute for 8 hours with silent visual notification = false
        val muted8h = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.muteConversationForDuration(
            context = context,
            conversationId = convId,
            conversationTitle = partnerName,
            durationCode = "8H",
            showSilentVisualNotification = false,
            vibrateEnabled = false
        )
        assertTrue(muted8h.isCurrentlyActive())
        assertEquals("8H", muted8h.durationCode)
        assertFalse(muted8h.showSilentVisualNotification)

        // Verify Android NotificationChannel was created & synchronized with silent sound
        val notificationManager =
            context.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val channelId = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getChannelIdForConversation(convId)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = notificationManager.getNotificationChannel(channelId)
            assertNotNull(channel)
            assertEquals(null, channel.sound)
        }

        // Verify incoming notification is suppressed when showSilentVisualNotification is false
        val dispatchedWhileSilent = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.dispatchIncomingChatNotificationIfAllowed(
            context = context,
            conversationId = convId,
            senderName = partnerName,
            messagePreview = "Mesaj pandan chat la an silans"
        )
        assertFalse(dispatchedWhileSilent)

        // 3. Verify PhoneNotificationSyncState reflects muted state
        val phoneSyncMuted = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getPhoneNotificationSyncState(
            context = context,
            conversationId = convId,
            conversationTitle = partnerName
        )
        assertTrue(phoneSyncMuted.isConversationMuted)
        assertTrue(phoneSyncMuted.effectiveMuted)

        // 4. Unmute conversation and verify OS NotificationChannel restores IMPORTANCE_HIGH
        val unmuted = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.unmuteConversation(
            context = context,
            conversationId = convId,
            conversationTitle = partnerName
        )
        assertFalse(unmuted.isCurrentlyActive())
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val activeChannelId = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getChannelIdForConversation(convId)
            val activeChannel = notificationManager.getNotificationChannel(activeChannelId)
            assertNotNull(activeChannel)
            assertEquals(android.app.NotificationManager.IMPORTANCE_HIGH, activeChannel.importance)
        }
    }

    @Test
    fun testContactInfoAndDeleteConversationPersistence() = runBlocking {
        val convId = "conv_contact_info_delete_test"
        val defaultName = "Sarah Jean-Louis"

        // 1. Default Contact Info
        val initialInfo = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getContactCustomInfo(context, convId)
        assertEquals("", initialInfo.customNickname)
        assertEquals("", initialInfo.personalNote)
        assertFalse(initialInfo.isBlocked)
        assertEquals(defaultName, initialInfo.effectiveDisplayName(defaultName))

        // 2. Save custom nickname and personal note
        val updatedInfo = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.saveContactNicknameAndNote(
            context = context,
            conversationId = convId,
            customNickname = "Sarah Achitèk VIP",
            personalNote = " Lidè ekip videyo Watch Mode Plaspam "
        )
        assertEquals("Sarah Achitèk VIP", updatedInfo.customNickname)
        assertEquals("Lidè ekip videyo Watch Mode Plaspam", updatedInfo.personalNote)
        assertEquals("Sarah Achitèk VIP", updatedInfo.effectiveDisplayName(defaultName))

        // 3. Toggle Block / Unblock Contact
        val blockedInfo = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.toggleBlockContact(context, convId)
        assertTrue(blockedInfo.isBlocked)
        val unblockedInfo = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.toggleBlockContact(context, convId)
        assertFalse(unblockedInfo.isBlocked)

        // 4. Populate conversation state (draft, favorite, reaction) then delete entire conversation
        com.zoutiw.plaspam.data.local.ChatDraftLocalStore.saveDraft(context, convId, "Brouyon mesaj anvan efasman")
        com.zoutiw.plaspam.data.local.ChatDraftLocalStore.toggleFavoriteMessage(context, convId, "m_1")
        com.zoutiw.plaspam.data.local.ChatDraftLocalStore.toggleMessageReaction(context, convId, "m_1", "[3d:love_ruby_red_heart_001]")
        assertFalse(com.zoutiw.plaspam.data.local.ChatDraftLocalStore.isConversationDeleted(context, convId))

        val deletedConvs = com.zoutiw.plaspam.data.local.ChatDraftLocalStore.deleteEntireConversation(
            context = context,
            conversationId = convId,
            allMessageIds = listOf("m_1", "m_2"),
            resetCustomBackground = true
        )
        assertTrue(convId in deletedConvs)
        assertTrue(com.zoutiw.plaspam.data.local.ChatDraftLocalStore.isConversationDeleted(context, convId))
        assertEquals("", com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getDraft(context, convId))
        assertTrue(com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getFavoriteMessageIds(context, convId).isEmpty())
        assertTrue(com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getMessageReactions(context, convId).isEmpty())
        assertEquals(setOf("m_1", "m_2"), com.zoutiw.plaspam.data.local.ChatDraftLocalStore.getDeletedMessageIds(context, convId))

        // 5. Restore deleted conversation when starting a new chat with that contact
        com.zoutiw.plaspam.data.local.ChatDraftLocalStore.restoreDeletedConversation(context, convId)
        assertFalse(com.zoutiw.plaspam.data.local.ChatDraftLocalStore.isConversationDeleted(context, convId))
    }

    @Test
    fun testOutgoingMessageStaysSentLocallyWithoutFakeDeliveryOrReadSimulations() = runBlocking {
        val convId = "conv_real_messaging_test_101"

        repository.sendMessage(
            conversationId = convId,
            text = "Bonjou, èske w la?",
            isOutgoing = true
        )

        val msgsAfterSend = repository.getMessages(convId).first()
        val sentMsg = msgsAfterSend.find { it.text == "Bonjou, èske w la?" }
        assertNotNull(sentMsg)
        // Without a remote Firestore DELIVERED or READ acknowledgment, status must stay SENT (never fake-promoted)
        assertEquals(com.zoutiw.plaspam.data.model.MessageStatus.SENT, sentMsg?.status)

        kotlinx.coroutines.delay(500)
        val msgsLater = repository.getMessages(convId).first()
        assertEquals(
            com.zoutiw.plaspam.data.model.MessageStatus.SENT,
            msgsLater.find { it.text == "Bonjou, èske w la?" }?.status
        )

        // Calling retryMessage updates status cleanly back to SENT when committed locally
        repository.retryMessage(sentMsg!!.id, convId)
        val msgsAfterRetry = repository.getMessages(convId).first()
        assertEquals(
            com.zoutiw.plaspam.data.model.MessageStatus.SENT,
            msgsAfterRetry.find { it.id == sentMsg.id }?.status
        )
    }

    @Test
    fun testUnifiedFollowSystemSyncsFeedPostsConversationsAndFollowingCount() = runBlocking {
        val authorId = "creator_follow_test_1"
        val partner = com.zoutiw.plaspam.data.model.User(
            id = authorId,
            username = "kreyate_reyel",
            name = "Kreyatè Reyèl",
            avatarUrl = "",
            bio = "Kreyatè Plaspam"
        )
        repository.ensureDirectConversation(partner, "Alo!")

        // Follow author
        repository.toggleFollowAuthor(authorId, currentFollowing = false)
        kotlinx.coroutines.delay(150)

        assertTrue(repository.currentUser.value.followingCount >= 1)
        val convAfterFollow = repository.conversationsFlow.value.find { it.participant.id == authorId }
        assertTrue(convAfterFollow?.participant?.isFollowing == true)

        // Unfollow author
        repository.toggleFollowAuthor(authorId, currentFollowing = true)
        kotlinx.coroutines.delay(150)

        assertEquals(0, repository.currentUser.value.followingCount)
        val convAfterUnfollow = repository.conversationsFlow.value.find { it.participant.id == authorId }
        assertFalse(convAfterUnfollow?.participant?.isFollowing == true)
    }

    @Test
    fun testStatusLikesReactionsAndCommentsPersistInRealRepository() = runBlocking {
        repository.postUsefulIdea(
            title = "Ide Estati Reyèl",
            content = "Tès reyaksyon ak kòmantè estati san done fiktif."
        )
        val status = repository.statusesFlow
            .first { list -> list.any { it.title == "Ide Estati Reyèl" } }
            .first { it.title == "Ide Estati Reyèl" }
        assertEquals(0, status.likesCount)
        assertEquals("", status.latestReactionId ?: "")

        // Like status
        repository.toggleStatusLike(status.id)
        val likedStatus = repository.statusesFlow
            .first { list -> list.any { it.id == status.id && it.isLikedByMe && it.likesCount == 1 } }
            .first { it.id == status.id }
        assertTrue(likedStatus.isLikedByMe)
        assertEquals(1, likedStatus.likesCount)

        // React with 3D emoji
        repository.reactToStatus(status.id, "entertainment_blazing_hype_fire_002")
        val reactedStatus = repository.statusesFlow
            .first { list ->
                list.any {
                    it.id == status.id &&
                        it.myReactionId == "entertainment_blazing_hype_fire_002" &&
                        it.reactionsCount == 1
                }
            }
            .first { it.id == status.id }
        assertEquals("entertainment_blazing_hype_fire_002", reactedStatus.myReactionId)
        assertEquals("entertainment_blazing_hype_fire_002", reactedStatus.latestReactionId)
        assertEquals(1, reactedStatus.reactionsCount)

        // Add real comment to status
        repository.addComment(status.id, "Gwo ide toutbon!")
        val commentsMap = repository.commentsFlow.first { map ->
            map[status.id]?.any { it.text == "Gwo ide toutbon!" } == true
        }
        val statusComments = commentsMap[status.id].orEmpty()
        assertTrue(statusComments.any { it.text == "Gwo ide toutbon!" })
    }
}
