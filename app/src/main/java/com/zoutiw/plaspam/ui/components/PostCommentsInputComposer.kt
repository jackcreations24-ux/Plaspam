package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.catalog.rememberAssetCatalogViewModel
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.VirtualGiftSurface
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

@Composable
internal fun PostCommentsInputComposer(
    post: Post?,
    postId: String,
    commentTextFieldValue: TextFieldValue,
    replyingTo: Comment?,
    showEmojiInSheet: Boolean,
    onCommentValueChange: (TextFieldValue) -> Unit,
    onSetShowEmojiInSheet: (Boolean) -> Unit,
    onClearReplyingTo: () -> Unit,
    onAddComment: (String, String, String?) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val emojiRepo = rememberAssetCatalogViewModel().emojiRepository
    var showVirtualGiftSheet by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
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
                            listOf(Color(0xFF0F172A), Color(0xFF0B1120))
                        } else {
                            listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFC))
                        }
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(Color(0xFF334155), Color(0xFF1E293B))
                        } else {
                            listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1))
                        }
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp)
                        .pointerInput(showEmojiInSheet) {
                            if (showEmojiInSheet) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    onSetShowEmojiInSheet(false)
                                }
                            }
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Inline3DEmojiInputField(
                        value = commentTextFieldValue.text,
                        onValueChange = { updated ->
                            onCommentValueChange(TextFieldValue(updated, TextRange(updated.length)))
                        },
                        placeholderText = "Ekri yon kòmantè...",
                        placeholderColor = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.72f),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.5.sp,
                            color = PlaspamGlassTokens.TextPrimary
                        ),
                        cursorColor = PlaspamGlassTokens.PrimaryIndigo,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sheet_comment_input_field")
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .plaspam3DGlassOrb(isActive = showVirtualGiftSheet)
                        .clickable {
                            onSetShowEmojiInSheet(false)
                            showVirtualGiftSheet = true
                        }
                        .testTag("sheet_comment_gift_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CardGiftcard,
                        contentDescription = "Voye kado 3D",
                        tint = PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .plaspam3DFrostedWhitePill()
                        .clickable { onSetShowEmojiInSheet(!showEmojiInSheet) }
                        .testTag("sheet_comment_emoji_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SentimentSatisfiedAlt,
                        contentDescription = "Emoji 3D",
                        tint = if (showEmojiInSheet) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        val canSend = commentTextFieldValue.text.trim().isNotEmpty()
        Box(
            modifier = Modifier
                .size(48.dp)
                .plaspam3DGlossyPill()
                .clickable(enabled = canSend) {
                    val cleanText = normalizeInline3DEmojisForStorage(commentTextFieldValue.text, emojiRepo).trim()
                    if (cleanText.isNotEmpty()) {
                        onAddComment(postId, cleanText, replyingTo?.id)
                        onCommentValueChange(TextFieldValue(""))
                        onClearReplyingTo()
                        onSetShowEmojiInSheet(false)
                    }
                }
                .testTag("sheet_send_comment_btn"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Voye kòmantè",
                tint = Color.White.copy(alpha = if (canSend) 1f else 0.72f),
                modifier = Modifier.size(20.dp)
            )
        }
    }

    if (showVirtualGiftSheet) {
        PlaspamVirtualGiftBottomSheet(
            surface = VirtualGiftSurface.COMMENTS_REACTIONS,
            recipientName = post?.author?.name ?: "Kreyatè",
            onDismiss = { showVirtualGiftSheet = false },
            onGiftSent = { gift, qty ->
                showVirtualGiftSheet = false
                val giftLabel = if (qty > 1) "${gift.name} x$qty" else gift.name
                onAddComment(postId, "🎁 [3d:${gift.id}] $giftLabel", replyingTo?.id)
                onClearReplyingTo()
            }
        )
    }
}
