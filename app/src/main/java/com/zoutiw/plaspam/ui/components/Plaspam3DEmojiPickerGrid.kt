package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.EmojiCategory
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.data.model.VirtualGiftCategory
import com.zoutiw.plaspam.data.model.VirtualGiftItem
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

@Composable
internal fun Plaspam3DEmojiPickerGridSection(
    selectedCategory: EmojiCategory,
    selectedVirtualGiftSubCategory: VirtualGiftCategory?,
    onSelectVirtualGiftSubCategory: (VirtualGiftCategory?) -> Unit,
    searchQuery: String,
    displayedEmojis: List<EmojiItem>,
    virtualGiftById: Map<String, VirtualGiftItem>,
    repository: EmojiRepository,
    onEmojiSelected: (EmojiItem) -> Unit,
    onStickerSelected: ((EmojiItem) -> Unit)?
) {
    if (selectedCategory == EmojiCategory.GIFTS) {
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("emoji_gift_subcategories_row"),
            contentPadding = PaddingValues(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                val isAllGifts = selectedVirtualGiftSubCategory == null
                Box(
                    modifier = Modifier
                        .height(26.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isAllGifts) PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.18f)
                            else Color.Transparent
                        )
                        .clickable { onSelectVirtualGiftSubCategory(null) }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tout Kado",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isAllGifts) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = if (isAllGifts) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextSecondary
                    )
                }
            }
            items(VirtualGiftCategory.entries) { subCat ->
                val isSubSelected = selectedVirtualGiftSubCategory == subCat
                Box(
                    modifier = Modifier
                        .height(26.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSubSelected) PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.18f)
                            else Color.Transparent
                        )
                        .clickable { onSelectVirtualGiftSubCategory(subCat) }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = subCat.displayTitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSubSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = if (isSubSelected) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextSecondary
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(6.dp))

    if (displayedEmojis.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (searchQuery.isNotBlank()) "Pa gen emoji 3D pou \"$searchQuery\"" else "Pa gen emoji disponib",
                style = MaterialTheme.typography.bodySmall,
                color = PlaspamGlassTokens.TextSecondary
            )
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
                .testTag("emoji_3d_grid"),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(displayedEmojis, key = { it.id }) { emoji ->
                val interactionSource = remember { MutableInteractionSource() }
                val giftMeta = virtualGiftById[emoji.id]
                Box(
                    modifier = Modifier
                        .height(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(bounded = true),
                            onClick = {
                                repository.recordRecentEmoji(emoji.id)
                                if (onStickerSelected != null && giftMeta != null) {
                                    onStickerSelected(emoji)
                                } else {
                                    onEmojiSelected(emoji)
                                }
                            }
                        )
                        .testTag("emoji_3d_item_${emoji.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Plaspam3DEmojiImage(
                        filePath = emoji.filePath,
                        contentDescription = emoji.name,
                        size = 42.dp,
                        eagerInlineLoad = true
                    )
                }
            }
        }
    }
}
