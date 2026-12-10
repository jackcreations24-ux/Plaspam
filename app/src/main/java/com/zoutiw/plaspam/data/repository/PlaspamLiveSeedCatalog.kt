package com.zoutiw.plaspam.data.repository

import com.zoutiw.plaspam.data.model.GuestInviteStatus
import com.zoutiw.plaspam.data.model.LiveChatMessage
import com.zoutiw.plaspam.data.model.LiveChatMessageType
import com.zoutiw.plaspam.data.model.LiveGiftCategory
import com.zoutiw.plaspam.data.model.LiveGiftItem
import com.zoutiw.plaspam.data.model.LiveGuestInvitation
import com.zoutiw.plaspam.data.model.LiveGuestParticipant
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.LiveStreamEffect
import com.zoutiw.plaspam.data.model.LiveSupporter
import com.zoutiw.plaspam.data.model.User

internal fun buildInitialPlaspamLiveSessions(): List<LiveRoomSession> = listOf(
    LiveRoomSession(
        id = "live_room_sarah_102",
        postId = "p_video_1",
        host = User(
            id = "usr_sarah_102",
            username = "sarah.tech",
            name = "Sarah Jean-Louis",
            avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
            bio = "Senior Android & Compose Architect • Live Coding & Q&A",
            followersCount = 28400,
            followingCount = 412,
            isFollowing = false,
            isVerified = true
        ),
        title = "LIVE: Building Ultra-Low Latency Android Video & 3D Shaders",
        topicTag = "Android & AI Live",
        streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
        thumbnailUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=800&q=80",
        isHostBroadcast = false,
        isLive = true,
        startedAtMs = System.currentTimeMillis() - 1000L * 60 * 14,
        viewerCount = 1482,
        peakViewerCount = 2190,
        likesCount = 24600,
        totalDiamondsEarned = 42800,
        roomGoalTitle = "Galaxy 3D Showcase Goal",
        roomGoalTargetCoins = 60000,
        activeEffect = LiveStreamEffect.NONE
    ),
    LiveRoomSession(
        id = "live_room_marcus_205",
        postId = "p_know_1",
        host = User(
            id = "usr_marcus_205",
            username = "marcus.saas",
            name = "Marcus Valéry",
            avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
            bio = "Founder & SaaS Strategist • Scaling AI Products",
            followersCount = 41900,
            followingCount = 290,
            isFollowing = true,
            isVerified = true
        ),
        title = "SaaS Pitch Night & Live Product Audit 🔥",
        topicTag = "SaaS & FinTech",
        streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        thumbnailUrl = "https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=800&q=80",
        isHostBroadcast = false,
        isLive = true,
        startedAtMs = System.currentTimeMillis() - 1000L * 60 * 27,
        viewerCount = 2340,
        peakViewerCount = 3100,
        likesCount = 39200,
        totalDiamondsEarned = 68500,
        roomGoalTitle = "Imperial Castle Goal",
        roomGoalTargetCoins = 100000,
        activeEffect = LiveStreamEffect.NONE
    ),
    LiveRoomSession(
        id = "live_room_david_404",
        postId = "p_video_2",
        host = User(
            id = "usr_david_404",
            username = "david.creative",
            name = "David Cadet",
            avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80",
            bio = "Motion Designer & 3D Creative Director",
            followersCount = 19300,
            followingCount = 510,
            isFollowing = false,
            isVerified = true
        ),
        title = "Glassmorphism & 3D Realtime Lighting Studio",
        topicTag = "Design Studio",
        streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
        thumbnailUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f?auto=format&fit=crop&w=800&q=80",
        isHostBroadcast = false,
        isLive = true,
        startedAtMs = System.currentTimeMillis() - 1000L * 60 * 9,
        viewerCount = 945,
        peakViewerCount = 1290,
        likesCount = 15800,
        totalDiamondsEarned = 19400,
        roomGoalTitle = "Crystal Crown Goal",
        roomGoalTargetCoins = 35000,
        activeEffect = LiveStreamEffect.NONE
    )
)

internal fun buildPlaspamLiveGiftCatalog(): List<LiveGiftItem> = listOf(
    LiveGiftItem(
        id = "gift_rose",
        name = "Rose",
        subtitle = "Velvet Neon Rose",
        category = LiveGiftCategory.POPULAR,
        coinPrice = 10,
        primaryColorHex = 0xFFFF1744,
        secondaryColorHex = 0xFFFF80AB,
        isFullScreen3DShowcase = false,
        statusArtworkId = "gift_heart"
    ),
    LiveGiftItem(
        id = "gift_heart",
        name = "Heart",
        subtitle = "Pulse Ruby Heart",
        category = LiveGiftCategory.POPULAR,
        coinPrice = 25,
        primaryColorHex = 0xFFFF2E93,
        secondaryColorHex = 0xFF7C4DFF,
        isFullScreen3DShowcase = false,
        statusArtworkId = "gift_heart"
    ),
    LiveGiftItem(
        id = "gift_magic_mic",
        name = "Gold Mic",
        subtitle = "Studio Encore",
        category = LiveGiftCategory.POPULAR,
        coinPrice = 99,
        primaryColorHex = 0xFFFFD54F,
        secondaryColorHex = 0xFFFF6D00,
        isFullScreen3DShowcase = false,
        statusArtworkId = "gift_trophy"
    ),
    LiveGiftItem(
        id = "gift_love_wings",
        name = "Eternal Heart",
        subtitle = "Seraphim Love Aura",
        category = LiveGiftCategory.LOVE,
        coinPrice = 199,
        primaryColorHex = 0xFFFF4081,
        secondaryColorHex = 0xFFE040FB,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_heart"
    ),
    LiveGiftItem(
        id = "gift_love_ring",
        name = "Promise Ring",
        subtitle = "Starlight Solitaire",
        category = LiveGiftCategory.LOVE,
        coinPrice = 520,
        primaryColorHex = 0xFFF50057,
        secondaryColorHex = 0xFF00E5FF,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_diamond"
    ),
    LiveGiftItem(
        id = "gift_diamond",
        name = "Diamond",
        subtitle = "Imperial Cut Solitaire",
        category = LiveGiftCategory.LUXURY,
        coinPrice = 450,
        primaryColorHex = 0xFF00E5FF,
        secondaryColorHex = 0xFF7C4DFF,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_diamond"
    ),
    LiveGiftItem(
        id = "gift_luxury_yacht",
        name = "Royal Yacht",
        subtitle = "Monaco Sovereign",
        category = LiveGiftCategory.LUXURY,
        coinPrice = 1800,
        primaryColorHex = 0xFF00B0FF,
        secondaryColorHex = 0xFFFFD740,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_trophy"
    ),
    LiveGiftItem(
        id = "gift_crystal_crown",
        name = "Crystal Crown",
        subtitle = "Prism Sovereign Diadem",
        category = LiveGiftCategory.CRYSTAL,
        coinPrice = 1200,
        primaryColorHex = 0xFF80D8FF,
        secondaryColorHex = 0xFFB388FF,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_crown"
    ),
    LiveGiftItem(
        id = "gift_crystal_lotus",
        name = "Crystal Lotus",
        subtitle = "Refractive Aurora",
        category = LiveGiftCategory.CRYSTAL,
        coinPrice = 680,
        primaryColorHex = 0xFF18FFFF,
        secondaryColorHex = 0xFFEA80FC,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_diamond"
    ),
    LiveGiftItem(
        id = "gift_vip_scepter",
        name = "VIP Throne Crown",
        subtitle = "Supreme Emperor Seal",
        category = LiveGiftCategory.VIP,
        coinPrice = 2500,
        primaryColorHex = 0xFFFFD700,
        secondaryColorHex = 0xFFFF3D00,
        isFullScreen3DShowcase = true,
        isVipExclusive = true,
        statusArtworkId = "gift_crown"
    ),
    LiveGiftItem(
        id = "gift_vip_phoenix",
        name = "Golden Phoenix",
        subtitle = "Ascendant VIP Flame",
        category = LiveGiftCategory.VIP,
        coinPrice = 3600,
        primaryColorHex = 0xFFFFAB00,
        secondaryColorHex = 0xFFFF1744,
        isFullScreen3DShowcase = true,
        isVipExclusive = true,
        statusArtworkId = "gift_fire"
    ),
    LiveGiftItem(
        id = "gift_sports_car",
        name = "Sports Car",
        subtitle = "Cyber Hypercar V12",
        category = LiveGiftCategory.CARS,
        coinPrice = 2200,
        primaryColorHex = 0xFFFF1744,
        secondaryColorHex = 0xFF00E5FF,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_rocket"
    ),
    LiveGiftItem(
        id = "gift_neon_roadster",
        name = "Neon Roadster",
        subtitle = "Midnight Wing GT",
        category = LiveGiftCategory.CARS,
        coinPrice = 1500,
        primaryColorHex = 0xFF651FFF,
        secondaryColorHex = 0xFF00E5FF,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_rocket"
    ),
    LiveGiftItem(
        id = "gift_dragon",
        name = "Dragon",
        subtitle = "Celestial Nebula Dragon",
        category = LiveGiftCategory.FANTASY,
        coinPrice = 3999,
        primaryColorHex = 0xFFFF3D00,
        secondaryColorHex = 0xFFAA00FF,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_fire"
    ),
    LiveGiftItem(
        id = "gift_galaxy",
        name = "Galaxy",
        subtitle = "Supernova Andromeda",
        category = LiveGiftCategory.FANTASY,
        coinPrice = 4999,
        primaryColorHex = 0xFF7C4DFF,
        secondaryColorHex = 0xFF00E5FF,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_galaxy"
    ),
    LiveGiftItem(
        id = "gift_castle",
        name = "Castle",
        subtitle = "Floating Sky Citadel",
        category = LiveGiftCategory.FANTASY,
        coinPrice = 6999,
        primaryColorHex = 0xFFFFD54F,
        secondaryColorHex = 0xFF7C4DFF,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_crown",
        assetFilePath = "gifts/luxury_lifestyle/luxury_pool_villa.png"
    )
) + VirtualGiftRepository.createMaster28GiftCatalog().map { it.toLiveGiftItem() }

internal fun buildInitialPlaspamLiveSupporters(): Map<String, List<LiveSupporter>> = mapOf(
    "live_room_sarah_102" to listOf(
        LiveSupporter(
            user = User("u_sup_1", "olivier.vip", "Olivier Laurent", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80", "Angel Investor", isVerified = true),
            totalCoinsContributed = 18400,
            rank = 1,
            vipLevel = 10,
            badgeTitle = "VIP 10 • Emperor"
        ),
        LiveSupporter(
            user = User("u_sup_2", "nadia.d", "Nadia Denis", "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=200&q=80", "Product Director", isVerified = true),
            totalCoinsContributed = 12200,
            rank = 2,
            vipLevel = 8,
            badgeTitle = "VIP 8 • Duke"
        ),
        LiveSupporter(
            user = User("u_sup_3", "kyle.chen", "Kyle Chen", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=200&q=80", "AI Founder"),
            totalCoinsContributed = 7600,
            rank = 3,
            vipLevel = 6,
            badgeTitle = "VIP 6 • Knight"
        ),
        LiveSupporter(
            user = User("u_sup_4", "chloe.v", "Chloé Valmont", "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=200&q=80", "UX Lead"),
            totalCoinsContributed = 4600,
            rank = 4,
            vipLevel = 4,
            badgeTitle = "VIP 4"
        )
    ),
    "live_room_marcus_205" to listOf(
        LiveSupporter(
            user = User("u_sup_2", "nadia.d", "Nadia Denis", "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=200&q=80", "Product Director", isVerified = true),
            totalCoinsContributed = 29000,
            rank = 1,
            vipLevel = 9,
            badgeTitle = "VIP 9 • Royal"
        ),
        LiveSupporter(
            user = User("u_sup_1", "olivier.vip", "Olivier Laurent", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80", "Angel Investor", isVerified = true),
            totalCoinsContributed = 19500,
            rank = 2,
            vipLevel = 10,
            badgeTitle = "VIP 10 • Emperor"
        )
    ),
    "live_room_david_404" to listOf(
        LiveSupporter(
            user = User("u_sup_3", "kyle.chen", "Kyle Chen", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=200&q=80", "AI Founder"),
            totalCoinsContributed = 11400,
            rank = 1,
            vipLevel = 7,
            badgeTitle = "VIP 7 • Lord"
        ),
        LiveSupporter(
            user = User("u_sup_4", "chloe.v", "Chloé Valmont", "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=200&q=80", "UX Lead"),
            totalCoinsContributed = 8000,
            rank = 2,
            vipLevel = 5,
            badgeTitle = "VIP 5"
        )
    )
)

internal fun buildInitialPlaspamLiveChats(): Map<String, List<LiveChatMessage>> = mapOf(
    "live_room_sarah_102" to listOf(
        LiveChatMessage(
            id = "lmsg_1",
            roomId = "live_room_sarah_102",
            sender = User("usr_sarah_102", "sarah.tech", "Sarah Jean-Louis", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80", "", isVerified = true),
            text = "Byenvini nan Gwow Live Studio! Aswè a n ap gade achitekti video streaming ak shaders 3D an dirèk.",
            type = LiveChatMessageType.HOST_ANNOUNCEMENT,
            vipLevel = 10,
            isModerator = true
        ),
        LiveChatMessage(
            id = "lmsg_2",
            roomId = "live_room_sarah_102",
            sender = User("u_sup_1", "olivier.vip", "Olivier Laurent", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80", "", isVerified = true),
            text = "Kalite imaj la ak glassmorphism lan vrèman ekstraòdinè 🔥💎",
            type = LiveChatMessageType.USER_MESSAGE,
            vipLevel = 10,
            isTopSupporter = true
        ),
        LiveChatMessage(
            id = "lmsg_3",
            roomId = "live_room_sarah_102",
            sender = User("u_sup_2", "nadia.d", "Nadia Denis", "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=200&q=80", "", isVerified = true),
            text = "sent Crystal Crown",
            type = LiveChatMessageType.GIFT_SENT,
            vipLevel = 8,
            isTopSupporter = true,
            giftId = "gift_crystal_crown",
            giftName = "Crystal Crown",
            giftComboCount = 1,
            giftCoins = 1200
        ),
        LiveChatMessage(
            id = "lmsg_4",
            roomId = "live_room_sarah_102",
            sender = User("u_sup_3", "kyle.chen", "Kyle Chen", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=200&q=80", ""),
            text = "Èske n ka fè yon PK Battle ak Marcus pita? ⚡",
            type = LiveChatMessageType.USER_MESSAGE,
            vipLevel = 6
        )
    ),
    "live_room_marcus_205" to listOf(
        LiveChatMessage(
            id = "lmsg_m1",
            roomId = "live_room_marcus_205",
            sender = User("usr_marcus_205", "marcus.saas", "Marcus Valéry", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80", "", isVerified = true),
            text = "Byenvini nan SaaS Pitch Night! Prepare pwojè nou yo pou odyans lan evalye an dirèk.",
            type = LiveChatMessageType.HOST_ANNOUNCEMENT,
            vipLevel = 10,
            isModerator = true
        ),
        LiveChatMessage(
            id = "lmsg_m2",
            roomId = "live_room_marcus_205",
            sender = User("u_sup_2", "nadia.d", "Nadia Denis", "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=200&q=80", "", isVerified = true),
            text = "sent Royal Yacht",
            type = LiveChatMessageType.GIFT_SENT,
            vipLevel = 9,
            isTopSupporter = true,
            giftId = "gift_luxury_yacht",
            giftName = "Royal Yacht",
            giftComboCount = 1,
            giftCoins = 1800
        ),
        LiveChatMessage(
            id = "lmsg_m3",
            roomId = "live_room_marcus_205",
            sender = User("u_sup_1", "olivier.vip", "Olivier Laurent", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80", "", isVerified = true),
            text = "Modèl B2B SaaS ki rezoud yon pwoblèm finansye toujou gen pi bon retansyon!",
            type = LiveChatMessageType.USER_MESSAGE,
            vipLevel = 10,
            isTopSupporter = true
        )
    ),
    "live_room_david_404" to listOf(
        LiveChatMessage(
            id = "lmsg_d1",
            roomId = "live_room_david_404",
            sender = User("usr_david_404", "david.creative", "David Cadet", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80", "", isVerified = true),
            text = "N ap konfigire ekleraj 3D ak glassmorphism an tan reyèl pou nouvo konpozan Gwow yo!",
            type = LiveChatMessageType.HOST_ANNOUNCEMENT,
            vipLevel = 10,
            isModerator = true
        ),
        LiveChatMessage(
            id = "lmsg_d2",
            roomId = "live_room_david_404",
            sender = User("u_sup_4", "chloe.v", "Chloé Valmont", "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=200&q=80", ""),
            text = "Efè limyè sou kwen kat yo sanble ak reglage Apple VisionOS! Bravo David 🔥",
            type = LiveChatMessageType.USER_MESSAGE,
            vipLevel = 5
        )
    )
)

internal fun buildInitialPlaspamLiveGuests(): Map<String, List<LiveGuestParticipant>> = mapOf(
    "live_room_sarah_102" to listOf(
        LiveGuestParticipant(
            user = User("u_sup_2", "nadia.d", "Nadia Denis", "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=200&q=80", "Product Director", isVerified = true),
            isMicMuted = false,
            isCameraOff = false,
            isSpeaking = true,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4"
        ),
        LiveGuestParticipant(
            user = User("u_sup_3", "kyle.chen", "Kyle Chen", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=200&q=80", "AI Founder", isVerified = true),
            isMicMuted = false,
            isCameraOff = false,
            isSpeaking = true,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
        )
    )
)

internal fun buildInitialPlaspamLiveInvitations(): Map<String, List<LiveGuestInvitation>> = mapOf(
    "live_room_sarah_102" to listOf(
        LiveGuestInvitation(
            id = "inv_kyle_1",
            roomId = "live_room_sarah_102",
            targetUser = User("u_sup_3", "kyle.chen", "Kyle Chen", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=200&q=80", "AI Founder"),
            invitedByHost = false,
            status = GuestInviteStatus.PENDING
        ),
        LiveGuestInvitation(
            id = "inv_chloe_2",
            roomId = "live_room_sarah_102",
            targetUser = User("u_sup_4", "chloe.v", "Chloé Valmont", "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=200&q=80", "UX Lead"),
            invitedByHost = false,
            status = GuestInviteStatus.PENDING
        )
    )
)
