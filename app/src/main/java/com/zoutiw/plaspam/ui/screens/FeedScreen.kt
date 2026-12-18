package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.CreatePostBottomSheet
import com.zoutiw.plaspam.ui.components.PostCard
import com.zoutiw.plaspam.ui.components.PostCommentsBottomSheet
import com.zoutiw.plaspam.ui.components.SkeletonKnowledgeCarousel
import com.zoutiw.plaspam.ui.components.SkeletonPostCard
import com.zoutiw.plaspam.ui.theme.PlaspamCategoryRegistry
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
                    onShowBarsChanged(false)
                } else if (index < lastIndex) {
                    onShowBarsChanged(true)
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

    val knowledgePosts = remember(posts) {
        posts.filter { it.priceUsd > 0.0 || (it.type == PostType.KNOWLEDGE && it.priceUsd > 0.0) }
    }

    val filteredPosts = remember(posts) {
        posts.filter { !(it.type == PostType.KNOWLEDGE && it.priceUsd > 0.0) }
    }

    val videoPostsById = remember(filteredPosts) {
        filteredPosts.filter { it.type == PostType.VIDEO }.associateBy { it.id }
    }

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
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("feed_lazy_column"),
                contentPadding = PaddingValues(start = 0.dp, end = 0.dp, top = 8.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                            onDismiss = { uploadState = null }
                        )
                    }
                }

                if (isLoading) {
                    item(key = "feed_skeleton_knowledge_carousel") {
                        SkeletonKnowledgeCarousel()
                    }
                    items(3, key = { "feed_skeleton_post_$it" }) { idx ->
                        SkeletonPostCard(index = idx)
                    }
                } else {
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
                                    .padding(40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Pa gen piblikasyon pou kounye a.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PlaspamGlassTokens.TextSecondary
                                )
                            }
                        }
                    } else {
                        items(filteredPosts.distinctBy { it.id }, key = { it.id }) { post ->
                            val isThisVideoActive = activeVideoPostId == post.id
                            PostCard(
                                post = post,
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
                                onOpenLiveRoom = onOpenLiveRoomForPost,
                                isInlinePlaying = isThisVideoActive && isVideoPlayingInline,
                                isMuted = isVideoMuted,
                                currentPositionMs = if (isThisVideoActive) currentVideoPositionMs else 0L,
                                effectiveDurationMs = if (isThisVideoActive && currentVideoDurationMs > 0L) currentVideoDurationMs else post.durationMs,
                                onToggleMute = { onToggleVideoMute(post) },
                                onSeekTo = { posMs -> onSeekVideoTo(post, posMs) },
                                onAttachPlayerView = onAttachPlayerView,
                                onDetachPlayerView = onDetachPlayerView,
                                currentUserId = currentUser?.id.orEmpty()
                            )
                        }
                    }
                }
            }
        }

        selectedKnowledgePost?.let { kPost ->
            FeedKnowledgeDetailSheet(
                post = kPost,
                onPurchaseKnowledge = onPurchaseKnowledge,
                onUpdateSelectedPost = { selectedKnowledgePost = it },
                onDismiss = { selectedKnowledgePost = null }
            )
        }

        activeCommentPost?.let { cPost ->
            PostCommentsBottomSheet(
                post = cPost,
                comments = commentsMap[cPost.id].orEmpty(),
                onDismissRequest = { activeCommentPost = null },
                onAddComment = onAddComment,
                onLikeComment = { commentId -> onLikeComment(cPost.id, commentId) },
                onReactComment = { commentId, reaction -> onReactComment(cPost.id, commentId, reaction) },
                onUserClick = onOpenAuthorProfile,
                currentUser = currentUser
            )
        }

        if (showCreateKnowledgeSheet) {
            CreatePostBottomSheet(
                currentUser = currentUser,
                initialType = createPostInitialType,
                onPublishPost = { title, content, price, category, tags, mediaUrl, type ->
                    showCreateKnowledgeSheet = false
                    startOptimisticUpload(title, content, price, category, tags, mediaUrl, type)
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
