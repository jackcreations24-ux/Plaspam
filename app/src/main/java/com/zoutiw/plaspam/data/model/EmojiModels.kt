package com.zoutiw.plaspam.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.Nightlife
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.ui.graphics.vector.ImageVector

enum class EmojiCategory(
    val id: String,
    val displayNameKreyol: String,
    val displayNameEn: String,
    val icon: ImageVector,
    val targetCount: Int
) {
    RECENT("recent", "Resan", "Recent", Icons.Default.AutoAwesome, 0),
    ALL("all", "Tout", "All", Icons.Default.Widgets, 1000),
    EMOTIONS("emotions", "Emosyon", "Emotions", Icons.Default.EmojiEmotions, 150),
    LOVE("love", "Lanmou", "Love", Icons.Default.Favorite, 120),
    GESTURES("gestures", "Jès & Men", "Gestures", Icons.Default.PanTool, 100),
    LUXURY("luxury", "Liksbaz & Kristal", "Luxury", Icons.Default.Diamond, 100),
    GIFTS("gifts", "Kado & Fèt", "Gifts", Icons.Default.CardGiftcard, 100),
    ANIMALS("animals", "Zannimo", "Animals", Icons.Default.Pets, 100),
    FOOD("food", "Manje & Bwason", "Food", Icons.Default.Restaurant, 80),
    FASHION("fashion", "Mòd & Bijou", "Fashion", Icons.Default.LocalMall, 80),
    ENTERTAINMENT("entertainment", "Jwèt & Fèt", "Entertainment", Icons.Default.Nightlife, 70),
    MISCELLANEOUS("miscellaneous", "Senbòl & Nati", "Miscellaneous", Icons.Default.AutoAwesome, 100);

    companion object {
        fun fromId(id: String): EmojiCategory {
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: MISCELLANEOUS
        }
    }
}

data class EmojiItem(
    val id: String,
    val name: String,
    val category: EmojiCategory,
    val filePath: String,
    val keywords: List<String> = emptyList(),
    val assetType: String = "3d_emoji",
    val isAnimated: Boolean = false,
    val isPilot: Boolean = false,
    val isPrimaryUnique: Boolean = true
) {
    val androidAssetUri: String
        get() = "file:///android_asset/$filePath"
}
