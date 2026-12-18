package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.LiveGiftCategory
import com.zoutiw.plaspam.data.model.LiveGiftItem
import com.zoutiw.plaspam.data.model.LivePKBattleState

// ==================== 3. VIRTUAL GIFTS 3D BOTTOM SHEET PANEL ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveGiftBottomSheetPanel(
    catalog: List<LiveGiftItem>,
    userCoinBalance: Int,
    onSendGift: (LiveGiftItem, Int) -> Unit,
    onRechargeCoins: (Int) -> Unit,
    onDismiss: () -> Unit,
    pkBattleState: LivePKBattleState? = null,
    initialTargetContenderSide: Int = 1,
    onSendGiftToTarget: ((LiveGiftItem, Int, Int) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember { mutableStateOf(LiveGiftCategory.POPULAR) }
    val filteredGifts = remember(catalog, selectedCategory) {
        catalog.filter { it.category == selectedCategory }
    }
    var selectedGift by remember(selectedCategory) {
        mutableStateOf(filteredGifts.firstOrNull() ?: catalog.first())
    }
    var selectedCombo by remember { mutableIntStateOf(1) }
    var selectedContenderSide by remember(initialTargetContenderSide) {
        mutableIntStateOf(initialTargetContenderSide)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xF20B061A),
        scrimColor = Color.Black.copy(alpha = 0.45f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("live_gift_bottom_sheet")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = LiveImperialGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Plaspam 3D Virtual Gifts",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "Dimensional 3D lighting & verified wallet",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = LiveDeepViolet,
                    border = BorderStroke(1.dp, LiveImperialGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .clickable { onRechargeCoins(5000) }
                        .testTag("live_wallet_recharge_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Diamond,
                            contentDescription = "Coins",
                            tint = LiveImperialGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "%,d".format(userCoinBalance),
                            color = LiveImperialGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            modifier = Modifier.testTag("live_coin_balance_text")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(LiveNeonPink),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Top up coins",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            if (pkBattleState != null && pkBattleState.isActive) {
                val nameA = pkBattleState.contenderA?.username ?: "Co-Host 1"
                val nameB = pkBattleState.contenderB?.username ?: pkBattleState.opponentUser.username
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_gift_battle_target_selector"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sipòte:",
                        color = LiveImperialGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selectedContenderSide == 1) LiveElectricBlue.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f),
                        border = BorderStroke(
                            1.dp,
                            if (selectedContenderSide == 1) LiveElectricBlue else Color.White.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedContenderSide = 1 }
                            .testTag("live_gift_target_contender_a")
                    ) {
                        Text(
                            text = "⚡ @$nameA",
                            color = if (selectedContenderSide == 1) LiveElectricBlue else Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selectedContenderSide == 2) LiveNeonPink.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f),
                        border = BorderStroke(
                            1.dp,
                            if (selectedContenderSide == 2) LiveNeonPink else Color.White.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedContenderSide = 2 }
                            .testTag("live_gift_target_contender_b")
                    ) {
                        Text(
                            text = "🔥 @$nameB",
                            color = if (selectedContenderSide == 2) LiveNeonPink else Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val officialCategories = remember {
                listOf(
                    LiveGiftCategory.RICHES_LAJAN,
                    LiveGiftCategory.DIAMONDS_BIJOU,
                    LiveGiftCategory.LUXURY_LIFESTYLE,
                    LiveGiftCategory.GIFTS_SURPRISES,
                    LiveGiftCategory.VIP_PREMIUM,
                    LiveGiftCategory.ACHIEVEMENTS_REWARDS
                )
            }
            val legacyCategories = remember {
                listOf(
                    LiveGiftCategory.POPULAR,
                    LiveGiftCategory.LOVE,
                    LiveGiftCategory.LUXURY,
                    LiveGiftCategory.CRYSTAL,
                    LiveGiftCategory.VIP,
                    LiveGiftCategory.CARS,
                    LiveGiftCategory.FANTASY
                )
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_official_gift_category_row")
            ) {
                items(officialCategories) { category ->
                    val isSelected = category == selectedCategory
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) LiveImperialGold else Color.White.copy(alpha = 0.10f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) Color.White else LiveImperialGold.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .clickable { selectedCategory = category }
                            .testTag("gift_category_tab_${category.name.lowercase()}")
                    ) {
                        Text(
                            text = category.displayTitle,
                            color = if (isSelected) Color(0xFF0B061A) else Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_gift_category_row")
            ) {
                items(legacyCategories) { category ->
                    val isSelected = category == selectedCategory
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) LiveNeonPink else Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) LiveImperialGold else Color.White.copy(alpha = 0.14f)
                        ),
                        modifier = Modifier
                            .clickable { selectedCategory = category }
                            .testTag("gift_category_tab_${category.name.lowercase()}")
                    ) {
                        Text(
                            text = category.displayTitle,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.78f),
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (pkBattleState?.isActive == true) 136.dp else 185.dp)
            ) {
                items(filteredGifts, key = { it.id }) { gift ->
                    LiveGiftGridItemCard(
                        gift = gift,
                        isSelected = selectedGift.id == gift.id,
                        onSelect = { selectedGift = gift }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val totalRequiredCoins = selectedGift.coinPrice * selectedCombo
            val canAfford = userCoinBalance >= totalRequiredCoins

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(1, 5, 10, 99).forEach { combo ->
                        val active = selectedCombo == combo
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) LiveElectricBlue.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.07f),
                            border = BorderStroke(
                                1.dp,
                                if (active) LiveElectricBlue else Color.White.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier
                                .clickable { selectedCombo = combo }
                                .testTag("live_gift_combo_$combo")
                        ) {
                            Text(
                                text = "x$combo",
                                color = if (active) LiveElectricBlue else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (onSendGiftToTarget != null) {
                            onSendGiftToTarget(selectedGift, selectedCombo, selectedContenderSide)
                        } else {
                            onSendGift(selectedGift, selectedCombo)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canAfford) LiveNeonPink else Color(0xFF4A2545)
                    ),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("live_send_gift_confirm_button")
                ) {
                    Text(
                        text = if (canAfford) {
                            "Send ${selectedGift.name} ($totalRequiredCoins)"
                        } else {
                            "Top Up Coins ($totalRequiredCoins)"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
