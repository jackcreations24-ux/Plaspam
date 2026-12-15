package com.zoutiw.plaspam.ui.components


import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SpatialAudioOff
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.ui.window.Dialog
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.EmojiCategory
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.repository.EmojiRepository
import androidx.compose.foundation.border
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import com.zoutiw.plaspam.ui.theme.PlaspamRose
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.sin

/**
 * Represents a selectable 3D emoji reaction for a Post in the Feed.
 */
data class PostReactionOption(
    val id: String,
    val label: String,
    val filePath: String,
    val accentHex: Long
) {
    val accentColor: Color
        get() = Color(accentHex)
}

/**
 * Reactive store for per-post custom emoji reactions selected via the long-press picker overlay
 * or quick tap, synchronized with the existing Like system.
 */
object PostReactionStore {
    val defaultQuickReactions: List<PostReactionOption> = listOf(
        PostReactionOption(
            id = "gestures_thumbs_up_gloss_001",
            label = "Renmen",
            filePath = "emojis/gestures/thumbs_up_gloss_standard_001.png",
            accentHex = 0xFF1877F2
        ),
        PostReactionOption(
            id = "love_ruby_red_heart_001",
            label = "Adore",
            filePath = "emojis/love/ruby_red_heart_standard_001.png",
            accentHex = 0xFFE11D48
        ),
        PostReactionOption(
            id = "emotions_laughing_tears_001",
            label = "Ri",
            filePath = "emojis/emotions/laughing_tears_standard_001.png",
            accentHex = 0xFFD97706
        ),
        PostReactionOption(
            id = "entertainment_blazing_hype_fire_002",
            label = "Dife",
            filePath = "emojis/entertainment/blazing_hype_fire_standard_002.png",
            accentHex = 0xFFEA580C
        ),
        PostReactionOption(
            id = "gestures_clapping_applause_005",
            label = "Bravo",
            filePath = "emojis/gestures/clapping_applause_standard_005.png",
            accentHex = 0xFF059669
        ),
        PostReactionOption(
            id = "emotions_star_struck_016",
            label = "Wòw",
            filePath = "emojis/emotions/star_struck_standard_016.png",
            accentHex = 0xFF7C3AED
        )
    )

    private val _reactionsMap = MutableStateFlow<Map<String, PostReactionOption>>(emptyMap())
    val reactionsMap: StateFlow<Map<String, PostReactionOption>> = _reactionsMap.asStateFlow()

    fun setReaction(postId: String, option: PostReactionOption) {
        val updated = _reactionsMap.value.toMutableMap()
        updated[postId] = option
        _reactionsMap.value = updated
    }

    fun clearReaction(postId: String) {
        if (_reactionsMap.value.containsKey(postId)) {
            val updated = _reactionsMap.value.toMutableMap()
            updated.remove(postId)
            _reactionsMap.value = updated
        }
    }

    fun clearAllForTesting() {
        _reactionsMap.value = emptyMap()
    }

    fun fromEmojiItem(item: EmojiItem): PostReactionOption {
        defaultQuickReactions.find {
            it.id.equals(item.id, ignoreCase = true) ||
                it.filePath.equals(item.filePath, ignoreCase = true)
        }?.let { return it }

        val key = "${item.id} ${item.name}".lowercase()
        val (label, hex) = when {
            key.contains("heart") || key.contains("love") || key.contains("kiss") || key.contains("rose") ->
                "Adore" to 0xFFE11D48L
            key.contains("laugh") || key.contains("tears") || key.contains("smile") ->
                "Ri" to 0xFFD97706L
            key.contains("fire") || key.contains("flame") || key.contains("hype") ->
                "Dife" to 0xFFEA580CL
            key.contains("clap") || key.contains("applause") || key.contains("peace") ->
                "Bravo" to 0xFF059669L
            key.contains("thumbs_up") || key.contains("like") ->
                "Renmen" to 0xFF1877F2L
            key.contains("star") || key.contains("crown") || key.contains("diamond") || key.contains("crystal") ->
                "Wòw" to 0xFF7C3AEDL
            else -> {
                val shortName = item.name.split(" ").firstOrNull()?.take(8)?.ifBlank { "Reyaksyon" } ?: "Reyaksyon"
                shortName to 0xFF4F46E5L
            }
        }
        return PostReactionOption(
            id = item.id,
            label = label,
            filePath = item.filePath,
            accentHex = hex
        )
    }
}

/**
 * Developer Launch & Feature Announcement Store for the Futuristic Audio Capsule ("Kapsil Odyo Fitiris 2.0").
 * Allows the platform developer to announce, preview, and toggle the official "Nouvo Fonksyon"
 * launch badge and release notes across Audio Posts when the platform takes off.
 */
object SonicAudioAnnouncementStore {
    private val _isAnnouncementBannerEnabled = MutableStateFlow(true)
    val isAnnouncementBannerEnabled: StateFlow<Boolean> = _isAnnouncementBannerEnabled.asStateFlow()

    private val _launchVersionTag = MutableStateFlow("SONIC AI 2.0 • NOUVO FONKSYON")
    val launchVersionTag: StateFlow<String> = _launchVersionTag.asStateFlow()

    fun setAnnouncementBannerEnabled(enabled: Boolean) {
        _isAnnouncementBannerEnabled.value = enabled
    }

    fun resetForTesting() {
        _isAnnouncementBannerEnabled.value = true
    }
}

/**
 * Premium Modern Social Media Post Card Component for Plaspam
 * Inspired by modern platforms (Facebook, Instagram, Threads) with Plaspam visual identity.
 * Features:
 * - 22dp rounded white card with subtle border & soft elevation
 * - Header with avatar, display name, verified badge, relative timestamp, visibility globe, & 3-dot dropdown menu
 * - Rich caption with clickable hashtag/mention styling, line breaks & "Wè plis" expander
 * - Multiple media formats: Single Image, Carousel with dots, Video with automatic inline playback + top-right Mute & WatchMode 3px progress bar, Text-only, Knowledge Masterclass, Audio waveform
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
    isInlinePlaying: Boolean = false,
    isMuted: Boolean = true,
    currentPositionMs: Long = 0L,
    effectiveDurationMs: Long = post.durationMs,
    onToggleMute: () -> Unit = {},
    onSeekTo: (Long) -> Unit = {},
    onAttachPlayerView: ((PlayerView) -> Unit)? = null,
    onDetachPlayerView: ((PlayerView) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val reactionsMap by PostReactionStore.reactionsMap.collectAsState()
    val customReaction = reactionsMap[post.id]
    var reactionSpringTrigger by remember(post.id) { mutableIntStateOf(0) }

    val isDark = com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme.current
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
        // User Profile Picture with subtle 3D glossy ring
        AsyncImage(
            model = post.author.avatarUrl,
            contentDescription = "Avatar ${post.author.name}",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFC7D2FE), Color(0xFFE9D5FF))
                    ),
                    shape = CircleShape
                )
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

                // Subtle Eye Icon + View Counter next to Timestamp
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("post_header_views_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = "Kantite moun ki wè pòs la",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        modifier = Modifier.size(11.5.dp)
                    )
                    Spacer(modifier = Modifier.width(2.5.dp))
                    Text(
                        text = formatCount(post.viewsCount),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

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

        // Three-dot Options Menu (3D Glassmorphism Orb + Translucent Glass Popup Menu)
        Box {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .plaspam3DGlassOrb(
                        elevation = 3.dp,
                        isActive = isMenuExpanded
                    )
                    .clickable { isMenuExpanded = true }
                    .testTag("post_menu_btn_${post.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MoreHoriz,
                    contentDescription = "Opsyon",
                    tint = if (isMenuExpanded) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            val isDark = com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme.current
            MaterialTheme(
                shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(22.dp))
            ) {
                DropdownMenu(
                    expanded = isMenuExpanded,
                    onDismissRequest = { isMenuExpanded = false },
                    shape = RoundedCornerShape(22.dp),
                    containerColor = if (isDark) Color(0xF5131928) else Color(0xF5FFFFFF),
                    tonalElevation = 0.dp,
                    shadowElevation = 12.dp,
                    border = BorderStroke(
                        width = 1.2.dp,
                        brush = Brush.verticalGradient(
                            colors = if (isDark) {
                                listOf(Color(0x5594A3B8), Color(0xFF334155), Color(0xFF4C1D95))
                            } else {
                                listOf(Color(0xFFFFFFFF), Color(0xFFDCE4FF), Color(0xFFE9D5FF))
                            }
                        )
                    ),
                    modifier = Modifier
                        .width(232.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = if (isDark) {
                                    listOf(Color(0xFA182034), Color(0xF5131928), Color(0xF20F172A))
                                } else {
                                    listOf(Color(0xFAFFFFFF), Color(0xF5F8FAFC), Color(0xF2F4F7FB))
                                }
                            ),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .testTag("post_menu_dropdown_${post.id}")
                ) {
                    // Top subtle specular reflection bar inside the glass menu
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 2.dp)
                            .height(1.5.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFFA5B4FC).copy(alpha = 0.55f),
                                        Color(0xFFE9D5FF).copy(alpha = 0.65f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (post.isSaved) "Retire nan achiv" else "Sove piblikasyon",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                        },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .plaspam3DGlassOrb(
                                        elevation = 2.dp,
                                        isActive = post.isSaved,
                                        tint = Color(0xFFEEF2FF)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (post.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = null,
                                    tint = PlaspamGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        },
                        onClick = {
                            isMenuExpanded = false
                            onSave(post)
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Kopye lyen",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                        },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .plaspam3DGlassOrb(
                                        elevation = 2.dp,
                                        tint = Color(0xFFF0F4FF)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    tint = PlaspamGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        },
                        onClick = {
                            isMenuExpanded = false
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Plaspam Post Link", "https://plaspam.app/p/${post.id}")
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Lyen kopye nan clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Pataje kontni",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                        },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .plaspam3DGlassOrb(
                                        elevation = 2.dp,
                                        tint = Color(0xFFF5F3FF)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    tint = PlaspamGlassTokens.SecondaryViolet,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        },
                        onClick = {
                            isMenuExpanded = false
                            onShare(post)
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    )

                    if (onEditPost != null) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Edite piblikasyon",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = PlaspamGlassTokens.TextPrimary
                                )
                            },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .plaspam3DGlassOrb(
                                            elevation = 2.dp,
                                            tint = Color(0xFFEEF2FF)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = PlaspamGlassTokens.PrimaryIndigo,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            onClick = {
                                isMenuExpanded = false
                                onEditPost(post)
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    HorizontalDivider(
                        color = Color(0xFFE2E8F0).copy(alpha = 0.75f),
                        thickness = 0.8.dp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Rapòte kontni sa a",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                ),
                                color = Color(0xFFE11D48)
                            )
                        },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .plaspam3DGlassOrb(
                                        elevation = 2.dp,
                                        tint = Color(0xFFFFF1F2)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ReportProblem,
                                    contentDescription = null,
                                    tint = Color(0xFFE11D48),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        },
                        onClick = {
                            isMenuExpanded = false
                            if (onReportPost != null) {
                                onReportPost(post)
                            } else {
                                Toast.makeText(context, "Rapò anrejistre pou revizyon.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    )

                    if (onDeletePost != null) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Efase",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = Color(0xFFE11D48)
                                )
                            },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .plaspam3DGlassOrb(
                                            elevation = 2.dp,
                                            tint = Color(0xFFFFF1F2)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = null,
                                        tint = Color(0xFFE11D48),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            onClick = {
                                isMenuExpanded = false
                                onDeletePost(post)
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private const val POST_CAPTION_PREVIEW_CHAR_LIMIT = 50
private const val POST_TEXT_BODY_PREVIEW_CHAR_LIMIT = 240

private fun truncateRawCaptionPreserving3DTokens(raw: String, maxVisibleChars: Int): String {
    val tokenRegex = Regex("""\[3d:([a-zA-Z0-9_]+)]""")
    val sb = StringBuilder()
    var visibleCount = 0
    var cursor = 0
    for (match in tokenRegex.findAll(raw)) {
        if (match.range.first > cursor) {
            val plainSegment = raw.substring(cursor, match.range.first)
            for (ch in plainSegment) {
                if (visibleCount >= maxVisibleChars) return sb.toString().trimEnd()
                sb.append(ch)
                visibleCount++
            }
        }
        if (visibleCount >= maxVisibleChars) return sb.toString().trimEnd()
        sb.append(match.value)
        visibleCount++
        cursor = match.range.last + 1
    }
    if (cursor < raw.length) {
        val remaining = raw.substring(cursor)
        for (ch in remaining) {
            if (visibleCount >= maxVisibleChars) return sb.toString().trimEnd()
            sb.append(ch)
            visibleCount++
        }
    }
    return sb.toString()
}

/**
 * Caption and Content with Hashtag & Mention Formatting
 * Strictly respects the Feed PostCard layout:
 * - Post Title (always left-aligned in header/content column)
 * - Post Body / Caption (preserves custom font, italic, alignment & line breaks; hidden here only when rendered inside the colored background media slot)
 * - Hashtag Pills Row (#Tag1, #Tag2, #Tag3) always anchored above PostMedia
 */
@Composable
fun PostContent(
    post: Post,
    showDescription: Boolean
) {
    var isExpanded by remember { mutableStateOf(false) }
    val studioStyle = remember(post.mediaUrl) { parseStudioTextPostStyle(post.mediaUrl) }
    val isColoredBgTextPost = post.type == PostType.TEXT && studioStyle?.hasColoredBg == true

    val hasDistinctTitle = remember(post.title, post.content, post.type) {
        val cleanTitle = post.title.trim()
        val cleanBody = post.content.trim()
        cleanTitle.isNotEmpty() &&
            !cleanTitle.equals("Ti Panse Enstriktif", ignoreCase = true) &&
            !cleanTitle.equals("Piblikasyon Plaspam", ignoreCase = true) &&
            !cleanTitle.equals(cleanBody, ignoreCase = true) &&
            !cleanTitle.equals(cleanBody.take(50).trim(), ignoreCase = true)
    }

    val customFontFamily = remember(studioStyle?.fontEnum) {
        studioStyle?.fontEnum?.let { FontFamily(Font(it.fontResId, it.fontWeight)) }
    }
    val customFontStyle = if (studioStyle?.isItalic == true) FontStyle.Italic else FontStyle.Normal
    val customTextAlign = if (post.type == PostType.TEXT) (studioStyle?.textAlign ?: TextAlign.Start) else TextAlign.Start

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // 1. Post Title (Bold, concise, supports rich 3D emojis — always aligned with PostCard header)
        if (hasDistinctTitle) {
            val hasTitle3DEmoji = post.title.contains("[3d:", ignoreCase = true) || post.title.any { isPua3DEmojiChar(it) }
            if (hasTitle3DEmoji) {
                InlineRich3DEmojiText(
                    text = post.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        lineHeight = 21.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    inlineEmojiSize = 20.sp,
                    maxLines = 2,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            } else {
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
        }

        // 2. Post Caption / Body (For colored-background text posts, the body is rendered inside the PostMedia slot)
        if (!isColoredBgTextPost && post.content.isNotBlank() && (showDescription || post.type == PostType.TEXT)) {
            val context = LocalContext.current
            val emojiRepo = remember { EmojiRepository.getInstance(context) }
            val (cleanCaption, inline3DEmojis) = remember(post.content) {
                parseTextAnd3DEmojis(post.content, emojiRepo)
            }
            val isSingleAnimatedSticker = cleanCaption.isBlank() && inline3DEmojis.size == 1
            val previewCharLimit = if (post.type == PostType.TEXT) {
                POST_TEXT_BODY_PREVIEW_CHAR_LIMIT
            } else {
                POST_CAPTION_PREVIEW_CHAR_LIMIT
            }
            val isLongCaption = cleanCaption.length > previewCharLimit || cleanCaption.count { it == '\n' } >= 6
            val collapsedMaxLines = if (post.type == PostType.TEXT) 6 else 3

            val textContainerAlignment = when (customTextAlign) {
                TextAlign.Center -> Alignment.Center
                TextAlign.End -> Alignment.CenterEnd
                else -> Alignment.CenterStart
            }

            if (isSingleAnimatedSticker) {
                inline3DEmojis.firstOrNull()?.let { firstEmoji ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = textContainerAlignment
                    ) {
                        Animated3DEmojiSticker(
                            emojiItem = firstEmoji,
                            stickerSize = 84.dp
                        )
                    }
                }
            } else if (inline3DEmojis.isNotEmpty()) {
                val displayedRawText = remember(post.content, isExpanded, isLongCaption, previewCharLimit) {
                    if (!isExpanded && isLongCaption) {
                        truncateRawCaptionPreserving3DTokens(post.content, previewCharLimit) + "..."
                    } else {
                        post.content
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpanded = !isExpanded },
                    contentAlignment = textContainerAlignment
                ) {
                    InlineRich3DEmojiText(
                        text = displayedRawText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = customFontFamily ?: MaterialTheme.typography.bodyMedium.fontFamily,
                            fontStyle = customFontStyle,
                            fontSize = if (post.type == PostType.TEXT) 15.5.sp else 13.5.sp,
                            lineHeight = if (post.type == PostType.TEXT) 22.5.sp else 19.sp,
                            textAlign = customTextAlign
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        inlineEmojiSize = if (cleanCaption.isBlank()) 30.sp else 21.sp,
                        maxLines = if (isExpanded) Int.MAX_VALUE else collapsedMaxLines,
                        highlightMentionsAndTags = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (isLongCaption) {
                    Text(
                        text = if (isExpanded) "Wè mwens" else "...Wè plis",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .clickable { isExpanded = !isExpanded }
                            .padding(top = 2.dp)
                            .testTag("post_see_more_btn_${post.id}")
                    )
                }
            } else if (cleanCaption.isNotBlank()) {
                val displayedCaption = if (!isExpanded && isLongCaption) {
                    cleanCaption.take(previewCharLimit).trimEnd() + "..."
                } else {
                    cleanCaption
                }
                val formattedCaption = buildAnnotatedString {
                    val lines = displayedCaption.split("\n")
                    lines.forEachIndexed { lineIndex, line ->
                        val words = line.split(" ")
                        words.forEachIndexed { wordIndex, word ->
                            when {
                                word.startsWith("#") && word.length > 1 -> {
                                    withStyle(SpanStyle(color = Color(0xFF1877F2), fontWeight = FontWeight.SemiBold)) {
                                        append(word)
                                    }
                                }
                                word.startsWith("@") && word.length > 1 -> {
                                    withStyle(SpanStyle(color = PlaspamCyanAccent, fontWeight = FontWeight.SemiBold)) {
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
                            if (wordIndex < words.size - 1) append(" ")
                        }
                        if (lineIndex < lines.size - 1) append("\n")
                    }
                }

                Text(
                    text = formattedCaption,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = customFontFamily ?: MaterialTheme.typography.bodyMedium.fontFamily,
                        fontStyle = customFontStyle,
                        fontSize = if (post.type == PostType.TEXT) 15.5.sp else 13.5.sp,
                        lineHeight = if (post.type == PostType.TEXT) 22.5.sp else 19.sp,
                        textAlign = customTextAlign
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = customTextAlign,
                    maxLines = if (isExpanded) Int.MAX_VALUE else collapsedMaxLines,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpanded = !isExpanded }
                )

                // "Wè plis" / "Wè mwens" toggle
                if (isLongCaption) {
                    Text(
                        text = if (isExpanded) "Wè mwens" else "...Wè plis",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .clickable { isExpanded = !isExpanded }
                            .padding(top = 2.dp)
                            .testTag("post_see_more_btn_${post.id}")
                    )
                }
            }
        }

        // 3. Tags pill row (Modern 3D Frosted Glass Hashtag Chips — always preserved in PostContent above PostMedia)
        if (post.tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
            ) {
                post.tags
                    .map { rawTag ->
                        val cleaned = rawTag.trim().removePrefix("#")
                        when {
                            cleaned.equals("Gwow", ignoreCase = true) -> "Plaspam"
                            cleaned.equals("GwowStudio", ignoreCase = true) -> "PlaspamStudio"
                            cleaned.equals("GwowLive", ignoreCase = true) -> "PlaspamLive"
                            cleaned.equals("KominoteGwow", ignoreCase = true) -> "KominotePlaspam"
                            else -> cleaned
                        }
                    }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .take(3)
                    .forEach { tag ->
                        val isDarkTag = com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme.current
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isDarkTag) Color(0xFF1E1B4B) else Color(0xFFF0F4FF),
                            border = BorderStroke(1.dp, if (isDarkTag) Color(0xFF3730A3) else Color(0xFFDCE4FF))
                        ) {
                            Text(
                                text = "#$tag",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDarkTag) Color(0xFFC7D2FE) else PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                            )
                        }
                    }
            }
        }
    }
}

/**
 * Media display with multiple formats
 * Photo and Video media are edge-to-edge on both sides of the PostCard with no rounded corners on the media itself.
 */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun PostMedia(
    post: Post,
    onOpenWatchMode: (Post) -> Unit,
    onOpenKnowledge: (Post) -> Unit,
    onOpenLiveRoom: (Post) -> Unit = onOpenWatchMode,
    isInlinePlaying: Boolean = false,
    isMuted: Boolean = true,
    currentPositionMs: Long = 0L,
    effectiveDurationMs: Long = post.durationMs,
    onToggleMute: () -> Unit = {},
    onSeekTo: (Long) -> Unit = {},
    onAttachPlayerView: ((PlayerView) -> Unit)? = null,
    onDetachPlayerView: ((PlayerView) -> Unit)? = null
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
                    color = Color(0xFFFF2D95),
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
                    color = Color(0xCC1E1B4B),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Join Live",
                            tint = Color.White,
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
            val density = LocalDensity.current
            val progressThickness = with(density) { 3.toDp() }
            var isScrubbing by remember(post.id) { mutableStateOf(false) }
            var scrubProgress by remember(post.id) { mutableFloatStateOf(0f) }

            val localCtx = LocalContext.current
            val durationMs = (if (isInlinePlaying && effectiveDurationMs > 0L) effectiveDurationMs else post.durationMs).coerceAtLeast(1L)
            val activePosMs = if (isInlinePlaying) currentPositionMs.coerceIn(0L, durationMs) else 0L
            val rawProgress = (activePosMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            val isRecordedBundle = remember(post.mediaUrl) {
                RecordedVideoBundleHelper.isRecordedCameraVideoUri(localCtx, post.mediaUrl)
            }
            var recordedBundleFrames by remember(post.mediaUrl) {
                mutableStateOf<List<android.graphics.Bitmap>>(emptyList())
            }
            LaunchedEffect(post.mediaUrl, isInlinePlaying, isRecordedBundle) {
                if (isInlinePlaying && isRecordedBundle && recordedBundleFrames.isEmpty()) {
                    recordedBundleFrames = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        RecordedVideoBundleHelper.loadRecordedVideoFrames(localCtx, post.mediaUrl)
                    }
                }
            }
            val activeRecordedFrame = remember(recordedBundleFrames, activePosMs, durationMs) {
                RecordedVideoBundleHelper.frameForPosition(
                    frames = recordedBundleFrames,
                    positionMs = activePosMs,
                    startMs = 0L,
                    endMs = durationMs
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
                    .clickable { onOpenWatchMode(post) }
                    .testTag("feed_video_player_${post.id}"),
                contentAlignment = Alignment.Center
            ) {
                SmartVideoThumbnailImage(
                    videoUrl = post.mediaUrl,
                    customThumbnailUrl = post.thumbnailUrl,
                    contentDescription = post.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Automatic inline video playback surface when inside the active Feed reading zone
                if (isInlinePlaying && onAttachPlayerView != null) {
                    AndroidView(
                        factory = { ctx ->
                            val playerView = try {
                                android.view.LayoutInflater.from(ctx)
                                    .inflate(com.zoutiw.plaspam.R.layout.plaspam_texture_player_view, null) as PlayerView
                            } catch (_: Exception) {
                                PlayerView(ctx)
                            }
                            playerView.apply {
                                useController = false
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                                layoutParams = android.view.ViewGroup.LayoutParams(
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                                onAttachPlayerView(this)
                            }
                        },
                        update = { view ->
                            onAttachPlayerView(view)
                        },
                        onRelease = { view ->
                            onDetachPlayerView?.invoke(view)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Top-Right Mute / Unmute Button (Transparent background)
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(36.dp)
                        .testTag("feed_video_mute_btn_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = if (isMuted) "Limen son" else "Koupe son",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Timestamps floating right above the bottom-edge progress line (Zero background)
                val timeTextShadow = androidx.compose.ui.graphics.Shadow(
                    color = Color.Black.copy(alpha = 0.8f),
                    blurRadius = 6f
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(start = 10.dp, end = 10.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatDuration(
                            if (isScrubbing) (scrubProgress * durationMs).toLong() else activePosMs
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            shadow = timeTextShadow
                        ),
                        color = Color.White
                    )

                    Text(
                        text = formatDuration(durationMs),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            shadow = timeTextShadow
                        ),
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }

                // Bottom-edge WatchMode Progress Bar placed directly on the player's bottom border line (0dp padding, 0 background)
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .align(Alignment.BottomCenter)
                        .testTag("feed_video_progress_slider_${post.id}")
                        .pointerInput(post.id, durationMs) {
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    isScrubbing = true
                                    scrubProgress = (offset.x / this.size.width).coerceIn(0f, 1f)
                                },
                                onDragEnd = {
                                    isScrubbing = false
                                    val targetMs = (scrubProgress * durationMs).toLong()
                                    onSeekTo(targetMs)
                                },
                                onDragCancel = {
                                    isScrubbing = false
                                },
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    scrubProgress = (change.position.x / this.size.width).coerceIn(0f, 1f)
                                }
                            )
                        }
                        .pointerInput(post.id, durationMs) {
                            detectTapGestures { offset ->
                                val progress = (offset.x / this.size.width).coerceIn(0f, 1f)
                                val targetMs = (progress * durationMs).toLong()
                                onSeekTo(targetMs)
                            }
                        },
                    contentAlignment = Alignment.BottomStart
                ) {
                    val currentFraction = (if (isScrubbing) scrubProgress else rawProgress).coerceIn(0f, 1f)
                    val activeWidth = maxWidth * currentFraction

                    // Inactive track (3px exact measurement flush at 0dp bottom edge)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(progressThickness)
                            .background(Color.White.copy(alpha = 0.32f))
                    )

                    // Active track (3px exact measurement flush at 0dp bottom edge)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .width(activeWidth)
                            .height(progressThickness)
                            .background(PlaspamIndigoPrimary)
                    )

                    // Sleek Thumb dot centered vertically on the bottom 3px line without lifting the bar
                    val thumbSize = if (isScrubbing) 12.dp else 8.dp
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(
                                x = (activeWidth - (thumbSize / 2)).coerceIn(
                                    0.dp,
                                    (maxWidth - thumbSize).coerceAtLeast(0.dp)
                                ),
                                y = (thumbSize - progressThickness) / 2
                            )
                            .size(thumbSize)
                            .background(Color.White, CircleShape)
                            .shadow(2.dp, CircleShape)
                    )
                }
            }
        }

        PostType.IMAGE -> {
            if (post.mediaUrl.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 520.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = post.mediaUrl,
                        contentDescription = post.title.ifBlank { "Imaj piblikasyon" },
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 520.dp)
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
                border = BorderStroke(1.dp, PlaspamCyanAccent.copy(alpha = 0.3f))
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
                                    listOf(PlaspamIndigoPrimary, PlaspamCyanAccent)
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
                                    color = PlaspamCyanAccent
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (post.isPurchased) Icons.Default.LockOpen else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (post.isPurchased) PlaspamEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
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
                            color = if (post.isPurchased) PlaspamEmerald else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        PostType.AUDIO -> {
            PlaspamSonicAudioCapsule(
                post = post,
                isExternalPlaying = isInlinePlaying,
                externalPositionMs = currentPositionMs,
                effectiveDurationMs = effectiveDurationMs,
                onSeekTo = onSeekTo,
                onOpenWatchMode = onOpenWatchMode
            )
        }

        PostType.TEXT -> {
            val studioStyle = remember(post.mediaUrl) { parseStudioTextPostStyle(post.mediaUrl) }
            if (studioStyle != null && studioStyle.hasColoredBg) {
                var isCardTextExpanded by remember(post.id) { mutableStateOf(false) }
                val context = LocalContext.current
                val emojiRepo = remember { EmojiRepository.getInstance(context) }
                val (cleanCaption, inline3DEmojis) = remember(post.content) {
                    parseTextAnd3DEmojis(post.content, emojiRepo)
                }
                val cardFontFamily = remember(studioStyle.fontEnum) {
                    FontFamily(Font(studioStyle.fontEnum.fontResId, studioStyle.fontEnum.fontWeight))
                }
                val cardFontStyle = if (studioStyle.isItalic) FontStyle.Italic else FontStyle.Normal
                val cardTextAlign = studioStyle.textAlign
                val boxAlignment = when (cardTextAlign) {
                    TextAlign.Center -> Alignment.Center
                    TextAlign.End -> Alignment.CenterEnd
                    else -> Alignment.CenterStart
                }
                val columnAlignment = when (cardTextAlign) {
                    TextAlign.Center -> Alignment.CenterHorizontally
                    TextAlign.End -> Alignment.End
                    else -> Alignment.Start
                }
                val dynamicFontSize = when {
                    cleanCaption.length <= 75 -> 22.sp
                    cleanCaption.length <= 165 -> 19.sp
                    else -> 16.5.sp
                }
                val dynamicLineHeight = when {
                    cleanCaption.length <= 75 -> 30.sp
                    cleanCaption.length <= 165 -> 26.sp
                    else -> 23.sp
                }
                val isLongColoredText = cleanCaption.length > 220 || cleanCaption.count { it == '\n' } >= 7
                val cardMaxLines = if (isCardTextExpanded) Int.MAX_VALUE else 7

                // Edge-to-edge inside the PostCard media slot (matching Photo & Video media layout in PostCard)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 250.dp)
                        .background(Brush.linearGradient(studioStyle.preset.colors))
                        .then(
                            if (isLongColoredText) {
                                Modifier.clickable { isCardTextExpanded = !isCardTextExpanded }
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = 22.dp, vertical = 28.dp)
                        .testTag("post_colored_bg_card_${post.id}"),
                    contentAlignment = boxAlignment
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = columnAlignment,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (inline3DEmojis.isNotEmpty()) {
                            val displayedCardRawText = remember(post.content, isCardTextExpanded, isLongColoredText) {
                                if (!isCardTextExpanded && isLongColoredText) {
                                    truncateRawCaptionPreserving3DTokens(post.content, 220) + "..."
                                } else {
                                    post.content
                                }
                            }
                            InlineRich3DEmojiText(
                                text = displayedCardRawText,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = cardFontFamily,
                                    fontStyle = cardFontStyle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = dynamicFontSize,
                                    lineHeight = dynamicLineHeight,
                                    textAlign = cardTextAlign,
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.30f),
                                        offset = Offset(0f, 2f),
                                        blurRadius = 6f
                                    )
                                ),
                                color = Color.White,
                                inlineEmojiSize = 26.sp,
                                maxLines = cardMaxLines,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            val displayedCardCaption = if (!isCardTextExpanded && isLongColoredText) {
                                post.content.take(220).trimEnd() + "..."
                            } else {
                                post.content
                            }
                            Text(
                                text = displayedCardCaption,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = cardFontFamily,
                                    fontStyle = cardFontStyle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = dynamicFontSize,
                                    lineHeight = dynamicLineHeight,
                                    color = Color.White,
                                    textAlign = cardTextAlign,
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.30f),
                                        offset = Offset(0f, 2f),
                                        blurRadius = 6f
                                    )
                                ),
                                textAlign = cardTextAlign,
                                maxLines = cardMaxLines,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (isLongColoredText) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.Black.copy(alpha = 0.24f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.38f)),
                                modifier = Modifier.clickable { isCardTextExpanded = !isCardTextExpanded }
                            ) {
                                Text(
                                    text = if (isCardTextExpanded) "Wè mwens" else "...Wè plis",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            } else if (post.mediaUrl.isNotBlank() && !post.mediaUrl.startsWith("BG_PRESET_")) {
                // If post has an attached photo or video media URL, display it properly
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
    }
}

/**
 * Futuristic Audio Capsule ("Plaspam Sonic Capsule 2.0") with Developer Feature Announcement Console,
 * Live 28-bar Frequency Spectrum Visualizer, Touch-to-Seek Waveform Scrubber, Speed Cycler (1.0x–2.0x),
 * Spatial 3D HD Voice Clarity toggle, and Smart Interactive Chapters.
 */
@Composable
fun PlaspamSonicAudioCapsule(
    post: Post,
    isExternalPlaying: Boolean = false,
    externalPositionMs: Long = 0L,
    effectiveDurationMs: Long = post.durationMs,
    onSeekTo: (Long) -> Unit = {},
    onOpenWatchMode: (Post) -> Unit = {}
) {
    val isAnnouncementEnabled by SonicAudioAnnouncementStore.isAnnouncementBannerEnabled.collectAsState()
    val launchVersionTag by SonicAudioAnnouncementStore.launchVersionTag.collectAsState()

    val totalDurationMs = effectiveDurationMs.coerceAtLeast(post.durationMs).coerceAtLeast(180_000L)
    var isLocalPlaying by remember(post.id) { mutableStateOf(false) }
    val isPlaying = isLocalPlaying || isExternalPlaying

    var localPositionMs by remember(post.id) { mutableStateOf(externalPositionMs.coerceAtLeast(0L)) }
    LaunchedEffect(externalPositionMs) {
        if (externalPositionMs > 0L) {
            localPositionMs = externalPositionMs
        }
    }

    val speedOptions = remember { listOf(1.0f, 1.25f, 1.5f, 2.0f) }
    var speedIndex by remember(post.id) { mutableIntStateOf(0) }
    val currentSpeed = speedOptions[speedIndex]

    var isSpatialHdEnabled by remember(post.id) { mutableStateOf(true) }
    var showDeveloperAnnouncementDialog by remember(post.id) { mutableStateOf(false) }
    var spectrumPhase by remember(post.id) { mutableFloatStateOf(0f) }

    // Advance inline sonic playback & animate spectrum bars when playing
    LaunchedEffect(isPlaying, currentSpeed, totalDurationMs) {
        while (isPlaying) {
            delay(80L)
            spectrumPhase += 0.45f * currentSpeed
            val nextPos = localPositionMs + (80L * currentSpeed).toLong()
            localPositionMs = if (nextPos >= totalDurationMs) 0L else nextPos
        }
    }

    val progressFraction = (localPositionMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)

    // Smart Chapters definition (Entwo 0%, Pwen Kle 35%, Konklizyon 75%)
    val chapters = remember {
        listOf(
            "Entwo" to 0f,
            "Pwen Kle" to 0.35f,
            "Konklizyon" to 0.75f
        )
    }
    val activeChapterIndex = when {
        progressFraction >= 0.75f -> 2
        progressFraction >= 0.35f -> 1
        else -> 0
    }

    val baseWaveformHeights = remember(post.id) {
        List(28) { idx ->
            val wave = sin(idx * 0.55f) * 0.35f + sin(idx * 1.15f) * 0.25f + 0.52f
            wave.coerceIn(0.22f, 1.0f)
        }
    }

    val coverBannerUrl = remember(post.thumbnailUrl, post.mediaUrl) {
        post.thumbnailUrl.ifBlank {
            VideoThumbnailGenerator.parseCustomThumbnailFromMediaUrl(post.mediaUrl)
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clip(RoundedCornerShape(20.dp))
            .testTag("sonic_audio_capsule_${post.id}"),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF06B6D4).copy(alpha = 0.85f),
                    Color(0xFF8B5CF6).copy(alpha = 0.85f),
                    Color(0xFFEC4899).copy(alpha = 0.75f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF1E1B4B),
                            Color(0xFF2E1065)
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // Optional Banner Cover Image ("yon imaj ki tankou yon banyè") at the top of the Audio Capsule
            if (coverBannerUrl.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(128.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .testTag("audio_capsule_cover_banner_${post.id}")
                ) {
                    AsyncImage(
                        model = coverBannerUrl,
                        contentDescription = post.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFF0F172A).copy(alpha = 0.65f)
                                    )
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // 1. Top Futuristic Launch & Developer Announcement Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isAnnouncementEnabled) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF06B6D4).copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color(0xFF22D3EE).copy(alpha = 0.65f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showDeveloperAnnouncementDialog = true }
                            .testTag("audio_futuristic_badge_${post.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Nouvo Fonksyon",
                                tint = Color(0xFF22D3EE),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = launchVersionTag,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                ),
                                color = Color(0xFFE0F2FE)
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.10f)
                    ) {
                        Text(
                            text = "PLASPAM SONIC STUDIO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = Color(0xFFCBD5E1),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Developer Announcement Launch Console Button
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF8B5CF6).copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, Color(0xFFC4B5FD).copy(alpha = 0.5f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showDeveloperAnnouncementDialog = true }
                            .testTag("audio_dev_announcement_btn_${post.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = "Anons Devlopè",
                                tint = Color(0xFFE9D5FF),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Anons Dev",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = Color.White
                            )
                        }
                    }

                    // Open Full Watch Mode / Studio Mode
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onOpenWatchMode(post) }
                            .testTag("audio_open_watch_mode_btn_${post.id}")
                    ) {
                        Text(
                            text = "Mòd Studio",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            ),
                            color = Color(0xFFE2E8F0),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Center Play/Pause 3D Neon Orb + Interactive 28-Bar Spectrum Waveform
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(8.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = if (isPlaying) {
                                    listOf(Color(0xFF06B6D4), Color(0xFF6366F1))
                                } else {
                                    listOf(Color(0xFF6366F1), Color(0xFFEC4899))
                                }
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                        .clickable { isLocalPlaying = !isLocalPlaying }
                        .testTag("audio_capsule_play_btn_${post.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Poz Odyo" else "Jwe Odyo",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kapsil Odyo Masterclass",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = "${formatDuration(localPositionMs)} / ${formatDuration(totalDurationMs)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = Color(0xFF38BDF8),
                            modifier = Modifier.testTag("audio_capsule_time_${post.id}")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Interactive 28-Bar Live Frequency Spectrum & Waveform Scrubber
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .pointerInput(post.id, totalDurationMs) {
                                detectTapGestures { offset ->
                                    val fraction = (offset.x / this.size.width).coerceIn(0f, 1f)
                                    val targetMs = (fraction * totalDurationMs).toLong()
                                    localPositionMs = targetMs
                                    onSeekTo(targetMs)
                                }
                            }
                            .pointerInput(post.id, totalDurationMs) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    val fraction = (change.position.x / this.size.width).coerceIn(0f, 1f)
                                    val targetMs = (fraction * totalDurationMs).toLong()
                                    localPositionMs = targetMs
                                    onSeekTo(targetMs)
                                }
                            }
                            .testTag("audio_waveform_scrubber_${post.id}"),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            baseWaveformHeights.forEachIndexed { idx, baseHeight ->
                                val barFraction = idx.toFloat() / baseWaveformHeights.size.toFloat()
                                val isBarPlayed = barFraction <= progressFraction
                                val dynamicBoost = if (isPlaying) {
                                    (sin(spectrumPhase + idx * 0.7f) * 0.22f)
                                } else {
                                    0f
                                }
                                val heightFraction = (baseHeight + dynamicBoost).coerceIn(0.20f, 1.0f)

                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height((32.dp * heightFraction).coerceAtLeast(6.dp))
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (isBarPlayed) {
                                                Brush.verticalGradient(
                                                    colors = listOf(Color(0xFF22D3EE), Color(0xFFA855F7))
                                                )
                                            } else {
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color.White.copy(alpha = 0.30f),
                                                        Color.White.copy(alpha = 0.16f)
                                                    )
                                                )
                                            }
                                        )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Bottom Futuristic Control Strip: Speed Cycler, Spatial 3D HD, Smart Chapters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Playback Speed Cycler (1.0x -> 1.25x -> 1.5x -> 2.0x)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                speedIndex = (speedIndex + 1) % speedOptions.size
                            }
                            .testTag("audio_speed_btn_${post.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = "Vitès Odyo",
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${currentSpeed}x",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.5.sp
                                ),
                                color = Color.White
                            )
                        }
                    }

                    // Spatial 3D HD Voice Clarity Toggle
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSpatialHdEnabled) {
                            Color(0xFF06B6D4).copy(alpha = 0.24f)
                        } else {
                            Color.White.copy(alpha = 0.08f)
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSpatialHdEnabled) Color(0xFF22D3EE) else Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { isSpatialHdEnabled = !isSpatialHdEnabled }
                            .testTag("audio_spatial_btn_${post.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSpatialHdEnabled) Icons.Default.SurroundSound else Icons.Default.SpatialAudioOff,
                                contentDescription = "Spatial 3D HD",
                                tint = if (isSpatialHdEnabled) Color(0xFF22D3EE) else Color(0xFF94A3B8),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isSpatialHdEnabled) "Spatial 3D" else "Estereyo",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = if (isSpatialHdEnabled) Color(0xFFE0F2FE) else Color(0xFF94A3B8)
                            )
                        }
                    }
                }

                // Smart Chapters Row (Entwo, Pwen Kle, Konklizyon)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    chapters.forEachIndexed { idx, (label, startFraction) ->
                        val isChapterSelected = activeChapterIndex == idx
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isChapterSelected) {
                                Color(0xFF8B5CF6).copy(alpha = 0.42f)
                            } else {
                                Color.White.copy(alpha = 0.08f)
                            },
                            border = BorderStroke(
                                width = 0.8.dp,
                                color = if (isChapterSelected) Color(0xFFC4B5FD) else Color.Transparent
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    val targetMs = (startFraction * totalDurationMs).toLong()
                                    localPositionMs = targetMs
                                    onSeekTo(targetMs)
                                }
                                .testTag("audio_chapter_chip_${idx}_${post.id}")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isChapterSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 9.5.sp
                                ),
                                color = if (isChapterSelected) Color.White else Color(0xFFCBD5E1),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeveloperAnnouncementDialog) {
        Dialog(onDismissRequest = { showDeveloperAnnouncementDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0F172A),
                border = BorderStroke(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF22D3EE), Color(0xFF8B5CF6), Color(0xFFEC4899))
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("audio_dev_announcement_dialog_${post.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF06B6D4).copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, Color(0xFF22D3EE))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Campaign,
                                    contentDescription = null,
                                    tint = Color(0xFF22D3EE),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ANONS OFISYÈL DEVLOPÈ",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    ),
                                    color = Color(0xFFE0F2FE)
                                )
                            }
                        }

                        IconButton(
                            onClick = { showDeveloperAnnouncementDialog = false },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("audio_dev_close_dialog_btn_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Fèmen",
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Nouvo Fonksyon: Kapsil Odyo Fitiris (Sonic AI 2.0)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        ),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Fonksyon odyo fitiris sa a pare pou devlopè a anonse li kòm gwo mizajou ofisyèl lè platfòm Plaspam la pran nèt.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = Color(0xFFCBD5E1)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Feature highlights
                    val highlights = listOf(
                        "Espektwòm Odyo Live 28-Bann" to "Vizyalizasyon frekans an tan reyèl ak glisman taktil presi sou vag odyo a.",
                        "Son Espasyal 3D HD" to "Amelyorasyon klète vwa otomatik pou podcast, masterclass, ak sesyon konesans.",
                        "Chapit Entelijan & Vitès 1.0x–2.0x" to "Navigasyon imedya nan Entwo, Pwen Kle, ak Konklizyon."
                    )
                    highlights.forEach { (title, desc) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.06f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "✦ $title",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF38BDF8)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Developer Toggle for Launch Badge
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1E1B4B),
                        border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Mòd Anons 'Nouvo Fonksyon'",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Afiche badj ofisyèl la sou tout post odyo yo",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = Color(0xFFCBD5E1)
                                )
                            }
                            Switch(
                                checked = isAnnouncementEnabled,
                                onCheckedChange = { SonicAudioAnnouncementStore.setAnnouncementBannerEnabled(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF06B6D4)
                                ),
                                modifier = Modifier.testTag("audio_dev_toggle_banner_switch_${post.id}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            SonicAudioAnnouncementStore.setAnnouncementBannerEnabled(true)
                            isLocalPlaying = true
                            showDeveloperAnnouncementDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("audio_dev_test_launch_btn_${post.id}")
                    ) {
                        Text(
                            text = "Aktive Anons & Teste Kapsil Odyo a",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF0F172A)
                        )
                    }
                }
            }
        }
    }
}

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

    val isDarkOverlay = com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme.current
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
