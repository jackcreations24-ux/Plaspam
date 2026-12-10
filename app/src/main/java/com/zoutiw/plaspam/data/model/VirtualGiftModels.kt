package com.zoutiw.plaspam.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * The 6 official Plaspam 3D Virtual Gift Categories:
 * - Richès & Lajan
 * - Diamonds & Bijou
 * - Luxury & Lifestyle
 * - Gifts & Surprises
 * - VIP & Premium
 * - Achievements & Rewards
 */
enum class VirtualGiftCategory(
    val id: String,
    val displayTitle: String,
    val icon: ImageVector,
    val accentColorHex: Long
) {
    RICHES_LAJAN(
        id = "riches_lajan",
        displayTitle = "Richès & Lajan",
        icon = Icons.Default.AccountBalanceWallet,
        accentColorHex = 0xFFF59E0B
    ),
    DIAMONDS_BIJOU(
        id = "diamonds_bijou",
        displayTitle = "Diamonds & Bijou",
        icon = Icons.Default.Diamond,
        accentColorHex = 0xFF00E5FF
    ),
    LUXURY_LIFESTYLE(
        id = "luxury_lifestyle",
        displayTitle = "Luxury & Lifestyle",
        icon = Icons.Default.DirectionsCar,
        accentColorHex = 0xFF8B5CF6
    ),
    GIFTS_SURPRISES(
        id = "gifts_surprises",
        displayTitle = "Gifts & Surprises",
        icon = Icons.Default.CardGiftcard,
        accentColorHex = 0xFFEF4444
    ),
    VIP_PREMIUM(
        id = "vip_premium",
        displayTitle = "VIP & Premium",
        icon = Icons.Default.WorkspacePremium,
        accentColorHex = 0xFFFFD700
    ),
    ACHIEVEMENTS_REWARDS(
        id = "achievements_rewards",
        displayTitle = "Achievements & Rewards",
        icon = Icons.Default.EmojiEvents,
        accentColorHex = 0xFF16A34A
    );

    companion object {
        fun fromId(rawId: String): VirtualGiftCategory {
            val clean = rawId.trim().lowercase()
            return entries.find {
                it.id.equals(clean, ignoreCase = true) ||
                    it.displayTitle.equals(clean, ignoreCase = true)
            } ?: RICHES_LAJAN
        }
    }
}

/**
 * Surfaces across Plaspam that access the reusable Virtual Gifts Asset Library.
 */
enum class VirtualGiftSurface(
    val id: String,
    val englishTitle: String,
    val kreyolTitle: String,
    val actionLabel: String
) {
    PRIVATE_CHAT(
        id = "private_chat",
        englishTitle = "Private Chat",
        kreyolTitle = "Kado 3D nan Chat Prive",
        actionLabel = "Voye nan Chat"
    ),
    LIVE_ROOMS(
        id = "live_rooms",
        englishTitle = "Live Rooms",
        kreyolTitle = "Kado 3D Live Room",
        actionLabel = "Voye sou Scène"
    ),
    USER_PROFILES(
        id = "user_profiles",
        englishTitle = "User Profiles",
        kreyolTitle = "Kado 3D pou Pwofil",
        actionLabel = "Voye sou Pwofil"
    ),
    COMMENTS_REACTIONS(
        id = "comments_reactions",
        englishTitle = "Comments and Reactions",
        kreyolTitle = "Reyaksyon & Kòmantè Kado 3D",
        actionLabel = "Reyaji ak Kado"
    ),
    CREATOR_SUPPORT(
        id = "creator_support",
        englishTitle = "Creator Support",
        kreyolTitle = "Sipòte Kreyatè a",
        actionLabel = "Sipòte Kreyatè"
    )
}

/**
 * Represents an individual, isolated 3D Virtual Gift asset with transparent RGBA background,
 * unique ID, name, category, image reference (`filePath` in Android assets), and configurable coin value.
 */
data class VirtualGiftItem(
    val id: String,
    val slug: String,
    val name: String,
    val subtitle: String,
    val category: VirtualGiftCategory,
    val filePath: String,
    val coinValue: Int,
    val primaryColorHex: Long = 0xFFF59E0B,
    val secondaryColorHex: Long = 0xFF7C4DFF,
    val isVip: Boolean = false,
    val isFullScreenShowcase: Boolean = false,
    val keywords: List<String> = emptyList()
) {
    val androidAssetUri: String
        get() = "file:///android_asset/$filePath"

    /**
     * Converts this VirtualGiftItem into a LiveGiftItem for seamless interoperability
     * with Live Room gift drawers, PK battles, and full-screen 3D showcases.
     */
    fun toLiveGiftItem(): LiveGiftItem {
        val mappedLiveCat = when (category) {
            VirtualGiftCategory.RICHES_LAJAN -> LiveGiftCategory.RICHES_LAJAN
            VirtualGiftCategory.DIAMONDS_BIJOU -> LiveGiftCategory.DIAMONDS_BIJOU
            VirtualGiftCategory.LUXURY_LIFESTYLE -> LiveGiftCategory.LUXURY_LIFESTYLE
            VirtualGiftCategory.GIFTS_SURPRISES -> LiveGiftCategory.GIFTS_SURPRISES
            VirtualGiftCategory.VIP_PREMIUM -> LiveGiftCategory.VIP_PREMIUM
            VirtualGiftCategory.ACHIEVEMENTS_REWARDS -> LiveGiftCategory.ACHIEVEMENTS_REWARDS
        }
        return LiveGiftItem(
            id = id,
            name = name,
            subtitle = subtitle,
            category = mappedLiveCat,
            coinPrice = coinValue,
            primaryColorHex = primaryColorHex,
            secondaryColorHex = secondaryColorHex,
            accentGoldHex = 0xFFFFD54F,
            isFullScreen3DShowcase = isFullScreenShowcase,
            isVipExclusive = isVip,
            statusArtworkId = id,
            assetFilePath = filePath
        )
    }

    /**
     * Converts this VirtualGiftItem into an EmojiItem so it can be rendered inline
     * in Private Chat messages, Comments, and Post Reactions via the existing 3D asset cache.
     */
    fun toEmojiItem(): EmojiItem {
        return EmojiItem(
            id = id,
            name = "$name ($coinValue 💎)",
            category = EmojiCategory.GIFTS,
            filePath = filePath,
            keywords = keywords + listOf(category.id, category.displayTitle, "gift", "kado"),
            assetType = "3d_virtual_gift",
            isAnimated = true,
            isPrimaryUnique = true
        )
    }
}

/**
 * Records a completed virtual gift send/support event across Private Chat, Live Rooms,
 * User Profiles, Comments & Reactions, or Creator Support.
 */
data class VirtualGiftTransaction(
    val id: String,
    val gift: VirtualGiftItem,
    val quantity: Int,
    val unitCoinValue: Int,
    val totalCoins: Int,
    val recipientId: String,
    val recipientName: String,
    val surface: VirtualGiftSurface,
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
