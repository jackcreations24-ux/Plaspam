package com.zoutiw.plaspam.data.repository

import com.zoutiw.plaspam.data.local.GwowDao
import com.zoutiw.plaspam.data.local.MessageEntity
import com.zoutiw.plaspam.data.local.NotificationEntity
import com.zoutiw.plaspam.data.mock.MockChatData
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.MessageStatus
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.User

internal fun buildInitialPlaspamConversations(): List<Conversation> {
    return MockChatData.getEffectiveConversations(
        listOf(
            Conversation(
                id = "conv_sarah",
                participant = User(
                    id = "usr_sarah_102",
                    username = "sarah.tech",
                    name = "Sarah Jean-Louis",
                    avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                    bio = "Android Engineer",
                    isVerified = true
                ),
                lastMessage = "Mèsi pou fidbak la sou videyo Watch Mode a! M ap poste kòd sous la byento.",
                lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 8,
                unreadCount = 1,
                isOnline = true,
                isPinned = true,
                isVerified = true,
                formattedTime = "12:50"
            ),
            Conversation(
                id = "conv_marcus",
                participant = User(
                    id = "usr_marcus_205",
                    username = "marcus.saas",
                    name = "Marcus Valéry",
                    avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
                    bio = "SaaS Creator",
                    isVerified = true
                ),
                lastMessage = "Bonjou Alex, èske w te resevwa watermark dijital sou pake konesans lan?",
                lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 45,
                unreadCount = 0,
                isOnline = true,
                isVerified = true,
                formattedTime = "11:40"
            )
        )
    )
}

internal suspend fun seedPlaspamMessagesAndNotifications(dao: GwowDao) {
    val initialMessages = listOf(
        MessageEntity(
            id = "m_1",
            conversationId = "conv_sarah",
            senderId = "usr_sarah_102",
            text = "Bonjou Alex! Mwen wè ou enterese nan achitekti videyo Gwow a.",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 30,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_2",
            conversationId = "conv_sarah",
            senderId = "usr_current_8921",
            text = "Wi Sarah! Watch Mode la vrèman pwòp, espesyalman fason player la retounen san entèripsyon.",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 25,
            status = MessageStatus.READ.name,
            isOutgoing = true
        ),
        MessageEntity(
            id = "m_3",
            conversationId = "conv_sarah",
            senderId = "usr_sarah_102",
            text = "Mèsi pou fidbak la sou videyo Watch Mode a! M ap poste kòd sous la byento.",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 15,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_4",
            conversationId = "conv_sarah",
            senderId = "usr_current_8921",
            text = "Super! M ap tann kòd sous la avèk enpasyans [3d:love_pink_crystal_heart_011]",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 10,
            status = MessageStatus.READ.name,
            isOutgoing = true
        ),
        MessageEntity(
            id = "m_5_3d",
            conversationId = "conv_sarah",
            senderId = "usr_sarah_102",
            text = "Heart Eyes 3D",
            mediaUrl = "file:///android_asset/emojis/emotions/heart_eyes_standard_002.png",
            mediaType = "EMOJI_3D",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 8,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_marcus_1",
            conversationId = "conv_marcus",
            senderId = "usr_current_8921",
            text = "Salut Marcus! Mwen sot debloke Masterclass SaaS & AI ou a.",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 90,
            status = MessageStatus.READ.name,
            isOutgoing = true
        ),
        MessageEntity(
            id = "m_marcus_2",
            conversationId = "conv_marcus",
            senderId = "usr_marcus_205",
            text = "Bonjou Alex, èske w te resevwa watermark dijital sou pake konesans lan?",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 45,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_marie_1",
            conversationId = "conv_marie_love",
            senderId = "usr_current_8921",
            text = "Salut Marie! Kijan avansman nouvo design Plaspam la ye?",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 12,
            status = MessageStatus.READ.name,
            isOutgoing = true
        ),
        MessageEntity(
            id = "m_marie_2",
            conversationId = "conv_marie_love",
            senderId = "mock_marie_love",
            text = "M ap travay sou pwojè Plaspam lan [3d:luxury_blue_diamond_cut_001]",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 5,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_marie_3_3d",
            conversationId = "conv_marie_love",
            senderId = "mock_marie_love",
            text = "Pink Crystal Heart 3D",
            mediaUrl = "file:///android_asset/emojis/love/pink_crystal_heart_standard_011.png",
            mediaType = "EMOJI_3D",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 3,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_jhon_1",
            conversationId = "conv_jhon_peterson",
            senderId = "usr_current_8921",
            text = "Jhon, voye dènye foto sesyon shooting nan Okap la pou mwen stp!",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 40,
            status = MessageStatus.READ.name,
            isOutgoing = true
        ),
        MessageEntity(
            id = "m_jhon_2",
            conversationId = "conv_jhon_peterson",
            senderId = "mock_jhon_peterson",
            text = "Men pi bèl piki nan sesyon foto Okap la an HD!",
            mediaUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1080&q=80",
            mediaType = "IMAGE",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 25,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_sophie_1",
            conversationId = "conv_sophie_martin",
            senderId = "mock_sophie_martin",
            text = "Èske n ap toujou fè reyinyon an jodi a?",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 65,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_sophie_2",
            conversationId = "conv_sophie_martin",
            senderId = "usr_current_8921",
            text = "Ok wi, n ap rankontre 3h a.",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 60,
            status = MessageStatus.READ.name,
            isOutgoing = true
        ),
        MessageEntity(
            id = "m_team_1",
            conversationId = "conv_team_plaspam",
            senderId = "usr_sarah_102",
            text = "Sarah: Tout tès inite ak tès UI pou nouvo Watch Mode la pase 100%.",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 150,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_team_2",
            conversationId = "conv_team_plaspam",
            senderId = "usr_current_8921",
            text = "Super travay ekip! Verifye ke tout videyo vètikal ale sou Estati otomatikman.",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 135,
            status = MessageStatus.READ.name,
            isOutgoing = true
        ),
        MessageEntity(
            id = "m_team_3",
            conversationId = "conv_team_plaspam",
            senderId = "mock_david_tech",
            text = "David: Nouvo fonksyon an pare!",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 120,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_komite_1",
            conversationId = "conv_komite_dev",
            senderId = "mock_komite_dev",
            text = "📄 Plan_Plaspam.pdf (2.4 MB) — Roadmap Achitekti & Sekirite v2.0",
            mediaUrl = "content://com.zoutiw.plaspam.documents/Plan_Plaspam.pdf",
            mediaType = "DOCUMENT",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 24,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_david_1",
            conversationId = "conv_david_tech",
            senderId = "mock_david_tech",
            text = "Gade dènye demonstrasyon animasyon Compose mwen sot anrejistre a!",
            mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            mediaType = "VIDEO",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 26,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_anita_1",
            conversationId = "conv_anita_charles",
            senderId = "mock_anita_charles",
            text = "Alex, mèsi pou konsèy sou monetizasyon konesans lan.",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 49,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_anita_2",
            conversationId = "conv_anita_charles",
            senderId = "usr_current_8921",
            text = "Mèsi anpil 🙏 Kontinye bati bèl pwodwi pou kominote a!",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 48,
            status = MessageStatus.READ.name,
            isOutgoing = true
        ),
        MessageEntity(
            id = "m_support_1",
            conversationId = "conv_support_plaspam",
            senderId = "mock_support_plaspam",
            text = "Byenvini sou Sèvis Sipò Kliyan Plaspam 24/7! Kont ou verifye epi sekirize.",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 73,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_support_2",
            conversationId = "conv_support_plaspam",
            senderId = "mock_support_plaspam",
            text = "N ap ede w pou w pa pèdi kesyon.",
            mediaUrl = null,
            mediaType = null,
            timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 72,
            status = MessageStatus.READ.name,
            isOutgoing = false
        ),
        MessageEntity(
            id = "m_christian_1",
            conversationId = "conv_christian",
            senderId = "mock_christian",
            text = "🎤 Mesaj vokal (0:45) — Maquette beat ofisyèl pou entwo podcast Gwow la",
            mediaUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            mediaType = "AUDIO",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 96,
            status = MessageStatus.READ.name,
            isOutgoing = false
        )
    )
    for (msg in initialMessages) {
        dao.insertMessage(msg)
    }

    val initialNotifications = listOf(
        NotificationEntity(
            id = "notif_1",
            title = "Nouvo kòmantè",
            message = "Sarah Jean-Louis te kòmante sou post konesans ou a.",
            type = NotificationType.COMMENT.name,
            targetId = "p_video_1",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 25,
            isRead = false
        ),
        NotificationEntity(
            id = "notif_2",
            title = "Nouvo Like",
            message = "Marcus Valéry renmen videyo Compose Watch Mode ou a.",
            type = NotificationType.LIKE.name,
            targetId = "p_video_1",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 60,
            isRead = false
        ),
        NotificationEntity(
            id = "notif_3",
            title = "Nouvo abònman",
            message = "Dr. Elena Paul kòmanse swiv ou sou Gwow.",
            type = NotificationType.FOLLOW.name,
            targetId = "usr_elena_303",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 120,
            isRead = true
        )
    )
    for (notif in initialNotifications) {
        dao.insertNotification(notif)
    }
}
