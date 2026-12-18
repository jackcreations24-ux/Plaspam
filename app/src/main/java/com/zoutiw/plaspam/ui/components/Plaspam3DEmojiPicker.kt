package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.EmojiCategory
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.data.model.VirtualGiftCategory
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.data.repository.VirtualGiftRepository
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

/**
 * Redesigned Full-Width Edge-to-Edge 3D Emoji Picker Sheet:
 * - Zero horizontal outer padding (spans edge-to-edge across the screen)
 * - "Klasik & Lottie" tab completely removed (100% dedicated to the new glossy 3D Emoji library)
 * - 5-column airy grid (`GridCells.Fixed(5)`) with NO dark background boxes behind emojis
 * - Displays only unique, cleanly isolated 3D emojis without side-by-side duplicates
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Plaspam3DEmojiPicker(
    onEmojiSelected: (EmojiItem) -> Unit,
    onStickerSelected: ((EmojiItem) -> Unit)? = null,
    onLegacyEmojiSelected: ((String) -> Unit)? = null,
    onLegacyStickerSelected: ((AnimatedSticker) -> Unit)? = null,
    onBackspaceClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    bgPreset: ChatBackgroundPreset? = null,
    hasCustomBgImage: Boolean = false
) {
    val isDark = LocalIsDarkTheme.current
    val harmony = remember(bgPreset, isDark, hasCustomBgImage) {
        bgPreset?.toHarmonyPalette(isDarkTheme = isDark, hasCustomBgImage = hasCustomBgImage)
    }
    val useDarkChrome = harmony?.isDarkChrome ?: isDark
    val context = LocalContext.current
    val repository = remember { EmojiRepository.getInstance(context) }
    val virtualGiftRepository = remember { VirtualGiftRepository.getInstance(context) }
    val allEmojis by repository.emojis.collectAsState()
    val virtualGifts by virtualGiftRepository.gifts.collectAsState()
    val recentIds by repository.recentEmojiIds.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(EmojiCategory.ALL) }
    var selectedVirtualGiftSubCategory by remember { mutableStateOf<VirtualGiftCategory?>(null) }

    val virtualGiftById = remember(virtualGifts) {
        virtualGifts.associateBy { it.id }
    }

    val displayedEmojis = remember(searchQuery, selectedCategory, selectedVirtualGiftSubCategory, allEmojis, virtualGifts, recentIds) {
        val base = if (searchQuery.isNotBlank()) {
            repository.searchEmojis(searchQuery, selectedCategory)
        } else {
            repository.getByCategory(selectedCategory)
        }
        if (selectedCategory == EmojiCategory.GIFTS) {
            val subCat = selectedVirtualGiftSubCategory
            val matchingGiftEmojis = virtualGifts
                .filter { subCat == null || it.category == subCat }
                .filter { gift ->
                    if (searchQuery.isBlank()) true
                    else gift.name.contains(searchQuery, ignoreCase = true) ||
                        gift.subtitle.contains(searchQuery, ignoreCase = true) ||
                        gift.keywords.any { it.contains(searchQuery, ignoreCase = true) }
                }
                .map { it.toEmojiItem() }
            if (subCat != null) {
                matchingGiftEmojis
            } else {
                val giftIds = matchingGiftEmojis.map { it.id }.toSet()
                matchingGiftEmojis + base.filter { it.id !in giftIds }
            }
        } else {
            base
        }
    }

    var isSearchFocused by remember { mutableStateOf(false) }
    val sheetShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    val panelBgColors = harmony?.panelBgColors ?: if (isDark) {
        listOf(
            PlaspamGlassTokens.DarkSheetSurface.copy(alpha = 0.99f),
            PlaspamGlassTokens.DarkOledSurface.copy(alpha = 0.99f)
        )
    } else {
        listOf(
            Color.White.copy(alpha = 0.98f),
            PlaspamGlassTokens.LightSecondaryPearl.copy(alpha = 0.94f),
            PlaspamGlassTokens.LightSubtleIceSurface.copy(alpha = 0.92f)
        )
    }
    val panelBorderColors = harmony?.panelBorderColors ?: if (isDark) {
        listOf(
            PlaspamGlassTokens.DarkSheetBorder,
            PlaspamGlassTokens.DarkCoolBorder,
            Color(0xFF818CF8).copy(alpha = 0.30f)
        )
    } else {
        listOf(
            Color.White,
            PlaspamGlassTokens.LightCoolBorder,
            Color(0xFFC7D2FE).copy(alpha = 0.65f)
        )
    }
    val searchBgColors = harmony?.composerInputBgColors ?: if (isDark) {
        listOf(PlaspamGlassTokens.DarkInputContainer, PlaspamGlassTokens.DarkSheetElevated)
    } else {
        listOf(Color.White, PlaspamGlassTokens.LightSubtleIceSurface)
    }
    val searchBorderColors = harmony?.composerInputBorderColors ?: if (isDark) {
        listOf(PlaspamGlassTokens.DarkInputBorder, PlaspamGlassTokens.DarkCoolBorder)
    } else {
        listOf(PlaspamGlassTokens.LightCoolBorder, Color(0xFFCBD5E1).copy(alpha = 0.75f))
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (useDarkChrome) 0.dp else 10.dp,
                shape = sheetShape,
                ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                spotColor = PlaspamGlassTokens.SoftIndigoShadow
            )
            .clip(sheetShape)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(colors = panelBorderColors),
                shape = sheetShape
            )
            .testTag("plaspam_3d_emoji_picker"),
        shape = sheetShape,
        color = panelBgColors.first(),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = Brush.verticalGradient(colors = panelBgColors))
                .padding(top = 6.dp, bottom = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val searchCapsuleShape = RoundedCornerShape(18.dp)
                val isSearchActive = isSearchFocused || searchQuery.isNotEmpty()

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .shadow(
                            elevation = if (useDarkChrome) 0.dp else if (isSearchActive) 3.dp else 1.5.dp,
                            shape = searchCapsuleShape,
                            ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                            spotColor = PlaspamGlassTokens.SoftIndigoShadow
                        )
                        .clip(searchCapsuleShape)
                        .background(
                            brush = Brush.verticalGradient(colors = searchBgColors),
                            shape = searchCapsuleShape
                        )
                        .border(
                            width = if (isSearchActive) 1.3.dp else 1.dp,
                            brush = if (isSearchActive) {
                                PlaspamGlassTokens.BrandVioletGradient
                            } else {
                                Brush.verticalGradient(colors = searchBorderColors)
                            },
                            shape = searchCapsuleShape
                        ),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 11.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            modifier = Modifier.size(16.dp),
                            tint = if (isSearchActive) (harmony?.accentColor ?: PlaspamGlassTokens.PrimaryIndigo) else PlaspamGlassTokens.TextSecondary
                        )

                        Spacer(modifier = Modifier.width(7.dp))

                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 13.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = PlaspamGlassTokens.TextPrimary
                            ),
                            cursorBrush = SolidColor(PlaspamGlassTokens.PrimaryIndigo),
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { isSearchFocused = it.isFocused }
                                .testTag("emoji_search_input"),
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Chèche emoji 3D (kè, ri, wòz, kado, dyaman...)",
                                            style = TextStyle(
                                                fontSize = 12.5.sp,
                                                lineHeight = 15.sp,
                                                fontWeight = FontWeight.Normal,
                                                color = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.85f)
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )

                        if (searchQuery.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(PlaspamGlassTokens.SubtleIceSurface, CircleShape)
                                    .clickable { searchQuery = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = PlaspamGlassTokens.TextSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                if (onBackspaceClick != null) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .plaspam3DGlassOrb(elevation = 3.dp)
                            .clickable(onClick = onBackspaceClick)
                            .testTag("emoji_picker_backspace_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = "Efase",
                            tint = PlaspamGlassTokens.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("emoji_category_chips_row"),
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val categories = EmojiCategory.entries.filter { it != EmojiCategory.RECENT || recentIds.isNotEmpty() }
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .height(30.dp)
                            .then(
                                if (isSelected) {
                                    Modifier.plaspam3DGlossyPill(
                                        cornerRadius = 11.dp,
                                        elevation = 4.dp,
                                        gradient = PlaspamGlassTokens.BrandVioletGradient
                                    )
                                } else {
                                    Modifier.plaspam3DFrostedWhitePill(
                                        cornerRadius = 11.dp,
                                        elevation = 1.5.dp
                                    )
                                }
                            )
                            .clickable {
                                selectedCategory = cat
                                if (cat != EmojiCategory.GIFTS) {
                                    selectedVirtualGiftSubCategory = null
                                }
                            }
                            .padding(horizontal = 10.dp)
                            .testTag("emoji_cat_chip_${cat.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(13.5.dp)
                            )
                            Text(
                                text = cat.displayNameKreyol,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = if (isSelected) Color.White else PlaspamGlassTokens.TextPrimary
                            )
                        }
                    }
                }
            }

            Plaspam3DEmojiPickerGridSection(
                selectedCategory = selectedCategory,
                selectedVirtualGiftSubCategory = selectedVirtualGiftSubCategory,
                onSelectVirtualGiftSubCategory = { selectedVirtualGiftSubCategory = it },
                searchQuery = searchQuery,
                displayedEmojis = displayedEmojis,
                virtualGiftById = virtualGiftById,
                repository = repository,
                onEmojiSelected = onEmojiSelected,
                onStickerSelected = onStickerSelected
            )
        }
    }
}

