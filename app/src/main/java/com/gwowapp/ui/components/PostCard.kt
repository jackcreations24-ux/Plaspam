package com.gwowapp.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.gwowapp.data.model.Post
import com.gwowapp.data.model.PostType
import com.gwowapp.ui.theme.GwowCyanAccent
import com.gwowapp.ui.theme.GwowEmerald
import com.gwowapp.ui.theme.GwowIndigoPrimary
import com.gwowapp.ui.theme.GwowRose

/**
 * Premium Modern Social Media Post Card Component for GwowApp
 * Inspired by modern platforms (Facebook, Instagram, Threads) with GwowApp visual identity.
 * Features:
 * - 22dp rounded white card with subtle border & soft elevation
 * - Header with avatar, display name, verified badge, relative timestamp, visibility globe, & 3-dot dropdown menu
 * - Rich caption with clickable hashtag/mention styling, line breaks & "Wè plis" expander
 * - Multiple media formats: Single Image, Carousel with dots, Video thumbnail with play button, Text-only, Knowledge Masterclass, Audio waveform
 * - Compact realistic engagement summary: 👍 ❤️ 1.2K • 156 kòmantè • 48 pataj
 * - Horizontal action bar with accessible 44-48dp touch targets: Like, Comment, Share, Save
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
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("post_card_${post.id}"),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.5.dp,
            pressedElevation = 2.dp
        ),
        border = BorderStroke(
            width = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // 1. Post Header
            PostHeader(
                post = post,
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
                onOpenLiveRoom = onOpenLiveRoom
            )

            // 4. Engagement Summary
            PostEngagement(
                post = post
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
                onSave = onSave
            )
        }
    }
}

/**
 * Header of the Post Card
 */
@Composable
fun PostHeader(
    post: Post,
    onOpenAuthorProfile: (String) -> Unit,
    onFollowAuthor: (String, Boolean) -> Unit,
    onSave: (Post) -> Unit,
    onShare: (Post) -> Unit,
    onEditPost: ((Post) -> Unit)?,
    onDeletePost: ((Post) -> Unit)?,
    onReportPost: ((Post) -> Unit)?
) {
    val context = LocalContext.current
    var isMenuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // User Profile Picture
        AsyncImage(
            model = post.author.avatarUrl,
            contentDescription = "Avatar ${post.author.name}",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .clickable { onOpenAuthorProfile(post.author.id) }
        )

        Spacer(modifier = Modifier.width(10.dp))

        // Author Name, Verified Badge, Timestamp & Visibility Globe
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable { onOpenAuthorProfile(post.author.id) }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = post.author.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (post.author.isVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Verifye",
                        tint = Color(0xFF1877F2),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(1.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Post Relative Timestamp (e.g. "2h", "15m", "1j")
                Text(
                    text = formatRelativeTimestamp(post.timestamp),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = " • ",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Post Visibility Indicator: Public (Globe)
                Icon(
                    imageVector = Icons.Default.Public,
                    contentDescription = "Piblik",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier.size(11.dp)
                )

                Spacer(modifier = Modifier.width(2.dp))

                Text(
                    text = "Piblik",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Three-dot Options Menu
        Box {
            IconButton(
                onClick = { isMenuExpanded = true },
                modifier = Modifier
                    .size(36.dp)
                    .testTag("post_menu_btn_${post.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.MoreHoriz,
                    contentDescription = "Opsyon",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            DropdownMenu(
                expanded = isMenuExpanded,
                onDismissRequest = { isMenuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = {
                        Text(if (post.isSaved) "Retire nan achiv" else "Sove piblikasyon")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (post.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            tint = if (post.isSaved) GwowIndigoPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    onClick = {
                        isMenuExpanded = false
                        onSave(post)
                    }
                )

                DropdownMenuItem(
                    text = { Text("Kopye lyen") },
                    leadingIcon = {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                    },
                    onClick = {
                        isMenuExpanded = false
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Gwow Post Link", "https://gwow.app/p/${post.id}")
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Lyen kopye nan clipboard!", Toast.LENGTH_SHORT).show()
                    }
                )

                DropdownMenuItem(
                    text = { Text("Pataje kontni") },
                    leadingIcon = {
                        Icon(Icons.Default.Share, contentDescription = null)
                    },
                    onClick = {
                        isMenuExpanded = false
                        onShare(post)
                    }
                )

                if (onEditPost != null) {
                    DropdownMenuItem(
                        text = { Text("Edite piblikasyon") },
                        leadingIcon = {
                            Icon(Icons.Default.Edit, contentDescription = null)
                        },
                        onClick = {
                            isMenuExpanded = false
                            onEditPost(post)
                        }
                    )
                }

                DropdownMenuItem(
                    text = { Text("Rapòte kontni sa a", color = MaterialTheme.colorScheme.error) },
                    leadingIcon = {
                        Icon(Icons.Default.ReportProblem, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    },
                    onClick = {
                        isMenuExpanded = false
                        if (onReportPost != null) {
                            onReportPost(post)
                        } else {
                            Toast.makeText(context, "Rapò anrejistre pou revizyon.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )

                if (onDeletePost != null) {
                    DropdownMenuItem(
                        text = { Text("Efase", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        },
                        onClick = {
                            isMenuExpanded = false
                            onDeletePost(post)
                        }
                    )
                }
            }
        }
    }
}

/**
 * Caption and Content with Hashtag & Mention Formatting
 */
@Composable
fun PostContent(
    post: Post,
    showDescription: Boolean
) {
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        // Post Title (Bold, concise)
        if (post.title.isNotBlank()) {
            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 21.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        // Post Caption / Body
        if (post.content.isNotBlank() && (showDescription || post.type == PostType.TEXT)) {
            val formattedCaption = buildAnnotatedString {
                val words = post.content.split(" ")
                words.forEachIndexed { index, word ->
                    when {
                        word.startsWith("#") && word.length > 1 -> {
                            withStyle(SpanStyle(color = Color(0xFF1877F2), fontWeight = FontWeight.SemiBold)) {
                                append(word)
                            }
                        }
                        word.startsWith("@") && word.length > 1 -> {
                            withStyle(SpanStyle(color = GwowCyanAccent, fontWeight = FontWeight.SemiBold)) {
                                append(word)
                            }
                        }
                        word.startsWith("http://") || word.startsWith("https://") -> {
                            withStyle(SpanStyle(color = Color(0xFF1877F2), fontWeight = FontWeight.Medium)) {
                                append(word)
                            }
                        }
                        else -> {
                            append(word)
                        }
                    }
                    if (index < words.size - 1) append(" ")
                }
            }

            Text(
                text = formattedCaption,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { isExpanded = !isExpanded }
            )

            // "Wè plis" / "Wè mwens" toggle for long text
            if (post.content.length > 100) {
                Text(
                    text = if (isExpanded) "Wè mwens" else "...Wè plis",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .clickable { isExpanded = !isExpanded }
                        .padding(top = 2.dp)
                )
            }
        }

        // Tags pill row
        if (post.tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 2.dp)
            ) {
                post.tags.take(3).forEach { tag ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "#$tag",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Media display with multiple formats
 */
@Composable
fun PostMedia(
    post: Post,
    onOpenWatchMode: (Post) -> Unit,
    onOpenKnowledge: (Post) -> Unit,
    onOpenLiveRoom: (Post) -> Unit = onOpenWatchMode
) {
    when (post.type) {
        PostType.LIVE -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clickable { onOpenLiveRoom(post) }
                    .testTag("live_post_media_${post.id}"),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = post.thumbnailUrl.ifBlank { post.author.avatarUrl },
                    contentDescription = post.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x66120524), Color(0xCC06040E))
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFF1E8A),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "● AN DIRÈK • LIVE ROOM",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xCC0A0518),
                    border = BorderStroke(1.dp, Color(0xFF00E5FF)),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Join Live",
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Antre nan Sal Live la",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
        PostType.VIDEO -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clickable { onOpenWatchMode(post) },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = post.thumbnailUrl.ifBlank { post.mediaUrl },
                    contentDescription = post.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Dark cinematic gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0x99000000))
                            )
                        )
                )

                // Centered Play Button with Glow Ring
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Jwe videyo",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Video Duration Badge
                if (post.durationMs > 0L) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xCC000000))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = formatDuration(post.durationMs),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        PostType.IMAGE -> {
            if (post.mediaUrl.isNotBlank()) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AsyncImage(
                        model = post.mediaUrl,
                        contentDescription = post.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                    )
                }
            }
        }

        PostType.KNOWLEDGE -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenKnowledge(post) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, GwowCyanAccent.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(GwowIndigoPrimary, GwowCyanAccent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "Konesans",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Konesans Masterclass",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = GwowCyanAccent
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (post.isPurchased) Icons.Default.LockOpen else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (post.isPurchased) GwowEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                        }

                        Text(
                            text = post.title,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = if (post.isPurchased) "Debloke pou ou" else "$${String.format("%.2f", post.priceUsd)} USD",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (post.isPurchased) GwowEmerald else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        PostType.AUDIO -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenWatchMode(post) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Audio Player",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Audio Masterclass",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = formatDuration(post.durationMs),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        PostType.TEXT -> {
            // Text-only posts: clean, beautiful, no empty media box!
        }
    }
}

/**
 * Compact Engagement Summary: Reaction icons, reaction count, comments, and shares
 * Example: 👍 ❤️ 1.2K • 156 kòmantè • 48 pataj
 */
@Composable
fun PostEngagement(
    post: Post
) {
    val totalReactions = post.likesCount
    val sharesCount = (post.viewsCount / 12).coerceAtLeast(1)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Stacked Reactions Icons (👍 ❤️) + Formatted Count
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.CenterStart) {
                Text(
                    text = "👍",
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 0.dp)
                )
                Text(
                    text = "❤️",
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 14.dp)
                )
            }
            Spacer(modifier = Modifier.width(18.dp))
            Text(
                text = formatCount(totalReactions),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
 * Horizontal Action Bar: Like, Comment, Share, Save
 * Evenly distributed with accessible 44-48dp touch targets and subtle animations
 */
@Composable
fun PostActions(
    post: Post,
    onLike: (Post) -> Unit,
    onComment: (Post) -> Unit,
    onShare: (Post) -> Unit,
    onSave: (Post) -> Unit
) {
    val likeScale by animateFloatAsState(
        targetValue = if (post.isLiked) 1.15f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "like_scale"
    )

    val likeTint by animateColorAsState(
        targetValue = if (post.isLiked) GwowRose else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "like_tint"
    )

    val saveTint by animateColorAsState(
        targetValue = if (post.isSaved) GwowIndigoPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "save_tint"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // 1. Like Action
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable { onLike(post) }
                .testTag("like_btn_${post.id}")
        ) {
            Icon(
                imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (post.isLiked) "Retire like" else "Renmen",
                tint = likeTint,
                modifier = Modifier
                    .size(19.dp)
                    .scale(likeScale)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Renmen",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (post.isLiked) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = likeTint
            )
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
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Kòmante",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                imageVector = Icons.Default.Share,
                contentDescription = "Pataje",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Pataje",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Sove",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (post.isSaved) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = saveTint
            )
        }
    }
}

/**
 * Format relative timestamps (e.g., "2h", "15m", "1j", "kounye a")
 */
fun formatRelativeTimestamp(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = (now - timestamp).coerceAtLeast(0L)
    if (diff < 60_000L) return "kounye a"
    val minutes = diff / 60_000L
    if (minutes < 60) return "${minutes}m"
    val hours = minutes / 60
    if (hours < 24) return "${hours}h"
    val days = hours / 24
    if (days < 7) return "${days}j"
    val weeks = days / 7
    return "${weeks}sm"
}

/**
 * Format numeric counts into human-readable compact notation (e.g. 1.2K, 2.4M)
 */
fun formatCount(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0).replace(".0M", "M")
        count >= 1_000 -> String.format("%.1fK", count / 1_000.0).replace(".0K", "K")
        else -> count.toString()
    }
}

/**
 * Format media duration in minutes:seconds
 */
fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format("%d:%02d", min, sec)
}
