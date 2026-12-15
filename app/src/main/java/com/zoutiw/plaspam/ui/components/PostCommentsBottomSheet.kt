package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.TransformOrigin
import kotlinx.coroutines.delay
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Velocity
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.PlaspamRose
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush

enum class CommentSortOption(val label: String, val shortLabel: String) {
    NEWEST("Ki pi resan", "Resan"),
    OLDEST("Ki pi ansyen", "Pi ansyen"),
    RELEVANT("Ki pi enpòtan", "Ki pi enpòtan")
}

fun formatRelativeTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diffMillis = (now - timestamp).coerceAtLeast(0)
    val seconds = diffMillis / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24
    val weeks = days / 7
    val months = days / 30

    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        weeks < 4 -> "${weeks}w ago"
        months < 12 -> "${months}mo ago"
        else -> "${days / 365}y ago"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostCommentsBottomSheet(
    post: Post? = null,
    postId: String = post?.id ?: "",
    comments: List<Comment>,
    onDismissRequest: () -> Unit,
    onAddComment: (String, String, String?) -> Unit,
    onLikeComment: (String) -> Unit = {},
    onReactComment: (String, String) -> Unit = { _, _ -> },
    onUserClick: ((String) -> Unit)? = null,
    currentUser: User? = null,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var commentTextFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    var showEmojiInSheet by remember { mutableStateOf(false) }
    var replyingTo by remember { mutableStateOf<Comment?>(null) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var sortOption by remember { mutableStateOf(CommentSortOption.NEWEST) }
    var sortDropdownExpanded by remember { mutableStateOf(false) }

    // Endikatè a deklanche SÈLMAN lè gen kòmantè reyèl k ap ekri nan chan an
    val isRealCommentBeingWritten = commentTextFieldValue.text.trim().isNotEmpty()

    val activeTypingAuthorName = if (isRealCommentBeingWritten) {
        currentUser?.name ?: "Ou menm"
    } else null

    val activeTypingAvatarUrl = if (isRealCommentBeingWritten) {
        currentUser?.avatarUrl
    } else null

    val activeTypingLabel = if (replyingTo != null) {
        "ap reponn @${replyingTo?.author?.name}..."
    } else {
        "ap ekri yon kòmantè..."
    }

    val sortedComments = remember(comments, sortOption) {
        when (sortOption) {
            CommentSortOption.NEWEST -> comments.sortedByDescending { it.timestamp }
            CommentSortOption.OLDEST -> comments.sortedBy { it.timestamp }
            CommentSortOption.RELEVANT -> comments.sortedByDescending { it.likesCount }
        }
    }

    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            containerColor = PlaspamGlassTokens.PrimaryBackground,
            title = {
                Text(
                    text = "Règ Kominote ak Kòmantè",
                    fontWeight = FontWeight.ExtraBold,
                    color = PlaspamGlassTokens.TextPrimary
                )
            },
            text = {
                Text(
                    text = "1. Rete poliman ak respè nan mitan itilizatè yo.\n2. Pa pibliye spam ni kontni ki pa apwopriye.\n3. Sèvi ak bouton reponn lan pou kenbe konvèsasyon yo an pye bwa (tree) nan kòmantè a.",
                    color = PlaspamGlassTokens.TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showRulesDialog = false }) {
                    Text(
                        text = "Mwen konprann",
                        fontWeight = FontWeight.Bold,
                        color = PlaspamGlassTokens.PrimaryIndigo
                    )
                }
            }
        )
    }

    val blockSheetSwipeNestedScroll = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset = Offset(x = 0f, y = available.y)

            override suspend fun onPostFling(
                consumed: Velocity,
                available: Velocity
            ): Velocity = Velocity(x = 0f, y = available.y)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .draggable(
                        state = rememberDraggableState {},
                        orientation = Orientation.Vertical
                    )
                    .padding(top = 10.dp, bottom = 4.dp)
                    .testTag("comments_sheet_drag_handle"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.5.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = if (isDark) {
                                    listOf(
                                        Color(0xFF334155),
                                        Color(0xFF6366F1),
                                        Color(0xFF334155)
                                    )
                                } else {
                                    listOf(
                                        Color(0xFFCBD5E1),
                                        Color(0xFFA5B4FC),
                                        Color(0xFFCBD5E1)
                                    )
                                }
                            )
                        )
                )
            }
        },
        containerColor = PlaspamGlassTokens.PrimaryBackground,
        modifier = modifier.testTag("post_comments_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .nestedScroll(blockSheetSwipeNestedScroll)
                .draggable(
                    state = rememberDraggableState {},
                    orientation = Orientation.Vertical
                )
                .background(PlaspamGlassTokens.PrimaryBackground)
                .padding(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 6.dp)
                .testTag("post_comments_sheet_content")
        ) {
            // Unified Single-Row 3D Glassmorphism Header Control Block: Title, Counter, Info rules icon & Sort Dropdown Selector
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("comments_header_control_block")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 0.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Group: Title, 3D Glossy Counter Pill, and 3D Glass Info Orb
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Kòmantè",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 2.dp,
                                    gradient = PlaspamGlassTokens.BrandVioletGradient
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${comments.size}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                ),
                                color = Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .plaspam3DGlassOrb(
                                    elevation = 2.dp,
                                    tint = if (isDark) Color(0xFF1E1B4B) else Color(0xFFEEF2FF)
                                )
                                .clickable { showRulesDialog = true }
                                .testTag("comment_rules_info_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Règ kòmantè",
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // Compact 3D Frosted Glass Sort Dropdown Selector Anchor
                    Box {
                        Box(
                            modifier = Modifier
                                .plaspam3DFrostedWhitePill(
                                    cornerRadius = 14.dp,
                                    elevation = 2.dp
                                )
                                .clickable { sortDropdownExpanded = true }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("sort_dropdown_trigger")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = sortOption.shortLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = PlaspamGlassTokens.PrimaryIndigo
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Chwazi triye",
                                    tint = PlaspamGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = sortDropdownExpanded,
                            onDismissRequest = { sortDropdownExpanded = false },
                            containerColor = PlaspamGlassTokens.PrimaryWhite,
                            modifier = Modifier.background(PlaspamGlassTokens.PrimaryWhite)
                        ) {
                            CommentSortOption.values().forEach { option ->
                                val isSelected = sortOption == option
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = option.label,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    fontSize = 13.sp,
                                                    color = if (isSelected) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary
                                                )
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Chwazi",
                                                    tint = PlaspamGlassTokens.PrimaryIndigo,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        sortOption = option
                                        sortDropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("sort_menu_${option.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                // Subtle glass hairline divider underneath the unified single-row controls
                HorizontalDivider(
                    thickness = 0.8.dp,
                    color = PlaspamGlassTokens.CoolBorder,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            // Comments Tree List (Sorted)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .height(320.dp)
                    .pointerInput(showEmojiInSheet) {
                        if (showEmojiInSheet) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                showEmojiInSheet = false
                            }
                        }
                    }
                    .testTag("comments_bottom_sheet_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (sortedComments.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Pa gen kòmantè ankò. Se ou menm ki pou kòmanse konvèsasyon an!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlaspamGlassTokens.TextSecondary
                            )
                        }
                    }
                } else {
                    itemsIndexed(sortedComments, key = { _, c -> c.id }) { index, comment ->
                        CommentTreeItem(
                            comment = comment,
                            isFirst = index == 0,
                            onLike = onLikeComment,
                            onReact = { cId, reaction -> onReactComment(cId, reaction) },
                            onReplyClick = { target ->
                                replyingTo = target
                                val mention = "@${target.author.name} "
                                commentTextFieldValue = TextFieldValue(
                                    text = mention,
                                    selection = TextRange(mention.length)
                                )
                            },
                            onUserClick = onUserClick,
                            onDismissSheet = onDismissRequest
                        )
                    }
                }

                // Real-time typing indicator inside the comments stream - deklannche sèlman lè gen kòmantè reyèl k ap ekri
                item(key = "typing_indicator_item") {
                    AnimatedVisibility(
                        visible = isRealCommentBeingWritten && activeTypingAuthorName != null,
                        enter = fadeIn(tween(250)) + expandVertically(tween(250)),
                        exit = fadeOut(tween(200)) + shrinkVertically(tween(200))
                    ) {
                        activeTypingAuthorName?.let { name ->
                            TypingCommentBubbleItem(
                                authorName = name,
                                avatarUrl = activeTypingAvatarUrl,
                                statusLabel = activeTypingLabel,
                                modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 3D Frosted Lavender Glass Replying-To Banner
            replyingTo?.let { target ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = if (isDark) {
                                    listOf(Color(0xFF1E1B4B), Color(0xFF1E163D))
                                } else {
                                    listOf(Color(0xFFEEF2FF), Color(0xFFF5F3FF))
                                }
                            )
                        )
                        .border(
                            1.dp,
                            if (isDark) Color(0xFF3730A3) else Color(0xFFC7D2FE),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Reponn ak @${target.author.name}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = PlaspamGlassTokens.PrimaryIndigo
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .plaspam3DGlassOrb(elevation = 2.dp)
                            .clickable {
                                replyingTo = null
                                if (commentTextFieldValue.text.startsWith("@${target.author.name}")) {
                                    commentTextFieldValue = TextFieldValue("")
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Anile repons",
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            // 3D Glassmorphism Comment Input Composer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Auto-expanding 3D Frosted White Glass TextField capsule with emoji orb inside on the right
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp, max = 110.dp)
                        .shadow(
                            elevation = 2.dp,
                            shape = RoundedCornerShape(20.dp),
                            ambientColor = Color(0x140F172A),
                            spotColor = Color(0x185145E5)
                        )
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = if (isDark) {
                                    listOf(
                                        Color(0xFF0F172A),
                                        Color(0xFF0B1120)
                                    )
                                } else {
                                    listOf(
                                        Color(0xFFFFFFFF),
                                        Color(0xFFF8FAFC)
                                    )
                                }
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = if (isDark) {
                                    listOf(
                                        Color(0xFF334155),
                                        Color(0xFF1E293B)
                                    )
                                } else {
                                    listOf(
                                        Color(0xFFE2E8F0),
                                        Color(0xFFCBD5E1)
                                    )
                                }
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 13.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Inline3DEmojiInputField(
                            value = commentTextFieldValue.text,
                            onValueChange = { updated ->
                                commentTextFieldValue = TextFieldValue(updated, TextRange(updated.length))
                            },
                            placeholder = if (replyingTo != null) "Reponn @${replyingTo?.author?.name}..." else "Ekri yon kòmantè...",
                            placeholderColor = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.7f),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.5.sp,
                                color = PlaspamGlassTokens.TextPrimary
                            ),
                            cursorBrush = SolidColor(PlaspamGlassTokens.PrimaryIndigo),
                            inlineEmojiSize = 21.sp,
                            maxLines = 5,
                            modifier = Modifier
                                .weight(1f)
                                .pointerInput(showEmojiInSheet) {
                                    if (showEmojiInSheet) {
                                        awaitEachGesture {
                                            awaitFirstDown(requireUnconsumed = false)
                                            showEmojiInSheet = false
                                        }
                                    }
                                }
                                .padding(vertical = 4.dp),
                            textFieldTestTag = "sheet_comment_input_field"
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        var showVirtualGiftSheet by remember { mutableStateOf(false) }

                        // 3D Virtual Gift Orb inside the comment input bar for Comments & Reactions
                        Box(
                            modifier = Modifier
                                .padding(bottom = 1.dp)
                                .size(28.dp)
                                .plaspam3DGlassOrb(
                                    elevation = 2.dp,
                                    tint = if (isDark) {
                                        if (showVirtualGiftSheet) Color(0xFF451A03) else Color(0xFF1E293B)
                                    } else {
                                        if (showVirtualGiftSheet) Color(0xFFFEF3C7) else Color(0xFFF8FAFC)
                                    }
                                )
                                .clickable { showVirtualGiftSheet = true }
                                .testTag("sheet_virtual_gift_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.CardGiftcard,
                                contentDescription = "Kado 3D",
                                tint = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        if (showVirtualGiftSheet) {
                            PlaspamVirtualGiftBottomSheet(
                                surface = com.zoutiw.plaspam.data.model.VirtualGiftSurface.COMMENTS_REACTIONS,
                                recipientName = post?.author?.name ?: "Kreyatè",
                                recipientId = post?.author?.id ?: postId,
                                onGiftSent = { gift, qty ->
                                    val giftCommentPayload = "[3d:${gift.id}] 🎁 ${gift.name} x$qty (${gift.coinValue * qty} 💎)"
                                    onAddComment(postId, giftCommentPayload, replyingTo?.id)
                                    replyingTo = null
                                    showVirtualGiftSheet = false
                                },
                                onDismiss = { showVirtualGiftSheet = false }
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // 3D Glass Emoji Toggle Orb inside on the right
                        Box(
                            modifier = Modifier
                                .padding(bottom = 1.dp)
                                .size(28.dp)
                                .plaspam3DGlassOrb(
                                    elevation = 2.dp,
                                    tint = if (isDark) {
                                        if (showEmojiInSheet) Color(0xFF1E1B4B) else Color(0xFF1E293B)
                                    } else {
                                        if (showEmojiInSheet) Color(0xFFEEF2FF) else Color(0xFFF8FAFC)
                                    }
                                )
                                .clickable { showEmojiInSheet = !showEmojiInSheet }
                                .testTag("sheet_emoji_toggle_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SentimentSatisfiedAlt,
                                contentDescription = "Emoji",
                                tint = if (showEmojiInSheet) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // 3D Glossy Violet-Blue Send Orb when active, 3D Pearl-Glass Orb when idle
                val context = LocalContext.current
                val emojiRepo = remember { EmojiRepository.getInstance(context) }
                val hasText = commentTextFieldValue.text.isNotBlank()
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .then(
                            if (hasText) {
                                Modifier.plaspam3DGlossyPill(
                                    cornerRadius = 18.dp,
                                    elevation = 4.dp,
                                    gradient = PlaspamGlassTokens.BrandVioletGradient
                                )
                            } else {
                                Modifier.plaspam3DGlassOrb(elevation = 2.dp)
                            }
                        )
                        .clickable(enabled = hasText) {
                            if (hasText) {
                                val normalizedComment = normalizeInline3DEmojisForStorage(commentTextFieldValue.text, emojiRepo)
                                onAddComment(postId, normalizedComment, replyingTo?.id)
                                commentTextFieldValue = TextFieldValue("")
                                replyingTo = null
                                showEmojiInSheet = false
                            }
                        }
                        .testTag("sheet_send_comment_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Voye",
                        tint = if (hasText) Color.White else PlaspamGlassTokens.TextSecondary.copy(alpha = 0.55f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (showEmojiInSheet) {
                val context = LocalContext.current
                val emojiRepo = remember { EmojiRepository.getInstance(context) }
                Plaspam3DEmojiPicker(
                    onEmojiSelected = { emojiItem ->
                        commentTextFieldValue = insertInline3DEmojiInTextFieldValue(commentTextFieldValue, emojiItem, emojiRepo)
                    },
                    onLegacyEmojiSelected = { emoji: String ->
                        val current = commentTextFieldValue.text
                        val sel = commentTextFieldValue.selection.start
                        val newText = if (sel in 0..current.length) {
                            current.substring(0, sel) + emoji + current.substring(sel)
                        } else {
                            current + emoji
                        }
                        val newPos = (if (sel in 0..current.length) sel else current.length) + emoji.length
                        commentTextFieldValue = TextFieldValue(newText, TextRange(newPos))
                    },
                    onBackspaceClick = {
                        commentTextFieldValue = deleteBeforeCursorOr3DEmoji(commentTextFieldValue, emojiRepo)
                    },
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
fun CommentTreeItem(
    comment: Comment,
    isFirst: Boolean,
    onLike: (String) -> Unit,
    onReact: (String, String) -> Unit,
    onReplyClick: (Comment) -> Unit,
    onUserClick: ((String) -> Unit)? = null,
    onDismissSheet: (() -> Unit)? = null,
    depth: Int = 0
) {
    val isDark = LocalIsDarkTheme.current
    var expandedReplies by remember { mutableStateOf(false) }
    var isExpandedText by remember { mutableStateOf(false) }
    var showReactionPicker by remember { mutableStateOf(false) }
    val lineColor = PlaspamGlassTokens.PrimaryIndigo.copy(alpha = if (isDark) 0.45f else 0.35f)

    val handleAuthorProfileClick: () -> Unit = {
        if (onUserClick != null) {
            onDismissSheet?.invoke()
            onUserClick(comment.author.id)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = (depth * 18).dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // 3D Glossy Gradient Framed Avatar
            AsyncImage(
                model = comment.author.avatarUrl,
                contentDescription = "Avatar ${comment.author.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(if (depth == 0) 36.dp else 28.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xFF6366F1),
                                    Color(0xFF7C3AED),
                                    Color(0xFF334155)
                                )
                            } else {
                                listOf(
                                    Color(0xFFC7D2FE),
                                    Color(0xFFE9D5FF),
                                    Color(0xFFFBCFE8)
                                )
                            }
                        ),
                        shape = CircleShape
                    )
                    .clickable(enabled = onUserClick != null, onClick = handleAuthorProfileClick)
                    .testTag("comment_avatar_${comment.id}")
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                // Floating 3D Glass Reaction Picker Bar triggered on long-press
                AnimatedVisibility(
                    visible = showReactionPicker,
                    enter = fadeIn() + scaleIn(transformOrigin = TransformOrigin(0f, 0f)),
                    exit = fadeOut() + scaleOut()
                ) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .plaspamWhiteGlassCard(
                                cornerRadius = 22.dp,
                                elevation = 8.dp
                            )
                            .testTag("reaction_picker_${comment.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("❤️", "🔥", "💡", "👏", "😂", "🎯", "💎", "😍").forEach { emoji ->
                                Text(
                                    text = emoji,
                                    fontSize = 20.sp,
                                    modifier = Modifier
                                        .clickable {
                                            onReact(comment.id, emoji)
                                            showReactionPicker = false
                                        }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                        .testTag("reaction_${emoji}_${comment.id}")
                                )
                            }
                        }
                    }
                }

                // 3D Frosted White Glass Comment Bubble with 100 char limit & "Li plis"
                val bubbleShape = RoundedCornerShape(
                    topStart = 6.dp,
                    topEnd = 18.dp,
                    bottomEnd = 18.dp,
                    bottomStart = 18.dp
                )
                Surface(
                    shape = bubbleShape,
                    color = if (depth == 0) PlaspamGlassTokens.PrimaryWhite else PlaspamGlassTokens.SecondaryPearl,
                    shadowElevation = if (isDark) 0.dp else 2.dp,
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xFF334155).copy(alpha = 0.72f),
                                    Color(0xFF1E293B).copy(alpha = 0.55f)
                                )
                            } else {
                                listOf(
                                    Color(0xFFFFFFFF),
                                    Color(0xFFE2E8F0)
                                )
                            }
                        )
                    ),
                    modifier = Modifier
                        .widthIn(min = 60.dp)
                        .pointerInput(comment.id) {
                            detectTapGestures(
                                onLongPress = { showReactionPicker = !showReactionPicker }
                            )
                        }
                        .testTag("comment_bubble_${comment.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = if (isDark) {
                                        if (depth == 0) {
                                            listOf(Color(0xFF0B1120), Color(0xFF0F172A))
                                        } else {
                                            listOf(Color(0xFF111827), Color(0xFF162033))
                                        }
                                    } else {
                                        listOf(
                                            Color(0xFFFFFFFF),
                                            if (depth == 0) Color(0xFFF8FAFC) else Color(0xFFF4F7FB)
                                        )
                                    }
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .animateContentSize()
                    ) {
                        // Author header row: Name (clickable), 3D 1st badge, bullet, relative timestamp
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = comment.author.name,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = PlaspamGlassTokens.TextPrimary,
                                modifier = Modifier
                                    .clickable(enabled = onUserClick != null, onClick = handleAuthorProfileClick)
                                    .testTag("comment_author_name_${comment.id}")
                            )
                            if (isFirst && depth == 0) {
                                Box(
                                    modifier = Modifier
                                        .plaspam3DGlossyPill(
                                            cornerRadius = 50.dp,
                                            elevation = 1.dp,
                                            gradient = PlaspamGlassTokens.BrandVioletGradient
                                        )
                                        .padding(horizontal = 6.dp, vertical = 1.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "1st",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.labelSmall,
                                color = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.55f)
                            )
                            Text(
                                text = formatRelativeTime(comment.timestamp),
                                style = MaterialTheme.typography.labelSmall,
                                color = PlaspamGlassTokens.TextSecondary,
                                modifier = Modifier.testTag("comment_timestamp_${comment.id}")
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Text content with inline 3D Emoji rendering: single emoji -> animated sticker, 2+ or text -> inline
                        val context = LocalContext.current
                        val emojiRepo = remember { EmojiRepository.getInstance(context) }
                        val allEmojisState by emojiRepo.emojis.collectAsState()
                        val (cleanCommentText, inline3DEmojis) = remember(comment.text, allEmojisState) {
                            parseTextAnd3DEmojis(comment.text, emojiRepo)
                        }
                        val isSingleAnimatedSticker = cleanCommentText.isBlank() && inline3DEmojis.size == 1
                        val isLongText = cleanCommentText.length > 100

                        if (isSingleAnimatedSticker) {
                            inline3DEmojis.firstOrNull()?.let { firstEmoji ->
                                Animated3DEmojiSticker(
                                    emojiItem = firstEmoji,
                                    stickerSize = 68.dp,
                                    modifier = Modifier.testTag("comment_3d_emojis_${comment.id}")
                                )
                            }
                        } else {
                            InlineRich3DEmojiText(
                                text = comment.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlaspamGlassTokens.TextPrimary,
                                inlineEmojiSize = if (cleanCommentText.isBlank()) 28.sp else 21.sp,
                                maxLines = if (isExpandedText) Int.MAX_VALUE else 4,
                                modifier = Modifier.testTag("comment_text_${comment.id}")
                            )
                        }

                        if (isLongText) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isExpandedText) "Wè mwens" else "Li plis",
                                color = PlaspamGlassTokens.PrimaryIndigo,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier
                                    .clickable { isExpandedText = !isExpandedText }
                                    .testTag("comment_read_more_${comment.id}")
                            )
                        }
                    }
                }

                // Refined 3D Action Row: Reponn with inline reply counter pill, Like/Reaction Trigger, and 3D Glass Reaction Badge
                Row(
                    modifier = Modifier
                        .padding(top = 5.dp, start = 4.dp)
                        .testTag("comment_actions_${comment.id}"),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reponn button with inline 3D Frosted Lavender reply badge counter
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Reponn",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier
                                .clickable { onReplyClick(comment) }
                                .testTag("reply_to_comment_${comment.id}")
                        )

                        // If comment has replies: compact 3D frosted lavender pill showing count and arrow toggle
                        if (comment.replies.isNotEmpty()) {
                            Surface(
                                onClick = { expandedReplies = !expandedReplies },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isDark) Color(0xFF1E1B4B) else Color(0xFFEEF2FF),
                                border = BorderStroke(1.dp, if (isDark) Color(0xFF3730A3) else Color(0xFFC7D2FE)),
                                modifier = Modifier.testTag("toggle_replies_${comment.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "${comment.replies.size}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp
                                        ),
                                        color = PlaspamGlassTokens.PrimaryIndigo
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = if (expandedReplies) "Kache repons yo" else "Wè repons yo",
                                        tint = PlaspamGlassTokens.PrimaryIndigo,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .rotate(if (expandedReplies) 180f else 0f)
                                    )
                                }
                            }
                        }
                    }

                    // Quick Like / Reaction trigger (Tap = like, LongPress = open reaction bar)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .pointerInput(comment.id) {
                                detectTapGestures(
                                    onTap = { onLike(comment.id) },
                                    onLongPress = { showReactionPicker = !showReactionPicker }
                                )
                            }
                            .testTag("like_comment_${comment.id}")
                    ) {
                        Icon(
                            imageVector = if (comment.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Renmen",
                            tint = if (comment.isLiked) PlaspamGlassTokens.HighlightPink else PlaspamGlassTokens.TextSecondary.copy(alpha = 0.75f),
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    // Compact 3D Glass Reaction Badge: Shows latest reaction and total reaction count
                    val totalReactions = comment.totalReactionsCount
                    if (totalReactions > 0) {
                        val displayEmoji = comment.latestReaction
                            ?: if (comment.isLiked) "❤️"
                            else comment.reactions.filter { it.value > 0 }.keys.lastOrNull()
                            ?: "❤️"
                        val hasUserReacted = comment.userReaction != null || comment.isLiked

                        Surface(
                            onClick = { showReactionPicker = !showReactionPicker },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDark) {
                                if (hasUserReacted) Color(0xFF1E1B4B) else Color(0xFF0F172A)
                            } else {
                                if (hasUserReacted) Color(0xFFEEF2FF) else Color(0xFFF8FAFC)
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isDark) {
                                    if (hasUserReacted) Color(0xFF3730A3) else Color(0xFF1E293B)
                                } else {
                                    if (hasUserReacted) Color(0xFFC7D2FE) else Color(0xFFE2E8F0)
                                }
                            ),
                            modifier = Modifier.testTag("comment_reaction_badge_${comment.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(text = displayEmoji, fontSize = 12.sp)
                                Text(
                                    text = "$totalReactions",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    ),
                                    color = if (hasUserReacted) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Nested tree replies with 3D glass branch line effect
        if (comment.replies.isNotEmpty()) {
            AnimatedVisibility(visible = expandedReplies) {
                Column(
                    modifier = Modifier
                        .padding(start = 14.dp, top = 8.dp)
                        .drawBehind {
                            drawLine(
                                color = lineColor,
                                start = Offset(0f, 0f),
                                end = Offset(0f, size.height - 12.dp.toPx()),
                                strokeWidth = 2.dp.toPx()
                            )
                        },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (reply in comment.replies) {
                        CommentTreeItem(
                            comment = reply,
                            isFirst = false,
                            onLike = onLike,
                            onReact = onReact,
                            onReplyClick = onReplyClick,
                            onUserClick = onUserClick,
                            onDismissSheet = onDismissSheet,
                            depth = depth + 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TypingDotsIndicator(
    dotColor: Color = MaterialTheme.colorScheme.primary,
    dotSize: androidx.compose.ui.unit.Dp = 7.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "typing_dots_breathing_plaspam")

    // Dot 1 breathing glow (scale + alpha + subtle float)
    val dot1Scale by infiniteTransition.animateFloat(
        initialValue = 0.70f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(0)
        ),
        label = "dot1_scale"
    )
    val dot1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(0)
        ),
        label = "dot1_alpha"
    )
    val dot1Float by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(0)
        ),
        label = "dot1_float"
    )

    // Dot 2 breathing glow
    val dot2Scale by infiniteTransition.animateFloat(
        initialValue = 0.70f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(180)
        ),
        label = "dot2_scale"
    )
    val dot2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(180)
        ),
        label = "dot2_alpha"
    )
    val dot2Float by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(180)
        ),
        label = "dot2_float"
    )

    // Dot 3 breathing glow
    val dot3Scale by infiniteTransition.animateFloat(
        initialValue = 0.70f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(360)
        ),
        label = "dot3_scale"
    )
    val dot3Alpha by infiniteTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(360)
        ),
        label = "dot3_alpha"
    )
    val dot3Float by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(360)
        ),
        label = "dot3_float"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .offset(y = dot1Float.dp)
                .scale(dot1Scale)
                .alpha(dot1Alpha)
                .size(dotSize)
                .background(dotColor, CircleShape)
        )
        Box(
            modifier = Modifier
                .offset(y = dot2Float.dp)
                .scale(dot2Scale)
                .alpha(dot2Alpha)
                .size(dotSize)
                .background(dotColor, CircleShape)
        )
        Box(
            modifier = Modifier
                .offset(y = dot3Float.dp)
                .scale(dot3Scale)
                .alpha(dot3Alpha)
                .size(dotSize)
                .background(dotColor, CircleShape)
        )
    }
}

@Composable
fun TypingCommentBubbleItem(
    authorName: String,
    avatarUrl: String? = null,
    statusLabel: String = "ap tape...",
    modifier: Modifier = Modifier
) {
    // Breathing aura effect sou boul kòmantè a
    val bubbleBreathTransition = rememberInfiniteTransition(label = "bubble_breathing_transition")
    val bubbleAlpha by bubbleBreathTransition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble_alpha"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("typing_comment_bubble"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Author Avatar
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            if (!avatarUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = authorName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = authorName.take(1).uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Author Name and status label
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = authorName,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "•",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }

            // Natural-sized Comment Bubble holding the pulsing dots with gentle breathing background
            Surface(
                shape = RoundedCornerShape(
                    topStart = 4.dp,
                    topEnd = 16.dp,
                    bottomEnd = 16.dp,
                    bottomStart = 16.dp
                ),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = bubbleAlpha),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
                ),
                modifier = Modifier.widthIn(min = 60.dp)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    TypingDotsIndicator()
                }
            }
        }
    }
}
