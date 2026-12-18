package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.EmojiCategory
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

/**
 * Floating 3D Frosted Glass Emoji Picker Overlay for Post Reactions.
 * - Shows 6 spring-animated default 3D reactions (Renmen, Adore, Ri, Dife, Bravo, Wòw)
 * - Includes an expand (+) button that reveals a wider collection of 3D emojis by category
 */
@Composable
fun PostReactionPickerOverlay(
    postId: String,
    selectedReaction: PostReactionOption?,
    onSelectReaction: (PostReactionOption) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val emojiRepository = remember { EmojiRepository.getInstance(context) }
    val allEmojis by emojiRepository.emojis.collectAsState()
    var isExpandedCatalog by remember { mutableStateOf(false) }
    var activeCategory by remember { mutableStateOf(EmojiCategory.ALL) }

    val overlayScale = remember { Animatable(0.75f) }
    LaunchedEffect(Unit) {
        overlayScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val categories = remember {
        listOf(
            EmojiCategory.ALL,
            EmojiCategory.EMOTIONS,
            EmojiCategory.LOVE,
            EmojiCategory.GESTURES,
            EmojiCategory.LUXURY,
            EmojiCategory.ENTERTAINMENT,
            EmojiCategory.GIFTS
        )
    }

    val catalogEmojis = remember(activeCategory, allEmojis) {
        emojiRepository.getByCategory(activeCategory)
    }

    val isDarkOverlay = LocalIsDarkTheme.current
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = if (isDarkOverlay) Color(0xFA131928) else Color(0xFAFFFFFF),
        tonalElevation = 0.dp,
        shadowElevation = 14.dp,
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.verticalGradient(
                colors = if (isDarkOverlay) {
                    listOf(Color(0x5594A3B8), Color(0xFF334155), Color(0xFF4C1D95))
                } else {
                    listOf(Color(0xFFFFFFFF), Color(0xFFDCE4FF), Color(0xFFE9D5FF))
                }
            )
        ),
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .widthIn(min = 280.dp, max = 352.dp)
            .graphicsLayer {
                scaleX = overlayScale.value
                scaleY = overlayScale.value
                transformOrigin = TransformOrigin(0.2f, 1f)
            }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            .testTag("post_reaction_overlay_$postId")
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = if (isDarkOverlay) {
                            listOf(Color(0xFF182034), Color(0xFF131928), Color(0xFF0F172A))
                        } else {
                            listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFC), Color(0xFFF1F5F9))
                        }
                    )
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            // Quick 3D Reactions Row + Expand (+) Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PostReactionStore.defaultQuickReactions.forEachIndexed { index, option ->
                    val isSelected = selectedReaction?.id == option.id
                    val itemScale = remember { Animatable(0.35f) }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(index * 22L)
                        itemScale.animateTo(
                            targetValue = if (isSelected) 1.18f else 1.0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .graphicsLayer {
                                scaleX = itemScale.value
                                scaleY = itemScale.value
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectReaction(option) }
                            .testTag("post_quick_reaction_${option.id}_$postId")
                    ) {
                        Plaspam3DEmojiImage(
                            filePath = option.filePath,
                            contentDescription = option.label,
                            size = 30.dp,
                            eagerInlineLoad = true
                        )
                    }
                }

                // Expand / Collapse button (+) to browse the wider collection of 3D emojis
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .plaspam3DGlassOrb(
                            elevation = 2.dp,
                            isActive = isExpandedCatalog,
                            tint = Color(0xFFEEF2FF)
                        )
                        .clickable { isExpandedCatalog = !isExpandedCatalog }
                        .testTag("expand_post_reactions_btn_$postId")
                ) {
                    Icon(
                        imageVector = if (isExpandedCatalog) Icons.Default.Close else Icons.Default.Add,
                        contentDescription = if (isExpandedCatalog) "Fèmen meni emoji" else "Plis emoji",
                        tint = PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Expanded Wider Emoji Collection
            AnimatedVisibility(
                visible = isExpandedCatalog,
                enter = fadeIn() + scaleIn(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ),
                exit = fadeOut() + scaleOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    HorizontalDivider(
                        color = Color(0xFFE2E8F0),
                        thickness = 0.8.dp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    // Category chips row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(categories, key = { it.id }) { category ->
                            val isCatSelected = activeCategory == category
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isCatSelected) PlaspamIndigoPrimary else Color(0xFFEEF2FF),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isCatSelected) PlaspamIndigoPrimary else Color(0xFFC7D2FE)
                                ),
                                modifier = Modifier
                                    .clickable { activeCategory = category }
                                    .testTag("post_emoji_cat_${category.id}_$postId")
                            ) {
                                Text(
                                    text = category.displayNameKreyol,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = if (isCatSelected) Color.White else PlaspamGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Scrollable grid of 3D emojis from EmojiRepository
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .testTag("post_expanded_emoji_grid_$postId"),
                        contentPadding = PaddingValues(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(catalogEmojis, key = { it.id }) { emojiItem ->
                            val option = remember(emojiItem) { PostReactionStore.fromEmojiItem(emojiItem) }
                            val isThisSelected = selectedReaction?.id == option.id
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .graphicsLayer {
                                        val s = if (isThisSelected) 1.15f else 1.0f
                                        scaleX = s
                                        scaleY = s
                                    }
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { onSelectReaction(option) }
                                    .testTag("post_picker_emoji_${emojiItem.id}_$postId")
                            ) {
                                Plaspam3DEmojiImage(
                                    filePath = emojiItem.filePath,
                                    contentDescription = emojiItem.name,
                                    size = 32.dp,
                                    eagerInlineLoad = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
