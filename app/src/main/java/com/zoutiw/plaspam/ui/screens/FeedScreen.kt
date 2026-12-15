package com.zoutiw.plaspam.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.ui.graphics.Brush
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.DigitalWatermarkOverlay
import com.zoutiw.plaspam.ui.components.PostCard
import com.zoutiw.plaspam.ui.components.CreatePostBottomSheet
import com.zoutiw.plaspam.ui.components.PostCommentsBottomSheet
import com.zoutiw.plaspam.ui.components.SkeletonKnowledgeCarousel
import com.zoutiw.plaspam.ui.components.SkeletonPostCard
import com.zoutiw.plaspam.ui.theme.PlaspamAmber
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.zoutiw.plaspam.ui.theme.PlaspamCategoryBadge
import com.zoutiw.plaspam.ui.theme.PlaspamCategoryRegistry

data class PostUploadState(
    val title: String,
    val content: String,
    val mediaUrl: String,
    val type: PostType,
    val tags: List<String>,
    val price: Double,
    val progress: Float,
    val isComplete: Boolean = false,
    val isError: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    posts: List<Post>,
    commentsMap: Map<String, List<Comment>>,
    onLike: (Post) -> Unit,
    onSave: (Post) -> Unit,
    onShare: (Post) -> Unit,
    onFollowAuthor: (String, Boolean) -> Unit,
    onOpenWatchMode: (Post) -> Unit,
    onOpenKnowledge: (Post) -> Unit,
    onOpenAuthorProfile: (String) -> Unit,
    onAddComment: (String, String, String?) -> Unit,
    onLikeComment: (String, String) -> Unit = { _, _ -> },
    onReactComment: (String, String, String) -> Unit = { _, _, _ -> },
    onPurchaseKnowledge: (Post) -> Unit = {},
    onCreateKnowledge: (title: String, content: String, price: Double, category: String, tags: List<String>) -> Unit = { _, _, _, _, _ -> },
    onCreatePost: ((title: String, content: String, mediaUrl: String, type: PostType, tags: List<String>, price: Double) -> Unit)? = null,
    liveSessions: List<LiveRoomSession> = emptyList(),
    onOpenLiveRoom: (String) -> Unit = {},
    onOpenLiveRoomForPost: (Post) -> Unit = {},
    onStartLiveBroadcast: (title: String, description: String, topicTag: String) -> Unit = { _, _, _ -> },
    isLoading: Boolean = false,
    currentUser: User? = null,
    requestOpenCreateKnowledge: Boolean = false,
    onResetCreateKnowledgeRequest: () -> Unit = {},
    onShowBarsChanged: (Boolean) -> Unit = {},
    activeVideoPostId: String? = null,
    isVideoPlayingInline: Boolean = false,
    isVideoMuted: Boolean = true,
    currentVideoPositionMs: Long = 0L,
    currentVideoDurationMs: Long = 0L,
    onAutoPlayVideo: (Post) -> Unit = {},
    onStopAutoPlayVideo: () -> Unit = {},
    onToggleVideoMute: (Post) -> Unit = {},
    onSeekVideoTo: (Post, Long) -> Unit = { _, _ -> },
    onAttachPlayerView: ((androidx.media3.ui.PlayerView) -> Unit)? = null,
    onDetachPlayerView: ((androidx.media3.ui.PlayerView) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    LaunchedEffect(listState) {
        var lastOffset = 0
        var lastIndex = 0
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (index, offset) ->
                if (index > lastIndex) {
                    onShowBarsChanged(false) // scrolling down -> hide
                } else if (index < lastIndex) {
                    onShowBarsChanged(true) // scrolling up -> show
                } else {
                    if (offset > lastOffset + 15) {
                        onShowBarsChanged(false)
                    } else if (offset < lastOffset - 15) {
                        onShowBarsChanged(true)
                    }
                }
                lastIndex = index
                lastOffset = offset
            }
    }

    var activeCommentPost by remember { mutableStateOf<Post?>(null) }
    var selectedKnowledgePost by remember { mutableStateOf<Post?>(null) }
    var showCreateKnowledgeSheet by remember { mutableStateOf(false) }
    var createPostInitialType by remember { mutableStateOf(PostType.TEXT) }

    LaunchedEffect(requestOpenCreateKnowledge) {
        if (requestOpenCreateKnowledge) {
            createPostInitialType = PostType.KNOWLEDGE
            showCreateKnowledgeSheet = true
            onResetCreateKnowledgeRequest()
        }
    }

    // Form state for creating knowledge
    var createTitle by remember { mutableStateOf("") }
    var createPrice by remember { mutableStateOf("19.99") }
    var createContent by remember { mutableStateOf("") }
    var createCategory by remember { mutableStateOf("Masterclass Dijital") }
    var createTags by remember { mutableStateOf("AI, Biznis, Dev") }

    val coroutineScope = rememberCoroutineScope()
    var uploadState by remember { mutableStateOf<PostUploadState?>(null) }

    fun startOptimisticUpload(
        title: String,
        content: String,
        price: Double,
        category: String,
        tags: List<String>,
        mediaUrl: String,
        type: PostType
    ) {
        coroutineScope.launch {
            uploadState = PostUploadState(
                title = title,
                content = content,
                mediaUrl = mediaUrl,
                type = type,
                tags = tags,
                price = price,
                progress = 0.25f
            )
            delay(150)
            uploadState = uploadState?.copy(progress = 0.60f)
            delay(180)
            uploadState = uploadState?.copy(progress = 0.90f)
            delay(140)

            if (onCreatePost != null) {
                onCreatePost(title, content, mediaUrl, type, tags, price)
            } else {
                onCreateKnowledge(title, content, price, category, tags)
            }

            uploadState = uploadState?.copy(progress = 1.0f, isComplete = true)
            delay(1500)
            uploadState = null
        }
    }

    // Only monetized items are shown in the top horizontal carousel for sale
    val knowledgePosts = remember(posts) {
        posts.filter { it.priceUsd > 0.0 || (it.type == PostType.KNOWLEDGE && it.priceUsd > 0.0) }
    }

    // General community feed displays standard publications, excluding purely monetized masterclasses
    val filteredPosts = remember(posts) {
        posts.filter { !(it.type == PostType.KNOWLEDGE && it.priceUsd > 0.0) }
    }

    val videoPostsById = remember(filteredPosts) {
        filteredPosts.filter { it.type == PostType.VIDEO }.associateBy { it.id }
    }

    // Automatic reading zone playback system (Sistèm Zòn Lekti Otomatik)
    LaunchedEffect(listState, videoPostsById) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val viewportStart = layoutInfo.viewportStartOffset
            val viewportEnd = layoutInfo.viewportEndOffset
            val viewportHeight = (viewportEnd - viewportStart).coerceAtLeast(1)
            val readingZoneCenter = viewportStart + (viewportHeight * 0.48f)

            var bestVideoPost: Post? = null
            var bestDistance = Float.MAX_VALUE

            for (item in layoutInfo.visibleItemsInfo) {
                val postId = item.key as? String ?: continue
                val videoPost = videoPostsById[postId] ?: continue
                val itemTop = item.offset
                val itemBottom = item.offset + item.size
                val visibleTop = maxOf(itemTop, viewportStart)
                val visibleBottom = minOf(itemBottom, viewportEnd)
                val visibleHeight = (visibleBottom - visibleTop).coerceAtLeast(0)
                val visibilityFraction = if (item.size > 0) {
                    visibleHeight.toFloat() / item.size.toFloat()
                } else {
                    0f
                }

                if (visibilityFraction >= 0.45f) {
                    val itemCenter = itemTop + (item.size / 2f)
                    val distance = kotlin.math.abs(itemCenter - readingZoneCenter)
                    if (distance < bestDistance) {
                        bestDistance = distance
                        bestVideoPost = videoPost
                    }
                }
            }
            bestVideoPost?.id
        }.collect { targetPostId ->
            val targetPost = targetPostId?.let { videoPostsById[it] }
            if (targetPost != null) {
                onAutoPlayVideo(targetPost)
            } else {
                onStopAutoPlayVideo()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Main Intelligent Fused Content Stream (Starting directly at the top)
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("feed_lazy_column"),
                contentPadding = PaddingValues(start = 0.dp, end = 0.dp, top = 8.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
             ) {
                // Optimistic post upload progress bar banner
                uploadState?.let { uState ->
                    item(key = "post_upload_progress_banner") {
                        OptimisticPostUploadBanner(
                            uploadState = uState,
                            onRetry = {
                                startOptimisticUpload(
                                    title = uState.title,
                                    content = uState.content,
                                    price = uState.price,
                                    category = "Piblikasyon Jeneral",
                                    tags = uState.tags,
                                    mediaUrl = uState.mediaUrl,
                                    type = uState.type
                                )
                            },
                            onDismiss = {
                                uploadState = null
                            }
                        )
                    }
                }

                // Shimmer Skeleton Loading State, Featured Knowledge Carousel, or Feed Stream
                if (isLoading) {
                    item(key = "feed_skeleton_knowledge_carousel") {
                        SkeletonKnowledgeCarousel()
                    }
                    items(3, key = { "feed_skeleton_post_$it" }) { idx ->
                        SkeletonPostCard(index = idx)
                    }
                } else {
                    // Display featured horizontal carousel for Knowledge at the top if available
                    if (knowledgePosts.isNotEmpty()) {
                        item(key = "featured_knowledge_header") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, bottom = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .plaspam3DGlossyPill(
                                                    cornerRadius = 9.dp,
                                                    elevation = 3.dp,
                                                    gradient = PlaspamGlassTokens.BrandVioletGradient
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(
                                                painter = painterResource(id = PlaspamCategoryRegistry.getDrawableForCategory("masterclass")),
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp),
                                                contentScale = ContentScale.Fit
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Konesans & Masterclass",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 16.5.sp
                                            ),
                                            color = PlaspamGlassTokens.TextPrimary
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = PlaspamGlassTokens.PrimaryIndigo,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Text(
                                        text = "Voir tout",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        ),
                                        color = PlaspamGlassTokens.PrimaryIndigo,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                knowledgePosts.firstOrNull()?.let { kPost ->
                                                    selectedKnowledgePost = kPost
                                                    onOpenKnowledge(kPost)
                                                }
                                            }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(knowledgePosts.distinctBy { it.id }, key = { "carousel_${it.id}" }) { kPost ->
                                        FeaturedKnowledgeCard(
                                            post = kPost,
                                            onClick = {
                                                selectedKnowledgePost = kPost
                                                onOpenKnowledge(kPost)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (filteredPosts.isEmpty()) {
                    item(key = "feed_empty_state") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Pa gen okenn piblikasyon disponib.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    // Posts Stream
                    items(filteredPosts.distinctBy { it.id }, key = { it.id }) { post ->
                        val isThisVideoActiveInline = post.type == PostType.VIDEO &&
                            isVideoPlayingInline &&
                            activeVideoPostId == post.id
                        val fallbackDurationMs = post.durationMs.coerceAtLeast(0L)
                        val effectiveDurMs = if (isThisVideoActiveInline && currentVideoDurationMs > 0L) {
                            currentVideoDurationMs
                        } else {
                            fallbackDurationMs
                        }
                        val effectivePosMs = if (isThisVideoActiveInline) {
                            currentVideoPositionMs
                        } else {
                            0L
                        }

                        PostCard(
                            post = post,
                            showDescription = true,
                            onLike = onLike,
                            onComment = { activeCommentPost = it },
                            onSave = onSave,
                            onShare = onShare,
                            onFollowAuthor = onFollowAuthor,
                            onOpenWatchMode = onOpenWatchMode,
                            onOpenKnowledge = { kPost ->
                                selectedKnowledgePost = kPost
                                onOpenKnowledge(kPost)
                            },
                            onOpenAuthorProfile = onOpenAuthorProfile,
                            onOpenLiveRoom = { livePost ->
                                onOpenLiveRoomForPost(livePost)
                            },
                            isInlinePlaying = isThisVideoActiveInline,
                            isMuted = isVideoMuted,
                            currentPositionMs = effectivePosMs,
                            effectiveDurationMs = effectiveDurMs,
                            onToggleMute = { onToggleVideoMute(post) },
                            onSeekTo = { targetMs -> onSeekVideoTo(post, targetMs) },
                            onAttachPlayerView = onAttachPlayerView,
                            onDetachPlayerView = onDetachPlayerView
                        )
                    }
                    }
                }
            }
        }

        // Shared Modal Bottom Sheet for Comments
        activeCommentPost?.let { post ->
            val comments = commentsMap[post.id] ?: emptyList()
            PostCommentsBottomSheet(
                post = post,
                comments = comments,
                onDismissRequest = { activeCommentPost = null },
                onAddComment = onAddComment,
                onLikeComment = { commentId -> onLikeComment(post.id, commentId) },
                onReactComment = { commentId, reaction -> onReactComment(post.id, commentId, reaction) },
                onUserClick = onOpenAuthorProfile,
                currentUser = currentUser
            )
        }

        // Knowledge Detail Bottom Sheet (Preview / Buy / Watermarked Unlocked Full Reader)
        selectedKnowledgePost?.let { post ->
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

            ModalBottomSheet(
                onDismissRequest = { selectedKnowledgePost = null },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlaspamCategoryBadge(
                            category = post.knowledgeDetails?.resourceType ?: "Konesans Dijital"
                        )
                        IconButton(onClick = { selectedKnowledgePost = null }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Fèmen")
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (!post.isPurchased) {
                        // PREVIEW STATE: Summary, modules list, and Buy Now button
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Apèsi (Preview):",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = post.knowledgeDetails?.summary ?: post.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Modil ki enkli nan gid sa a:",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        post.knowledgeDetails?.modules?.forEachIndexed { index, mod ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mod.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        text = mod.durationOrLength,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Fèmen",
                                    tint = PlaspamAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Buy button
                        Button(
                            onClick = {
                                onPurchaseKnowledge(post)
                                selectedKnowledgePost = post.copy(isPurchased = true)
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("buy_knowledge_button")
                        ) {
                            Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Debloke tout kontni an • $${String.format("%.2f", post.priceUsd)} USD",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    } else {
                        // UNLOCKED STATE: With Automatic Digital Watermark & Full Reader
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PlaspamEmerald.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = PlaspamEmerald
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Aksè konplè debloke. Lisans ou verifye sou rezo Plaspam nan.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = PlaspamEmerald
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Automatic Digital Watermark Area
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                .padding(16.dp)
                        ) {
                            Column {
                                Text(
                                    text = post.knowledgeDetails?.fullGuide ?: post.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 22.sp
                                )
                            }
                            DigitalWatermarkOverlay(
                                watermarkId = post.knowledgeDetails?.buyerWatermarkId ?: "PLASPAM-LIC-8921",
                                modifier = Modifier.matchParentSize()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                }
            }
        }

        // Professional General Create Post Bottom Sheet
        if (showCreateKnowledgeSheet) {
            CreatePostBottomSheet(
                currentUser = currentUser,
                initialType = createPostInitialType,
                onPublishPost = { title, content, price, category, tags, mediaUrl, type ->
                    showCreateKnowledgeSheet = false
                    if (type == PostType.LIVE) {
                        onStartLiveBroadcast(title, content, category)
                    } else {
                        startOptimisticUpload(
                            title = title,
                            content = content,
                            price = price,
                            category = category,
                            tags = tags,
                            mediaUrl = mediaUrl,
                            type = type
                        )
                    }
                },
                onStartLiveBroadcast = { title, description, topicTag ->
                    showCreateKnowledgeSheet = false
                    onStartLiveBroadcast(title, description, topicTag)
                },
                onDismiss = { showCreateKnowledgeSheet = false }
            )
        }
    }
}

@Composable
private fun FeaturedLiveRoomCard(
    session: LiveRoomSession,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(210.dp)
            .height(128.dp)
            .clickable { onClick() }
            .testTag("featured_live_room_${session.id}"),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = session.thumbnailUrl.ifBlank { session.host.avatarUrl },
                contentDescription = session.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0x6606040E), Color(0xEE090418))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFF1E8A)
                ) {
                    Text(
                        text = "● LIVE",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xAA06040E)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.RemoveRedEye,
                            contentDescription = null,
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${session.viewerCount}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Text(
                    text = session.title,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = session.host.avatarUrl,
                        contentDescription = session.host.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "@${session.host.username} • ${session.topicTag}",
                        color = Color(0xFF00E5FF),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedKnowledgeCard(
    post: Post,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(236.dp)
            .height(182.dp)
            .plaspamWhiteGlassCard(
                cornerRadius = 22.dp,
                elevation = 5.dp,
                surfaceColor = PlaspamGlassTokens.PrimaryWhite,
                secondaryColor = PlaspamGlassTokens.SecondaryPearl
            )
            .clickable { onClick() }
            .testTag("featured_knowledge_${post.id}")
    ) {
        // Subtle 3D violet/indigo decorative glow in the bottom-right corner
        Box(
            modifier = Modifier
                .size(86.dp)
                .align(Alignment.BottomEnd)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF7C3AED).copy(alpha = 0.14f),
                            Color(0xFF5145E5).copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // 3D Glass Hero Illustration (40.dp) floating in bottom-right
        val heroDrawable = PlaspamCategoryRegistry.getFeaturedHeroDrawableForCategory(
            post.knowledgeDetails?.resourceType ?: post.tags.firstOrNull() ?: post.title
        )
        Image(
            painter = painterResource(id = heroDrawable),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 10.dp)
                .size(40.dp),
            contentScale = ContentScale.Fit
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Premium Lavender Category Badge + Glossy Gold Price/Lock Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlaspamCategoryBadge(
                    category = post.knowledgeDetails?.resourceType ?: "Masterclass & Code",
                    modifier = Modifier.weight(1f, fill = false)
                )

                Spacer(modifier = Modifier.width(6.dp))

                val isDarkCard = com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme.current
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (post.isPurchased) {
                        if (isDarkCard) Color(0xFF064E3B) else Color(0xFFECFDF5)
                    } else {
                        if (isDarkCard) Color(0xFF451A03) else Color(0xFFFFFBEB)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (post.isPurchased) {
                            if (isDarkCard) Color(0xFF059669) else Color(0xFFA7F3D0)
                        } else {
                            if (isDarkCard) Color(0xFFB45309) else Color(0xFFFDE68A)
                        }
                    )
                ) {
                    val badgeInk = if (post.isPurchased) {
                        if (isDarkCard) Color(0xFF34D399) else PlaspamEmerald
                    } else {
                        if (isDarkCard) Color(0xFFFBBF24) else Color(0xFFD97706)
                    }
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (post.isPurchased) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = null,
                            tint = badgeInk,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (post.isPurchased) "Debloke" else "$${String.format("%.2f", post.priceUsd)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeInk
                        )
                    }
                }
            }

            // Middle: Bold Dark Title + "more..." link
            Column(
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp,
                        lineHeight = 19.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "more...",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PlaspamGlassTokens.PrimaryIndigo
                )
            }

            // Bottom Row: Author Avatar + Name on Left
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 46.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = post.author.avatarUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color(0xFFC7D2FE), CircleShape)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = post.author.name,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = PlaspamGlassTokens.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OptimisticPostUploadBanner(
    uploadState: PostUploadState,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("post_upload_progress_bar"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PlaspamGlassTokens.PrimaryWhite),
        border = BorderStroke(1.dp, if (uploadState.isError) Color(0xFFFECDD3) else PlaspamGlassTokens.CoolBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Media thumbnail or type icon
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (uploadState.mediaUrl.isNotBlank() && !uploadState.mediaUrl.startsWith("BG_PRESET_")) {
                        if (uploadState.type == PostType.VIDEO) {
                            com.zoutiw.plaspam.ui.components.SmartVideoThumbnailImage(
                                videoUrl = uploadState.mediaUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            AsyncImage(
                                model = uploadState.mediaUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (uploadState.isComplete) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = if (uploadState.isComplete) PlaspamEmerald else PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    val statusText = when {
                        uploadState.isError -> "Erè pandan chajman an. Travay ou an sekirite."
                        uploadState.isComplete -> "Piblikasyon afiche avèk siksè!"
                        else -> "Ap pibliye pòs ou a... ${(uploadState.progress * 100).toInt()}%"
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        color = when {
                            uploadState.isError -> Color(0xFFE11D48)
                            uploadState.isComplete -> PlaspamEmerald
                            else -> PlaspamGlassTokens.TextPrimary
                        }
                    )
                    Text(
                        text = uploadState.title.ifBlank { uploadState.content.take(40).ifBlank { "Nouvo kontni" } },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (uploadState.isError) {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = PlaspamGlassTokens.PrimaryIndigo),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("Eseye", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (uploadState.isComplete) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Fini",
                        tint = PlaspamEmerald,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (!uploadState.isComplete && !uploadState.isError) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { uploadState.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = PlaspamGlassTokens.PrimaryIndigo,
                    trackColor = PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.15f)
                )
            }
        }
    }
}

