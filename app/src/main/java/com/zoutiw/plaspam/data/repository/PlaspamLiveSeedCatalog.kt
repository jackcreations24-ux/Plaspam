package com.zoutiw.plaspam.data.repository

import com.zoutiw.plaspam.data.model.LiveChatMessage
import com.zoutiw.plaspam.data.model.LiveGiftCategory
import com.zoutiw.plaspam.data.model.LiveGiftItem
import com.zoutiw.plaspam.data.model.LiveGuestInvitation
import com.zoutiw.plaspam.data.model.LiveGuestParticipant
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.LiveSupporter

internal fun buildInitialPlaspamLiveSessions(): List<LiveRoomSession> = emptyList()

internal fun buildInitialPlaspamLiveSupporters(): Map<String, List<LiveSupporter>> = emptyMap()

internal fun buildInitialPlaspamLiveChats(): Map<String, List<LiveChatMessage>> = emptyMap()

internal fun buildInitialPlaspamLiveGuests(): Map<String, List<LiveGuestParticipant>> = emptyMap()

internal fun buildInitialPlaspamLiveInvitations(): Map<String, List<LiveGuestInvitation>> = emptyMap()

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
        name = "Magic Mic",
        subtitle = "Golden Studio Mic",
        category = LiveGiftCategory.POPULAR,
        coinPrice = 99,
        primaryColorHex = 0xFFFFD54F,
        secondaryColorHex = 0xFF7C4DFF,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_trophy"
    ),
    LiveGiftItem(
        id = "gift_love_wings",
        name = "Love Wings",
        subtitle = "Crystal Angel Wings",
        category = LiveGiftCategory.LOVE,
        coinPrice = 199,
        primaryColorHex = 0xFFFF4081,
        secondaryColorHex = 0xFFFF80AB,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_heart"
    ),
    LiveGiftItem(
        id = "gift_love_ring",
        name = "Love Ring",
        subtitle = "Royal Diamond Band",
        category = LiveGiftCategory.LOVE,
        coinPrice = 299,
        primaryColorHex = 0xFFEC4899,
        secondaryColorHex = 0xFFFDE047,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_diamond"
    ),
    LiveGiftItem(
        id = "gift_diamond",
        name = "Diamond",
        subtitle = "Sapphire 3D Prism",
        category = LiveGiftCategory.CRYSTAL,
        coinPrice = 500,
        primaryColorHex = 0xFF00E5FF,
        secondaryColorHex = 0xFF3B82F6,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_diamond"
    ),
    LiveGiftItem(
        id = "gift_crystal_crown",
        name = "Crystal Crown",
        subtitle = "Imperial Royal Crown",
        category = LiveGiftCategory.CRYSTAL,
        coinPrice = 1200,
        primaryColorHex = 0xFF38BDF8,
        secondaryColorHex = 0xFFFFD54F,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_crown"
    ),
    LiveGiftItem(
        id = "gift_luxury_yacht",
        name = "Luxury Yacht",
        subtitle = "Ocean Platinum Cruiser",
        category = LiveGiftCategory.LUXURY,
        coinPrice = 2500,
        primaryColorHex = 0xFF0EA5E9,
        secondaryColorHex = 0xFFFFD54F,
        isFullScreen3DShowcase = true
    ),
    LiveGiftItem(
        id = "gift_vip_scepter",
        name = "VIP Scepter",
        subtitle = "Plaspam Royal Sovereign",
        category = LiveGiftCategory.VIP,
        coinPrice = 3000,
        primaryColorHex = 0xFFFFD54F,
        secondaryColorHex = 0xFF8B5CF6,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_crown"
    ),
    LiveGiftItem(
        id = "gift_sports_car",
        name = "Golden Supercar",
        subtitle = "Hyperion Turbo GT",
        category = LiveGiftCategory.CARS,
        coinPrice = 5000,
        primaryColorHex = 0xFFF59E0B,
        secondaryColorHex = 0xFFEF4444,
        isFullScreen3DShowcase = true
    ),
    LiveGiftItem(
        id = "gift_galaxy",
        name = "Private Jet",
        subtitle = "Starlight VIP Jet",
        category = LiveGiftCategory.FANTASY,
        coinPrice = 7500,
        primaryColorHex = 0xFF6366F1,
        secondaryColorHex = 0xFF00E5FF,
        isFullScreen3DShowcase = true,
        statusArtworkId = "gift_rocket"
    )
)
