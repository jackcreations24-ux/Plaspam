package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.media3.ui.PlayerView
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

/**
 * Premium Modern Social Media Post Card Component for Plaspam.
 * Modularized across dedicated header, content, media, audio capsule, engagement, and reaction picker files.
 */
@Composable
fun PostCard(
    post: Post,
    onLike: (Post) -> Unit,
    onComment: (Post) -> Unit,
    onSave: (Post) -> Unit,
    onShare: (Post) -> Unit,
    onFollowAuthor: (String, Boolean) -> Unit,
    onOpenWatchMode: (Post) -> Unit,
    onOpenKnowledge: (Post) -> Unit,
    onOpenAuthorProfile: (String) -> Unit,
    showDescription: Boolean = true,
    onEditPost: ((Post) -> Unit)? = null,
    onDeletePost: ((Post) -> Unit)? = null,
    onReportPost: ((Post) -> Unit)? = null,
    onOpenLiveRoom: (Post) -> Unit = onOpenWatchMode,
    isInlinePlaying: Boolean = false,
    isMuted: Boolean = true,
    currentPositionMs: Long = 0L,
    effectiveDurationMs: Long = post.durationMs,
    onToggleMute: () -> Unit = {},
    onSeekTo: (Long) -> Unit = {},
    onAttachPlayerView: ((PlayerView) -> Unit)? = null,
    onDetachPlayerView: ((PlayerView) -> Unit)? = null,
    currentUserId: String = "",
    modifier: Modifier = Modifier
) {
    val reactionsMap by PostReactionStore.reactionsMap.collectAsState()
    val customReaction = reactionsMap[post.id]
    var reactionSpringTrigger by remember(post.id) { mutableIntStateOf(0) }

    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF0B1120) else PlaspamGlassTokens.PrimaryWhite
    val cardBorder = if (isDark) Color(0xFF1E293B) else PlaspamGlassTokens.CoolBorder

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp, vertical = 4.dp)
            .plaspamWhiteGlassCard(
                cornerRadius = 22.dp,
                elevation = 4.dp,
                surfaceColor = cardBg,
                secondaryColor = cardBg
            )
            .testTag("post_card_${post.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardBg
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp,
            pressedElevation = 1.dp
        ),
        border = BorderStroke(
            width = 1.dp,
            color = cardBorder
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // 1. Post Header
            PostHeader(
                post = post,
                currentUserId = currentUserId,
                onOpenAuthorProfile = onOpenAuthorProfile,
                onFollowAuthor = onFollowAuthor,
                onSave = onSave,
                onShare = onShare,
                onEditPost = onEditPost,
                onDeletePost = onDeletePost,
                onReportPost = onReportPost
            )

            // 2. Post Caption / Content
            PostContent(
                post = post,
                showDescription = showDescription
            )

            Spacer(modifier = Modifier.height(6.dp))

            // 3. Post Media
            PostMedia(
                post = post,
                onOpenWatchMode = onOpenWatchMode,
                onOpenKnowledge = onOpenKnowledge,
                onOpenLiveRoom = onOpenLiveRoom,
                isInlinePlaying = isInlinePlaying,
                isMuted = isMuted,
                currentPositionMs = currentPositionMs,
                effectiveDurationMs = effectiveDurationMs,
                onToggleMute = onToggleMute,
                onSeekTo = onSeekTo,
                onAttachPlayerView = onAttachPlayerView,
                onDetachPlayerView = onDetachPlayerView
            )

            // 4. Engagement Summary
            PostEngagement(
                post = post,
                selectedReaction = customReaction,
                reactionSpringTrigger = reactionSpringTrigger
            )

            // Divider between engagement summary and action buttons
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.20f),
                thickness = 0.75.dp,
                modifier = Modifier.padding(horizontal = 14.dp)
            )

            // 5. Post Action Bar
            PostActions(
                post = post,
                onLike = onLike,
                onComment = onComment,
                onShare = onShare,
                onSave = onSave,
                selectedReaction = customReaction,
                reactionSpringTrigger = reactionSpringTrigger,
                onTriggerReactionSpring = { reactionSpringTrigger++ }
            )
        }
    }
}
