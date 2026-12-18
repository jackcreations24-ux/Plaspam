package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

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

    val isRealCommentBeingWritten = commentTextFieldValue.text.trim().isNotEmpty()
    val activeTypingAuthorName = if (isRealCommentBeingWritten) currentUser?.name ?: "Ou menm" else null
    val activeTypingAvatarUrl = if (isRealCommentBeingWritten) currentUser?.avatarUrl else null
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
        PostCommentsRulesDialog(onDismiss = { showRulesDialog = false })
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
                                    listOf(Color(0xFF334155), Color(0xFF6366F1), Color(0xFF334155))
                                } else {
                                    listOf(Color(0xFFCBD5E1), Color(0xFFA5B4FC), Color(0xFFCBD5E1))
                                }
                            )
                        )
                )
            }
        },
        containerColor = PlaspamGlassTokens.SheetSurface,
        scrimColor = PlaspamGlassTokens.SheetScrim,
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
                .background(PlaspamGlassTokens.SheetSurface)
                .padding(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 6.dp)
                .testTag("post_comments_sheet_content")
        ) {
            PostCommentsHeaderControlBlock(
                commentsCount = comments.size,
                sortOption = sortOption,
                sortDropdownExpanded = sortDropdownExpanded,
                onShowRulesDialog = { showRulesDialog = true },
                onSetSortDropdownExpanded = { sortDropdownExpanded = it },
                onSelectSortOption = { sortOption = it }
            )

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

            replyingTo?.let { target ->
                PostCommentsReplyingBanner(
                    target = target,
                    onCancelReply = {
                        replyingTo = null
                        if (commentTextFieldValue.text.startsWith("@${target.author.name}")) {
                            commentTextFieldValue = TextFieldValue("")
                        }
                    }
                )
            }

            PostCommentsInputComposer(
                post = post,
                postId = postId,
                commentTextFieldValue = commentTextFieldValue,
                replyingTo = replyingTo,
                showEmojiInSheet = showEmojiInSheet,
                onCommentValueChange = { commentTextFieldValue = it },
                onSetShowEmojiInSheet = { showEmojiInSheet = it },
                onClearReplyingTo = { replyingTo = null },
                onAddComment = onAddComment
            )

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
