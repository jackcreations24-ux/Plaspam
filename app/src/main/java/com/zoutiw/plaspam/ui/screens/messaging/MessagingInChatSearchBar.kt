package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.PlaspamRose
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Synchronized 3D Glassmorphism In-Chat Message Search Bar.
 * Harmonizes with the active conversation wallpaper preset (`bgPreset`), provides live match counts,
 * Up/Down match navigation, a horizontal quick-jump strip of matched messages, and instant scroll sync.
 */
@Composable
fun ChatInConversationSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onCloseSearch: () -> Unit,
    matchedMessages: List<Message>,
    activeMatchOrd: Int,
    onSelectMatchOrd: (Int) -> Unit,
    onPreviousMatch: () -> Unit,
    onNextMatch: () -> Unit,
    partnerName: String,
    bgPreset: ChatBackgroundPreset,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val resultsStripState = rememberLazyListState()
    val hasQuery = query.trim().isNotEmpty()
    val matchCount = matchedMessages.size
    val safeActiveOrd = if (matchCount == 0) 0 else activeMatchOrd.coerceIn(0, matchCount - 1)

    LaunchedEffect(safeActiveOrd, matchCount) {
        if (matchCount > 0) {
            resultsStripState.animateScrollToItem(safeActiveOrd)
        }
    }

    val isDark = LocalIsDarkTheme.current
    val barShape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .shadow(
                elevation = if (isDark) 0.dp else 7.dp,
                shape = barShape,
                ambientColor = bgPreset.accentColor.copy(alpha = 0.22f),
                spotColor = bgPreset.accentColor.copy(alpha = 0.26f)
            )
            .clip(barShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(
                            Color(0xFF0B1120).copy(alpha = 0.98f),
                            Color(0xFF0F172A).copy(alpha = 0.95f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.96f),
                            PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.93f)
                        )
                    }
                ),
                shape = barShape
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        bgPreset.accentColor.copy(alpha = 0.45f),
                        PlaspamGlassTokens.CoolBorder,
                        bgPreset.accentColor.copy(alpha = 0.35f)
                    )
                ),
                shape = barShape
            )
            .testTag("chat_in_conversation_search_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // 3D Glass Search Icon Orb harmonized with active chat preset
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .plaspam3DGlassOrb(elevation = 3.dp, isActive = hasQuery),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Chèche mesaj",
                        tint = bgPreset.accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Search Text Input Capsule
                val inputShape = RoundedCornerShape(14.dp)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 36.dp)
                        .clip(inputShape)
                        .background(
                            PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.90f),
                            inputShape
                        )
                        .border(
                            width = 0.8.dp,
                            color = if (hasQuery) bgPreset.accentColor.copy(alpha = 0.40f) else PlaspamGlassTokens.CoolBorder,
                            shape = inputShape
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Chèche mesaj nan chat la...",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.5.sp,
                                    color = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.75f)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PlaspamGlassTokens.TextPrimary
                            ),
                            cursorBrush = SolidColor(bgPreset.accentColor),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    keyboardController?.hide()
                                    if (matchCount > 0) {
                                        onNextMatch()
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .testTag("chat_message_search_input")
                        )
                    }

                    if (query.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(PlaspamGlassTokens.TextSecondary.copy(alpha = 0.14f))
                                .clickable { onClearQuery() }
                                .testTag("chat_search_clear_query_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Efase tèks rechèch",
                                tint = PlaspamGlassTokens.TextSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                // Live Match Counter Pill ("1/3" or "0/0")
                if (hasQuery) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (matchCount > 0) {
                            bgPreset.accentColor.copy(alpha = 0.14f)
                        } else {
                            PlaspamRose.copy(alpha = 0.12f)
                        },
                        border = BorderStroke(
                            0.8.dp,
                            if (matchCount > 0) bgPreset.accentColor.copy(alpha = 0.35f) else PlaspamRose.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.testTag("chat_search_match_counter")
                    ) {
                        Text(
                            text = if (matchCount > 0) "${safeActiveOrd + 1}/$matchCount" else "0/0",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp
                            ),
                            color = if (matchCount > 0) bgPreset.accentColor else PlaspamRose,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Up (Older match) button
                IconButton(
                    onClick = onPreviousMatch,
                    enabled = matchCount > 0,
                    modifier = Modifier
                        .size(32.dp)
                        .plaspam3DGlassOrb(elevation = 2.dp, isActive = matchCount > 1)
                        .alpha(if (matchCount > 0) 1f else 0.42f)
                        .testTag("chat_search_prev_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Mesaj anvan",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Down (Newer match) button
                IconButton(
                    onClick = onNextMatch,
                    enabled = matchCount > 0,
                    modifier = Modifier
                        .size(32.dp)
                        .plaspam3DGlassOrb(elevation = 2.dp, isActive = matchCount > 1)
                        .alpha(if (matchCount > 0) 1f else 0.42f)
                        .testTag("chat_search_next_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Mesaj apre",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Close Search Bar button
                IconButton(
                    onClick = onCloseSearch,
                    modifier = Modifier
                        .size(32.dp)
                        .plaspam3DGlassOrb(elevation = 2.dp)
                        .testTag("chat_search_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen rechèch",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Synchronized Match Results Strip or Empty State Notice when query is non-blank
            if (hasQuery) {
                if (matchCount == 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .testTag("chat_search_empty_notice"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = PlaspamRose,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Pa gen mesaj ki koresponn ak \"${query.trim()}\"",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = PlaspamGlassTokens.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    val partnerShortName = remember(partnerName) {
                        partnerName.trim().substringBefore(" ").ifBlank { "Patnè" }
                    }
                    LazyRow(
                        state = resultsStripState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_search_results_strip"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                    ) {
                        items(matchCount, key = { idx -> matchedMessages[idx].id }) { ord ->
                            val matchedMsg = matchedMessages[ord]
                            val isSelectedMatch = ord == safeActiveOrd
                            val cleanPreview = remember(matchedMsg) {
                                extractSearchableMessageText(matchedMsg)
                            }
                            val senderPrefix = if (matchedMsg.isOutgoing) "Ou" else partnerShortName
                            val formattedTime = remember(matchedMsg.timestamp) {
                                val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
                                sdf.format(Date(matchedMsg.timestamp))
                            }
                            val chipShape = RoundedCornerShape(12.dp)
                            Surface(
                                onClick = { onSelectMatchOrd(ord) },
                                shape = chipShape,
                                color = if (isSelectedMatch) {
                                    bgPreset.accentColor.copy(alpha = 0.15f)
                                } else {
                                    PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.80f)
                                },
                                border = BorderStroke(
                                    width = if (isSelectedMatch) 1.3.dp else 0.8.dp,
                                    color = if (isSelectedMatch) {
                                        bgPreset.accentColor
                                    } else {
                                        PlaspamGlassTokens.CoolBorder
                                    }
                                ),
                                modifier = Modifier
                                    .widthIn(min = 110.dp, max = 230.dp)
                                    .testTag("chat_search_result_chip_$ord")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "$senderPrefix:",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp
                                        ),
                                        color = if (isSelectedMatch) bgPreset.accentColor else PlaspamGlassTokens.TextPrimary
                                    )
                                    Text(
                                        text = buildSearchHighlightedAnnotatedString(cleanPreview, query),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.sp
                                        ),
                                        color = PlaspamGlassTokens.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Text(
                                        text = formattedTime,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp
                                        ),
                                        color = PlaspamGlassTokens.TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
