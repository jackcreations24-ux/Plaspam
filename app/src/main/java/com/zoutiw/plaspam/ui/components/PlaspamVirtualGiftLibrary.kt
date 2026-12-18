package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.VirtualGiftCategory
import com.zoutiw.plaspam.data.model.VirtualGiftItem
import com.zoutiw.plaspam.data.model.VirtualGiftSurface
import com.zoutiw.plaspam.data.repository.VirtualGiftRepository
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

/**
 * Reusable Virtual Gifts Library Bottom Sheet accessible from:
 * - Private Chat
 * - Live Rooms
 * - User Profiles
 * - Comments and Reactions
 * - Creator Support
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaspamVirtualGiftBottomSheet(
    surface: VirtualGiftSurface,
    recipientName: String = "",
    recipientId: String = "",
    onDismiss: () -> Unit,
    onGiftSent: (gift: VirtualGiftItem, quantity: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { VirtualGiftRepository.getInstance(context) }
    val allGifts by repository.gifts.collectAsState()

    var selectedCategory by remember { mutableStateOf<VirtualGiftCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCombo by remember { mutableIntStateOf(1) }

    val displayedGifts = remember(allGifts, selectedCategory, searchQuery) {
        repository.searchGifts(searchQuery, selectedCategory)
    }

    var selectedGift by remember(displayedGifts, allGifts) {
        mutableStateOf(displayedGifts.firstOrNull() ?: allGifts.firstOrNull())
    }

    var editingCoinGift by remember { mutableStateOf<VirtualGiftItem?>(null) }
    var customCoinInput by remember { mutableStateOf("") }

    val isDark = LocalIsDarkTheme.current
    editingCoinGift?.let { targetGift ->
        VirtualGiftCoinConfigDialog(
            targetGift = targetGift,
            customCoinInput = customCoinInput,
            isDark = isDark,
            onInputChange = { customCoinInput = it },
            onSave = { parsed ->
                repository.configureGiftCoinValue(targetGift.id, parsed)
                if (selectedGift?.id == targetGift.id) {
                    selectedGift = targetGift.copy(coinValue = parsed)
                }
            },
            onDismiss = { editingCoinGift = null }
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        containerColor = PlaspamGlassTokens.SheetSurface,
        scrimColor = PlaspamGlassTokens.SheetScrim,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(PlaspamGlassTokens.SheetDragHandle)
            )
        },
        modifier = modifier.testTag("plaspam_virtual_gift_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PlaspamGlassTokens.SheetSurface)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            // 1. Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 50.dp,
                                elevation = 4.dp,
                                gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = surface.kreyolTitle,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = PlaspamGlassTokens.TextPrimary
                        )
                        Text(
                            text = if (recipientName.isNotBlank()) {
                                "Bibliyotèk 28 Kado 3D • Pou $recipientName"
                            } else {
                                "Bibliyotèk Kado Vityèl 3D • 6 Kategori Ofisyèl"
                            },
                            fontSize = 11.5.sp,
                            color = PlaspamGlassTokens.TextSecondary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .plaspam3DGlassOrb(elevation = 3.dp)
                        .clickable { onDismiss() }
                        .testTag("virtual_gift_sheet_close_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            // 2. Search Capsule
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .height(36.dp)
                    .plaspam3DFrostedWhitePill(cornerRadius = 18.dp, elevation = 1.5.dp)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = PlaspamGlassTokens.TextPrimary
                        ),
                        cursorBrush = SolidColor(PlaspamGlassTokens.PrimaryIndigo),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("virtual_gift_search_input"),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Chèche kado 3D (dyaman, kouwòn, yatch, lajan, tròfe...)",
                                        fontSize = 12.sp,
                                        color = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                inner()
                            }
                        }
                    )
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Efase",
                            tint = PlaspamGlassTokens.TextSecondary,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { searchQuery = "" }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 3. The 6 Official Gift Categories Filter Row (Edge-to-Edge)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("virtual_gift_categories_row"),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item(key = "cat_all") {
                    val isAllSelected = selectedCategory == null
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .then(
                                if (isAllSelected) {
                                    Modifier.plaspam3DGlossyPill(
                                        cornerRadius = 16.dp,
                                        elevation = 4.dp,
                                        gradient = PlaspamGlassTokens.BrandVioletGradient
                                    )
                                } else {
                                    Modifier.plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 1.5.dp)
                                }
                            )
                            .clickable { selectedCategory = null }
                            .padding(horizontal = 12.dp)
                            .testTag("virtual_gift_cat_all"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tout (${allGifts.size})",
                            fontSize = 12.sp,
                            fontWeight = if (isAllSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (isAllSelected) Color.White else PlaspamGlassTokens.TextPrimary
                        )
                    }
                }

                items(VirtualGiftCategory.entries, key = { it.id }) { cat ->
                    val isSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .then(
                                if (isSelected) {
                                    Modifier.plaspam3DGlossyPill(
                                        cornerRadius = 16.dp,
                                        elevation = 4.dp,
                                        gradient = PlaspamGlassTokens.BrandVioletGradient
                                    )
                                } else {
                                    Modifier.plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 1.5.dp)
                                }
                            )
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 11.dp)
                            .testTag("virtual_gift_cat_${cat.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else Color(cat.accentColorHex),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = cat.displayTitle,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isSelected) Color.White else PlaspamGlassTokens.TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 4. Lazy Loaded 3D Gifts Grid (4 columns)
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .testTag("virtual_gift_lazy_grid")
            ) {
                items(displayedGifts.distinctBy { it.id }, key = { it.id }) { gift ->
                    VirtualGiftGridItemCard(
                        gift = gift,
                        isSelected = selectedGift?.id == gift.id,
                        isDark = isDark,
                        onSelect = { selectedGift = gift },
                        onEditCoin = {
                            customCoinInput = gift.coinValue.toString()
                            editingCoinGift = gift
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 5. Combo Selector + Send Action Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(1, 5, 10, 99).forEach { combo ->
                        val isComboActive = selectedCombo == combo
                        Box(
                            modifier = Modifier
                                .height(32.dp)
                                .then(
                                    if (isComboActive) {
                                        Modifier.plaspam3DGlossyPill(
                                            cornerRadius = 16.dp,
                                            elevation = 3.dp,
                                            gradient = PlaspamGlassTokens.BrandVioletGradient
                                        )
                                    } else {
                                        Modifier.plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 1.5.dp)
                                    }
                                )
                                .clickable { selectedCombo = combo }
                                .padding(horizontal = 10.dp)
                                .testTag("virtual_gift_combo_$combo"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "x$combo",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isComboActive) Color.White else PlaspamGlassTokens.TextPrimary
                            )
                        }
                    }
                }

                val activeGift = selectedGift
                val totalCoins = (activeGift?.coinValue ?: 0) * selectedCombo
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .plaspam3DGlossyPill(
                            cornerRadius = 19.dp,
                            elevation = 5.dp,
                            gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                        )
                        .clickable(enabled = activeGift != null) {
                            activeGift?.let { giftToSend ->
                                repository.recordGiftSent(
                                    gift = giftToSend,
                                    quantity = selectedCombo,
                                    recipientId = recipientId,
                                    recipientName = recipientName,
                                    surface = surface
                                )
                                onGiftSent(giftToSend, selectedCombo)
                            }
                        }
                        .padding(horizontal = 16.dp)
                        .testTag("virtual_gift_send_confirm_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (activeGift != null) {
                            "${surface.actionLabel} • ${activeGift.name} ($totalCoins 💎)"
                        } else {
                            surface.actionLabel
                        },
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
