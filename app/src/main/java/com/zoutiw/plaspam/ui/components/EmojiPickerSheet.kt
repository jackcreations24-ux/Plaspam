package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.EmojiItem

val POPULAR_EMOJIS = listOf(
    "🔥", "👏", "💡", "🧠", "❤️", "🚀", "👑", "💯", "🙌", "🎯",
    "👍", "😍", "🎉", "📈", "💪", "🤩", "📚", "💎", "⚡", "🤝"
)

@Composable
fun CompactEmojiPicker(
    onEmojiSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(POPULAR_EMOJIS) { emoji ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { onEmojiSelected(emoji) }
                            .testTag("compact_emoji_${emoji}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 20.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Plaspam3DEmojiPickerBottomSheet(
    onDismissRequest: () -> Unit,
    onEmojiSelected: (EmojiItem) -> Unit,
    onStickerSelected: ((EmojiItem) -> Unit)? = null,
    onLegacyEmojiSelected: ((String) -> Unit)? = null,
    onLegacyStickerSelected: ((AnimatedSticker) -> Unit)? = null,
    onBackspaceClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens.SheetDragHandle) },
        containerColor = com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens.SheetSurface,
        scrimColor = com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens.SheetScrim,
        modifier = modifier.testTag("plaspam_3d_emoji_bottom_sheet")
    ) {
        Plaspam3DEmojiPicker(
            onEmojiSelected = { emoji ->
                onEmojiSelected(emoji)
            },
            onStickerSelected = { sticker ->
                if (onStickerSelected != null) {
                    onStickerSelected(sticker)
                } else {
                    onEmojiSelected(sticker)
                }
            },
            onLegacyEmojiSelected = onLegacyEmojiSelected,
            onLegacyStickerSelected = onLegacyStickerSelected,
            onBackspaceClick = onBackspaceClick,
            modifier = Modifier.padding(bottom = 16.dp)
        )
    }
}
