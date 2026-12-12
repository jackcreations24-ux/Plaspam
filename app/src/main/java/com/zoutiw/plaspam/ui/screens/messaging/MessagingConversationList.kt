package com.zoutiw.plaspam.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.mock.MockChatData
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.ConversationCategory
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.ChatCameraGalleryOverlay
import com.zoutiw.plaspam.ui.components.ChatStatusShareBottomSheet
import com.zoutiw.plaspam.ui.components.CreateStatusBottomSheet
import com.zoutiw.plaspam.ui.components.StatusSubmissionPayload

@Composable
fun ConversationListView(
    conversations: List<Conversation>,
    statuses: List<StatusItem>,
    currentUser: User,
    onSelectConversation: (String) -> Unit,
    onOpenContacts: () -> Unit = {},
    onPostStatus: (title: String, content: String) -> Unit,
    onPostStatusRich: ((StatusSubmissionPayload) -> Unit)? = null,
    commentsMap: Map<String, List<Comment>> = emptyMap(),
    onAddComment: (String, String, String?) -> Unit = { _, _, _ -> },
    onLikeComment: (String, String) -> Unit = { _, _ -> },
    onReactComment: (String, String, String) -> Unit = { _, _, _ -> },
    onOpenStatus: ((String) -> Unit)? = null,
    onAvatarClick: ((User) -> Unit)? = null,
    onCameraOverlayVisibilityChanged: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ConversationCategory.ALL) }
    var showCreateStatusSheet by remember { mutableStateOf(false) }
    var showInChatCameraOverlay by remember { mutableStateOf(false) }

    LaunchedEffect(showInChatCameraOverlay) {
        onCameraOverlayVisibilityChanged?.invoke(showInChatCameraOverlay)
    }
    var pendingStatusShareUri by remember { mutableStateOf<Uri?>(null) }
    var pendingStatusShareMediaType by remember { mutableStateOf("IMAGE") }
    val gwowContacts = remember { mutableStateListOf(*MockChatData.sampleUsers.toTypedArray()) }
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val triggerCameraCapture: () -> Unit = {
        keyboardController?.hide()
        showInChatCameraOverlay = true
    }
    var viewingStatusId by remember { mutableStateOf<String?>(null) }
    val viewedStatusMap = remember { mutableStateMapOf<String, Boolean>() }

    var locallyPostedStatuses by remember { mutableStateOf<List<StatusItem>>(emptyList()) }

    val deletedConvIds = ChatDraftLocalStore.getDeletedConversationIds(context)
    val readStateVersion = MockChatData.readConversationState.size
    // Use MockChatData to supply realistic development data while preserving real repo data when available
    val effectiveConversations = remember(conversations, deletedConvIds, readStateVersion) {
        val base = if (conversations.isEmpty()) emptyList() else MockChatData.getEffectiveConversations(conversations)
        base.filter { it.id !in deletedConvIds }
    }
    val effectiveStatuses = remember(statuses, locallyPostedStatuses) {
        val base = MockChatData.getEffectiveStatuses(statuses)
        val existingIds = base.map { it.id }.toSet()
        locallyPostedStatuses.filter { it.id !in existingIds } + base
    }

    val totalUnreadCount = remember(effectiveConversations) {
        effectiveConversations.sumOf { it.unreadCount }
    }

    val filteredConversations = remember(effectiveConversations, searchQuery, selectedCategory) {
        effectiveConversations.filter { conv ->
            val matchesCategory = when (selectedCategory) {
                ConversationCategory.ALL -> true
                ConversationCategory.UNREAD -> conv.unreadCount > 0
                ConversationCategory.PRIVATE -> !conv.isGroup
                ConversationCategory.GROUPS -> conv.isGroup
                ConversationCategory.PINNED -> conv.isPinned
            }
            val matchesQuery = if (searchQuery.isBlank()) true else {
                conv.participant.name.contains(searchQuery, ignoreCase = true) ||
                    conv.lastMessage.contains(searchQuery, ignoreCase = true) ||
                    conv.participant.username.contains(searchQuery, ignoreCase = true)
            }
            matchesCategory && matchesQuery
        }
    }

    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 20
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Header with Edge-to-Edge Status Bar Integration, Title/Plaspam, Search, and Category Filters
            ChatListHeader(
                isScrolled = isScrolled,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                selectedCategory = selectedCategory,
                onSelectCategory = { selectedCategory = it },
                totalUnreadCount = totalUnreadCount,
                onCameraClick = { triggerCameraCapture() },
                onNewChatClick = onOpenContacts
            )

            // 2. Scrollable Chat Content (110.dp bottom padding guarantees clearance above Floating Bottom Navigation)
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("conversation_list"),
                contentPadding = PaddingValues(top = 4.dp, bottom = 110.dp)
            ) {
                // Stories / Status Carousel (Shown in All or Unread when no active search query)
                if (searchQuery.isBlank() && selectedCategory != ConversationCategory.GROUPS) {
                    item(key = "stories_carousel") {
                        ChatStoriesCarousel(
                            statuses = effectiveStatuses,
                            currentUser = currentUser,
                            viewedStatusMap = viewedStatusMap,
                            onAddStatus = { showCreateStatusSheet = true },
                            onSelectStatus = { statId ->
                                viewedStatusMap[statId] = true
                                if (onOpenStatus != null) {
                                    onOpenStatus(statId)
                                } else {
                                    viewingStatusId = statId
                                }
                            }
                        )
                    }
                }

                // Empty Search State
                if (filteredConversations.isEmpty()) {
                    item(key = "empty_state") {
                        ChatListEmptyState(
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            onReset = {
                                searchQuery = ""
                                selectedCategory = ConversationCategory.ALL
                            }
                        )
                    }
                } else {
                    // When in ALL view without a search query, show Pinned items in a dedicated section
                    val pinnedItems = if (searchQuery.isBlank() && selectedCategory == ConversationCategory.ALL) {
                        filteredConversations.filter { it.isPinned }
                    } else emptyList()

                    val standardItems = if (searchQuery.isBlank() && selectedCategory == ConversationCategory.ALL) {
                        filteredConversations.filter { !it.isPinned }
                    } else filteredConversations

                    if (pinnedItems.isNotEmpty()) {
                        item(key = "header_pinned") {
                            SectionHeaderLabel(
                                title = "Epingle",
                                icon = Icons.Default.PushPin,
                                count = pinnedItems.size
                            )
                        }

                        items(pinnedItems.distinctBy { it.id }, key = { "pin_${it.id}" }) { conv ->
                            ConversationRowItem(
                                conversation = conv,
                                onClick = {
                                    MockChatData.markConversationRead(conv.id)
                                    onSelectConversation(conv.id)
                                },
                                onAvatarClick = { onAvatarClick?.invoke(conv.participant) }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 76.dp, end = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                                thickness = 0.5.dp
                            )
                        }
                    }

                    if (standardItems.isNotEmpty()) {
                        if (pinnedItems.isNotEmpty()) {
                            item(key = "header_all") {
                                SectionHeaderLabel(
                                    title = "Tout konvèsasyon yo",
                                    icon = Icons.AutoMirrored.Filled.Chat,
                                    count = standardItems.size
                                )
                            }
                        }

                        items(standardItems.distinctBy { it.id }, key = { it.id }) { conv ->
                            ConversationRowItem(
                                conversation = conv,
                                onClick = {
                                    MockChatData.markConversationRead(conv.id)
                                    onSelectConversation(conv.id)
                                },
                                onAvatarClick = { onAvatarClick?.invoke(conv.participant) }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 76.dp, end = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                                thickness = 0.5.dp
                            )
                        }
                    }
                }
            }
        }

        // Fullscreen Status Viewer Dialog
        if (onOpenStatus == null && viewingStatusId != null) {
            StatusTikTokFeedScreen(
                statuses = effectiveStatuses,
                initialStatusId = viewingStatusId,
                onDismiss = { viewingStatusId = null },
                onLikeStatus = { _ -> },
                onShareStatus = { _ -> },
                onMarkStatusViewed = { id -> viewedStatusMap[id] = true },
                commentsMap = commentsMap,
                onAddComment = onAddComment,
                onLikeComment = onLikeComment,
                onReactComment = onReactComment,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Create Status Studio Bottom Sheet (Replaces legacy AlertDialog modal)
        if (showCreateStatusSheet) {
            CreateStatusBottomSheet(
                currentUser = currentUser,
                onDismiss = { showCreateStatusSheet = false },
                onPostStatus = { payload ->
                    if (onPostStatusRich != null) {
                        onPostStatusRich(payload)
                    } else {
                        val richLocalStatus = StatusItem(
                            id = "stat_${System.currentTimeMillis()}",
                            author = currentUser,
                            title = payload.title,
                            content = payload.content,
                            timestamp = System.currentTimeMillis(),
                            mediaUrl = payload.mediaUrl,
                            mediaType = payload.mediaType,
                            backgroundGradientIndex = payload.backgroundGradientIndex,
                            audioTrackTitle = payload.audioTrackTitle,
                            categoryBadge = payload.categoryBadge,
                            privacyAudience = payload.privacyAudience,
                            durationHours = payload.durationHours,
                            fontStyleIndex = payload.fontStyleIndex,
                            textAlignIndex = payload.textAlignIndex,
                            giftId = payload.giftId,
                            stickerId = payload.stickerId,
                            voiceDurationSeconds = payload.voiceDurationSeconds
                        )
                        locallyPostedStatuses = listOf(richLocalStatus) + locallyPostedStatuses
                        onPostStatus(payload.title, payload.content)
                    }
                    showCreateStatusSheet = false
                }
            )
        }

        // In-Chat Camera Overlay with Live CameraX Preview, Video Recording & Real Device Gallery Strip
        if (showInChatCameraOverlay) {
            ChatCameraGalleryOverlay(
                onDismiss = { showInChatCameraOverlay = false },
                onImageSelected = { selectedOrCapturedUri ->
                    showInChatCameraOverlay = false
                    pendingStatusShareUri = selectedOrCapturedUri
                    pendingStatusShareMediaType = "IMAGE"
                },
                onVideoCaptured = { videoUri, _ ->
                    showInChatCameraOverlay = false
                    pendingStatusShareUri = videoUri
                    pendingStatusShareMediaType = "VIDEO"
                }
            )
        }

        val activeStatusUri = pendingStatusShareUri
        if (activeStatusUri != null) {
            ChatStatusShareBottomSheet(
                mediaUri = activeStatusUri,
                mediaType = pendingStatusShareMediaType,
                currentUser = currentUser,
                contacts = gwowContacts,
                onDismiss = { pendingStatusShareUri = null },
                onShareToStatus = { selectedUserIds, shareToStatus, caption ->
                    pendingStatusShareUri = null
                    val statusContent = caption.ifBlank { if (pendingStatusShareMediaType == "VIDEO") "Videyo estati" else "Foto estati" }
                    if (shareToStatus) {
                        val richLocalStatus = StatusItem(
                            id = "stat_${System.currentTimeMillis()}",
                            author = currentUser,
                            title = "Pataje Estati",
                            content = statusContent,
                            timestamp = System.currentTimeMillis(),
                            mediaUrl = activeStatusUri.toString(),
                            mediaType = pendingStatusShareMediaType,
                            privacyAudience = if (selectedUserIds.isEmpty()) "Tout kontak" else "${selectedUserIds.size} kontak chwazi"
                        )
                        locallyPostedStatuses = listOf(richLocalStatus) + locallyPostedStatuses
                        if (onPostStatusRich != null) {
                            onPostStatusRich(
                                StatusSubmissionPayload(
                                    content = statusContent,
                                    mediaUrl = activeStatusUri.toString(),
                                    mediaType = pendingStatusShareMediaType,
                                    privacyAudience = if (selectedUserIds.isEmpty()) "Tout kontak" else "${selectedUserIds.size} kontak chwazi"
                                )
                            )
                        } else {
                            onPostStatus("Estati", statusContent)
                        }
                    }
                    if (selectedUserIds.isNotEmpty() || shareToStatus) {
                        Toast.makeText(context, "Pataje avèk siksè!", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }
}

/**
 * Top Header section with Status Bar safe area, Screen Title, Action Icons,
 * integrated modern search bar, and filter chips row.
 */
@Composable
private fun ChatListHeader(
    isScrolled: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: ConversationCategory,
    onSelectCategory: (ConversationCategory) -> Unit,
    totalUnreadCount: Int,
    onCameraClick: () -> Unit,
    onNewChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (isScrolled) 3.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            // Row 1: Brand / Title bar (Chats on left when top, Plaspam centered when scrolled)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                // Left Title: "Chats" (Visible when at top, without counter badge)
                this@Column.AnimatedVisibility(
                    visible = !isScrolled,
                    enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.90f),
                    exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.90f),
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Chats",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 23.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("chats_header_title")
                        )
                    }
                }

                // Center Brand: "Plaspam" (Liquid appearance when user scrolls up / swipes up)
                this@Column.AnimatedVisibility(
                    visible = isScrolled,
                    enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.85f),
                    exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.85f),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(
                        text = "Plaspam",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 19.sp,
                            letterSpacing = 0.4.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Right Quick Action Icons (Camera & New Chat)
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onCameraClick,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("camera_status_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Pran foto / stati",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    IconButton(
                        onClick = onNewChatClick,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("header_new_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Nouvo diskisyon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            // Row 2 & 3: Coordinated Collapsing Search & Filter Container (Seamless scroll movement, 0 extra padding)
            AnimatedVisibility(
                visible = !isScrolled,
                enter = expandVertically(
                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(220)),
                exit = shrinkVertically(
                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(180))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 2.dp)
                ) {
                    // Search Field (Compact 40dp tailored height)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Chèche",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Chèche konvèsasyon, moun...",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = onSearchQueryChange,
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 13.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("chat_search_input")
                                    )
                                }

                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Netwaye rechèch la",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Category Filter Chips Row (Placed directly above statuses, 0 extra padding)
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item {
                            ChatFilterChip(
                                label = "Tout",
                                isSelected = selectedCategory == ConversationCategory.ALL,
                                onClick = { onSelectCategory(ConversationCategory.ALL) }
                            )
                        }
                        item {
                            ChatFilterChip(
                                label = "Ki pa li",
                                isSelected = selectedCategory == ConversationCategory.UNREAD,
                                badgeCount = if (totalUnreadCount > 0) totalUnreadCount else null,
                                onClick = { onSelectCategory(ConversationCategory.UNREAD) }
                            )
                        }
                        item {
                            ChatFilterChip(
                                label = "Gwoup",
                                isSelected = selectedCategory == ConversationCategory.GROUPS,
                                onClick = { onSelectCategory(ConversationCategory.GROUPS) }
                            )
                        }
                        item {
                            ChatFilterChip(
                                label = "Epingle",
                                isSelected = selectedCategory == ConversationCategory.PINNED,
                                onClick = { onSelectCategory(ConversationCategory.PINNED) }
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isScrolled) 0.35f else 0.15f),
                thickness = 0.5.dp
            )
        }
    }
}

/**
 * Filter Chip pill component with smooth color switching.
 */
@Composable
private fun ChatFilterChip(
    label: String,
    isSelected: Boolean,
    badgeCount: Int? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .height(32.dp)
            .testTag("chat_filter_chip_$label")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.5.sp
                )
            )
            if (badgeCount != null && badgeCount > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .background(
                            if (isSelected) Color.White.copy(alpha = 0.25f) else MaterialTheme.colorScheme.primary,
                            CircleShape
                        )
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$badgeCount",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        modifier = Modifier.testTag("chat_filter_chip_badge_$label")
                    )
                }
            }
        }
    }
}

/**
 * Status and Stories Carousel Row with gradient rings for unviewed stories.
 */
@Composable
private fun ChatStoriesCarousel(
    statuses: List<StatusItem>,
    currentUser: User,
    viewedStatusMap: Map<String, Boolean>,
    onAddStatus: () -> Unit,
    onSelectStatus: (String) -> Unit
) {
    val groupedStories = remember(statuses) {
        statuses.groupBy { it.author.id }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Istwa & Ide Itil",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Gade tout",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { onAddStatus() }
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // First item: Add my story (+)
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(68.dp)
                        .clickable { onAddStatus() }
                ) {
                    Box(
                        modifier = Modifier.size(60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = currentUser.avatarUrl,
                            contentDescription = "Avatar mwen",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                .align(Alignment.BottomEnd),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Ajoute",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ajoute pa w",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Contact Stories (Grouped by author with Segmented Story Rings representing status count)
            items(groupedStories.entries.toList(), key = { (authorId, _) -> authorId }) { (_, userStatuses) ->
                val firstStat = userStatuses.firstOrNull() ?: return@items
                val allViewed = userStatuses.all { viewedStatusMap[it.id] == true }
                val segmentCount = userStatuses.size

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(68.dp)
                        .clickable { onSelectStatus(firstStat.id) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        SegmentedStoryRing(
                            segmentCount = segmentCount,
                            isAllViewed = allViewed,
                            modifier = Modifier.fillMaxSize()
                        )

                        AsyncImage(
                            model = firstStat.author.avatarUrl,
                            contentDescription = firstStat.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                        )

                        if (allViewed) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .background(Color.Gray, CircleShape)
                                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                    .align(Alignment.BottomEnd),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Gade",
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    val displayName = firstStat.author.name.split(" ").firstOrNull() ?: firstStat.author.name
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (allViewed) FontWeight.Normal else FontWeight.SemiBold,
                            color = if (allViewed) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface,
                            fontSize = 11.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
