package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.data.repository.EmojiRepository

fun resolve3DReactionEmojiItem(
    reactionKey: String,
    emojiRepo: EmojiRepository
): EmojiItem {
    val trimmed = reactionKey.trim()
    val direct = emojiRepo.getEmojiById(trimmed)
    if (direct != null) return direct

    val mappedId = when (trimmed) {
        "❤️", "❤", "💖", "💗" -> "love_ruby_red_heart_001"
        "👍" -> "gestures_thumbs_up_gloss_001"
        "😂", "🤣" -> "emotions_laughing_tears_001"
        "😮", "🤩", "✨" -> "emotions_star_struck_016"
        "😢", "😭", "🥰", "😍" -> "emotions_heart_eyes_002"
        "🙏", "👏" -> "gestures_clapping_applause_005"
        "🔥", "❤️‍🔥" -> "entertainment_blazing_hype_fire_002"
        "🎉", "🎂" -> "gifts_birthday_candle_cake_001"
        "💯", "👑" -> "luxury_royal_golden_crown_003"
        "💎" -> "luxury_blue_diamond_cut_001"
        "😘", "💋" -> "emotions_kiss_face_003"
        "🌹" -> "love_velvet_red_rose_012"
        else -> "love_ruby_red_heart_001"
    }
    return emojiRepo.getEmojiById(mappedId)
        ?: EmojiRepository.createFallbackSeedEmojis().first()
}

@Composable
fun ChatQuickReactionPopupBar(
    currentReaction: String?,
    selectedCount: Int,
    bgPreset: ChatBackgroundPreset,
    onSelectReaction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val emojiRepo = remember { EmojiRepository.getInstance(context) }

    val primaryReactionItems = remember(emojiRepo) {
        listOf(
            "love_ruby_red_heart_001",
            "gestures_thumbs_up_gloss_001",
            "emotions_laughing_tears_001",
            "emotions_heart_eyes_002",
            "emotions_star_struck_016",
            "entertainment_blazing_hype_fire_002",
            "gestures_clapping_applause_005"
        ).map { id -> resolve3DReactionEmojiItem(id, emojiRepo) }
    }

    val extraReactionItems = remember(emojiRepo) {
        val primaryIds = primaryReactionItems.map { it.id }.toSet()
        val fromRepo = emojiRepo.getUniqueEmojis()
            .filter { it.id !in primaryIds }
            .take(7)
        if (fromRepo.isNotEmpty()) {
            fromRepo
        } else {
            listOf(
                "emotions_kiss_face_003",
                "love_flaming_passion_heart_007",
                "luxury_blue_diamond_cut_001",
                "luxury_royal_golden_crown_003",
                "gifts_birthday_candle_cake_001",
                "love_sparkling_love_004",
                "miscellaneous_pink_crystal_butterfly_002"
            ).map { id -> resolve3DReactionEmojiItem(id, emojiRepo) }
        }
    }

    val activeResolvedId = remember(currentReaction, emojiRepo) {
        currentReaction?.takeIf { it.isNotBlank() }?.let { resolve3DReactionEmojiItem(it, emojiRepo).id }
    }

    var showExtraReactions by remember { mutableStateOf(false) }

    val pillShape = RoundedCornerShape(26.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag("chat_quick_reaction_bar"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .shadow(
                    elevation = 6.dp,
                    shape = pillShape,
                    ambientColor = bgPreset.accentColor.copy(alpha = 0.18f),
                    spotColor = bgPreset.accentColor.copy(alpha = 0.22f)
                )
                .clip(pillShape)
                .background(
                    color = Color.White.copy(alpha = 0.90f),
                    shape = pillShape
                )
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    primaryReactionItems.forEach { item ->
                        val isActive = activeResolvedId == item.id || currentReaction == item.id
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isActive) {
                                        bgPreset.accentColor.copy(alpha = 0.16f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .clickable { onSelectReaction(item.id) }
                                .testTag("chat_reaction_option_${item.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Animated3DEmojiSticker(
                                filePath = item.filePath,
                                contentDescription = item.name,
                                size = 32.dp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(bgPreset.accentColor.copy(alpha = 0.12f))
                            .clickable { showExtraReactions = !showExtraReactions }
                            .testTag("chat_reaction_more_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (showExtraReactions) "−" else "+",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            ),
                            color = bgPreset.accentColor
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showExtraReactions,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        extraReactionItems.forEach { item ->
                            val isActive = activeResolvedId == item.id || currentReaction == item.id
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isActive) {
                                            bgPreset.accentColor.copy(alpha = 0.16f)
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                                    .clickable { onSelectReaction(item.id) }
                                    .testTag("chat_reaction_option_${item.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Animated3DEmojiSticker(
                                    filePath = item.filePath,
                                    contentDescription = item.name,
                                    size = 30.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatMessageReactionBadge(
    reactionEmoji: String,
    messageId: String,
    isOutgoing: Boolean,
    bgPreset: ChatBackgroundPreset,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val emojiRepo = remember { EmojiRepository.getInstance(context) }
    val item = remember(reactionEmoji, emojiRepo) {
        resolve3DReactionEmojiItem(reactionEmoji, emojiRepo)
    }

    Box(
        modifier = modifier
            .padding(top = 2.dp, start = 2.dp, end = 2.dp)
            .clickable { onClick() }
            .testTag("chat_message_reaction_badge_$messageId"),
        contentAlignment = Alignment.Center
    ) {
        Animated3DEmojiSticker(
            filePath = item.filePath,
            contentDescription = item.name,
            size = 28.dp
        )
    }
}
