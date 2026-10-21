package com.gwowapp.ui.screens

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
import androidx.compose.runtime.setValue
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
import com.gwowapp.data.model.Comment
import com.gwowapp.data.model.LiveRoomSession
import com.gwowapp.data.model.Post
import com.gwowapp.data.model.PostType
import com.gwowapp.data.model.User
import com.gwowapp.ui.components.DigitalWatermarkOverlay
import com.gwowapp.ui.components.PostCard
import com.gwowapp.ui.components.CreatePostBottomSheet
import com.gwowapp.ui.components.PostCommentsBottomSheet
import com.gwowapp.ui.components.SkeletonPostCard
import com.gwowapp.ui.theme.GwowAmber
import com.gwowapp.ui.theme.GwowEmerald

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
    liveSessions: List<LiveRoomSession> = emptyList(),
    onOpenLiveRoom: (String) -> Unit = {},
    onOpenLiveRoomForPost: (Post) -> Unit = {},
    onStartLiveBroadcast: (title: String, description: String, topicTag: String) -> Unit = { _, _, _ -> },
    isLoading: Boolean = false,
    currentUser: User? = null,
    requestOpenCreateKnowledge: Boolean = false,
    onResetCreateKnowledgeRequest: () -> Unit = {},
    onShowBarsChanged: (Boolean) -> Unit = {},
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

    val knowledgePosts = remember(posts) {
        posts.filter { it.type == PostType.KNOWLEDGE }
    }

    val filteredPosts = posts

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
                // Active Live Rooms & Go Live Studio Strip
                val activeLiveRooms = liveSessions.filter { it.isLive }
                if (activeLiveRooms.isNotEmpty()) {
                    item(key = "active_live_rooms_strip") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp, bottom = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Podcasts,
                                        contentDescription = null,
                                        tint = Color(0xFFFF1E8A),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Sal An Dirèk • Live Rooms",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFFFF1E8A),
                                    modifier = Modifier
                                        .clickable {
                                            createPostInitialType = PostType.LIVE
                                            showCreateKnowledgeSheet = true
                                        }
                                        .testTag("feed_go_live_studio_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Podcasts,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Go Live",
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(activeLiveRooms, key = { "live_card_${it.id}" }) { room ->
                                    FeaturedLiveRoomCard(
                                        session = room,
                                        onClick = { onOpenLiveRoom(room.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Display featured horizontal carousel for Knowledge at the top if available
                if (knowledgePosts.isNotEmpty()) {
                    item(key = "featured_knowledge_header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Konesans & Masterclasses",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(knowledgePosts, key = { "carousel_${it.id}" }) { kPost ->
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

                // Skeleton loading state or Empty state
                if (isLoading) {
                    items(3) { _ ->
                        SkeletonPostCard()
                    }
                } else if (filteredPosts.isEmpty()) {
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
                    items(filteredPosts, key = { it.id }) { post ->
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
                            }
                        )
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
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = post.knowledgeDetails?.resourceType ?: "Konesans Dijital",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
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
                                    tint = GwowAmber,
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
                            color = GwowEmerald.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = GwowEmerald
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Aksè konplè debloke. Lisans ou verifye sou rezo Gwow a.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = GwowEmerald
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
                                watermarkId = post.knowledgeDetails?.buyerWatermarkId ?: "GWOW-LIC-8921",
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
                    if (type == PostType.LIVE) {
                        onStartLiveBroadcast(title, content, category)
                    } else {
                        onCreateKnowledge(title, content, price, category, tags)
                    }
                },
                onStartLiveBroadcast = { title, description, topicTag ->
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
    Card(
        modifier = modifier
            .width(220.dp)
            .height(175.dp)
            .clickable { onClick() }
            .testTag("featured_knowledge_${post.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = post.knowledgeDetails?.resourceType ?: "Konesans",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (post.isPurchased) GwowEmerald.copy(alpha = 0.15f) else GwowAmber.copy(alpha = 0.15f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (post.isPurchased) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (post.isPurchased) GwowEmerald else GwowAmber,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (post.isPurchased) "Debloke" else "$${String.format("%.2f", post.priceUsd)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (post.isPurchased) GwowEmerald else GwowAmber
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "more...",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = post.author.avatarUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = post.author.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
