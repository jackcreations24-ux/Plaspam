package com.zoutiw.plaspam.data.mock

import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.ConversationCategory
import com.zoutiw.plaspam.data.model.MessagePreviewType
import com.zoutiw.plaspam.data.model.MessageStatus
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User

/**
 * Dedicated preview & development mock data layer for Plaspam Chat List.
 * Allows the developer to evaluate full visual hierarchy, interactions, badges,
 * and media preview types without depending on backend connectivity.
 */
object MockChatData {

    val sampleUsers = listOf(
        User(
            id = "mock_marie_love",
            username = "marielove",
            name = "Marie Love",
            avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
            bio = "Designer & Kontni Kreyatè sou Plaspam",
            isVerified = true
        ),
        User(
            id = "mock_jhon_peterson",
            username = "jhon.p",
            name = "Jhon Peterson",
            avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80",
            bio = "Fotograf & Videyast Pwofesyonèl"
        ),
        User(
            id = "mock_sophie_martin",
            username = "sophie.m",
            name = "Sophie Martin",
            avatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=400&q=80",
            bio = "Jiris & Konsiltan Kiltirèl"
        ),
        User(
            id = "mock_team_plaspam",
            username = "team.plaspam",
            name = "Team Plaspam",
            avatarUrl = "https://images.unsplash.com/photo-1522071820081-009f0129c71c?auto=format&fit=crop&w=400&q=80",
            bio = "Ekip ofisyèl devlopman Plaspam",
            isVerified = true
        ),
        User(
            id = "mock_komite_dev",
            username = "komite.dev",
            name = "Komite Devlopman",
            avatarUrl = "https://images.unsplash.com/photo-1556761175-5973dc0f32e7?auto=format&fit=crop&w=400&q=80",
            bio = "Gwoup estratejik kowòdinasyon"
        ),
        User(
            id = "mock_david_tech",
            username = "david.tech",
            name = "David Tech",
            avatarUrl = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=400&q=80",
            bio = "Software Engineer & Mentor Tech"
        ),
        User(
            id = "mock_anita_charles",
            username = "anita.c",
            name = "Anita Charles",
            avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=400&q=80",
            bio = "Ekonomis & Antreprenè dijital"
        ),
        User(
            id = "mock_support_plaspam",
            username = "support.plaspam",
            name = "Support Plaspam",
            avatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=400&q=80",
            bio = "Sèvis Sipò Kliyan 24/7 Plaspam",
            isVerified = true
        ),
        User(
            id = "mock_christian",
            username = "christian.p",
            name = "Christian",
            avatarUrl = "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?auto=format&fit=crop&w=400&q=80",
            bio = "Atis & Pwodiktè Mizik"
        )
    )

    data class PhoneContact(
        val id: String,
        val name: String,
        val phoneNumber: String,
        val initialLetter: String = name.take(1).uppercase()
    )

    val samplePhoneContacts = listOf(
        PhoneContact("p1", "Jean-Marc Desrosiers", "+509 37 12 3456"),
        PhoneContact("p2", "Vanessa Pierre", "+509 44 88 9900"),
        PhoneContact("p3", "Pierre-Richard Louis", "+509 31 55 7711"),
        PhoneContact("p4", "Nadège Etienne", "+509 38 44 2233"),
        PhoneContact("p5", "Frantzdy Paul", "+509 46 20 1199"),
        PhoneContact("p6", "Widline Joseph", "+509 32 99 8877"),
        PhoneContact("p7", "Claudel Bellegarde", "+509 34 10 0233"),
        PhoneContact("p8", "Stephanie Célestin", "+509 48 55 1290")
    )

    val sampleConversations = listOf(
        Conversation(
            id = "conv_marie_love",
            participant = sampleUsers[0],
            lastMessage = "M ap travay sou pwojè Plaspam lan 🚀",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 5, // 5 min ago
            unreadCount = 2,
            isOnline = true,
            isPinned = true,
            isMuted = false,
            isGroup = false,
            isVerified = true,
            messageType = MessagePreviewType.TEXT,
            lastMessageStatus = MessageStatus.DELIVERED,
            isLastMessageOutgoing = false,
            formattedTime = "12:45",
            isTyping = true
        ),
        Conversation(
            id = "conv_jhon_peterson",
            participant = sampleUsers[1],
            lastMessage = "Foto",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 25,
            unreadCount = 0,
            isOnline = true,
            isPinned = false,
            isMuted = false,
            isGroup = false,
            isVerified = false,
            messageType = MessagePreviewType.PHOTO,
            lastMessageStatus = MessageStatus.DELIVERED,
            isLastMessageOutgoing = false,
            formattedTime = "11:20"
        ),
        Conversation(
            id = "conv_sophie_martin",
            participant = sampleUsers[2],
            lastMessage = "Ok wi, n ap rankontre 3h a.",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 60,
            unreadCount = 0,
            isOnline = false,
            isPinned = false,
            isMuted = false,
            isGroup = false,
            isVerified = false,
            messageType = MessagePreviewType.TEXT,
            lastMessageStatus = MessageStatus.READ,
            isLastMessageOutgoing = true,
            formattedTime = "10:15"
        ),
        Conversation(
            id = "conv_team_plaspam",
            participant = sampleUsers[3],
            lastMessage = "David: Nouvo fonksyon an pare!",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 120,
            unreadCount = 5,
            isOnline = true,
            isPinned = true,
            isMuted = false,
            isGroup = true,
            isVerified = true,
            groupMembersCount = 18,
            messageType = MessagePreviewType.TEXT,
            lastMessageStatus = MessageStatus.DELIVERED,
            isLastMessageOutgoing = false,
            formattedTime = "09:30"
        ),
        Conversation(
            id = "conv_komite_dev",
            participant = sampleUsers[4],
            lastMessage = "Plan_Plaspam.pdf · 2.4 MB",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 24,
            unreadCount = 0,
            isOnline = false,
            isPinned = false,
            isMuted = true,
            isGroup = true,
            groupMembersCount = 7,
            messageType = MessagePreviewType.DOCUMENT,
            mediaAttachmentName = "Plan_Plaspam.pdf",
            lastMessageStatus = MessageStatus.DELIVERED,
            isLastMessageOutgoing = false,
            formattedTime = "Yè"
        ),
        Conversation(
            id = "conv_david_tech",
            participant = sampleUsers[5],
            lastMessage = "Videyo",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 26,
            unreadCount = 1,
            isOnline = false,
            isPinned = false,
            isMuted = false,
            isGroup = false,
            isVerified = false,
            messageType = MessagePreviewType.VIDEO,
            lastMessageStatus = MessageStatus.DELIVERED,
            isLastMessageOutgoing = false,
            formattedTime = "Yè"
        ),
        Conversation(
            id = "conv_anita_charles",
            participant = sampleUsers[6],
            lastMessage = "Mèsi anpil 🙏",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 48,
            unreadCount = 0,
            isOnline = true,
            isPinned = false,
            isMuted = false,
            isGroup = false,
            isVerified = false,
            messageType = MessagePreviewType.TEXT,
            lastMessageStatus = MessageStatus.DELIVERED,
            isLastMessageOutgoing = true,
            formattedTime = "Lendi"
        ),
        Conversation(
            id = "conv_support_plaspam",
            participant = sampleUsers[7],
            lastMessage = "N ap ede w pou w pa pèdi kesyon.",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 72,
            unreadCount = 0,
            isOnline = true,
            isPinned = false,
            isMuted = false,
            isGroup = false,
            isVerified = true,
            messageType = MessagePreviewType.TEXT,
            lastMessageStatus = MessageStatus.DELIVERED,
            isLastMessageOutgoing = false,
            formattedTime = "14 Okt"
        ),
        Conversation(
            id = "conv_christian",
            participant = sampleUsers[8],
            lastMessage = "Mesaj vokal (0:45)",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 96,
            unreadCount = 0,
            isOnline = false,
            isPinned = false,
            isMuted = true,
            isGroup = false,
            isVerified = false,
            messageType = MessagePreviewType.VOICE,
            lastMessageStatus = MessageStatus.DELIVERED,
            isLastMessageOutgoing = false,
            formattedTime = "12 Okt"
        )
    )

    val sampleStatuses = listOf(
        StatusItem(
            id = "stat_marie",
            author = sampleUsers[0],
            title = "Lansman Plaspam v2.0",
            content = "🚀 Lansman Plaspam v2.0 an preparasyon! Nouvo Design System 3D Glass ak Watch Mode fluid pare pou kominote a.",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 40,
            viewsCount = 142,
            mediaUrl = "https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=800&q=80",
            mediaType = "IMAGE",
            backgroundGradientIndex = 1,
            audioTrackTitle = "Gwow Studio Vibes - Original Mix",
            categoryBadge = "Design & Tech",
            giftId = "gift_diamond"
        ),
        StatusItem(
            id = "stat_jhon",
            author = sampleUsers[1],
            title = "Sesyon Foto nan Okap",
            content = "📸 Nouvo sesyon foto ak videyo nan Sitadèl Laferyè pou valorize kreyatè lokal yo.",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 90,
            viewsCount = 189,
            mediaUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800&q=80",
            mediaType = "IMAGE",
            backgroundGradientIndex = 2,
            audioTrackTitle = "Karayib Acoustic - Instrumental",
            categoryBadge = "Fotografi"
        ),
        StatusItem(
            id = "stat_david",
            author = sampleUsers[5],
            title = "Jetpack Compose & Video",
            content = "💡 Konsèy: Toujou itilize StateFlow ak ExoPlayer singleton pou tranzisyon Watch Mode san koupe son!",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 180,
            viewsCount = 310,
            mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            mediaType = "VIDEO",
            backgroundGradientIndex = 0,
            audioTrackTitle = "Odyo Orijinal - David Tech",
            categoryBadge = "Videyo Kout"
        ),
        StatusItem(
            id = "stat_sophie",
            author = sampleUsers[2],
            title = "Konsèy Jiris & Biznis",
            content = "🎙️ Koute nòt vokal sa a sou kijan pou pwoteje pwopriyete entèlektyèl aplikasyon w lan.",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 300,
            viewsCount = 165,
            mediaType = "VOICE",
            backgroundGradientIndex = 3,
            audioTrackTitle = "Nòt Vokal - Sophie Martin",
            categoryBadge = "Vokal Itil",
            voiceDurationSeconds = 38
        ),
        StatusItem(
            id = "stat_anita",
            author = sampleUsers[6],
            title = "Estrateji Monetizasyon",
            content = "Viv kreyativite w sou Plaspam chak jou! Konstwi yon odyans fidèl ak kontni ki pote valè reyèl.",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 420,
            viewsCount = 126,
            mediaType = "TEXT",
            backgroundGradientIndex = 4,
            categoryBadge = " Antreprenarya",
            giftId = "gift_crown"
        )
    )

    val readConversationState = androidx.compose.runtime.mutableStateMapOf<String, Boolean>()

    fun markConversationRead(conversationId: String) {
        readConversationState[conversationId] = true
    }

    fun clearReadConversationsForTesting() {
        readConversationState.clear()
    }

    /**
     * Resolves conversations list: If repo provided list has items, merges or enriches them.
     * If the repo list is empty (e.g., offline or development preview), returns realistic sample conversations.
     * Applies any read state recorded via markConversationRead so unread badges update reactively.
     */
    fun getEffectiveConversations(provided: List<Conversation>): List<Conversation> {
        val merged = if (provided.isEmpty()) {
            sampleConversations
        } else {
            // If repo has few items (like the 2 default ones), enrich with mock data so full UI is previewable
            val providedIds = provided.map { it.id }.toSet()
            val complementary = sampleConversations.filter { it.id !in providedIds }
            provided + complementary
        }
        if (readConversationState.isEmpty()) return merged
        return merged.map { conv ->
            if (readConversationState[conv.id] == true && conv.unreadCount > 0) {
                conv.copy(unreadCount = 0)
            } else {
                conv
            }
        }
    }

    /**
     * Resolves statuses list: Merges repo provided statuses with sampleStatuses so all rich status types are testable.
     */
    fun getEffectiveStatuses(provided: List<StatusItem>): List<StatusItem> {
        if (provided.isEmpty()) return sampleStatuses
        val providedIds = provided.map { it.id }.toSet()
        val complementary = sampleStatuses.filter { it.id !in providedIds }
        return provided + complementary
    }
}
