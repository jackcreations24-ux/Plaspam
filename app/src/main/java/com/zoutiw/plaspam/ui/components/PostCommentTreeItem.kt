package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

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
                                listOf(Color(0xFF6366F1), Color(0xFF7C3AED), Color(0xFF334155))
                            } else {
                                listOf(Color(0xFFC7D2FE), Color(0xFFE9D5FF), Color(0xFFFBCFE8))
                            }
                        ),
                        shape = CircleShape
                    )
                    .clickable(enabled = onUserClick != null, onClick = handleAuthorProfileClick)
                    .testTag("comment_avatar_${comment.id}")
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                AnimatedVisibility(
                    visible = showReactionPicker,
                    enter = fadeIn() + scaleIn(transformOrigin = TransformOrigin(0f, 0f)),
                    exit = fadeOut() + scaleOut()
                ) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .plaspamWhiteGlassCard(cornerRadius = 22.dp, elevation = 8.dp)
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
                                listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0))
                            }
                        )
                    ),
                    modifier = Modifier
                        .widthIn(min = 60.dp)
                        .pointerInput(comment.id) {
                            detectTapGestures(onLongPress = { showReactionPicker = !showReactionPicker })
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

                Row(
                    modifier = Modifier
                        .padding(top = 5.dp, start = 4.dp)
                        .testTag("comment_actions_${comment.id}"),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
