package com.gwowapp.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import com.gwowapp.ui.components.WhatsAppAttachmentPanel
import com.gwowapp.ui.components.WhatsAppLocationShareDialog
import com.gwowapp.ui.components.WhatsAppLocationBubbleCard
import com.gwowapp.ui.components.WhatsAppContactBubbleCard
import com.gwowapp.ui.components.getDocumentMetadata
import com.gwowapp.ui.components.formatFileSize
import com.gwowapp.ui.components.openDocumentIntent
import com.gwowapp.ui.components.openMapIntent
import com.gwowapp.ui.components.dialPhoneIntent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.gwowapp.data.mock.MockChatData
import com.gwowapp.data.model.Comment
import com.gwowapp.data.model.Conversation
import com.gwowapp.data.model.ConversationCategory
import com.gwowapp.data.model.Message
import com.gwowapp.data.model.MessagePreviewType
import com.gwowapp.data.model.MessageStatus
import com.gwowapp.data.model.StatusItem
import com.gwowapp.data.model.User
import com.gwowapp.ui.components.AnimatedStickerPicker
import com.gwowapp.ui.components.AnimatedStickerVisual
import com.gwowapp.ui.components.CompactEmojiPicker
import com.gwowapp.ui.components.CreateStatusBottomSheet
import com.gwowapp.ui.components.StatusSubmissionPayload
import com.gwowapp.ui.components.extractSingleAnimatedEmoji
import com.gwowapp.ui.components.resolveAnimatedSticker
import com.gwowapp.ui.theme.GwowCyanAccent
import com.gwowapp.ui.theme.GwowEmerald
import com.gwowapp.ui.theme.GwowIndigoPrimary
import com.gwowapp.ui.theme.GwowRose

sealed class MessagingSubScreen {
    object Conversations : MessagingSubScreen()
    object Contacts : MessagingSubScreen()
    object AddContact : MessagingSubScreen()
    object GroupSelectMembers : MessagingSubScreen()
    data class GroupFinalize(val selectedIds: Set<String>) : MessagingSubScreen()
}

@Composable
fun MessagingScreen(
    conversations: List<Conversation>,
    statuses: List<StatusItem>,
    activeConversationId: String?,
    messages: List<Message>,
    currentUser: User,
    onSelectConversation: (String) -> Unit,
    onBackToList: () -> Unit,
    onSendMessage: (conversationId: String, text: String, mediaUrl: String?, mediaType: String?, isOutgoing: Boolean) -> Unit,
    onRetryMessage: (messageId: String) -> Unit,
    onPostStatus: (title: String, content: String) -> Unit,
    onPostStatusRich: ((StatusSubmissionPayload) -> Unit)? = null,
    onMarkConversationRead: (String) -> Unit = {},
    commentsMap: Map<String, List<Comment>> = emptyMap(),
    onAddComment: (String, String, String?) -> Unit = { _, _, _ -> },
    onLikeComment: (String, String) -> Unit = { _, _ -> },
    onReactComment: (String, String, String) -> Unit = { _, _, _ -> },
    onOpenStatus: ((String) -> Unit)? = null,
    onOpenAuthorProfile: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {

    var subScreen by remember { mutableStateOf<MessagingSubScreen>(MessagingSubScreen.Conversations) }
    val gwowContacts = remember { mutableStateListOf(*MockChatData.sampleUsers.toTypedArray()) }
    val createdConversations = remember { mutableStateListOf<Conversation>() }
    var groupSelectedIds by remember { mutableStateOf(setOf<String>()) }
    var previewAvatarUser by remember { mutableStateOf<User?>(null) }

    val allConversations = remember(conversations, createdConversations.size) {
        val base = MockChatData.getEffectiveConversations(conversations)
        createdConversations + base.filter { b -> createdConversations.none { it.id == b.id } }
    }

    val openOrCreateChatForUser: (User) -> Unit = { user ->
        subScreen = MessagingSubScreen.Conversations
        val matching = allConversations.find { !it.isGroup && it.participant.id == user.id }
        if (matching != null) {
            onSelectConversation(matching.id)
        } else {
            val newConvId = "conv_${user.id}"
            val newConv = Conversation(
                id = newConvId,
                participant = user,
                lastMessage = "Kòmanse yon konvèsasyon ak ${user.name}",
                lastTimestamp = System.currentTimeMillis(),
                unreadCount = 0,
                isOnline = true,
                isVerified = user.isVerified,
                formattedTime = "kounye a"
            )
            createdConversations.add(0, newConv)
            onSelectConversation(newConvId)
        }
    }

    val openOrCreateChatForContact: (name: String, phone: String) -> Unit = { name, phone ->
        subScreen = MessagingSubScreen.Conversations
        val cleanName = name.replace("👤", "").trim()
        val cleanDigits = phone.filter { it.isDigit() }
        val foundUser = gwowContacts.find {
            it.name.equals(cleanName, ignoreCase = true) ||
            it.username.equals(cleanName, ignoreCase = true)
        } ?: allConversations.find {
            !it.isGroup && (
                it.participant.name.equals(cleanName, ignoreCase = true) ||
                it.participant.username.equals(cleanName, ignoreCase = true)
            )
        }?.participant ?: run {
            val phoneContact = MockChatData.samplePhoneContacts.find {
                it.name.equals(cleanName, ignoreCase = true) ||
                (cleanDigits.isNotEmpty() && it.phoneNumber.filter { c -> c.isDigit() } == cleanDigits)
            }
            val newUserId = "user_${System.currentTimeMillis()}"
            val defaultAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80"
            val newUser = User(
                id = newUserId,
                name = cleanName,
                username = cleanName.lowercase().replace(" ", "_").replace("-", "_"),
                avatarUrl = defaultAvatar,
                bio = "Manm GwowApp · ${phoneContact?.phoneNumber ?: phone}",
                isVerified = false
            )
            gwowContacts.add(0, newUser)
            newUser
        }
        openOrCreateChatForUser(foundUser)
    }

    if (activeConversationId != null) {
        val activeConv = allConversations.find { it.id == activeConversationId }
        ChatDetailView(
            conversation = activeConv,
            messages = messages,
            currentUserAvatarUrl = currentUser.avatarUrl,
            gwowContacts = gwowContacts,
            onBack = onBackToList,
            onSendMessage = { text, mediaUrl, mediaType, isOutgoing ->
                onSendMessage(activeConversationId, text, mediaUrl, mediaType, isOutgoing)
            },
            onRetryMessage = onRetryMessage,
            onMarkRead = { onMarkConversationRead(activeConversationId) },
            onAvatarClick = { user -> previewAvatarUser = user },
            onOpenContactChat = openOrCreateChatForContact,
            modifier = modifier
        )
    } else {
        when (val currentSub = subScreen) {
            MessagingSubScreen.Conversations -> {
                ConversationListView(
                    conversations = allConversations,
                    statuses = statuses,
                    currentUser = currentUser,
                    onSelectConversation = onSelectConversation,
                    onOpenContacts = { subScreen = MessagingSubScreen.Contacts },
                    onPostStatus = onPostStatus,
                    onPostStatusRich = onPostStatusRich,
                    commentsMap = commentsMap,
                    onAddComment = onAddComment,
                    onLikeComment = onLikeComment,
                    onReactComment = onReactComment,
                    onOpenStatus = onOpenStatus,
                    onAvatarClick = { user -> previewAvatarUser = user },
                    modifier = modifier
                )
            }
            MessagingSubScreen.Contacts -> {
                ContactsListScreen(
                    contacts = gwowContacts,
                    onBack = { subScreen = MessagingSubScreen.Conversations },
                    onSelectContact = { user -> openOrCreateChatForUser(user) },
                    onOpenAddContact = { subScreen = MessagingSubScreen.AddContact },
                    onOpenGroupSelect = {
                        groupSelectedIds = emptySet()
                        subScreen = MessagingSubScreen.GroupSelectMembers
                    },
                    onAvatarClick = { user -> previewAvatarUser = user },
                    modifier = modifier
                )
            }
            MessagingSubScreen.AddContact -> {
                AddContactScreen(
                    onBack = { subScreen = MessagingSubScreen.Contacts },
                    onContactSaved = { newUser ->
                        gwowContacts.add(0, newUser)
                    },
                    modifier = modifier
                )
            }
            MessagingSubScreen.GroupSelectMembers -> {
                GroupMemberSelectionScreen(
                    contacts = gwowContacts,
                    selectedUserIds = groupSelectedIds,
                    onToggleSelectUser = { userId ->
                        groupSelectedIds = if (groupSelectedIds.contains(userId)) {
                            groupSelectedIds - userId
                        } else {
                            groupSelectedIds + userId
                        }
                    },
                    onBack = { subScreen = MessagingSubScreen.Contacts },
                    onNext = {
                        subScreen = MessagingSubScreen.GroupFinalize(groupSelectedIds)
                    },
                    modifier = modifier
                )
            }
            is MessagingSubScreen.GroupFinalize -> {
                GroupFinalizeScreen(
                    selectedUserIds = currentSub.selectedIds,
                    allUsers = gwowContacts,
                    onBack = { subScreen = MessagingSubScreen.GroupSelectMembers },
                    onGroupCreated = { name, desc, memberIds ->
                        val groupId = "group_${System.currentTimeMillis()}"
                        val groupUser = User(
                            id = groupId,
                            username = name.lowercase().replace(" ", "_"),
                            name = name,
                            avatarUrl = "https://images.unsplash.com/photo-1522071820081-009f0129c71c?auto=format&fit=crop&w=400&q=80",
                            bio = desc.ifBlank { "Gwoup GwowApp • ${memberIds.size + 1} manm" }
                        )
                        createdConversations.add(
                            0,
                            Conversation(
                                id = groupId,
                                participant = groupUser,
                                lastMessage = desc.ifBlank { "Gwoup \"$name\" kreye" },
                                lastTimestamp = System.currentTimeMillis(),
                                unreadCount = 0,
                                isGroup = true,
                                groupMembersCount = memberIds.size + 1,
                                isOnline = true,
                                formattedTime = "kounye a"
                            )
                        )
                        subScreen = MessagingSubScreen.Conversations
                        onSelectConversation(groupId)
                    },
                    modifier = modifier
                )
            }
        }
    }

    previewAvatarUser?.let { targetUser ->
        AdvancedUserProfileBottomSheet(
            user = targetUser,
            onDismiss = { previewAvatarUser = null },
            onOpenProfileDetails = { u ->
                previewAvatarUser = null
                onOpenAuthorProfile?.invoke(u.id)
            },
            onStartChat = { u ->
                previewAvatarUser = null
                openOrCreateChatForUser(u)
            }
        )
    }
}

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
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ConversationCategory.ALL) }
    var showCreateStatusSheet by remember { mutableStateOf(false) }
    var viewingStatusId by remember { mutableStateOf<String?>(null) }
    val viewedStatusMap = remember { mutableStateMapOf<String, Boolean>() }

    var locallyPostedStatuses by remember { mutableStateOf<List<StatusItem>>(emptyList()) }

    // Use MockChatData to supply realistic development data while preserving real repo data when available
    val effectiveConversations = remember(conversations) {
        MockChatData.getEffectiveConversations(conversations)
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
            // 1. Header with Edge-to-Edge Status Bar Integration, Title/GwowApp, Search, and Category Filters
            ChatListHeader(
                isScrolled = isScrolled,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                selectedCategory = selectedCategory,
                onSelectCategory = { selectedCategory = it },
                totalUnreadCount = totalUnreadCount,
                onCameraClick = { showCreateStatusSheet = true },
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

                        items(pinnedItems, key = { "pin_${it.id}" }) { conv ->
                            ConversationRowItem(
                                conversation = conv,
                                onClick = { onSelectConversation(conv.id) },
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

                        items(standardItems, key = { it.id }) { conv ->
                            ConversationRowItem(
                                conversation = conv,
                                onClick = { onSelectConversation(conv.id) },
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
            // Row 1: Brand / Title bar (Chats on left when top, GwowApp centered when scrolled)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                // Left Title: "Chats" + unread badge (Visible when at top)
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
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (totalUnreadCount > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$totalUnreadCount",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // Center Brand: "GwowApp" (Liquid appearance when user scrolls up / swipes up)
                this@Column.AnimatedVisibility(
                    visible = isScrolled,
                    enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.85f),
                    exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.85f),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(
                        text = "GwowApp",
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
                                label = "Prive",
                                isSelected = selectedCategory == ConversationCategory.PRIVATE,
                                onClick = { onSelectCategory(ConversationCategory.PRIVATE) }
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
        modifier = Modifier.height(32.dp)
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
                        )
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
                val firstStat = userStatuses.first()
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

/**
 * Individual Conversation Item Row with responsive avatar, online indicator,
 * verified/group badges, media icons, formatted timestamp, and unread badge.
 */
@Composable
private fun ConversationRowItem(
    conversation: Conversation,
    onClick: () -> Unit,
    onAvatarClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("conv_item_${conversation.id}"),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Avatar with Online Status Indicator and Initials Fallback
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .then(if (onAvatarClick != null) Modifier.clickable(onClick = onAvatarClick) else Modifier)
                    .testTag("conv_avatar_${conversation.id}")
            ) {
                AsyncImage(
                    model = conversation.participant.avatarUrl,
                    contentDescription = "Avatar ${conversation.participant.name}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )

                if (conversation.isOnline) {
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .background(GwowEmerald, CircleShape)
                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                            .align(Alignment.BottomEnd)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 2. Main Conversation Details Column
            Column(modifier = Modifier.weight(1f)) {
                // Line 1: Name + Badges + Timestamp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = conversation.participant.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (conversation.isVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Verifye",
                            tint = GwowCyanAccent,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    if (conversation.isGroup) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = "Gwoup",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            if (conversation.groupMembersCount != null) {
                                Text(
                                    text = "${conversation.groupMembersCount}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(start = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = conversation.formattedTime ?: "kounye a",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = if (conversation.unreadCount > 0) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (conversation.unreadCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                // Line 2: Message Status Check + Media Icon + Preview Text + Pin / Mute / Unread Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Outgoing message status indicators
                    if (conversation.isLastMessageOutgoing) {
                        when (conversation.lastMessageStatus) {
                            MessageStatus.READ -> {
                                Icon(
                                    imageVector = Icons.Default.DoneAll,
                                    contentDescription = "Li",
                                    tint = GwowCyanAccent,
                                    modifier = Modifier
                                        .size(15.dp)
                                        .padding(end = 4.dp)
                                )
                            }
                            MessageStatus.DELIVERED -> {
                                Icon(
                                    imageVector = Icons.Default.DoneAll,
                                    contentDescription = "Distribye",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .size(15.dp)
                                        .padding(end = 4.dp)
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Voye",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .size(15.dp)
                                        .padding(end = 4.dp)
                                )
                            }
                        }
                    }

                    // Media Type Preview Icon
                    when (conversation.messageType) {
                        MessagePreviewType.PHOTO -> {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Foto",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(14.dp)
                                    .padding(end = 3.dp)
                            )
                        }
                        MessagePreviewType.VIDEO -> {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = "Videyo",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(14.dp)
                                    .padding(end = 3.dp)
                            )
                        }
                        MessagePreviewType.DOCUMENT -> {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = "Dokiman",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(14.dp)
                                    .padding(end = 3.dp)
                            )
                        }
                        MessagePreviewType.VOICE -> {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Vokal",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(14.dp)
                                    .padding(end = 3.dp)
                            )
                        }
                        else -> Unit
                    }

                    // Message Preview Text or Typing status
                    if (conversation.isTyping) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "ap ekri...",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.5.sp,
                                    color = GwowCyanAccent,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                    } else {
                        Text(
                            text = conversation.lastMessage,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 13.5.sp,
                                color = if (conversation.unreadCount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (conversation.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Mute indicator
                    if (conversation.isMuted) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = "Silans",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(14.dp)
                        )
                    }

                    // Pinned indicator
                    if (conversation.isPinned) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = "Epingle",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(14.dp)
                        )
                    }

                    // Unread Count Badge
                    if (conversation.unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${conversation.unreadCount}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Section Header Label with icon and count pill.
 */
@Composable
private fun SectionHeaderLabel(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "($count)",
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        )
    }
}

/**
 * Clean Empty State when search or filter yields no results.
 */
@Composable
private fun ChatListEmptyState(
    searchQuery: String,
    selectedCategory: ConversationCategory,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp, start = 32.dp, end = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (searchQuery.isNotEmpty()) "Pa jwenn rezilta pou \"$searchQuery\"" else "Pa gen konvèsasyon nan kategori sa a",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Eseye chanje filtre a oswa chèche yon lòt non moun oswa mesaj.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onReset) {
            Text("Afiche tout konvèsasyon yo")
        }
    }
}

/**
 * Polished, dedicated Contacts Screen displaying users on GwowApp and invite-ready address book contacts.
 * Engineered with calculated metrics, zero wasted padding, and seamless Edge-to-Edge aesthetics.
 */
@Composable
fun ContactsListScreen(
    contacts: List<User>,
    onBack: () -> Unit,
    onSelectContact: (User) -> Unit,
    onOpenAddContact: () -> Unit = {},
    onOpenGroupSelect: () -> Unit = {},
    onAvatarClick: ((User) -> Unit)? = null,
    isShareMode: Boolean = false,
    onSelectPhoneContact: ((MockChatData.PhoneContact) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current

    // Register BackHandler to return gracefully to chat list
    BackHandler(onBack = onBack)

    val allGwowContacts = contacts
    val allPhoneContacts = remember { MockChatData.samplePhoneContacts }

    val filteredGwowContacts = remember(allGwowContacts, searchQuery) {
        if (searchQuery.isBlank()) allGwowContacts else {
            allGwowContacts.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.username.contains(searchQuery, ignoreCase = true) ||
                it.bio.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    val filteredPhoneContacts = remember(allPhoneContacts, searchQuery) {
        if (searchQuery.isBlank()) allPhoneContacts else {
            allPhoneContacts.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.phoneNumber.contains(searchQuery)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 1. Top App Bar with Edge-to-Edge Status Bar Integration
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("contacts_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Tounen",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 4.dp)
                    ) {
                        Text(
                            text = if (isShareMode) "Pataje kontak" else "Nouvo mesaj",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isShareMode) "Chwazi yon kontak pou pataje nan chat la" else "${allGwowContacts.size} kontak sou GwowApp",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Share Invite Link Action
                    IconButton(
                        onClick = {
                            Toast.makeText(context, "Lyen envitasyon GwowApp kopye nan papye-kolé!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Pataje envitasyon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Integrated Search Field (Zero wasted vertical padding)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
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
                                contentDescription = "Chèche kontak",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Chèche kontak, non, nimewo...",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 13.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("contacts_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Netwaye",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
            }
        }

        // 2. Contacts Body List with Clean Clearances
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("contacts_list"),
            contentPadding = PaddingValues(top = 4.dp, bottom = 110.dp)
        ) {
            // Quick Action Buttons (shown only when not in share mode and search is blank)
            if (!isShareMode && searchQuery.isBlank()) {
                item(key = "action_new_group") {
                    ContactActionItem(
                        icon = Icons.Default.Groups,
                        title = "Nouvo gwoup",
                        subtitle = "Kreye yon diskisyon ak plizyè manm",
                        onClick = onOpenGroupSelect
                    )
                }
                item(key = "action_new_contact") {
                    ContactActionItem(
                        icon = Icons.Default.PersonAdd,
                        title = "Nouvo kontak",
                        subtitle = "Ajoute yon nouvo moun nan lis ou",
                        onClick = onOpenAddContact
                    )
                }

                item(key = "divider_quick_actions") {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                        thickness = 0.5.dp
                    )
                }
            }

            // Section 1: Contacts on GwowApp
            if (filteredGwowContacts.isNotEmpty()) {
                item(key = "header_gwow_contacts") {
                    Text(
                        text = "KONTAK SOU GWOWAPP (${filteredGwowContacts.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            fontSize = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                items(filteredGwowContacts, key = { "gwow_${it.id}" }) { user ->
                    GwowContactRowItem(
                        user = user,
                        isShareMode = isShareMode,
                        onClick = { onSelectContact(user) },
                        onAvatarClick = { onAvatarClick?.invoke(user) }
                    )
                }
            }

            // Section 2: Phone Contacts / Invite Friends
            if (filteredPhoneContacts.isNotEmpty()) {
                item(key = "header_invite_contacts") {
                    Text(
                        text = if (isShareMode) "KONTAK TELEFÒN (${filteredPhoneContacts.size})" else "ENVITE SOU GWOWAPP (${filteredPhoneContacts.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            fontSize = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp)
                    )
                }

                items(filteredPhoneContacts, key = { "phone_${it.id}" }) { phoneContact ->
                    PhoneContactRowItem(
                        contact = phoneContact,
                        isShareMode = isShareMode,
                        onAction = {
                            if (isShareMode) {
                                onSelectPhoneContact?.invoke(phoneContact)
                            } else {
                                Toast.makeText(context, "Lyen envitasyon SMS prepare pou ${phoneContact.name} (${phoneContact.phoneNumber})", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }

            // Empty state if nothing matches
            if (filteredGwowContacts.isEmpty() && filteredPhoneContacts.isEmpty()) {
                item(key = "empty_contacts") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Pa gen kontak ki koresponn ak \"$searchQuery\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun GwowContactRowItem(
    user: User,
    isShareMode: Boolean = false,
    onClick: () -> Unit,
    onAvatarClick: (() -> Unit)? = null
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gwow_contact_${user.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .then(if (onAvatarClick != null) Modifier.clickable(onClick = onAvatarClick) else Modifier)
                    .testTag("contact_avatar_${user.id}")
            ) {
                AsyncImage(
                    model = user.avatarUrl,
                    contentDescription = user.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .background(GwowEmerald, CircleShape)
                        .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        .align(Alignment.BottomEnd)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (user.isVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Verifye",
                            tint = GwowCyanAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = "@${user.username} · ${user.bio}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Quick message or share button
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (isShareMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isShareMode) Icons.AutoMirrored.Filled.Send else Icons.AutoMirrored.Filled.Chat,
                    contentDescription = if (isShareMode) "Pataje kontak sa a" else "Voye mesaj",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun PhoneContactRowItem(
    contact: MockChatData.PhoneContact,
    isShareMode: Boolean = false,
    onAction: () -> Unit
) {
    Surface(
        onClick = onAction,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("phone_contact_${contact.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = contact.initialLetter,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = contact.phoneNumber,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Action Button Pill (Pataje nan Share Mode, Envite nan Standard Mode)
            Surface(
                onClick = onAction,
                shape = RoundedCornerShape(14.dp),
                color = if (isShareMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                contentColor = if (isShareMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.height(28.dp)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isShareMode) "Pataje" else "Envite",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                    )
                }
            }
        }
    }
}

/**
 * Real-time Chat Partner Typing Indicator with breathing dots and Lottie-compatible animation,
 * matching the exact quality, configuration, and styling of the comments sheet indicator.
 */
@Composable
fun ChatTypingBubbleItem(
    partnerName: String,
    partnerAvatar: String? = null,
    modifier: Modifier = Modifier
) {
    // Breathing aura effect for the bubble
    val auraTransition = rememberInfiniteTransition(label = "chat_typing_aura")
    val auraAlpha by auraTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_alpha"
    )

    // Animated breathing dots (synchronized timing as PostCommentsBottomSheet)
    val dot1Scale by auraTransition.animateFloat(
        initialValue = 0.70f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(0)
        ),
        label = "dot1_scale"
    )
    val dot1Alpha by auraTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(0)
        ),
        label = "dot1_alpha"
    )
    val dot1Float by auraTransition.animateFloat(
        initialValue = 0f,
        targetValue = -3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(0)
        ),
        label = "dot1_float"
    )

    val dot2Scale by auraTransition.animateFloat(
        initialValue = 0.70f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(180)
        ),
        label = "dot2_scale"
    )
    val dot2Alpha by auraTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(180)
        ),
        label = "dot2_alpha"
    )
    val dot2Float by auraTransition.animateFloat(
        initialValue = 0f,
        targetValue = -3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(180)
        ),
        label = "dot2_float"
    )

    val dot3Scale by auraTransition.animateFloat(
        initialValue = 0.70f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(360)
        ),
        label = "dot3_scale"
    )
    val dot3Alpha by auraTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(360)
        ),
        label = "dot3_alpha"
    )
    val dot3Float by auraTransition.animateFloat(
        initialValue = 0f,
        targetValue = -3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(360)
        ),
        label = "dot3_float"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("chat_typing_indicator"),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Start
    ) {
        // Partner small avatar with online status
        Box(modifier = Modifier.size(28.dp)) {
            AsyncImage(
                model = partnerAvatar,
                contentDescription = partnerName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(GwowEmerald, CircleShape)
                    .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                    .align(Alignment.BottomEnd)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Bubble with breathing aura
        Surface(
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 4.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = auraAlpha),
            tonalElevation = 2.dp,
            modifier = Modifier.defaultMinSize(minHeight = 36.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "$partnerName ap ekri",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.width(2.dp))

                // Three animated dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .offset(y = dot1Float.dp)
                            .scale(dot1Scale)
                            .alpha(dot1Alpha)
                            .size(6.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .offset(y = dot2Float.dp)
                            .scale(dot2Scale)
                            .alpha(dot2Alpha)
                            .size(6.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .offset(y = dot3Float.dp)
                            .scale(dot3Scale)
                            .alpha(dot3Alpha)
                            .size(6.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatDetailView(
    conversation: Conversation?,
    messages: List<Message>,
    onBack: () -> Unit,
    onSendMessage: (text: String, mediaUrl: String?, mediaType: String?, isOutgoing: Boolean) -> Unit,
    onRetryMessage: (String) -> Unit,
    onMarkRead: () -> Unit = {},
    onAvatarClick: ((User) -> Unit)? = null,
    currentUserAvatarUrl: String = "",
    gwowContacts: List<User> = emptyList(),
    onOpenContactChat: ((name: String, phone: String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    var headerNotice by remember { mutableStateOf<String?>(null) }
    var isPartnerTyping by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    
    // States for mutually exclusive keyboard / attachment panel / emoji sheet
    var attachmentPanelOpen by remember { mutableStateOf(false) }
    var emojiSheetOpen by remember { mutableStateOf(false) }

    // Media fullscreen gallery viewer state
    var viewingMediaUrl by remember { mutableStateOf<String?>(null) }
    var viewingMediaType by remember { mutableStateOf<String?>(null) }

    var showLocationDialog by remember { mutableStateOf(false) }
    var showContactsScreen by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    // 1. Document Picker Launcher (OpenDocument)
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size, mime) = getDocumentMetadata(context, uri)
            val formattedSize = formatFileSize(size)
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            onSendMessage(
                "$name|$formattedSize|$mime",
                uri.toString(),
                "DOCUMENT",
                true
            )
        }
    }

    // 2. Photo / Gallery Picker Launcher (PickVisualMedia)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            onSendMessage(
                "📷 Foto",
                uri.toString(),
                "IMAGE",
                true
            )
        }
    }

    // 3. Video Picker Launcher (PickVisualMedia)
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            onSendMessage(
                "🎥 Videyo",
                uri.toString(),
                "VIDEO",
                true
            )
        }
    }

    // 4. Camera Photo Capture Launcher (TakePicture)
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success && pendingCameraUri != null) {
            onSendMessage(
                "📸 Foto Kamera",
                pendingCameraUri.toString(),
                "IMAGE",
                true
            )
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) {
            try {
                val photoFile = File(context.cacheDir, "camera_capture_${System.currentTimeMillis()}.jpg")
                val photoUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    photoFile
                )
                pendingCameraUri = photoUri
                takePictureLauncher.launch(photoUri)
            } catch (e: Exception) {
                Toast.makeText(context, "Erè pou louvri kamera: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Pèmisyon kamera nesesè pou pran foto", Toast.LENGTH_SHORT).show()
        }
    }

    val triggerCameraCapture: () -> Unit = {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            try {
                val photoFile = File(context.cacheDir, "camera_capture_${System.currentTimeMillis()}.jpg")
                val photoUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    photoFile
                )
                pendingCameraUri = photoUri
                takePictureLauncher.launch(photoUri)
            } catch (e: Exception) {
                Toast.makeText(context, "Erè pou louvri kamera: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // 5. Audio Picker Launcher (GetContent)
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size, _) = getDocumentMetadata(context, uri)
            val formattedSize = formatFileSize(size)
            onSendMessage(
                "🎵 $name ($formattedSize)",
                uri.toString(),
                "AUDIO",
                true
            )
        }
    }

    val triggerContactPick: () -> Unit = {
        showContactsScreen = true
    }

    // 6. Location Permission Launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        showLocationDialog = true
    }

    val triggerLocationShare: () -> Unit = {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasFine || hasCoarse) {
            showLocationDialog = true
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val keyboardController = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()

    // Automatically mark messages as read when opening the private chat or when recipient is active/typing
    LaunchedEffect(conversation?.id, isPartnerTyping) {
        onMarkRead()
    }

    // Scroll to bottom when new messages arrive or when partner starts typing
    LaunchedEffect(messages.size, isPartnerTyping) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(if (isPartnerTyping) messages.size else messages.size - 1)
        }
    }

    // Handle Android Back button: close media viewer, attachment panel, contact selector, or emoji picker first if open
    BackHandler(enabled = viewingMediaUrl != null || attachmentPanelOpen || emojiSheetOpen || showMenu || showLocationDialog || showContactsScreen) {
        if (viewingMediaUrl != null) viewingMediaUrl = null
        else if (showMenu) showMenu = false
        else if (showLocationDialog) showLocationDialog = false
        else if (showContactsScreen) showContactsScreen = false
        else if (attachmentPanelOpen) attachmentPanelOpen = false
        else if (emojiSheetOpen) emojiSheetOpen = false
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Fullscreen Media Gallery Viewer Dialog with real media URL and video playback controls
    if (viewingMediaUrl != null) {
        FullScreenMediaDialog(
            mediaUrl = viewingMediaUrl!!,
            mediaType = viewingMediaType ?: "IMAGE",
            onDismiss = { viewingMediaUrl = null }
        )
    }

    if (showContactsScreen) {
        ContactsListScreen(
            contacts = gwowContacts.ifEmpty { MockChatData.sampleUsers },
            onBack = { showContactsScreen = false },
            isShareMode = true,
            onSelectContact = { user ->
                showContactsScreen = false
                val contactPhone = "+509 " + (30000000 + (Math.abs(user.id.hashCode()) % 10000000))
                onSendMessage(
                    "${user.name}|$contactPhone",
                    "tel:$contactPhone",
                    "CONTACT",
                    true
                )
            },
            onSelectPhoneContact = { phoneContact ->
                showContactsScreen = false
                onSendMessage(
                    "${phoneContact.name}|${phoneContact.phoneNumber}",
                    "tel:${phoneContact.phoneNumber}",
                    "CONTACT",
                    true
                )
            },
            onOpenAddContact = {},
            onOpenGroupSelect = {},
            onAvatarClick = onAvatarClick,
            modifier = modifier.fillMaxSize()
        )
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .imePadding()
        ) {
        // 1. WhatsApp Pro Header with Edge-to-Edge Status Bar integration
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(attachmentPanelOpen) {
                    if (attachmentPanelOpen) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            attachmentPanelOpen = false
                        }
                    }
                },
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_btn")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Tounen"
                    )
                }

                if (conversation != null) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { onAvatarClick?.invoke(conversation.participant) }
                            .testTag("chat_header_avatar")
                    ) {
                        AsyncImage(
                            model = conversation.participant.avatarUrl,
                            contentDescription = conversation.participant.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(GwowEmerald, CircleShape)
                                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                .align(Alignment.BottomEnd)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = conversation.participant.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isPartnerTyping) {
                            Text(
                                text = "ap ekri...",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = GwowCyanAccent
                            )
                        } else {
                            Text(
                                text = "Sou entènèt kounye a",
                                style = MaterialTheme.typography.labelSmall,
                                color = GwowEmerald
                            )
                        }
                    }

                    // Video Call Action
                    IconButton(onClick = {
                        headerNotice = "Apèl videyo nan kòmansman ak ${conversation.participant.name}..."
                    }) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = "Videofon",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Voice Call Action
                    IconButton(onClick = {
                        headerNotice = "Apèl odyo konekte ak ${conversation.participant.name}..."
                    }) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Apèl",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // More Menu Action
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Plis opsyon",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Simile 'ap ekri...' (Typing test)") },
                                onClick = {
                                    showMenu = false
                                    coroutineScope.launch {
                                        isPartnerTyping = true
                                        delay(3000)
                                        isPartnerTyping = false
                                        onSendMessage("Bonjou! Mwen wè ou ap teste chat la sou GwowApp 👍", null, null, false)
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Enfòmasyon kontak") },
                                onClick = {
                                    showMenu = false
                                    headerNotice = "Kontak: ${conversation.participant.name} (@${conversation.participant.username})"
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Chèche nan chat la") },
                                onClick = {
                                    showMenu = false
                                    headerNotice = "Rechèch nan konvèsasyon an aktif"
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Silansye notifikasyon") },
                                onClick = {
                                    showMenu = false
                                    headerNotice = "Notifikasyon silansye pou chat sa a"
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Efase konvèsasyon") },
                                onClick = {
                                    showMenu = false
                                    onBack()
                                }
                            )
                        }
                    }
                }
            }
        }

        // Header Notice Banner if any action clicked
        val notice = headerNotice
        if (notice != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notice,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { headerNotice = null }) {
                        Text("Fèmen", fontSize = 12.sp)
                    }
                }
            }
        }

        // 2. Chat Area with Unified Doodle Pattern Wallpaper extending all the way to the bottom edge
        val isDarkChat = MaterialTheme.colorScheme.background.luminance() < 0.5f
        val wallpaperBaseColor = if (isDarkChat) {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
        } else {
            Color(0xFFF6EFE2) // Warm cream WhatsApp-style wallpaper in Light Mode
        }
        val doodleTint = if (isDarkChat) {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.20f)
        } else {
            Color(0xFF786852).copy(alpha = 0.22f)
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .chatDoodleWallpaper(
                    baseColor = wallpaperBaseColor,
                    patternColor = doodleTint
                )
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Messages Bubble List
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .pointerInput(attachmentPanelOpen) {
                            if (attachmentPanelOpen) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    attachmentPanelOpen = false
                                }
                            }
                        }
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        val senderAvatar = if (msg.isOutgoing) {
                            currentUserAvatarUrl
                        } else {
                            conversation?.participant?.avatarUrl ?: ""
                        }
                        MessageBubble(
                            message = msg,
                            onRetry = { onRetryMessage(msg.id) },
                            onOpenMedia = { url, type ->
                                viewingMediaUrl = url
                                viewingMediaType = type
                            },
                            onOpenContactChat = onOpenContactChat,
                            senderAvatarUrl = senderAvatar
                        )
                    }

                    // Real-time Partner Typing Indicator Bubble
                    if (isPartnerTyping) {
                        item(key = "typing_bubble_indicator") {
                            ChatTypingBubbleItem(
                                partnerName = conversation?.participant?.name ?: "Patnè",
                                partnerAvatar = conversation?.participant?.avatarUrl
                            )
                        }
                    }
                }

                // 3. Floating Message Composer & Interactive Input (Transparent Background, seamless over wallpaper)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Attachment Button (+) on the left (compact 30dp)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable {
                                    keyboardController?.hide()
                                    emojiSheetOpen = false
                                    attachmentPanelOpen = !attachmentPanelOpen
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = "Atachman",
                                tint = if (attachmentPanelOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Auto-expanding TextField with Emoji button inside on the RIGHT
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 32.dp, max = 120.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, Color.Black)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 6.dp, top = 3.dp, bottom = 3.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .pointerInput(attachmentPanelOpen) {
                                            if (attachmentPanelOpen) {
                                                awaitEachGesture {
                                                    awaitFirstDown(requireUnconsumed = false)
                                                    attachmentPanelOpen = false
                                                }
                                            }
                                        }
                                        .padding(vertical = 3.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (inputText.isEmpty()) {
                                        Text(
                                            text = "Tape yon mesaj...",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                        )
                                    }
                                    BasicTextField(
                                        value = inputText,
                                        onValueChange = { 
                                            inputText = it
                                            if (it.isNotBlank()) {
                                                attachmentPanelOpen = false
                                                emojiSheetOpen = false
                                            }
                                        },
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface),
                                        singleLine = false,
                                        maxLines = 6,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("chat_text_input")
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                // Emoji / Sticker Button placed on the RIGHT side inside the textfield
                                Box(
                                    modifier = Modifier
                                        .padding(bottom = 2.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            keyboardController?.hide()
                                            attachmentPanelOpen = false
                                            emojiSheetOpen = !emojiSheetOpen
                                        }
                                        .testTag("chat_emoji_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEmotions,
                                        contentDescription = "Emoji ak stickers",
                                        tint = if (emojiSheetOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Camera quick shortcut placed OUTSIDE to the RIGHT of the textfield (compact 30dp)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable {
                                    attachmentPanelOpen = false
                                    emojiSheetOpen = false
                                    triggerCameraCapture()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Kamera",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Dynamic Microphone or Send button with EXACTLY 30.dp background (NEVER cut off, NO overflow)
                        val hasText = inputText.isNotBlank()
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable {
                                    if (hasText) {
                                        val sentMsg = inputText
                                        onSendMessage(sentMsg, null, null, true)
                                        inputText = ""
                                        // Real-time partner typing simulation & reply (incoming message from partner)
                                        coroutineScope.launch {
                                            delay(700)
                                            isPartnerTyping = true
                                            delay(2800)
                                            isPartnerTyping = false
                                            val autoReplies = listOf(
                                                "Wi, mwen wè mesaj ou a! M ap prepare sa kounye a 🤝",
                                                "Dakò nèt! Mèsi anpil pou enfòmasyon an 👍",
                                                "Bèl bagay! M ap rele w pita pou nou fini pale sou sa.",
                                                "Mwen resevwa l! Tout bagay an lò sou GwowApp ✨"
                                            )
                                            onSendMessage(autoReplies.random(), null, null, false)
                                        }
                                    } else {
                                        // Voice note action
                                        onSendMessage("🎤 Nòt vwa (0:18)", "https://www.soundhelix.com.gwows/mp3/SoundHelix-Song-1.mp3", "AUDIO", true)
                                        coroutineScope.launch {
                                            delay(1000)
                                            isPartnerTyping = true
                                            delay(2500)
                                            isPartnerTyping = false
                                            onSendMessage("Mwen tande nòt vwa a byen! M ap reponn ou touswit.", null, null, false)
                                        }
                                    }
                                }
                                .testTag(if (hasText) "chat_send_button" else "chat_mic_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (hasText) Icons.AutoMirrored.Filled.Send else Icons.Default.Mic,
                                contentDescription = if (hasText) "Voye" else "Voye vwa",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // 4. Emoji Sheet or Attachment Panel (Mutually Exclusive Keyboard Replacement)
                    AnimatedVisibility(
                        visible = emojiSheetOpen,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                                CompactEmojiPicker(
                                    onEmojiSelected = { emoji ->
                                        inputText += emoji
                                    }
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                AnimatedStickerPicker(
                                    onStickerSelected = { sticker ->
                                        emojiSheetOpen = false
                                        onSendMessage("${sticker.emoji} ${sticker.name}", sticker.url, "STICKER", true)
                                    }
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = attachmentPanelOpen,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        WhatsAppAttachmentPanel(
                            onPickDocument = {
                                attachmentPanelOpen = false
                                try {
                                    documentPickerLauncher.launch(
                                        arrayOf(
                                            "application/pdf",
                                            "application/msword",
                                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                            "text/plain",
                                            "application/zip"
                                        )
                                    )
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Erè dokiman: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onLaunchCamera = {
                                attachmentPanelOpen = false
                                triggerCameraCapture()
                            },
                            onPickGallery = {
                                attachmentPanelOpen = false
                                try {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Erè galeri: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onPickAudio = {
                                attachmentPanelOpen = false
                                try {
                                    audioPickerLauncher.launch("audio/*")
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Erè odyo: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onShareLocation = {
                                attachmentPanelOpen = false
                                triggerLocationShare()
                            },
                            onShareContact = {
                                attachmentPanelOpen = false
                                triggerContactPick()
                            },
                            onPickVideo = {
                                attachmentPanelOpen = false
                                try {
                                    videoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Erè videyo: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
    }

    if (showLocationDialog) {
        WhatsAppLocationShareDialog(
            onDismiss = { showLocationDialog = false },
            onShareLocation = { lat, lng, placeName, address ->
                showLocationDialog = false
                onSendMessage(
                    "$placeName|$address|$lat|$lng",
                    "https://maps.google.com/?q=$lat,$lng",
                    "LOCATION",
                    true
                )
            }
        )
    }
}

/**
 * Enhanced Full-Screen Media Gallery Viewer Modal with ExoPlayer for Videos and AsyncImage for Photos.
 */
@Composable
fun FullScreenMediaDialog(
    mediaUrl: String,
    mediaType: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    
    val exoPlayer = remember(mediaUrl) {
        if (mediaType == "VIDEO") {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(mediaUrl))
                prepare()
                playWhenReady = true
            }
        } else null
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer?.release()
        }
    }

    BackHandler {
        exoPlayer?.release()
        onDismiss()
    }

    Dialog(
        onDismissRequest = {
            exoPlayer?.release()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (mediaType == "VIDEO" && exoPlayer != null) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = true
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            layoutParams = android.view.ViewGroup.LayoutParams(
                                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                android.view.ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            setBackgroundColor(android.graphics.Color.BLACK)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AsyncImage(
                    model = mediaUrl,
                    contentDescription = "Full Image Viewer",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            IconButton(
                onClick = {
                    exoPlayer?.release()
                    onDismiss()
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Fèmen",
                    tint = Color.White
                )
            }
        }
    }
}



/**
 * Telegram/WhatsApp-style chat bubble text with seamless integrated timestamp:
 * Places the timestamp on the exact same line as the last piece of text whenever there is room,
 * completely eliminating any empty line or gap inside the message bubble.
 */
@Composable
fun ChatBubbleTextWithTimestamp(
    text: String,
    style: TextStyle,
    color: Color,
    timeContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Layout(
        content = {
            Text(
                text = text,
                style = style,
                color = color
            )
            timeContent()
        },
        modifier = modifier
    ) { measurables, constraints ->
        val textMeasurable = measurables[0]
        val timeMeasurable = measurables[1]

        val timePlaceable = timeMeasurable.measure(Constraints())
        val spacing = 7.dp.roundToPx()

        val textResult = textMeasurer.measure(
            text = AnnotatedString(text),
            style = style,
            constraints = Constraints(maxWidth = constraints.maxWidth)
        )
        val textPlaceable = textMeasurable.measure(
            Constraints(
                minWidth = 0,
                maxWidth = constraints.maxWidth,
                minHeight = 0,
                maxHeight = constraints.maxHeight
            )
        )

        val lineCount = textResult.lineCount
        val lastLineIndex = (lineCount - 1).coerceAtLeast(0)
        val lastLineWidth = (textResult.getLineRight(lastLineIndex) - textResult.getLineLeft(lastLineIndex)).toInt()
        val textWidth = textPlaceable.width
        val textHeight = textPlaceable.height

        val timeWidth = timePlaceable.width
        val timeHeight = timePlaceable.height

        // Check if timestamp can fit on the same line as the last piece of text
        val fitsOnLastLine = (lastLineWidth + spacing + timeWidth) <= constraints.maxWidth

        val layoutWidth: Int
        val layoutHeight: Int
        val timeX: Int
        val timeY: Int

        if (fitsOnLastLine) {
            // Timestamp fits directly on the last line of text with ZERO wasted line height
            layoutWidth = maxOf(textWidth, lastLineWidth + spacing + timeWidth)
            layoutHeight = maxOf(textHeight, timeHeight)
            timeX = layoutWidth - timeWidth
            timeY = (layoutHeight - timeHeight).coerceAtLeast(0)
        } else {
            // The last line was full, so timestamp wraps directly below with minimum padding
            layoutWidth = maxOf(textWidth, timeWidth)
            layoutHeight = textHeight + timeHeight + 1.dp.roundToPx()
            timeX = layoutWidth - timeWidth
            timeY = textHeight + 1.dp.roundToPx()
        }

        layout(layoutWidth, layoutHeight) {
            textPlaceable.placeRelative(0, 0)
            timePlaceable.placeRelative(timeX, timeY)
        }
    }
}

/**
 * Seamless Vector Doodle Pattern Wallpaper (WhatsApp/Telegram style) rendered via [Modifier.drawWithCache].
 * Draws 10 fine-line motifs (speech bubble, paper plane, musical note, heart, camera, microphone,
 * star, smiley, graduation cap, and education open book) with balanced spacing, natural rotation,
 * and enhanced vector size & visibility across both Light and Dark themes.
 */
private fun Modifier.chatDoodleWallpaper(
    baseColor: Color,
    patternColor: Color
): Modifier = this.drawWithCache {
    val cellSizePx = 50.dp.toPx()
    val iconRadiusPx = 13.dp.toPx()
    val strokePx = 1.65.dp.toPx()
    val strokeStyle = Stroke(
        width = strokePx,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )
    val miniStrokeStyle = Stroke(
        width = 1.3.dp.toPx(),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )
    val reusablePath = Path()

    onDrawBehind {
        // 1. Draw solid base wallpaper surface (warm cream in Light Mode, dark surface in Dark Mode)
        drawRect(color = baseColor)

        val cols = (size.width / cellSizePx).toInt() + 2
        val rows = (size.height / cellSizePx).toInt() + 2

        for (row in 0 until rows) {
            val rowOffsetX = if (row % 2 == 1) cellSizePx * 0.5f else 0f
            for (col in 0 until cols) {
                val seed = (row * 11 + col * 17) and 0x7FFFFFFF
                val jitterX = (((seed % 5) - 2) * 0.035f) * cellSizePx
                val jitterY = ((((seed / 5) % 5) - 2) * 0.035f) * cellSizePx

                val cx = col * cellSizePx + rowOffsetX + cellSizePx * 0.38f + jitterX
                val cy = row * cellSizePx + cellSizePx * 0.38f + jitterY
                if (cx - iconRadiusPx * 2f > size.width || cy - iconRadiusPx * 2f > size.height) continue

                val motifType = (row * 3 + col) % 10
                val angleDeg = when (seed % 8) {
                    0 -> -20f
                    1 -> 15f
                    2 -> -12f
                    3 -> 18f
                    4 -> -8f
                    5 -> 12f
                    6 -> -15f
                    else -> 8f
                }

                withTransform({
                    rotate(degrees = angleDeg, pivot = Offset(cx, cy))
                }) {
                    drawChatDoodleMotif(
                        motifType = motifType,
                        cx = cx,
                        cy = cy,
                        r = iconRadiusPx,
                        color = patternColor,
                        stroke = strokeStyle,
                        path = reusablePath
                    )
                }

                // Secondary interstitial mini accent (tiny ring, plus-sparkle, or dot) so the background feels richly populated ("founi")
                val ax = cx + cellSizePx * 0.48f
                val ay = cy + cellSizePx * 0.46f
                if (ax < size.width && ay < size.height) {
                    val accentR = iconRadiusPx * 0.22f
                    when ((row + col) % 3) {
                        0 -> {
                            drawCircle(
                                color = patternColor.copy(alpha = patternColor.alpha * 0.85f),
                                radius = accentR,
                                center = Offset(ax, ay),
                                style = miniStrokeStyle
                            )
                        }
                        1 -> {
                            drawLine(
                                color = patternColor.copy(alpha = patternColor.alpha * 0.85f),
                                start = Offset(ax - accentR, ay),
                                end = Offset(ax + accentR, ay),
                                strokeWidth = miniStrokeStyle.width,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = patternColor.copy(alpha = patternColor.alpha * 0.85f),
                                start = Offset(ax, ay - accentR),
                                end = Offset(ax, ay + accentR),
                                strokeWidth = miniStrokeStyle.width,
                                cap = StrokeCap.Round
                            )
                        }
                        else -> {
                            drawCircle(
                                color = patternColor.copy(alpha = patternColor.alpha * 0.85f),
                                radius = accentR * 0.55f,
                                center = Offset(ax, ay)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawChatDoodleMotif(
    motifType: Int,
    cx: Float,
    cy: Float,
    r: Float,
    color: Color,
    stroke: Stroke,
    path: Path
) {
    when (motifType) {
        0 -> {
            // 1. Boul mesaj (Rounded speech bubble with tail + inner text lines)
            path.reset()
            path.addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = cx - r * 0.92f,
                    top = cy - r * 0.75f,
                    right = cx + r * 0.92f,
                    bottom = cy + r * 0.52f,
                    cornerRadius = CornerRadius(r * 0.42f, r * 0.42f)
                )
            )
            drawPath(path = path, color = color, style = stroke)
            // Speech bubble tail
            path.reset()
            path.moveTo(cx - r * 0.45f, cy + r * 0.52f)
            path.lineTo(cx - r * 0.72f, cy + r * 0.85f)
            path.lineTo(cx - r * 0.12f, cy + r * 0.52f)
            drawPath(path = path, color = color, style = stroke)
            // Inner lines
            drawLine(
                color = color,
                start = Offset(cx - r * 0.52f, cy - r * 0.25f),
                end = Offset(cx + r * 0.52f, cy - r * 0.25f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.52f, cy + r * 0.12f),
                end = Offset(cx + r * 0.20f, cy + r * 0.12f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        1 -> {
            // 2. Avyon papye (Telegram-style paper airplane with wing fold)
            path.reset()
            path.moveTo(cx - r * 0.92f, cy + r * 0.08f)
            path.lineTo(cx + r * 0.92f, cy - r * 0.78f)
            path.lineTo(cx + r * 0.22f, cy + r * 0.86f)
            path.lineTo(cx - r * 0.14f, cy + r * 0.22f)
            path.close()
            drawPath(path = path, color = color, style = stroke)
            drawLine(
                color = color,
                start = Offset(cx + r * 0.92f, cy - r * 0.78f),
                end = Offset(cx - r * 0.14f, cy + r * 0.22f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        2 -> {
            // 3. Nòt mizik (Beamed double eighth note)
            val noteR = r * 0.27f
            drawCircle(
                color = color,
                radius = noteR,
                center = Offset(cx - r * 0.44f, cy + r * 0.50f),
                style = stroke
            )
            drawCircle(
                color = color,
                radius = noteR,
                center = Offset(cx + r * 0.36f, cy + r * 0.34f),
                style = stroke
            )
            path.reset()
            path.moveTo(cx - r * 0.17f, cy + r * 0.50f)
            path.lineTo(cx - r * 0.17f, cy - r * 0.56f)
            path.lineTo(cx + r * 0.63f, cy - r * 0.74f)
            path.lineTo(cx + r * 0.63f, cy + r * 0.34f)
            drawPath(path = path, color = color, style = stroke)
            drawLine(
                color = color,
                start = Offset(cx - r * 0.17f, cy - r * 0.28f),
                end = Offset(cx + r * 0.63f, cy - r * 0.46f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        3 -> {
            // 4. Kè (Heart outline doodle)
            path.reset()
            path.moveTo(cx, cy + r * 0.78f)
            path.cubicTo(
                cx - r * 1.12f, cy + r * 0.12f,
                cx - r * 0.96f, cy - r * 0.86f,
                cx, cy - r * 0.28f
            )
            path.cubicTo(
                cx + r * 0.96f, cy - r * 0.86f,
                cx + r * 1.12f, cy + r * 0.12f,
                cx, cy + r * 0.78f
            )
            drawPath(path = path, color = color, style = stroke)
        }
        4 -> {
            // 5. Kamera (Camera body, top viewfinder, and lens circle)
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - r * 0.92f, cy - r * 0.52f),
                size = Size(r * 1.84f, r * 1.32f),
                cornerRadius = CornerRadius(r * 0.28f, r * 0.28f),
                style = stroke
            )
            path.reset()
            path.moveTo(cx - r * 0.42f, cy - r * 0.52f)
            path.lineTo(cx - r * 0.26f, cy - r * 0.78f)
            path.lineTo(cx + r * 0.26f, cy - r * 0.78f)
            path.lineTo(cx + r * 0.42f, cy - r * 0.52f)
            drawPath(path = path, color = color, style = stroke)
            drawCircle(
                color = color,
                radius = r * 0.36f,
                center = Offset(cx, cy + r * 0.14f),
                style = stroke
            )
        }
        5 -> {
            // 6. Mikwo (Microphone / Voice note capsule + U-stand + base)
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - r * 0.34f, cy - r * 0.84f),
                size = Size(r * 0.68f, r * 1.10f),
                cornerRadius = CornerRadius(r * 0.34f, r * 0.34f),
                style = stroke
            )
            drawArc(
                color = color,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.62f, cy - r * 0.46f),
                size = Size(r * 1.24f, r * 1.04f),
                style = stroke
            )
            drawLine(
                color = color,
                start = Offset(cx, cy + r * 0.58f),
                end = Offset(cx, cy + r * 0.88f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.34f, cy + r * 0.88f),
                end = Offset(cx + r * 0.34f, cy + r * 0.88f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        6 -> {
            // 7. Zetwal (Four-point sparkle star + mini accent dot)
            path.reset()
            path.moveTo(cx, cy - r * 0.88f)
            path.quadraticTo(cx, cy, cx + r * 0.88f, cy)
            path.quadraticTo(cx, cy, cx, cy + r * 0.88f)
            path.quadraticTo(cx, cy, cx - r * 0.88f, cy)
            path.quadraticTo(cx, cy, cx, cy - r * 0.88f)
            path.close()
            drawPath(path = path, color = color, style = stroke)
            drawCircle(
                color = color,
                radius = stroke.width * 0.8f,
                center = Offset(cx + r * 0.58f, cy - r * 0.58f)
            )
        }
        7 -> {
            // 8. Smiley (Smiley face circle with eyes & smile arc)
            drawCircle(
                color = color,
                radius = r * 0.86f,
                center = Offset(cx, cy),
                style = stroke
            )
            drawCircle(
                color = color,
                radius = stroke.width * 0.85f,
                center = Offset(cx - r * 0.30f, cy - r * 0.20f)
            )
            drawCircle(
                color = color,
                radius = stroke.width * 0.85f,
                center = Offset(cx + r * 0.30f, cy - r * 0.20f)
            )
            drawArc(
                color = color,
                startAngle = 25f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.46f, cy - r * 0.24f),
                size = Size(r * 0.92f, r * 0.70f),
                style = stroke
            )
        }
        8 -> {
            // 9. Chapo gradye (Graduation cap / Mortarboard with tassel)
            path.reset()
            // Top diamond board
            path.moveTo(cx, cy - r * 0.72f)
            path.lineTo(cx + r * 0.96f, cy - r * 0.18f)
            path.lineTo(cx, cy + r * 0.34f)
            path.lineTo(cx - r * 0.96f, cy - r * 0.18f)
            path.close()
            drawPath(path = path, color = color, style = stroke)

            // Skullcap base underneath
            path.reset()
            path.moveTo(cx - r * 0.54f, cy + r * 0.06f)
            path.lineTo(cx - r * 0.54f, cy + r * 0.52f)
            path.quadraticTo(cx, cy + r * 0.84f, cx + r * 0.54f, cy + r * 0.52f)
            path.lineTo(cx + r * 0.54f, cy + r * 0.06f)
            drawPath(path = path, color = color, style = stroke)

            // Hanging tassel on right side
            drawLine(
                color = color,
                start = Offset(cx + r * 0.78f, cy - r * 0.08f),
                end = Offset(cx + r * 0.78f, cy + r * 0.58f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = color,
                radius = stroke.width * 0.9f,
                center = Offset(cx + r * 0.78f, cy + r * 0.64f)
            )
        }
        else -> {
            // 10. Edikasyon (Open book / knowledge pages with spine & reading lines)
            path.reset()
            // Left page
            path.moveTo(cx, cy - r * 0.56f)
            path.quadraticTo(cx - r * 0.48f, cy - r * 0.74f, cx - r * 0.92f, cy - r * 0.52f)
            path.lineTo(cx - r * 0.92f, cy + r * 0.58f)
            path.quadraticTo(cx - r * 0.48f, cy + r * 0.38f, cx, cy + r * 0.60f)
            // Right page
            path.quadraticTo(cx + r * 0.48f, cy + r * 0.38f, cx + r * 0.92f, cy + r * 0.58f)
            path.lineTo(cx + r * 0.92f, cy - r * 0.52f)
            path.quadraticTo(cx + r * 0.48f, cy - r * 0.74f, cx, cy - r * 0.56f)
            drawPath(path = path, color = color, style = stroke)

            // Central book spine
            drawLine(
                color = color,
                start = Offset(cx, cy - r * 0.56f),
                end = Offset(cx, cy + r * 0.60f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            // Page lines (left & right)
            drawLine(
                color = color,
                start = Offset(cx - r * 0.68f, cy - r * 0.16f),
                end = Offset(cx - r * 0.24f, cy - r * 0.08f),
                strokeWidth = stroke.width * 0.85f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.68f, cy + r * 0.14f),
                end = Offset(cx - r * 0.24f, cy + r * 0.22f),
                strokeWidth = stroke.width * 0.85f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx + r * 0.24f, cy - r * 0.08f),
                end = Offset(cx + r * 0.68f, cy - r * 0.16f),
                strokeWidth = stroke.width * 0.85f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx + r * 0.24f, cy + r * 0.22f),
                end = Offset(cx + r * 0.68f, cy + r * 0.14f),
                strokeWidth = stroke.width * 0.85f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Optimized Elastic Media & Text Message Bubble:
 * - Media (Image/Video): Appears with NO bubble background at all (as if no bubble exists), elastic sizing, timestamp floating at bottom-right inside overlay.
 * - Text: Slightly bolder text (FontWeight.Medium), timestamp close to text without unnecessary gap.
 */
@Composable
fun MessageBubble(
    message: Message,
    onRetry: () -> Unit,
    onOpenMedia: (String, String) -> Unit,
    onOpenContactChat: ((name: String, phone: String) -> Unit)? = null,
    senderAvatarUrl: String = ""
) {
    val isOut = message.isOutgoing
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val context = LocalContext.current

    val matchedSticker = remember(message.mediaUrl, message.mediaType, message.text) {
        resolveAnimatedSticker(message.mediaUrl, message.mediaType, message.text)
            ?: extractSingleAnimatedEmoji(message.text, message.mediaType)
    }

    val isMedia = (message.mediaType == "IMAGE" || message.mediaType == "VIDEO") && matchedSticker == null

    val formattedTime = remember(message.timestamp) {
        val date = java.util.Date(message.timestamp)
        val sdf = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
        sdf.format(date)
    }

    // Dynamic professional styling for incoming vs outgoing bubbles
    val bubbleBg = if (isOut) {
        if (isDark) Color(0xFF6366F1) else Color(0xFF4F46E5)
    } else {
        if (isDark) Color(0xFF1E293B) else Color.White
    }

    val bubbleBorder = if (isOut) {
        null
    } else {
        if (isDark) BorderStroke(1.dp, Color(0x3364748B)) else BorderStroke(1.dp, Color(0x14000000))
    }

    val shadowElevation = if (isOut) 1.dp else if (isDark) 0.dp else 1.5.dp

    val textColor = if (isOut) {
        Color.White
    } else {
        if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    }

    val timeColor = if (isOut) {
        Color.White.copy(alpha = 0.75f)
    } else {
        if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    }

    val statusIconTint = if (isOut) {
        Color.White.copy(alpha = 0.85f)
    } else {
        Color.Transparent
    }

    // Tailored bubble corner shapes (asymmetrical tail pointing to sender)
    val bubbleShape = if (isOut) {
        // Outgoing: tail at bottom-right pointing to current user
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp)
    } else {
        // Incoming: tail at bottom-left pointing to partner
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = if (isOut) 48.dp else 0.dp,
                end = if (isOut) 0.dp else 48.dp,
                top = 1.5.dp,
                bottom = 1.5.dp
            ),
        contentAlignment = if (isOut) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        if (matchedSticker != null) {
            // Animated Sticker / Animated Emoji message (transparent background + live animation + timestamp below)
            val stickerTimeColor = MaterialTheme.colorScheme.onSurfaceVariant
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .wrapContentSize()
                    .testTag("sticker_bubble_${message.id}")
            ) {
                AnimatedStickerVisual(
                    sticker = matchedSticker,
                    size = 92.dp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = stickerTimeColor
                    )
                    if (isOut) {
                        MessageStatusIndicatorIcons(
                            status = message.status,
                            messageId = message.id,
                            onRetry = onRetry,
                            tint = stickerTimeColor,
                            isOnDarkBubble = false
                        )
                    }
                }
            }
        } else if (isMedia && message.mediaUrl != null) {
            // Media messages (Image or Video)
            Box(
                modifier = Modifier
                    .widthIn(min = 160.dp, max = 280.dp)
                    .heightIn(min = 140.dp, max = 260.dp)
                    .clip(bubbleShape)
                    .background(if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0))
                    .clickable { onOpenMedia(message.mediaUrl!!, message.mediaType!!) },
                contentAlignment = Alignment.Center
            ) {
                if (message.mediaType == "IMAGE") {
                    AsyncImage(
                        model = message.mediaUrl,
                        contentDescription = "Atachman imaj",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AsyncImage(
                        model = "https://images.unsplash.com/photo-1550745165-9bc0b252726f?auto=format&fit=crop&w=600&q=80",
                        contentDescription = "Videyo preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color.Black.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = "Jwe videyo",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                // Floating timestamp overlay at bottom right
                Surface(
                    shape = RoundedCornerShape(topStart = 8.dp),
                    color = Color.Black.copy(alpha = 0.60f),
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = Color.White
                        )
                        if (isOut) {
                            MessageStatusIndicatorIcons(
                                status = message.status,
                                messageId = message.id,
                                onRetry = onRetry,
                                tint = Color.White.copy(alpha = 0.9f),
                                isOnDarkBubble = true
                            )
                        }
                    }
                }
            }
        } else if (message.mediaType == "AUDIO") {
            // Voice Note Bubble: 85.dp circular user avatar ONLY (zero background color on bubble),
            // 2.dp progress ring with draggable microphone thumb for forward/backward scrubbing,
            // centered Play/Pause button featuring 70% opacity glass blur effect,
            // and timestamp directly below the avatar bubble.
            var isPlaying by remember(message.id) { mutableStateOf(false) }
            var progress by remember(message.id) { mutableFloatStateOf(0f) }
            var isDragging by remember(message.id) { mutableStateOf(false) }
            val primaryColor = MaterialTheme.colorScheme.primary
            val trackColor = if (isDark) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.16f)
            val resolvedAvatarUrl = senderAvatarUrl.ifBlank {
                "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80"
            }

            LaunchedEffect(isPlaying, isDragging) {
                if (isPlaying && !isDragging) {
                    val totalDurationMs = 18000f
                    val stepMs = 50L
                    while (isPlaying && !isDragging && progress < 1f) {
                        delay(stepMs)
                        progress = (progress + (stepMs / totalDurationMs)).coerceIn(0f, 1f)
                    }
                    if (progress >= 1f && !isDragging) {
                        isPlaying = false
                        progress = 0f
                    }
                }
            }

            val updateProgressFromTouch: (Offset, Float, Float) -> Unit = { touchOffset, widthPx, heightPx ->
                val centerX = widthPx / 2f
                val centerY = heightPx / 2f
                val dx = touchOffset.x - centerX
                val dy = touchOffset.y - centerY
                // Angle in degrees where 0 deg is at 12 o'clock (-90 deg in standard polar coordinates)
                var angleDeg = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                if (angleDeg < 0f) angleDeg += 360f
                progress = (angleDeg / 360f).coerceIn(0f, 1f)
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.wrapContentSize()
            ) {
                Box(
                    modifier = Modifier
                        .size(85.dp)
                        .pointerInput(message.id) {
                            detectDragGestures(
                                onDragStart = { startOffset ->
                                    isDragging = true
                                    updateProgressFromTouch(startOffset, size.width.toFloat(), size.height.toFloat())
                                },
                                onDragEnd = {
                                    isDragging = false
                                },
                                onDragCancel = {
                                    isDragging = false
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    updateProgressFromTouch(change.position, size.width.toFloat(), size.height.toFloat())
                                }
                            )
                        }
                        .pointerInput(message.id) {
                            detectTapGestures { tapOffset ->
                                val centerX = size.width / 2f
                                val centerY = size.height / 2f
                                val dx = tapOffset.x - centerX
                                val dy = tapOffset.y - centerY
                                val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                                val innerBtnRadius = size.width * 0.22f
                                if (dist <= innerBtnRadius) {
                                    if (!isPlaying && progress >= 1f) progress = 0f
                                    isPlaying = !isPlaying
                                } else {
                                    updateProgressFromTouch(tapOffset, size.width.toFloat(), size.height.toFloat())
                                }
                            }
                        }
                        .testTag("voice_avatar_bubble_${message.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    // 1. User Avatar inside the 85.dp circle
                    AsyncImage(
                        model = resolvedAvatarUrl,
                        contentDescription = "Avatar mesaj vokal",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp)
                            .clip(CircleShape)
                    )

                    // 2. 2.dp Progress Ring around the 85.dp avatar
                    Canvas(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val strokeWidthPx = 2.dp.toPx()
                        val diameter = size.minDimension - strokeWidthPx
                        val topLeftOffset = Offset(strokeWidthPx / 2f, strokeWidthPx / 2f)
                        val arcSize = Size(diameter, diameter)

                        // Subtle background ring track (2.dp)
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeftOffset,
                            size = arcSize,
                            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                        )

                        // Active progress arc (2.dp thickness)
                        drawArc(
                            color = primaryColor,
                            startAngle = -90f,
                            sweepAngle = (progress * 360f).coerceIn(0f, 360f),
                            useCenter = false,
                            topLeft = topLeftOffset,
                            size = arcSize,
                            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                        )
                    }

                    // 3. Draggable Small Microphone Icon Thumb along the 2.dp ring
                    val angleRad = Math.toRadians((progress * 360.0) - 90.0)
                    val ringRadiusDp = 41.5f
                    val micOffsetX = (kotlin.math.cos(angleRad) * ringRadiusDp).dp
                    val micOffsetY = (kotlin.math.sin(angleRad) * ringRadiusDp).dp

                    Box(
                        modifier = Modifier
                            .offset(x = micOffsetX, y = micOffsetY)
                            .size(16.dp)
                            .background(primaryColor, CircleShape)
                            .border(1.dp, Color.White, CircleShape)
                            .testTag("voice_seek_mic_thumb_${message.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Glise pou avanse oswa fè bak",
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    }

                    // 4. Centered Play/Pause button with 70% opacity glass blur effect
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (!isPlaying && progress >= 1f) progress = 0f
                                isPlaying = !isPlaying
                            }
                            .testTag("voice_play_pause_btn_${message.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        // Glass blur backdrop at 70% opacity
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(0.70f)
                                .blur(8.dp)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.90f),
                                            Color(0xFFE2E8F0).copy(alpha = 0.75f)
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    color = Color.White.copy(alpha = 0.70f),
                                    shape = CircleShape
                                )
                                .border(
                                    width = 0.8.dp,
                                    color = Color.White.copy(alpha = 0.70f),
                                    shape = CircleShape
                                )
                        )
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Poz nòt vwa" else "Jwe nòt vwa",
                            tint = Color(0xFF0F172A),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                // 5. Timestamp directly below the 85.dp voice avatar bubble
                val voiceTimeColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.testTag("voice_timestamp_${message.id}")
                ) {
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = voiceTimeColor
                    )
                    if (isOut) {
                        MessageStatusIndicatorIcons(
                            status = message.status,
                            messageId = message.id,
                            onRetry = onRetry,
                            tint = voiceTimeColor,
                            isOnDarkBubble = false
                        )
                    }
                }
            }
        } else {
            // Text or Document Bubbles
            Surface(
                shape = bubbleShape,
                color = bubbleBg,
                border = bubbleBorder,
                shadowElevation = shadowElevation,
                modifier = Modifier
                    .wrapContentSize()
                    .widthIn(min = 44.dp, max = 320.dp)
            ) {
                if (message.mediaType == "DOCUMENT") {
                    val parts = remember(message.text) { message.text.split("|") }
                    val docName = parts.getOrNull(0)?.ifBlank { "Dokiman" } ?: "Dokiman"
                    val docSize = parts.getOrNull(1) ?: ""
                    val docMime = parts.getOrNull(2) ?: ""
                    val docExt = remember(docName) {
                        when {
                            docName.endsWith(".pdf", ignoreCase = true) -> "PDF"
                            docName.endsWith(".doc", ignoreCase = true) || docName.endsWith(".docx", ignoreCase = true) -> "DOC"
                            docName.endsWith(".xls", ignoreCase = true) || docName.endsWith(".xlsx", ignoreCase = true) -> "XLS"
                            docName.endsWith(".zip", ignoreCase = true) -> "ZIP"
                            else -> "FILE"
                        }
                    }
                    val subtitle = listOf(docSize, docExt).filter { it.isNotBlank() }.joinToString(" • ")

                    Column(
                        modifier = Modifier
                            .wrapContentSize()
                            .padding(horizontal = 9.dp, vertical = 7.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (!message.mediaUrl.isNullOrBlank()) {
                                        try {
                                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                                                setDataAndType(Uri.parse(message.mediaUrl), docMime.ifBlank { "*/*" })
                                                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                            Toast.makeText(context, "Ouvri dokiman: $docName", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        Toast.makeText(context, "Ouvri dokiman: $docName", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .background(
                                    if (isOut) Color.White.copy(alpha = 0.15f) else if (isDark) Color(0xFF0F172A) else Color(0xFFF1F5F9),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        when (docExt) {
                                            "PDF" -> Color(0xFFE53935)
                                            "DOC" -> Color(0xFF1E88E5)
                                            "XLS" -> Color(0xFF43A047)
                                            else -> Color(0xFF7E57C2)
                                        },
                                        RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = docExt,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = docName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    ),
                                    color = textColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = subtitle.ifBlank { "Dokiman atache" },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = timeColor
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = timeColor
                            )
                            if (isOut) {
                                MessageStatusIndicatorIcons(
                                    status = message.status,
                                    messageId = message.id,
                                    onRetry = onRetry,
                                    tint = statusIconTint,
                                    isOnDarkBubble = true
                                )
                            }
                        }
                    }
                } else if (message.mediaType == "LOCATION") {
                    val parts = remember(message.text) { message.text.split("|") }
                    val placeName = parts.getOrNull(0)?.ifBlank { "Lokalizasyon an dirèk" } ?: "Lokalizasyon an dirèk"
                    val address = parts.getOrNull(1) ?: ""
                    val lat = parts.getOrNull(2) ?: ""
                    val lng = parts.getOrNull(3) ?: ""
                    val mapsUrl = message.mediaUrl ?: "https://maps.google.com/?q=$lat,$lng"

                    Column(
                        modifier = Modifier
                            .wrapContentSize()
                            .widthIn(min = 220.dp, max = 290.dp)
                            .clickable {
                                try {
                                    val mapIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(mapsUrl))
                                    context.startActivity(mapIntent)
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Lokalizasyon: $placeName", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .padding(8.dp)
                    ) {
                        // Map graphic header preview
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = if (isDark) listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                                        else listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color(0xFF25D366), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Kat",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Lokalizasyon an dirèk",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = if (isDark) Color.White else Color(0xFF0F172A)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = placeName,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (address.isNotBlank()) {
                            Text(
                                text = address,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = timeColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Gade sou kat ↗",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = if (isOut) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.primary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = formattedTime,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = timeColor
                                )
                                if (isOut) {
                                    MessageStatusIndicatorIcons(
                                        status = message.status,
                                        messageId = message.id,
                                        onRetry = onRetry,
                                        tint = statusIconTint,
                                        isOnDarkBubble = true
                                    )
                                }
                            }
                        }
                    }
                } else if (message.mediaType == "CONTACT") {
                    val parts = remember(message.text) { message.text.split("|") }
                    val contactName = parts.getOrNull(0)?.ifBlank { "Kontak" } ?: "Kontak"
                    val contactPhone = parts.getOrNull(1) ?: (message.mediaUrl?.removePrefix("tel:") ?: "")

                    Column(
                        modifier = Modifier
                            .wrapContentSize()
                            .widthIn(min = 210.dp, max = 280.dp)
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onOpenContactChat?.invoke(contactName, contactPhone)
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        if (isOut) Color.White.copy(alpha = 0.25f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Kontak",
                                    tint = if (isOut) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = contactName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = textColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = contactPhone.ifBlank { "Nimewo enkoni" },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = timeColor
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 6.dp),
                            color = if (isOut) Color.White.copy(alpha = 0.2f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            thickness = 0.5.dp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isOut) Color.White.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                    modifier = Modifier.clickable {
                                        try {
                                            val dialIntent = android.content.Intent(android.content.Intent.ACTION_DIAL, Uri.parse("tel:$contactPhone"))
                                            context.startActivity(dialIntent)
                                        } catch (_: Exception) {
                                            Toast.makeText(context, "Rele $contactPhone", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Call,
                                            contentDescription = "Rele",
                                            tint = if (isOut) Color.White else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Rele",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            ),
                                            color = if (isOut) Color.White else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isOut) Color.White.copy(alpha = 0.25f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    modifier = Modifier
                                        .testTag("contact_message_button_${message.id}")
                                        .clickable {
                                            if (onOpenContactChat != null) {
                                                onOpenContactChat(contactName, contactPhone)
                                            } else {
                                                try {
                                                    val smsIntent = android.content.Intent(android.content.Intent.ACTION_SENDTO, Uri.parse("smsto:$contactPhone"))
                                                    context.startActivity(smsIntent)
                                                } catch (_: Exception) {
                                                    Toast.makeText(context, "Voye mesaj bay $contactName", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Chat,
                                            contentDescription = "Mesaj",
                                            tint = if (isOut) Color.White else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Mesaj",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            ),
                                            color = if (isOut) Color.White else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = formattedTime,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = timeColor
                                )
                                if (isOut) {
                                    MessageStatusIndicatorIcons(
                                        status = message.status,
                                        messageId = message.id,
                                        onRetry = onRetry,
                                        tint = statusIconTint,
                                        isOnDarkBubble = true
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Regular Text Message with Telegram/WhatsApp style seamless timestamp on the same line:
                    // Eliminates any empty line or gap inside the message bubble for both incoming and outgoing
                    ChatBubbleTextWithTimestamp(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 16.sp,
                            lineHeight = 21.5.sp
                        ),
                        color = textColor,
                        timeContent = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(bottom = 1.dp)
                            ) {
                                Text(
                                    text = formattedTime,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = timeColor
                                )
                                if (isOut) {
                                    MessageStatusIndicatorIcons(
                                        status = message.status,
                                        messageId = message.id,
                                        onRetry = onRetry,
                                        tint = statusIconTint,
                                        isOnDarkBubble = true
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .wrapContentSize()
                            .padding(start = 12.dp, end = 12.dp, top = 7.dp, bottom = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageStatusIndicatorIcons(
    status: MessageStatus?,
    onRetry: () -> Unit,
    tint: Color = Color.Unspecified,
    messageId: String = "",
    isOnDarkBubble: Boolean = true
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val defaultIconTint = if (tint != Color.Unspecified) tint else Color(0xFF9CA3AF)
    // Vibrant Read Receipt Double-Check color: bright cyan on dark/indigo bubbles, rich sky-blue on light cream wallpaper
    val readColor = if (isOnDarkBubble || isDarkTheme) {
        Color(0xFF67E8F9)
    } else {
        Color(0xFF0284C7)
    }
    val tagSuffix = if (messageId.isNotEmpty()) "_$messageId" else ""

    when (status) {
        MessageStatus.SENDING -> {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = "Ap voye...",
                tint = defaultIconTint,
                modifier = Modifier
                    .size(11.dp)
                    .testTag("sending_status_icon$tagSuffix")
            )
        }
        MessageStatus.SENT -> {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Voye",
                tint = defaultIconTint,
                modifier = Modifier
                    .size(12.dp)
                    .testTag("sent_single_check$tagSuffix")
            )
        }
        MessageStatus.DELIVERED -> {
            Icon(
                imageVector = Icons.Default.DoneAll,
                contentDescription = "Distribye",
                tint = defaultIconTint,
                modifier = Modifier
                    .size(13.dp)
                    .testTag("delivered_double_check$tagSuffix")
            )
        }
        MessageStatus.READ -> {
            Icon(
                imageVector = Icons.Default.DoneAll,
                contentDescription = "Li (Seen)",
                tint = readColor,
                modifier = Modifier
                    .size(13.dp)
                    .testTag("read_receipt_double_check$tagSuffix")
            )
        }
        MessageStatus.FAILED -> {
            IconButton(
                onClick = onRetry,
                modifier = Modifier
                    .size(14.dp)
                    .testTag("failed_retry_button$tagSuffix")
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = "Echwe",
                    tint = GwowRose,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
        null -> {}
    }
}




@Composable
fun AddContactScreen(
    onBack: () -> Unit,
    onContactSaved: (User) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var avatarUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80") }

    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retounen")
            }
            Text(
                text = "Anrejistre Nouvo Kontak",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (name.isNotBlank() && username.isNotBlank()) {
                        val newUser = User(
                            id = "user_${System.currentTimeMillis()}",
                            name = name.trim(),
                            username = username.trim().removePrefix("@"),
                            avatarUrl = avatarUrl,
                            bio = "Nouvo kontak GwowApp"
                        )
                        onContactSaved(newUser)
                        onBack()
                    }
                },
                enabled = name.isNotBlank() && username.isNotBlank(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text("Anrejistre", style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(90.dp)
                .align(Alignment.CenterHorizontally)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Non konplè kontak la") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Non itilizatè (@username)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Nimewo telefòn (opsyonèl)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun GroupMemberSelectionScreen(
    contacts: List<User>,
    selectedUserIds: Set<String>,
    onToggleSelectUser: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retounen")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kreye Nouvo Gwoup",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${selectedUserIds.size} manm chwazi",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Button(
                    onClick = onNext,
                    enabled = selectedUserIds.isNotEmpty(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Swivan", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(contacts) { contact ->
                val isSelected = selectedUserIds.contains(contact.id)
                Surface(
                    onClick = { onToggleSelectUser(contact.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AsyncImage(
                            model = contact.avatarUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = contact.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "@${contact.username}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Chwazi",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GroupFinalizeScreen(
    selectedUserIds: Set<String>,
    allUsers: List<User>,
    onBack: () -> Unit,
    onGroupCreated: (name: String, desc: String, members: List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    var groupName by remember { mutableStateOf("") }
    var groupDesc by remember { mutableStateOf("") }
    val selectedMembers = allUsers.filter { selectedUserIds.contains(it.id) }

    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retounen")
            }
            Text(
                text = "Detay Gwoup la",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (groupName.isNotBlank()) {
                        onGroupCreated(groupName.trim(), groupDesc.trim(), selectedUserIds.toList())
                    }
                },
                enabled = groupName.isNotBlank(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text("Kreye", style = MaterialTheme.typography.labelMedium)
            }
        }

        Box(
            modifier = Modifier
                .size(90.dp)
                .align(Alignment.CenterHorizontally)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Groups,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(44.dp)
            )
        }

        OutlinedTextField(
            value = groupName,
            onValueChange = { groupName = it },
            label = { Text("Non Gwoup la (pa egz. Dev Team)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = groupDesc,
            onValueChange = { groupDesc = it },
            label = { Text("Deskripsyon gwoup la...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
        )

        Text(
            text = "Manm yo chwazi (${selectedMembers.size})",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(selectedMembers) { member ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.height(36.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AsyncImage(
                            model = member.avatarUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = member.name,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedUserProfileBottomSheet(
    user: User,
    onDismiss: () -> Unit,
    onOpenProfileDetails: (User) -> Unit,
    onStartChat: (User) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isFollowingLocal by remember { mutableStateOf(user.isFollowing) }
    var viewingAvatarFull by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 4.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 36.dp)
        ) {
            // 1. Gorgeous Banner / Cover Image with Gradient Scrim
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=900&q=80",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                            )
                        )
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(32.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // 2. Overlapping Avatar & Identity Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .offset(y = (-46.dp))
                        .clip(CircleShape)
                        .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable { viewingAvatarFull = true },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = user.avatarUrl,
                        contentDescription = user.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height((-32.dp)))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (user.isVerified) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verifye",
                            tint = GwowCyanAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = "@${user.username}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )

                if (user.bio.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = user.bio,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Stats Row
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileStatItem(label = "Aboné", count = "${user.followersCount}")
                        ProfileStatItem(label = "Ap Suiv", count = "${user.followingCount}")
                        ProfileStatItem(label = "Pòs", count = "24")
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 4. Ultra-Pro Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            Toast.makeText(context, "Rele an dirèk nan vwa ak ${user.name} ap konekte...", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GwowEmerald),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Rele", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    }

                    Button(
                        onClick = {
                            onDismiss()
                            onStartChat(user)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mesaj", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            Toast.makeText(context, "Lyen pwofil ${user.name} kopye nan papye a!", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pataje", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenProfileDetails(user)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Wè Pwofil Konplè", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            isFollowingLocal = !isFollowingLocal
                            val statusText = if (isFollowingLocal) "Kounye a ou ap swiv ${user.name}" else "Ou pa swiv ${user.name} ankò"
                            Toast.makeText(context, statusText, Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFollowingLocal) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFFF1E8A)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text(
                            text = if (isFollowingLocal) "Ap Swiv" else "Swiv",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isFollowingLocal) MaterialTheme.colorScheme.onSurfaceVariant else Color.White
                        )
                    }
                }
            }
        }
    }

    // Fullscreen Avatar Gallery Preview Dialog
    if (viewingAvatarFull) {
        Dialog(
            onDismissRequest = { viewingAvatarFull = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.95f))
                    .clickable { viewingAvatarFull = false },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = user.avatarUrl,
                    contentDescription = user.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
                IconButton(
                    onClick = { viewingAvatarFull = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStatItem(label: String, count: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SegmentedStoryRing(
    segmentCount: Int,
    isAllViewed: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val totalSegments = segmentCount.coerceAtLeast(1)
        val sweepAngleTotal = 360f
        val gapAngle = if (totalSegments > 1) 6f else 0f
        val availableSweep = sweepAngleTotal - (gapAngle * totalSegments)
        val segmentSweep = (availableSweep / totalSegments).coerceAtLeast(5f)
        
        var startAngle = -90f
        for (i in 0 until totalSegments) {
            drawArc(
                brush = if (isAllViewed) {
                    Brush.sweepGradient(listOf(Color.Gray.copy(alpha = 0.5f), Color.DarkGray))
                } else {
                    Brush.sweepGradient(listOf(GwowIndigoPrimary, GwowCyanAccent, GwowEmerald))
                },
                startAngle = startAngle,
                sweepAngle = segmentSweep,
                useCenter = false,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )
            startAngle += segmentSweep + gapAngle
        }
    }
}
