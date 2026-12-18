package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import com.zoutiw.plaspam.ui.theme.PlaspamRose
import kotlinx.coroutines.launch

/**
 * Compact Engagement Summary:
 * Starts with NO pre-recorded reaction icons or numbers when totalReactions == 0 and no user has reacted.
 * Once a user reacts, displays only the user's reaction icon and the authentic count.
 */
@Composable
fun PostEngagement(
    post: Post,
    selectedReaction: PostReactionOption? = null,
    reactionSpringTrigger: Int = 0
) {
    val hasUserReaction = post.isLiked || selectedReaction != null
    val totalReactions = when {
        selectedReaction != null && !post.isLiked -> post.likesCount + 1
        hasUserReaction && post.likesCount <= 0 -> 1
        else -> post.likesCount
    }
    val showReactionsSummary = totalReactions > 0 || hasUserReaction
    val sharesCount = (post.viewsCount / 12).coerceAtLeast(1)

    val engagementSpringScale = remember { Animatable(1f) }
    LaunchedEffect(reactionSpringTrigger) {
        if (reactionSpringTrigger > 0) {
            engagementSpringScale.snapTo(1.26f)
            engagementSpringScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val activeIconPath = selectedReaction?.filePath
        ?: "emojis/gestures/thumbs_up_gloss_standard_001.png"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (showReactionsSummary) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.testTag("post_engagement_reactions_${post.id}")
            ) {
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier.graphicsLayer {
                        scaleX = engagementSpringScale.value
                        scaleY = engagementSpringScale.value
                    }
                ) {
                    Plaspam3DEmojiImage(
                        filePath = activeIconPath,
                        contentDescription = selectedReaction?.label ?: "Renmen",
                        size = 18.dp,
                        eagerInlineLoad = true
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formatCount(totalReactions),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("post_reaction_count_${post.id}")
                )
            }
        } else {
            // No pre-recorded reaction icons or numbers when no user has reacted yet
            Spacer(modifier = Modifier.width(1.dp))
        }

        // Comment Count and Share Count
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${post.commentsCount} kòmantè",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = " • ",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "$sharesCount pataj",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Horizontal Action Bar: Like (with spring animation + long-press emoji picker overlay), Comment, Share, Save
 * Evenly distributed with accessible 44-48dp touch targets and fluid physics-based animations.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PostActions(
    post: Post,
    onLike: (Post) -> Unit,
    onComment: (Post) -> Unit,
    onShare: (Post) -> Unit,
    onSave: (Post) -> Unit,
    selectedReaction: PostReactionOption? = null,
    reactionSpringTrigger: Int = 0,
    onTriggerReactionSpring: () -> Unit = {}
) {
    val context = LocalContext.current
    var showReactionPicker by remember(post.id) { mutableStateOf(false) }
    var wasLiked by remember(post.id) { mutableStateOf(post.isLiked) }

    LaunchedEffect(post.isLiked) {
        if (wasLiked && !post.isLiked) {
            PostReactionStore.clearReaction(post.id)
        }
        wasLiked = post.isLiked
    }

    val isReacted = post.isLiked || selectedReaction != null

    // State-driven spring scale when active vs inactive
    val restingLikeScale by animateFloatAsState(
        targetValue = if (isReacted) 1.15f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "like_scale"
    )

    // Impulse spring bounce + tilt whenever the user taps or picks a reaction
    val tapImpulseScale = remember { Animatable(1f) }
    val tapImpulseRotation = remember { Animatable(0f) }

    LaunchedEffect(reactionSpringTrigger) {
        if (reactionSpringTrigger > 0) {
            launch {
                tapImpulseScale.snapTo(1.36f)
                tapImpulseScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                tapImpulseRotation.snapTo(-12f)
                tapImpulseRotation.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }
    }

    val combinedReactionScale = restingLikeScale * tapImpulseScale.value

    val targetLikeColor = when {
        selectedReaction != null -> selectedReaction.accentColor
        post.isLiked -> PlaspamRose
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val likeTint by animateColorAsState(
        targetValue = targetLikeColor,
        label = "like_tint"
    )

    val saveTint by animateColorAsState(
        targetValue = if (post.isSaved) PlaspamIndigoPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "save_tint"
    )

    val likeInteractionSource = remember { MutableInteractionSource() }

    Box(modifier = Modifier.fillMaxWidth()) {
        // Floating Emoji Picker Overlay triggered on long-press of the reaction button
        if (showReactionPicker) {
            val density = LocalDensity.current
            val popupOffsetY = with(density) { (-56).dp.roundToPx() }
            Popup(
                alignment = Alignment.TopStart,
                offset = IntOffset(x = 12, y = popupOffsetY),
                onDismissRequest = { showReactionPicker = false },
                properties = PopupProperties(
                    focusable = true,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true
                )
            ) {
                PostReactionPickerOverlay(
                    postId = post.id,
                    selectedReaction = selectedReaction,
                    onSelectReaction = { option ->
                        onTriggerReactionSpring()
                        val emojiRepo = EmojiRepository.getInstance(context)
                        emojiRepo.recordRecentEmoji(option.id)

                        if (selectedReaction?.id == option.id && isReacted) {
                            // Tapping the same active reaction removes it
                            PostReactionStore.clearReaction(post.id)
                            if (post.isLiked) {
                                onLike(post)
                            }
                        } else {
                            PostReactionStore.setReaction(post.id, option)
                            if (!post.isLiked) {
                                onLike(post)
                            }
                        }
                        showReactionPicker = false
                    },
                    onDismiss = { showReactionPicker = false }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // 1. Like / Reaction Action (Tap = normal Like with spring animation; Long-Press = open Emoji Picker Overlay)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .combinedClickable(
                        interactionSource = likeInteractionSource,
                        indication = ripple(bounded = true),
                        onClick = {
                            if (showReactionPicker) {
                                showReactionPicker = false
                            } else {
                                onTriggerReactionSpring()
                                if (isReacted) {
                                    PostReactionStore.clearReaction(post.id)
                                    if (post.isLiked) {
                                        onLike(post)
                                    }
                                } else {
                                    PostReactionStore.clearReaction(post.id)
                                    onLike(post)
                                }
                            }
                        },
                        onLongClick = {
                            // Long-press opens the Emoji Picker Overlay WITHOUT triggering normal Like
                            onTriggerReactionSpring()
                            showReactionPicker = true
                        }
                    )
                    .testTag("like_btn_${post.id}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = combinedReactionScale
                            scaleY = combinedReactionScale
                            rotationZ = tapImpulseRotation.value
                        }
                        .testTag("like_icon_${post.id}")
                ) {
                    if (selectedReaction != null) {
                        Plaspam3DEmojiImage(
                            filePath = selectedReaction.filePath,
                            contentDescription = selectedReaction.label,
                            size = 22.dp,
                            eagerInlineLoad = true
                        )
                    } else {
                        Icon(
                            imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (post.isLiked) "Retire like" else "Renmen",
                            tint = likeTint,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            // 2. Comment Action
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onComment(post) }
                    .testTag("comment_btn_${post.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.ChatBubbleOutline,
                    contentDescription = "Kòmantè",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            // 3. Share Action
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onShare(post) }
                    .testTag("share_btn_${post.id}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Reply,
                    contentDescription = "Pataje",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            // 4. Save Action
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSave(post) }
                    .testTag("save_btn_${post.id}")
            ) {
                Icon(
                    imageVector = if (post.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = if (post.isSaved) "Retire nan achiv" else "Sove",
                    tint = saveTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
