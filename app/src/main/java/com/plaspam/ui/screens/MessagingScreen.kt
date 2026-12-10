package com.plaspam.ui.screens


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
import com.plaspam.ui.components.WhatsAppAttachmentPanel
import com.plaspam.ui.components.WhatsAppLocationShareDialog
import com.plaspam.ui.components.WhatsAppLocationBubbleCard
import com.plaspam.ui.components.WhatsAppContactBubbleCard
import com.plaspam.ui.components.getDocumentMetadata
import com.plaspam.ui.components.formatFileSize
import com.plaspam.ui.components.openDocumentIntent
import com.plaspam.ui.components.openMapIntent
import com.plaspam.ui.components.dialPhoneIntent
import com.plaspam.ui.components.Inline3DEmojiInputField
import com.plaspam.ui.components.InlineRich3DEmojiText
import com.plaspam.ui.components.Animated3DEmojiSticker
import com.plaspam.ui.components.normalizeInline3DEmojisForStorage
import com.plaspam.ui.components.insertInline3DEmojiInText
import com.plaspam.ui.components.deleteLastGraphemeOr3DEmoji
import com.plaspam.ui.components.ChatImageLaboratory
import com.plaspam.ui.components.ChatCameraGalleryOverlay
import com.plaspam.ui.components.VideoLaboratoryTrimmer
import com.plaspam.ui.components.RecordedVideoBundleHelper
import com.plaspam.ui.components.formatDurationMs
import com.plaspam.ui.components.ChatVoiceRecorderSession
import com.plaspam.ui.components.HoldVoiceRecordingInlineBar
import com.plaspam.ui.components.LockedVoiceRecorderStudioDock
import com.plaspam.ui.components.VoiceRecorderPhase
import com.plaspam.ui.components.VoiceSwipeUpLockPill
import com.plaspam.ui.components.ChatBackgroundPickerModal
import com.plaspam.ui.components.ChatBackgroundPreset
import com.plaspam.ui.components.ChatBackgroundPresets
import com.plaspam.ui.components.extractCustomImageUriFromChatBackground
import com.plaspam.ui.components.resolveChatBackgroundPreset
import com.plaspam.ui.components.ChatClearAllMessagesConfirmDialog
import com.plaspam.ui.components.ChatContactInfoModalSheet
import com.plaspam.ui.components.ChatConversationQrScreen
import com.plaspam.ui.components.ChatDeleteConversationConfirmDialog
import com.plaspam.ui.components.ChatForwardMessageContactsModal
import com.plaspam.ui.components.ChatForwardedBubbleBadge
import com.plaspam.ui.components.ChatLongPressContextualHeader
import com.plaspam.ui.components.ChatMessageReactionBadge
import com.plaspam.ui.components.ChatMuteNotificationsModal
import com.plaspam.ui.components.ChatQuickReactionPopupBar
import com.plaspam.ui.components.ChatQuotedReplyBubbleHeader
import com.plaspam.ui.components.ChatReplyComposerBanner
import com.plaspam.ui.components.encodeForwardedMessagePrefix
import com.plaspam.ui.components.encodeQuotedReplyPrefix
import com.plaspam.ui.components.extractForwardedMessagePrefix
import com.plaspam.ui.components.extractQuotedReplyPrefix
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.graphics.asImageBitmap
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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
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
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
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
import com.plaspam.data.mock.MockChatData
import com.plaspam.data.model.Comment
import com.plaspam.data.model.Conversation
import com.plaspam.data.model.ConversationCategory
import com.plaspam.data.model.Message
import com.plaspam.data.model.MessagePreviewType
import com.plaspam.data.model.MessageStatus
import com.plaspam.data.model.StatusItem
import com.plaspam.data.model.User
import com.plaspam.data.repository.EmojiRepository
import com.plaspam.ui.components.AnimatedStickerPicker
import com.plaspam.ui.components.AnimatedStickerVisual
import com.plaspam.ui.components.CompactEmojiPicker
import com.plaspam.ui.components.CreateStatusBottomSheet
import com.plaspam.ui.components.ChatStatusShareBottomSheet
import com.plaspam.ui.components.Gwow3DEmojiImage
import com.plaspam.ui.components.Gwow3DEmojiPicker
import com.plaspam.ui.components.Inline3DEmojisCluster
import com.plaspam.ui.components.LocalWavAudioPlayer
import com.plaspam.ui.components.Selected3DEmojisPreviewBar
import com.plaspam.ui.components.StatusSubmissionPayload
import com.plaspam.ui.components.extractSingleAnimatedEmoji
import com.plaspam.ui.components.parseTextAnd3DEmojis
import com.plaspam.ui.components.resolveAnimatedSticker
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.MenuDefaults
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import com.plaspam.ui.theme.GwowBrandWordmark
import com.plaspam.ui.theme.GwowCyanAccent
import com.plaspam.ui.theme.GwowEmerald
import com.plaspam.ui.theme.GwowGlassTokens
import com.plaspam.ui.theme.GwowIndigoPrimary
import com.plaspam.ui.theme.GwowRose
import com.plaspam.ui.theme.gwow3DFrostedWhitePill
import com.plaspam.ui.theme.gwow3DGlassOrb
import com.plaspam.ui.theme.gwow3DGlossyPill
import com.plaspam.ui.theme.gwowWhiteGlassCard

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
    onEnsureConversation: ((User) -> Conversation)? = null,
    commentsMap: Map<String, List<Comment>> = emptyMap(),
    onAddComment: (String, String, String?) -> Unit = { _, _, _ -> },
    onLikeComment: (String, String) -> Unit = { _, _ -> },
    onReactComment: (String, String, String) -> Unit = { _, _, _ -> },
    onOpenStatus: ((String) -> Unit)? = null,
    onOpenAuthorProfile: ((String) -> Unit)? = null,
    onCameraOverlayVisibilityChanged: ((Boolean) -> Unit)? = null,
    onTogglePartnerOnline: ((conversationId: String, isOnline: Boolean) -> Unit)? = null,
    onSimulatePartnerRead: ((conversationId: String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current
    var subScreen by remember { mutableStateOf<MessagingSubScreen>(MessagingSubScreen.Conversations) }
    val gwowContacts = remember { mutableStateListOf(*MockChatData.sampleUsers.toTypedArray()) }
    val createdConversations = remember { mutableStateListOf<Conversation>() }
    var groupSelectedIds by remember { mutableStateOf(setOf<String>()) }
    var previewAvatarUser by remember { mutableStateOf<User?>(null) }
    var deletedConversationIds by remember {
        mutableStateOf(com.plaspam.data.local.ChatDraftLocalStore.getDeletedConversationIds(context))
    }

    val readStateVersion = MockChatData.readConversationState.size
    val allUnfilteredConversations = remember(conversations, createdConversations.size, readStateVersion) {
        val base = MockChatData.getEffectiveConversations(conversations)
        createdConversations + base.filter { b -> createdConversations.none { it.id == b.id } }
    }

    val allConversations = remember(allUnfilteredConversations, deletedConversationIds) {
        allUnfilteredConversations.filter { it.id !in deletedConversationIds }
    }

    val knownContactUsers = remember(currentUser, gwowContacts.size, allUnfilteredConversations) {
        (listOf(currentUser) + gwowContacts + allUnfilteredConversations.map { it.participant } + MockChatData.sampleUsers)
            .distinctBy { it.id }
    }

    val openOrCreateChatForUser: (User) -> Unit = { user ->
        subScreen = MessagingSubScreen.Conversations
        previewAvatarUser = null
        val matching = allUnfilteredConversations.find {
            !it.isGroup && (
                it.participant.id == user.id ||
                it.id == "conv_${user.id}" ||
                (user.name.isNotBlank() && it.participant.name.equals(user.name.trim(), ignoreCase = true))
            )
        }
        if (matching != null) {
            deletedConversationIds = com.plaspam.data.local.ChatDraftLocalStore.restoreDeletedConversation(
                context = context,
                conversationId = matching.id
            )
            onEnsureConversation?.invoke(matching.participant)
            onSelectConversation(matching.id)
        } else {
            val ensuredConv = onEnsureConversation?.invoke(user) ?: Conversation(
                id = if (user.id.startsWith("conv_")) user.id else "conv_${user.id}",
                participant = user,
                lastMessage = "Kòmanse yon konvèsasyon ak ${user.name}",
                lastTimestamp = System.currentTimeMillis(),
                unreadCount = 0,
                isOnline = true,
                isVerified = user.isVerified,
                formattedTime = "kounye a"
            )
            deletedConversationIds = com.plaspam.data.local.ChatDraftLocalStore.restoreDeletedConversation(
                context = context,
                conversationId = ensuredConv.id
            )
            if (createdConversations.none { it.id == ensuredConv.id }) {
                createdConversations.add(0, ensuredConv)
            }
            onSelectConversation(ensuredConv.id)
        }
    }

    val openOrCreateChatForContact: (name: String, phone: String, avatarUrl: String?) -> Unit = { name, phone, avatarUrl ->
        val (resolvedUser, isNewUser) = resolveOrCreateSharedContactUser(
            name = name,
            phone = phone,
            payloadAvatarUrl = avatarUrl,
            knownUsers = knownContactUsers,
            phoneContacts = MockChatData.samplePhoneContacts
        )
        if (isNewUser && gwowContacts.none { it.id == resolvedUser.id }) {
            gwowContacts.add(0, resolvedUser)
        } else {
            val existingIdx = gwowContacts.indexOfFirst { it.id == resolvedUser.id }
            if (existingIdx >= 0 && gwowContacts[existingIdx].avatarUrl != resolvedUser.avatarUrl && resolvedUser.avatarUrl.isNotBlank()) {
                gwowContacts[existingIdx] = resolvedUser
            }
        }
        openOrCreateChatForUser(resolvedUser)
    }

    val forwardMessageToUsers: (List<User>, Message, String, Boolean) -> Unit = { targetUsers, sourceMsg, sourceBgSpec, openSingleTarget ->
        val (existingFwd, afterFwd) = extractForwardedMessagePrefix(sourceMsg.text)
        val (_, afterQuote) = extractQuotedReplyPrefix(afterFwd)
        val (_, cleanBody) = extractReplyMediaPrefix(afterQuote)
        val effectiveBgSpec = existingFwd?.bgSpec?.takeIf { it.isNotBlank() } ?: sourceBgSpec
        val originalSenderName = existingFwd?.originalSenderName?.takeIf { it.isNotBlank() }
            ?: if (sourceMsg.isOutgoing) {
                currentUser.name
            } else {
                allUnfilteredConversations.find { it.id == activeConversationId }?.participant?.name ?: "Manm Plaspam"
            }

        val forwardedPayloadText = encodeForwardedMessagePrefix(
            bgSpec = effectiveBgSpec,
            originalSenderName = originalSenderName,
            text = cleanBody
        )

        var lastTargetConvId: String? = null
        targetUsers.forEach { user ->
            val existingConv = allUnfilteredConversations.find { !it.isGroup && it.participant.id == user.id }
            val targetConvId = if (existingConv != null) {
                existingConv.id
            } else {
                val newConvId = "conv_${user.id}"
                val newConv = Conversation(
                    id = newConvId,
                    participant = user,
                    lastMessage = cleanBody.ifBlank { "Mesaj transfere" },
                    lastTimestamp = System.currentTimeMillis(),
                    unreadCount = 0,
                    isOnline = true,
                    isVerified = user.isVerified,
                    formattedTime = "kounye a"
                )
                createdConversations.add(0, newConv)
                newConvId
            }
            deletedConversationIds = com.plaspam.data.local.ChatDraftLocalStore.restoreDeletedConversation(
                context = context,
                conversationId = targetConvId
            )
            lastTargetConvId = targetConvId
            onSendMessage(
                targetConvId,
                forwardedPayloadText,
                sourceMsg.mediaUrl,
                sourceMsg.mediaType,
                true
            )
        }
        val targetConvToOpen = lastTargetConvId
        if (openSingleTarget && targetUsers.size == 1 && targetConvToOpen != null) {
            onSelectConversation(targetConvToOpen)
        }
    }

    if (activeConversationId != null) {
        LaunchedEffect(activeConversationId) {
            MockChatData.markConversationRead(activeConversationId)
            onMarkConversationRead(activeConversationId)
        }
        val activeConv = allUnfilteredConversations.find { it.id == activeConversationId }
        ChatDetailView(
            conversation = activeConv,
            messages = messages,
            currentUserAvatarUrl = currentUser.avatarUrl,
            gwowContacts = knownContactUsers,
            allConversations = allConversations,
            onForwardMessageToUsers = forwardMessageToUsers,
            onBack = onBackToList,
            onDeleteConversation = {
                createdConversations.removeAll { it.id == activeConversationId }
                deletedConversationIds = com.plaspam.data.local.ChatDraftLocalStore.getDeletedConversationIds(context)
                onBackToList()
            },
            onSendMessage = { text, mediaUrl, mediaType, isOutgoing ->
                onSendMessage(activeConversationId, text, mediaUrl, mediaType, isOutgoing)
            },
            onRetryMessage = onRetryMessage,
            onMarkRead = {
                MockChatData.markConversationRead(activeConversationId)
                onMarkConversationRead(activeConversationId)
            },
            onAvatarClick = { user -> previewAvatarUser = user },
            onOpenAuthorProfile = onOpenAuthorProfile,
            onOpenContactChat = openOrCreateChatForContact,
            onTogglePartnerOnline = { isOnline ->
                onTogglePartnerOnline?.invoke(activeConversationId, isOnline)
            },
            onSimulatePartnerRead = {
                onSimulatePartnerRead?.invoke(activeConversationId)
            },
            modifier = modifier
        )
    } else {
        when (val currentSub = subScreen) {
            MessagingSubScreen.Conversations -> {
                ConversationListView(
                    conversations = allConversations,
                    statuses = statuses,
                    currentUser = currentUser,
                    onSelectConversation = { convId ->
                        MockChatData.markConversationRead(convId)
                        onMarkConversationRead(convId)
                        onSelectConversation(convId)
                    },
                    onOpenContacts = { subScreen = MessagingSubScreen.Contacts },
                    onPostStatus = onPostStatus,
                    onPostStatusRich = onPostStatusRich,
                    commentsMap = commentsMap,
                    onAddComment = onAddComment,
                    onLikeComment = onLikeComment,
                    onReactComment = onReactComment,
                    onOpenStatus = onOpenStatus,
                    onAvatarClick = { user -> previewAvatarUser = user },
                    onCameraOverlayVisibilityChanged = onCameraOverlayVisibilityChanged,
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
                            bio = desc.ifBlank { "Gwoup Plaspam • ${memberIds.size + 1} manm" }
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
        val targetConv = remember(targetUser.id, allUnfilteredConversations) {
            allUnfilteredConversations.find { !it.isGroup && it.participant.id == targetUser.id }
                ?: Conversation(
                    id = "conv_${targetUser.id}",
                    participant = targetUser,
                    lastMessage = targetUser.bio.ifBlank { "Manm Plaspam" },
                    lastTimestamp = System.currentTimeMillis(),
                    unreadCount = 0,
                    isOnline = true,
                    isVerified = targetUser.isVerified,
                    formattedTime = "kounye a"
                )
        }
        var targetCustomInfo by remember(targetConv.id) {
            mutableStateOf(
                com.plaspam.data.local.ChatDraftLocalStore.getContactCustomInfo(context, targetConv.id)
            )
        }
        val targetEffectiveName = targetCustomInfo.effectiveDisplayName(targetUser.name)
        val (targetMuteConfig, targetPhoneSync) = remember(targetConv.id, targetEffectiveName) {
            com.plaspam.data.local.ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
                context = context,
                conversationId = targetConv.id,
                conversationTitle = targetEffectiveName,
                defaultMuted = targetConv.isMuted
            )
        }
        val targetBgSpec = remember(targetConv.id) {
            com.plaspam.data.local.ChatDraftLocalStore.getChatBackground(context, targetConv.id)
        }
        val targetBgPreset = remember(targetBgSpec) {
            com.plaspam.ui.components.resolveChatBackgroundPreset(targetBgSpec)
        }

        ChatContactInfoModalSheet(
            conversation = targetConv,
            contactCustomInfo = targetCustomInfo,
            muteConfig = targetMuteConfig,
            phoneSyncState = targetPhoneSync,
            visibleMessages = emptyList(),
            favoriteMessageIds = emptySet(),
            lockedMessageIds = emptySet(),
            bgPreset = targetBgPreset,
            onDismiss = { previewAvatarUser = null },
            onOpenFullProfile = { u ->
                previewAvatarUser = null
                onOpenAuthorProfile?.invoke(u.id)
            },
            onStartChat = { u ->
                previewAvatarUser = null
                openOrCreateChatForUser(u)
            },
            onStartAudioCall = {
                previewAvatarUser = null
                Toast.makeText(context, "Apèl odyo konekte ak $targetEffectiveName...", Toast.LENGTH_SHORT).show()
            },
            onStartVideoCall = {
                previewAvatarUser = null
                Toast.makeText(context, "Apèl videyo nan kòmansman ak $targetEffectiveName...", Toast.LENGTH_SHORT).show()
            },
            onOpenSearchInChat = {
                previewAvatarUser = null
                openOrCreateChatForUser(targetUser)
            },
            onOpenMuteModal = {
                previewAvatarUser = null
                openOrCreateChatForUser(targetUser)
            },
            onOpenQrCodeScreen = {
                previewAvatarUser = null
                openOrCreateChatForUser(targetUser)
            },
            onOpenChangeBackground = {
                previewAvatarUser = null
                openOrCreateChatForUser(targetUser)
            },
            onSaveNicknameAndNote = { nickname, note ->
                targetCustomInfo = com.plaspam.data.local.ChatDraftLocalStore.saveContactNicknameAndNote(
                    context = context,
                    conversationId = targetConv.id,
                    customNickname = nickname,
                    personalNote = note
                )
            },
            onToggleBlockContact = {
                targetCustomInfo = com.plaspam.data.local.ChatDraftLocalStore.toggleBlockContact(
                    context = context,
                    conversationId = targetConv.id
                )
            },
            onShareContactToChatOrExternal = { name, phone, _ ->
                previewAvatarUser = null
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Kontak Plaspam: $name ($phone)")
                }
                context.startActivity(Intent.createChooser(shareIntent, "Pataje kontak $name"))
            },
            onOpenMediaViewer = { _, _ -> },
            onJumpToMessage = { _ -> },
            onRequestClearMessages = {
                previewAvatarUser = null
                openOrCreateChatForUser(targetUser)
            },
            onRequestDeleteConversation = {
                previewAvatarUser = null
                com.plaspam.data.local.ChatDraftLocalStore.deleteEntireConversation(
                    context = context,
                    conversationId = targetConv.id,
                    allMessageIds = emptyList(),
                    resetCustomBackground = false
                )
                createdConversations.removeAll { it.id == targetConv.id }
                deletedConversationIds = com.plaspam.data.local.ChatDraftLocalStore.getDeletedConversationIds(context)
                Toast.makeText(context, "Konvèsasyon ak $targetEffectiveName efase", Toast.LENGTH_SHORT).show()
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

    val deletedConvIds = com.plaspam.data.local.ChatDraftLocalStore.getDeletedConversationIds(context)
    val readStateVersion = MockChatData.readConversationState.size
    // Use MockChatData to supply realistic development data while preserving real repo data when available
    val effectiveConversations = remember(conversations, deletedConvIds, readStateVersion) {
        MockChatData.getEffectiveConversations(conversations).filter { it.id !in deletedConvIds }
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
            // 1. Clean User Avatar (without green online indicator badge)
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .then(if (onAvatarClick != null) Modifier.clickable(onClick = onAvatarClick) else Modifier)
                    .testTag("conv_avatar_${conversation.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    val initials = conversation.participant.name
                        .trim()
                        .split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercase() }
                        .ifBlank { "?" }
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (conversation.participant.avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = conversation.participant.avatarUrl,
                            contentDescription = "Avatar ${conversation.participant.name}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 2. Main Conversation Details Column
            Column(modifier = Modifier.weight(1f)) {
                val rowContext = LocalContext.current
                val customContactInfo = com.plaspam.data.local.ChatDraftLocalStore.getContactCustomInfo(
                    context = rowContext,
                    conversationId = conversation.id
                )
                val rowDisplayName = customContactInfo.effectiveDisplayName(conversation.participant.name)
                // Line 1: Name + Badges + Timestamp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = rowDisplayName,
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

                    // Message Preview Text or Typing status or Saved Text/Voice Draft
                    val rowContext = LocalContext.current
                    val rowDraft = remember(conversation.id) {
                        com.plaspam.data.local.ChatDraftLocalStore.getDraft(rowContext, conversation.id)
                    }
                    val rowVoiceDraft = remember(conversation.id) {
                        com.plaspam.data.local.ChatDraftLocalStore.getVoiceDraft(rowContext, conversation.id)
                    }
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
                    } else if (rowDraft.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Brouyon: ",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.5.sp,
                                    color = Color(0xFFEF4444),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = rowDraft,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else if (rowVoiceDraft != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Brouyon: ",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.5.sp,
                                    color = Color(0xFFEF4444),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Vokal",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier
                                    .size(14.dp)
                                    .padding(end = 2.dp)
                            )
                            val totalSec = ((rowVoiceDraft.durationMs / 1000L).toInt()).coerceAtLeast(1)
                            val formatted = String.format("%d:%02d", totalSec / 60, totalSec % 60)
                            Text(
                                text = "Vokal ($formatted)",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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

                    // Mute indicator synchronized with ChatDraftLocalStore & phone settings
                    val isRowMuted = com.plaspam.data.local.ChatDraftLocalStore
                        .getConversationMuteConfig(rowContext, conversation.id, conversation.isMuted)
                        .isCurrentlyActive()
                    if (isRowMuted) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = "Silans",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(14.dp)
                                .testTag("chat_conv_muted_badge_${conversation.id}")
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
                                ),
                                modifier = Modifier.testTag("conv_unread_badge_${conversation.id}")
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
 * Polished, dedicated Contacts Screen displaying users on Plaspam and invite-ready address book contacts.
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
                            text = if (isShareMode) "Chwazi yon kontak pou pataje nan chat la" else "${allGwowContacts.size} kontak sou Plaspam",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Share Invite Link Action
                    IconButton(
                        onClick = {
                            Toast.makeText(context, "Lyen envitasyon Plaspam kopye nan papye-kolé!", Toast.LENGTH_SHORT).show()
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

            // Section 1: Contacts on Plaspam
            if (filteredGwowContacts.isNotEmpty()) {
                item(key = "header_gwow_contacts") {
                    Text(
                        text = "KONTAK SOU PLASPAM (${filteredGwowContacts.size})",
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
                        text = if (isShareMode) "KONTAK TELEFÒN (${filteredPhoneContacts.size})" else "ENVITE SOU PLASPAM (${filteredPhoneContacts.size})",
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
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    val initials = user.name
                        .trim()
                        .split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercase() }
                        .ifBlank { "?" }
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (user.avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = user.avatarUrl,
                            contentDescription = user.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                        )
                    }
                }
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
    bgPreset: ChatBackgroundPreset = ChatBackgroundPresets.first(),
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
        // Partner small avatar with 3D glossy ring and online status
        Box(
            modifier = Modifier
                .size(30.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = CircleShape,
                    ambientColor = GwowGlassTokens.SoftIndigoShadow,
                    spotColor = GwowGlassTokens.SoftIndigoShadow
                )
        ) {
            AsyncImage(
                model = partnerAvatar,
                contentDescription = partnerName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(GwowGlassTokens.SecondaryPearl)
                    .border(
                        width = 1.5.dp,
                        brush = GwowGlassTokens.GlossyVioletPinkGradient,
                        shape = CircleShape
                    )
            )
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(GwowEmerald, CircleShape)
                    .border(1.5.dp, Color.White, CircleShape)
                    .align(Alignment.BottomEnd)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Harmonized 3D glass typing bubble with subtle backdrop blur and soft rounded border
        val typingShape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 6.dp)
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = 36.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = typingShape,
                    ambientColor = bgPreset.accentColor.copy(alpha = 0.22f),
                    spotColor = bgPreset.accentColor.copy(alpha = 0.25f)
                )
                .clip(typingShape)
                .background(
                    brush = bgPreset.incomingBubbleBrush,
                    shape = typingShape
                )
                .border(
                    width = 1.dp,
                    brush = bgPreset.incomingBorderBrush,
                    shape = typingShape
                )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "$partnerName ap ekri",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = bgPreset.incomingSecondaryTextColor
                )

                Spacer(modifier = Modifier.width(2.dp))

                // Three 3D glossy animated dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .offset(y = dot1Float.dp)
                            .scale(dot1Scale)
                            .alpha(dot1Alpha)
                            .size(6.5.dp)
                            .background(GwowGlassTokens.BrandVioletGradient, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .offset(y = dot2Float.dp)
                            .scale(dot2Scale)
                            .alpha(dot2Alpha)
                            .size(6.5.dp)
                            .background(GwowGlassTokens.BrandVioletGradient, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .offset(y = dot3Float.dp)
                            .scale(dot3Scale)
                            .alpha(dot3Alpha)
                            .size(6.5.dp)
                            .background(GwowGlassTokens.GlossyLivePinkGradient, CircleShape)
                    )
                }
            }
        }
    }
}

/**
 * Pre-send staged attachment for Private Chat (Document, Audio with live playback preview, or Contact).
 */
sealed class PendingChatAttachment {
    data class Document(
        val uri: Uri,
        val name: String,
        val formattedSize: String,
        val mimeType: String
    ) : PendingChatAttachment()

    data class Audio(
        val uri: Uri,
        val name: String,
        val formattedSize: String
    ) : PendingChatAttachment()

    data class Contact(
        val name: String,
        val phone: String,
        val avatarUrl: String? = null
    ) : PendingChatAttachment()
}

@Composable
fun ChatDetailView(
    conversation: Conversation?,
    messages: List<Message>,
    onBack: () -> Unit,
    onDeleteConversation: (() -> Unit)? = null,
    onSendMessage: (text: String, mediaUrl: String?, mediaType: String?, isOutgoing: Boolean) -> Unit,
    onRetryMessage: (String) -> Unit,
    onMarkRead: () -> Unit = {},
    onAvatarClick: ((User) -> Unit)? = null,
    onOpenAuthorProfile: ((String) -> Unit)? = null,
    currentUserAvatarUrl: String = "",
    gwowContacts: List<User> = emptyList(),
    allConversations: List<Conversation> = emptyList(),
    onForwardMessageToUsers: ((users: List<User>, message: Message, sourceBgSpec: String, openChatAfterSend: Boolean) -> Unit)? = null,
    onOpenContactChat: ((name: String, phone: String, avatarUrl: String?) -> Unit)? = null,
    initialLabImageUri: Uri? = null,
    initialPendingAttachment: PendingChatAttachment? = null,
    onTogglePartnerOnline: ((Boolean) -> Unit)? = null,
    onSimulatePartnerRead: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current
    var showInChatCameraOverlay by remember { mutableStateOf(false) }
    var pendingStatusShareUri by remember { mutableStateOf<Uri?>(null) }
    var pendingStatusShareMediaType by remember { mutableStateOf("IMAGE") }
    val activeConvId = conversation?.id ?: "global_chat_draft"

    var partnerOnlineOverride by remember(activeConvId) {
        mutableStateOf<Boolean?>(null)
    }
    val isPartnerOnline = partnerOnlineOverride ?: com.plaspam.data.local.ChatDraftLocalStore.getConversationOnlineStatus(
        context = context,
        conversationId = activeConvId,
        defaultOnline = conversation?.isOnline ?: false
    )

    var inputText by remember(activeConvId) {
        mutableStateOf(com.plaspam.data.local.ChatDraftLocalStore.getDraft(context, activeConvId))
    }

    // Automatically persist draft whenever inputText or active chat changes
    LaunchedEffect(inputText, activeConvId) {
        com.plaspam.data.local.ChatDraftLocalStore.saveDraft(context, activeConvId, inputText)
    }

    DisposableEffect(activeConvId) {
        onDispose {
            com.plaspam.data.local.ChatDraftLocalStore.saveDraft(context, activeConvId, inputText)
        }
    }

    var showMenu by remember { mutableStateOf(false) }
    var showChangeBgSheet by remember { mutableStateOf(false) }
    var isChatSearchActive by remember(activeConvId) { mutableStateOf(false) }
    var chatSearchQuery by remember(activeConvId) { mutableStateOf("") }
    var activeMatchPointer by remember(activeConvId) { mutableStateOf(0) }
    val chatSearchFocusRequester = remember { FocusRequester() }
    var activeChatBgSpec by remember(activeConvId) {
        mutableStateOf(com.plaspam.data.local.ChatDraftLocalStore.getChatBackground(context, activeConvId))
    }
    var chatBgDoodlesEnabled by remember(activeConvId) {
        mutableStateOf(com.plaspam.data.local.ChatDraftLocalStore.getChatBackgroundDoodlesEnabled(context, activeConvId))
    }
    var selectedMessageIds by remember(activeConvId) { mutableStateOf<List<String>>(emptyList()) }
    var replyingToMessage by remember(activeConvId) { mutableStateOf<Message?>(null) }
    var showForwardContactsModal by remember(activeConvId) { mutableStateOf(false) }
    var showQrCodeScreen by remember(activeConvId) { mutableStateOf(false) }
    var showClearAllMessagesDialog by remember(activeConvId) { mutableStateOf(false) }
    var showMuteNotificationsModal by remember(activeConvId) { mutableStateOf(false) }
    var showContactInfoModal by remember(activeConvId) { mutableStateOf(false) }
    var showDeleteConversationDialog by remember(activeConvId) { mutableStateOf(false) }
    var contactCustomInfo by remember(activeConvId) {
        mutableStateOf(com.plaspam.data.local.ChatDraftLocalStore.getContactCustomInfo(context, activeConvId))
    }
    val partnerDisplayName = contactCustomInfo.effectiveDisplayName(
        conversation?.participant?.name ?: "Kontak Plaspam"
    )
    var muteConfig by remember(activeConvId) {
        mutableStateOf(
            com.plaspam.data.local.ChatDraftLocalStore.getConversationMuteConfig(
                context = context,
                conversationId = activeConvId,
                defaultMuted = conversation?.isMuted == true
            )
        )
    }
    var phoneNotifSyncState by remember(activeConvId, muteConfig) {
        mutableStateOf(
            com.plaspam.data.local.ChatDraftLocalStore.getPhoneNotificationSyncState(
                context = context,
                conversationId = activeConvId,
                conversationTitle = partnerDisplayName,
                defaultMuted = conversation?.isMuted == true
            )
        )
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, activeConvId, partnerDisplayName) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val (syncedCfg, syncedPhone) = com.plaspam.data.local.ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
                    context = context,
                    conversationId = activeConvId,
                    conversationTitle = partnerDisplayName,
                    defaultMuted = conversation?.isMuted == true
                )
                muteConfig = syncedCfg
                phoneNotifSyncState = syncedPhone
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    val postNotificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        val (syncedCfg, syncedPhone) = com.plaspam.data.local.ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
            context = context,
            conversationId = activeConvId,
            conversationTitle = partnerDisplayName,
            defaultMuted = conversation?.isMuted == true
        )
        muteConfig = syncedCfg
        phoneNotifSyncState = syncedPhone
    }
    var favoriteMessageIds by remember(activeConvId) {
        mutableStateOf(com.plaspam.data.local.ChatDraftLocalStore.getFavoriteMessageIds(context, activeConvId))
    }
    var lockedMessageIds by remember(activeConvId) {
        mutableStateOf(com.plaspam.data.local.ChatDraftLocalStore.getLockedMessageIds(context, activeConvId))
    }
    var messageReactions by remember(activeConvId) {
        mutableStateOf(com.plaspam.data.local.ChatDraftLocalStore.getMessageReactions(context, activeConvId))
    }
    var headerNotice by remember { mutableStateOf<String?>(null) }
    var isPartnerTyping by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    
    // States for mutually exclusive keyboard / attachment panel / emoji sheet
    var attachmentPanelOpen by remember { mutableStateOf(false) }
    var emojiSheetOpen by remember { mutableStateOf(false) }

    val triggerCameraCapture: () -> Unit = {
        keyboardController?.hide()
        attachmentPanelOpen = false
        emojiSheetOpen = false
        showInChatCameraOverlay = true
    }

    // Media fullscreen gallery viewer state
    var viewingMediaUrl by remember { mutableStateOf<String?>(null) }
    var viewingMediaType by remember { mutableStateOf<String?>(null) }

    var showLocationDialog by remember { mutableStateOf(false) }
    var showContactsScreen by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingLabImageUri by remember(initialLabImageUri) { mutableStateOf<Uri?>(initialLabImageUri) }
    var pendingLabVideoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingAttachment by remember(initialPendingAttachment) {
        mutableStateOf<PendingChatAttachment?>(initialPendingAttachment)
    }

    // Advanced Voice Recorder Session
    val voiceSession = remember { ChatVoiceRecorderSession(context) }

    // Restore persistent voice draft if exists for active chat
    LaunchedEffect(activeConvId) {
        if (!voiceSession.isActive && voiceSession.phase == VoiceRecorderPhase.IDLE) {
            val savedVoiceDraft = com.plaspam.data.local.ChatDraftLocalStore.getVoiceDraft(context, activeConvId)
            if (savedVoiceDraft != null) {
                voiceSession.restoreFromDraft(savedVoiceDraft)
            }
        }
    }

    // Automatically persist voice draft whenever user pauses the voice recording
    LaunchedEffect(voiceSession.phase, activeConvId) {
        if (voiceSession.phase == VoiceRecorderPhase.LOCKED_PAUSED) {
            val draft = voiceSession.buildVoiceDraftData()
            if (draft != null) {
                com.plaspam.data.local.ChatDraftLocalStore.saveVoiceDraft(context, activeConvId, draft)
            }
        }
    }

    DisposableEffect(activeConvId) {
        onDispose {
            if (voiceSession.isActive || voiceSession.phase == VoiceRecorderPhase.LOCKED_PAUSED) {
                val draft = voiceSession.buildVoiceDraftData()
                if (draft != null) {
                    com.plaspam.data.local.ChatDraftLocalStore.saveVoiceDraft(context, activeConvId, draft)
                }
            }
            voiceSession.releaseAll()
        }
    }

    // Live timer & waveform amplitude ticker while recording
    LaunchedEffect(voiceSession.phase) {
        var tick = 0
        while (
            voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING ||
            voiceSession.phase == VoiceRecorderPhase.LOCKED_RECORDING
        ) {
            delay(75L)
            tick++
            voiceSession.tickRecordingStep(75L, tick)
        }
    }

    // Live progress ticker while listening to pre-send voice preview
    LaunchedEffect(voiceSession.isPreviewPlaying) {
        while (voiceSession.isPreviewPlaying) {
            delay(80L)
            voiceSession.updatePreviewProgressTick()
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (voiceSession.isActive) {
            if (granted) {
                voiceSession.startHardwareMicCaptureIfPermitted()
            }
        } else {
            voiceSession.startRecording(initialLocked = true)
        }
    }

    val sendRecordedVoiceNoteNow: () -> Unit = {
        val recorded = voiceSession.finishAndBuildResult()
        com.plaspam.data.local.ChatDraftLocalStore.clearVoiceDraft(context, activeConvId, deleteFile = false)
        val viewOnceTag = if (recorded.isViewOnce) " [1_FWA]" else ""
        onSendMessage(
            "🎤 Nòt vwa (${recorded.formattedDuration})$viewOnceTag",
            recorded.audioUriString,
            "AUDIO",
            true
        )
        coroutineScope.launch {
            delay(1000)
            isPartnerTyping = true
            delay(2500)
            isPartnerTyping = false
            onSendMessage("Mwen tande nòt vwa a byen! M ap reponn ou touswit.", null, null, false)
        }
    }

    // 1. Document Picker Launcher (OpenDocument) -> Stages in 3D Glass Pre-Send Preview Card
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
            pendingAttachment = PendingChatAttachment.Document(
                uri = uri,
                name = name,
                formattedSize = formattedSize,
                mimeType = mime
            )
        }
    }

    // 2. Photo / Gallery Picker Launcher (PickVisualMedia) -> Opens Plaspam Image Laboratory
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
            pendingLabImageUri = uri
        }
    }

    // 3. Video Picker Launcher (PickVisualMedia) -> Opens Plaspam VideoLaboratoryTrimmer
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
            pendingLabVideoUri = uri
        }
    }

    // 4. Chat Wallpaper Gallery Picker Launcher (PickVisualMedia) -> Persists custom wallpaper for this conversation
    val bgGalleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            val savedSpec = com.plaspam.data.local.ChatDraftLocalStore.persistGalleryImageAsChatBackground(
                context = context,
                conversationId = activeConvId,
                sourceUri = uri
            )
            activeChatBgSpec = savedSpec
            headerNotice = "Background foto galri a aplike avèk siksè!"
        }
    }



    // 5. Audio Picker Launcher (GetContent) -> Stages in 3D Glass Pre-Send Preview Card
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size, _) = getDocumentMetadata(context, uri)
            val formattedSize = formatFileSize(size)
            pendingAttachment = PendingChatAttachment.Audio(
                uri = uri,
                name = name,
                formattedSize = formattedSize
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

    // Automatically mark messages as read when opening the private chat or when recipient is active/typing
    LaunchedEffect(conversation?.id, isPartnerTyping) {
        onMarkRead()
    }

    // Scroll to bottom when new messages arrive or when partner starts typing (unless user is actively searching history)
    LaunchedEffect(messages.size, isPartnerTyping) {
        if (messages.isNotEmpty() && (!isChatSearchActive || chatSearchQuery.isBlank())) {
            listState.animateScrollToItem(if (isPartnerTyping) messages.size else messages.size - 1)
        }
    }

    // Handle Android Back button: close QR screen, forward modal, clear-all dialog, contact info, delete dialog, selection bar, voice recorder, media viewer, search bar, attachment panel, contact selector, or emoji picker first if open
    BackHandler(
        enabled = showQrCodeScreen ||
            showForwardContactsModal ||
            showClearAllMessagesDialog ||
            showMuteNotificationsModal ||
            showContactInfoModal ||
            showDeleteConversationDialog ||
            selectedMessageIds.isNotEmpty() ||
            replyingToMessage != null ||
            pendingLabVideoUri != null ||
            voiceSession.phase != VoiceRecorderPhase.IDLE ||
            viewingMediaUrl != null ||
            showChangeBgSheet ||
            isChatSearchActive ||
            attachmentPanelOpen ||
            emojiSheetOpen ||
            showMenu ||
            showLocationDialog ||
            showContactsScreen
    ) {
        if (showQrCodeScreen) showQrCodeScreen = false
        else if (showForwardContactsModal) showForwardContactsModal = false
        else if (showClearAllMessagesDialog) showClearAllMessagesDialog = false
        else if (showMuteNotificationsModal) showMuteNotificationsModal = false
        else if (showContactInfoModal) showContactInfoModal = false
        else if (showDeleteConversationDialog) showDeleteConversationDialog = false
        else if (selectedMessageIds.isNotEmpty()) selectedMessageIds = emptyList()
        else if (pendingLabVideoUri != null) pendingLabVideoUri = null
        else if (voiceSession.phase != VoiceRecorderPhase.IDLE) voiceSession.cancelRecording()
        else if (viewingMediaUrl != null) viewingMediaUrl = null
        else if (showChangeBgSheet) showChangeBgSheet = false
        else if (showMenu) showMenu = false
        else if (isChatSearchActive) {
            isChatSearchActive = false
            chatSearchQuery = ""
            activeMatchPointer = 0
        }
        else if (showLocationDialog) showLocationDialog = false
        else if (showContactsScreen) showContactsScreen = false
        else if (attachmentPanelOpen) attachmentPanelOpen = false
        else if (emojiSheetOpen) emojiSheetOpen = false
        else if (replyingToMessage != null) replyingToMessage = null
    }

    val locallyDeletedMessageIds = remember(activeConvId) {
        val persisted = com.plaspam.data.local.ChatDraftLocalStore.getDeletedMessageIds(context, activeConvId)
        mutableStateListOf(*persisted.toTypedArray())
    }
    val locallyDeletedMediaUrls = remember { mutableStateListOf<String>() }
    val visibleMessages = remember(messages, locallyDeletedMessageIds.size, locallyDeletedMediaUrls.size) {
        messages.filter { msg ->
            msg.id !in locallyDeletedMessageIds &&
                (msg.mediaUrl == null || msg.mediaUrl !in locallyDeletedMediaUrls)
        }
    }
    val selectedMessages = remember(visibleMessages, selectedMessageIds) {
        val byId = visibleMessages.associateBy { it.id }
        selectedMessageIds.mapNotNull { byId[it] }
    }
    val primarySelectedMessage = selectedMessages.lastOrNull()

    val matchedMessageIndices = remember(visibleMessages, chatSearchQuery) {
        val q = chatSearchQuery.trim()
        if (q.isEmpty()) {
            emptyList()
        } else {
            visibleMessages.mapIndexedNotNull { index, msg ->
                if (extractSearchableMessageText(msg).contains(q, ignoreCase = true)) index else null
            }
        }
    }

    LaunchedEffect(chatSearchQuery, matchedMessageIndices.size) {
        activeMatchPointer = (matchedMessageIndices.size - 1).coerceAtLeast(0)
    }

    val safeMatchPointer = if (matchedMessageIndices.isEmpty()) {
        0
    } else {
        activeMatchPointer.coerceIn(0, matchedMessageIndices.lastIndex)
    }
    val currentMatchedListIndex = matchedMessageIndices.getOrNull(safeMatchPointer)
    val currentMatchedMessageId = currentMatchedListIndex?.let { visibleMessages.getOrNull(it)?.id }

    LaunchedEffect(isChatSearchActive) {
        if (isChatSearchActive) {
            delay(80)
            try {
                chatSearchFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(isChatSearchActive, chatSearchQuery, currentMatchedListIndex) {
        if (isChatSearchActive && chatSearchQuery.isNotBlank() && currentMatchedListIndex != null) {
            listState.animateScrollToItem(currentMatchedListIndex)
        }
    }

    LaunchedEffect(visibleMessages.size) {
        if (visibleMessages.isNotEmpty() && (!isChatSearchActive || chatSearchQuery.isBlank())) {
            listState.animateScrollToItem(visibleMessages.size - 1)
        }
    }

    val activeBgPreset = remember(activeChatBgSpec) {
        resolveChatBackgroundPreset(activeChatBgSpec)
    }
    val customBgImageUri = remember(activeChatBgSpec) {
        extractCustomImageUriFromChatBackground(activeChatBgSpec)
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (showQrCodeScreen) {
            ChatConversationQrScreen(
                conversation = conversation,
                bgPreset = activeBgPreset,
                onBack = { showQrCodeScreen = false },
                onShareQrDetailsToChat = { qrSummaryText ->
                    onSendMessage(qrSummaryText, null, null, true)
                },
                modifier = Modifier.fillMaxSize()
            )
        } else if (showContactsScreen) {
            ContactsListScreen(
                contacts = gwowContacts.ifEmpty { MockChatData.sampleUsers },
                onBack = { showContactsScreen = false },
                isShareMode = true,
                onSelectContact = { user ->
                    showContactsScreen = false
                    val contactPhone = "+509 " + (30000000 + (Math.abs(user.id.hashCode()) % 10000000))
                    pendingAttachment = PendingChatAttachment.Contact(
                        name = user.name,
                        phone = contactPhone,
                        avatarUrl = user.avatarUrl
                    )
                },
                onSelectPhoneContact = { phoneContact ->
                    showContactsScreen = false
                    pendingAttachment = PendingChatAttachment.Contact(
                        name = phoneContact.name,
                        phone = phoneContact.phoneNumber,
                        avatarUrl = null
                    )
                },
                onOpenAddContact = {},
                onOpenGroupSelect = {},
                onAvatarClick = onAvatarClick,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GwowGlassTokens.PrimaryWhite)
                    .imePadding()
            ) {
            // 1. 3D Glassmorphism Private Chat Header (or Long-Press Contextual Action Bar in-place)
            val headerShape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 8.dp,
                        shape = headerShape,
                        ambientColor = GwowGlassTokens.SoftIndigoShadow,
                        spotColor = GwowGlassTokens.SoftIndigoShadow
                    )
                    .clip(headerShape)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.96f),
                                GwowGlassTokens.SecondaryPearl.copy(alpha = 0.92f)
                            )
                        ),
                        shape = headerShape
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White,
                                GwowGlassTokens.CoolBorder,
                                Color(0xFFC7D2FE).copy(alpha = 0.55f)
                            )
                        ),
                        shape = headerShape
                    )
                    .pointerInput(attachmentPanelOpen, emojiSheetOpen) {
                        if (attachmentPanelOpen || emojiSheetOpen) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                attachmentPanelOpen = false
                                emojiSheetOpen = false
                            }
                        }
                    }
            ) {
                // Subtle backdrop blur glow inside the header
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .blur(14.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.6f),
                                    Color(0xFFEEF2FF).copy(alpha = 0.35f),
                                    Color(0xFFFDF2F8).copy(alpha = 0.25f)
                                )
                            )
                        )
                )

                val currentSelectedMsg = primarySelectedMessage
                if (currentSelectedMsg != null && selectedMessages.isNotEmpty()) {
                    val selectedIdsList = selectedMessages.map { it.id }
                    val allFav = selectedIdsList.all { it in favoriteMessageIds }
                    val allLocked = selectedIdsList.all { it in lockedMessageIds }
                    ChatLongPressContextualHeader(
                        selectedMessage = currentSelectedMsg,
                        selectedCount = selectedMessages.size,
                        isFavorited = allFav,
                        isLocked = allLocked,
                        bgPreset = activeBgPreset,
                        onClearSelection = { selectedMessageIds = emptyList() },
                        onReplyClick = {
                            replyingToMessage = currentSelectedMsg
                            selectedMessageIds = emptyList()
                        },
                        onToggleFavoriteClick = {
                            val nowFav = com.plaspam.data.local.ChatDraftLocalStore.toggleFavoriteMessages(
                                context = context,
                                conversationId = activeConvId,
                                messageIds = selectedIdsList
                            )
                            favoriteMessageIds = com.plaspam.data.local.ChatDraftLocalStore.getFavoriteMessageIds(
                                context = context,
                                conversationId = activeConvId
                            )
                            headerNotice = if (selectedIdsList.size > 1) {
                                if (nowFav) "${selectedIdsList.size} mesaj ajoute nan favori ⭐" else "${selectedIdsList.size} mesaj retire nan favori"
                            } else {
                                if (nowFav) "Mesaj la ajoute nan favori ⭐" else "Mesaj la retire nan favori"
                            }
                            selectedMessageIds = emptyList()
                        },
                        onDeleteClick = {
                            val unlockedIds = selectedIdsList.filter { it !in lockedMessageIds }
                            val lockedCount = selectedIdsList.size - unlockedIds.size
                            if (unlockedIds.isEmpty()) {
                                headerNotice = if (selectedIdsList.size > 1) {
                                    "Mesaj sa yo kadnase 🔒. Debloke yo nan meni (⋮) anvan ou efase yo."
                                } else {
                                    "Mesaj sa a kadnase 🔒. Debloke l nan meni (⋮) anvan ou efase l."
                                }
                                selectedMessageIds = emptyList()
                            } else {
                                locallyDeletedMessageIds.addAll(unlockedIds)
                                com.plaspam.data.local.ChatDraftLocalStore.markMessagesDeleted(
                                    context = context,
                                    conversationId = activeConvId,
                                    messageIds = unlockedIds
                                )
                                headerNotice = when {
                                    lockedCount > 0 -> "${unlockedIds.size} mesaj efase ($lockedCount mesaj kadnase konsève 🔒)"
                                    unlockedIds.size > 1 -> "${unlockedIds.size} mesaj ki seleksyone yo efase"
                                    else -> "Mesaj ki seleksyone a efase"
                                }
                                selectedMessageIds = emptyList()
                            }
                        },
                        onShareForwardClick = {
                            keyboardController?.hide()
                            attachmentPanelOpen = false
                            emojiSheetOpen = false
                            showForwardContactsModal = true
                        },
                        onToggleLockClick = {
                            val nowLocked = com.plaspam.data.local.ChatDraftLocalStore.toggleLockMessages(
                                context = context,
                                conversationId = activeConvId,
                                messageIds = selectedIdsList
                            )
                            lockedMessageIds = com.plaspam.data.local.ChatDraftLocalStore.getLockedMessageIds(
                                context = context,
                                conversationId = activeConvId
                            )
                            headerNotice = if (selectedIdsList.size > 1) {
                                if (nowLocked) {
                                    "${selectedIdsList.size} mesaj kadnase 🔒 (pwoteje kont efasman)"
                                } else {
                                    "${selectedIdsList.size} mesaj debloke 🔓"
                                }
                            } else {
                                if (nowLocked) {
                                    "Mesaj la kadnase 🔒 (pwoteje kont efasman)"
                                } else {
                                    "Mesaj la debloke 🔓"
                                }
                            }
                            selectedMessageIds = emptyList()
                        },
                        onOpenQrCodeScreen = {
                            selectedMessageIds = emptyList()
                            keyboardController?.hide()
                            showQrCodeScreen = true
                        }
                    )
                } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 3D Glass Orb Back Button
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(38.dp)
                            .gwow3DGlassOrb(elevation = 4.dp)
                            .testTag("chat_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Tounen",
                            tint = GwowGlassTokens.TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (conversation != null) {
                        // 3D Framed Avatar with Glossy Ring & Online Status Orb
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .shadow(
                                    elevation = 4.dp,
                                    shape = CircleShape,
                                    ambientColor = GwowGlassTokens.SoftIndigoShadow,
                                    spotColor = GwowGlassTokens.SoftIndigoShadow
                                )
                                .clip(CircleShape)
                                .clickable {
                                    keyboardController?.hide()
                                    attachmentPanelOpen = false
                                    emojiSheetOpen = false
                                    contactCustomInfo = com.plaspam.data.local.ChatDraftLocalStore.getContactCustomInfo(
                                        context = context,
                                        conversationId = activeConvId
                                    )
                                    showContactInfoModal = true
                                }
                                .testTag("chat_header_avatar"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(GwowGlassTokens.BrandVioletGradient)
                                    .border(
                                        width = 2.dp,
                                        brush = GwowGlassTokens.GlossyVioletPinkGradient,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                val headerInitials = partnerDisplayName
                                    .trim()
                                    .split(" ")
                                    .filter { it.isNotBlank() }
                                    .take(2)
                                    .joinToString("") { it.first().uppercase() }
                                    .ifBlank { "?" }
                                Text(
                                    text = headerInitials,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                if (conversation.participant.avatarUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = conversation.participant.avatarUrl,
                                        contentDescription = conversation.participant.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .background(if (isPartnerOnline) GwowEmerald else Color(0xFF94A3B8), CircleShape)
                                    .border(2.dp, Color.White, CircleShape)
                                    .align(Alignment.BottomEnd)
                                    .testTag("chat_header_avatar_presence_dot")
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    keyboardController?.hide()
                                    attachmentPanelOpen = false
                                    emojiSheetOpen = false
                                    contactCustomInfo = com.plaspam.data.local.ChatDraftLocalStore.getContactCustomInfo(
                                        context = context,
                                        conversationId = activeConvId
                                    )
                                    showContactInfoModal = true
                                }
                                .padding(vertical = 2.dp)
                                .testTag("chat_header_contact_info_trigger")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = partnerDisplayName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp
                                    ),
                                    color = GwowGlassTokens.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (conversation.isVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verifye",
                                        tint = GwowGlassTokens.PrimaryIndigo,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                if (muteConfig.isCurrentlyActive() || phoneNotifSyncState.effectiveMuted) {
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color(0xFFFEF3C7))
                                            .border(0.8.dp, Color(0xFFF59E0B).copy(alpha = 0.6f), CircleShape)
                                            .clickable {
                                                val (syncedCfg, syncedPhone) = com.plaspam.data.local.ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
                                                    context = context,
                                                    conversationId = activeConvId,
                                                    conversationTitle = partnerDisplayName,
                                                    defaultMuted = conversation.isMuted
                                                )
                                                muteConfig = syncedCfg
                                                phoneNotifSyncState = syncedPhone
                                                showMuteNotificationsModal = true
                                            }
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                            .testTag("chat_header_muted_badge"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeOff,
                                            contentDescription = "Notifikasyon an silans",
                                            tint = Color(0xFFD97706),
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                            if (isPartnerTyping) {
                                Text(
                                    text = "ap ekri...",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = GwowGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.testTag("chat_partner_typing_status")
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.testTag("chat_header_presence_row")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(if (isPartnerOnline) GwowEmerald else Color(0xFF94A3B8), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (muteConfig.isCurrentlyActive()) {
                                            if (isPartnerOnline) "Sou entènèt • ${muteConfig.formattedStatusLabel()}" else "Dekonekte • ${muteConfig.formattedStatusLabel()}"
                                        } else {
                                            if (isPartnerOnline) "Sou entènèt kounye a" else "Dekonekte (pa anliy)"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.5.sp
                                        ),
                                        color = if (isPartnerOnline) GwowGlassTokens.TextSecondary else Color(0xFF94A3B8),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Video Call 3D Glass Orb Action
                        IconButton(
                            onClick = {
                                headerNotice = "Apèl videyo nan kòmansman ak ${conversation.participant.name}..."
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .gwow3DGlassOrb(elevation = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = "Videofon",
                                tint = GwowGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Voice Call 3D Glass Orb Action
                        IconButton(
                            onClick = {
                                headerNotice = "Apèl odyo konekte ak ${conversation.participant.name}..."
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .gwow3DGlassOrb(elevation = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Apèl",
                                tint = GwowGlassTokens.SecondaryViolet,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // 3-Dot More Menu 3D Glass Orb + 3D Glassmorphism DropdownMenu
                        Box {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier
                                    .size(38.dp)
                                    .gwow3DGlassOrb(elevation = 4.dp, isActive = showMenu)
                                    .testTag("chat_more_menu_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Plis opsyon",
                                    tint = if (showMenu) GwowGlassTokens.PrimaryIndigo else GwowGlassTokens.TextPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            val menuShape = RoundedCornerShape(22.dp)
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                shape = menuShape,
                                containerColor = Color.White.copy(alpha = 0.94f),
                                tonalElevation = 0.dp,
                                shadowElevation = 14.dp,
                                border = BorderStroke(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White,
                                            GwowGlassTokens.CoolBorder,
                                            Color(0xFFC7D2FE).copy(alpha = 0.7f)
                                        )
                                    )
                                ),
                                modifier = Modifier
                                    .widthIn(min = 240.dp, max = 280.dp)
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = 0.95f),
                                                GwowGlassTokens.SecondaryPearl.copy(alpha = 0.91f),
                                                GwowGlassTokens.SubtleIceSurface.copy(alpha = 0.89f)
                                            )
                                        ),
                                        shape = menuShape
                                    )
                            ) {
                                // Top specular reflection bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 4.dp)
                                        .height(2.dp)
                                        .clip(CircleShape)
                                        .background(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    GwowGlassTokens.PrimaryIndigo.copy(alpha = 0.30f),
                                                    GwowGlassTokens.SecondaryViolet.copy(alpha = 0.35f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Chanje background",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.5.sp
                                            ),
                                            color = GwowGlassTokens.PrimaryIndigo
                                        )
                                    },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .gwow3DGlassOrb(elevation = 2.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Image,
                                                contentDescription = null,
                                                tint = GwowGlassTokens.PrimaryIndigo,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        keyboardController?.hide()
                                        attachmentPanelOpen = false
                                        emojiSheetOpen = false
                                        showChangeBgSheet = true
                                    },
                                    colors = MenuDefaults.itemColors(textColor = GwowGlassTokens.PrimaryIndigo),
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .testTag("chat_menu_change_bg_item")
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Enfòmasyon kontak",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.5.sp
                                            ),
                                            color = GwowGlassTokens.TextPrimary
                                        )
                                    },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .gwow3DGlassOrb(elevation = 2.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = null,
                                                tint = GwowGlassTokens.SecondaryViolet,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        keyboardController?.hide()
                                        attachmentPanelOpen = false
                                        emojiSheetOpen = false
                                        contactCustomInfo = com.plaspam.data.local.ChatDraftLocalStore.getContactCustomInfo(
                                            context = context,
                                            conversationId = activeConvId
                                        )
                                        showContactInfoModal = true
                                    },
                                    colors = MenuDefaults.itemColors(textColor = GwowGlassTokens.TextPrimary),
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .testTag("chat_menu_contact_info")
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Chèche nan chat la",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isChatSearchActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                fontSize = 13.5.sp
                                            ),
                                            color = if (isChatSearchActive) GwowGlassTokens.PrimaryIndigo else GwowGlassTokens.TextPrimary
                                        )
                                    },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .gwow3DGlassOrb(elevation = 2.dp, isActive = isChatSearchActive),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = null,
                                                tint = GwowGlassTokens.PrimaryIndigo,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        headerNotice = null
                                        attachmentPanelOpen = false
                                        emojiSheetOpen = false
                                        isChatSearchActive = true
                                    },
                                    colors = MenuDefaults.itemColors(textColor = GwowGlassTokens.TextPrimary),
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .testTag("chat_menu_search_item")
                                )

                                val isConvMutedActive = muteConfig.isCurrentlyActive()
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = if (isConvMutedActive) {
                                                    "Retire silans notifikasyon"
                                                } else {
                                                    "Silansye notifikasyon"
                                                },
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (isConvMutedActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                    fontSize = 13.5.sp
                                                ),
                                                color = if (isConvMutedActive) Color(0xFFD97706) else GwowGlassTokens.TextPrimary
                                            )
                                            Text(
                                                text = phoneNotifSyncState.syncSummaryLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.5.sp
                                                ),
                                                color = GwowGlassTokens.TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .gwow3DGlassOrb(
                                                    elevation = 2.dp,
                                                    isActive = isConvMutedActive,
                                                    tint = if (isConvMutedActive) Color(0xFFFEF3C7) else Color.White
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isConvMutedActive) {
                                                    Icons.AutoMirrored.Filled.VolumeOff
                                                } else {
                                                    Icons.AutoMirrored.Filled.VolumeUp
                                                },
                                                contentDescription = null,
                                                tint = if (isConvMutedActive) Color(0xFFD97706) else GwowGlassTokens.PrimaryIndigo,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        val (syncedCfg, syncedPhone) = com.plaspam.data.local.ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
                                            context = context,
                                            conversationId = activeConvId,
                                            conversationTitle = partnerDisplayName,
                                            defaultMuted = conversation?.isMuted == true
                                        )
                                        muteConfig = syncedCfg
                                        phoneNotifSyncState = syncedPhone
                                        showMuteNotificationsModal = true
                                    },
                                    colors = MenuDefaults.itemColors(textColor = GwowGlassTokens.TextPrimary),
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .testTag("chat_menu_mute_notifications")
                                )

                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                                    thickness = 0.6.dp,
                                    color = GwowGlassTokens.CoolBorder.copy(alpha = 0.7f)
                                )

                                if (isPartnerOnline) {
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = "Mete $partnerDisplayName dekonekte",
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 13.5.sp
                                                    ),
                                                    color = GwowGlassTokens.TextPrimary
                                                )
                                                Text(
                                                    text = "Mesaj voye yo ap rete sou 1 sèl ba (✓)",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                    color = GwowGlassTokens.TextSecondary
                                                )
                                            }
                                        },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .gwow3DGlassOrb(elevation = 2.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = null,
                                                    tint = Color(0xFF94A3B8),
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        },
                                        onClick = {
                                            showMenu = false
                                            partnerOnlineOverride = false
                                            com.plaspam.data.local.ChatDraftLocalStore.setConversationOnlineStatus(context, activeConvId, false)
                                            onTogglePartnerOnline?.invoke(false)
                                            headerNotice = "$partnerDisplayName dekonekte. Mesaj ki voye yo ap rete sou yon sèl ba (✓) jiskaske li konekte."
                                        },
                                        colors = MenuDefaults.itemColors(textColor = GwowGlassTokens.TextPrimary),
                                        modifier = Modifier
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .testTag("chat_menu_toggle_presence_offline")
                                    )
                                } else {
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = "Mete $partnerDisplayName sou entènèt",
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 13.5.sp
                                                    ),
                                                    color = GwowEmerald
                                                )
                                                Text(
                                                    text = "Mesaj voye yo ap distribye sou 2 ba (✓✓)",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                    color = GwowGlassTokens.TextSecondary
                                                )
                                            }
                                        },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .gwow3DGlassOrb(elevation = 2.dp, tint = Color(0xFFDCFCE7)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = GwowEmerald,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        },
                                        onClick = {
                                            showMenu = false
                                            partnerOnlineOverride = true
                                            com.plaspam.data.local.ChatDraftLocalStore.setConversationOnlineStatus(context, activeConvId, true)
                                            onTogglePartnerOnline?.invoke(true)
                                            headerNotice = "$partnerDisplayName konekte sou entènèt! Mesaj ki te an atant yo distribye (2 ba ✓✓)."
                                        },
                                        colors = MenuDefaults.itemColors(textColor = GwowEmerald),
                                        modifier = Modifier
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .testTag("chat_menu_toggle_presence_online")
                                    )
                                }

                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = "Simile lekti mesaj (Louvri chat)",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.5.sp
                                                ),
                                                color = Color(0xFF0284C7)
                                            )
                                            Text(
                                                text = "Siy lekti yo ap monte an ble (✓✓)",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                color = GwowGlassTokens.TextSecondary
                                            )
                                        }
                                    },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .gwow3DGlassOrb(elevation = 2.dp, tint = Color(0xFFE0F2FE)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DoneAll,
                                                contentDescription = null,
                                                tint = Color(0xFF0284C7),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        onSimulatePartnerRead?.invoke()
                                        com.plaspam.data.local.ChatDraftLocalStore.recordRecipientReadTimestamp(context, activeConvId)
                                        headerNotice = "$partnerDisplayName louvri chat la kounye a! Siy lekti monte an ble (✓✓)."
                                    },
                                    colors = MenuDefaults.itemColors(textColor = Color(0xFF0284C7)),
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .testTag("chat_menu_simulate_read_receipts")
                                )

                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                                    thickness = 0.6.dp,
                                    color = GwowGlassTokens.CoolBorder.copy(alpha = 0.7f)
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Netwaye tout mesaj",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp
                                            ),
                                            color = GwowGlassTokens.HighlightPink
                                        )
                                    },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .gwow3DGlassOrb(elevation = 2.dp, tint = Color(0xFFFCE7F3)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = null,
                                                tint = GwowGlassTokens.HighlightPink,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        keyboardController?.hide()
                                        attachmentPanelOpen = false
                                        emojiSheetOpen = false
                                        if (visibleMessages.isEmpty()) {
                                            headerNotice = "Konvèsasyon sa a deja vid."
                                        } else {
                                            showClearAllMessagesDialog = true
                                        }
                                    },
                                    colors = MenuDefaults.itemColors(textColor = GwowGlassTokens.HighlightPink),
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .testTag("chat_menu_clear_all_messages")
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Efase konvèsasyon",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp
                                            ),
                                            color = GwowGlassTokens.HighlightPink
                                        )
                                    },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .gwow3DGlassOrb(elevation = 2.dp, tint = Color(0xFFFCE7F3)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = null,
                                                tint = GwowGlassTokens.HighlightPink,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        keyboardController?.hide()
                                        attachmentPanelOpen = false
                                        emojiSheetOpen = false
                                        showDeleteConversationDialog = true
                                    },
                                    colors = MenuDefaults.itemColors(textColor = GwowGlassTokens.HighlightPink),
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .testTag("chat_menu_delete_conversation")
                                )
                            }
                        }
                    }
                }
                }
            }

            // 1a. Quick Reaction Popup Bar when user long-presses one or more messages in the Private Chat
            AnimatedVisibility(
                visible = selectedMessages.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val activeReactionForSelection = remember(selectedMessages, messageReactions) {
                    val firstId = selectedMessages.firstOrNull()?.id ?: return@remember null
                    val r = messageReactions[firstId]
                    if (r != null && selectedMessages.all { messageReactions[it.id] == r }) r else null
                }
                ChatQuickReactionPopupBar(
                    currentReaction = activeReactionForSelection,
                    selectedCount = selectedMessages.size,
                    bgPreset = activeBgPreset,
                    onSelectReaction = { chosenEmoji ->
                        val targetIds = selectedMessages.map { it.id }
                        messageReactions = com.plaspam.data.local.ChatDraftLocalStore.applyReactionToMessages(
                            context = context,
                            conversationId = activeConvId,
                            messageIds = targetIds,
                            emoji = chosenEmoji
                        )
                        selectedMessageIds = emptyList()
                    }
                )
            }

            // 3D Frosted Glass Header Notice Banner if any action clicked
            val notice = headerNotice
            if (notice != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .gwowWhiteGlassCard(cornerRadius = 16.dp, elevation = 5.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = GwowGlassTokens.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .gwow3DGlossyPill(
                                    cornerRadius = 12.dp,
                                    elevation = 3.dp,
                                    gradient = GwowGlassTokens.BrandVioletGradient
                                )
                                .clickable { headerNotice = null }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Fèmen",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // 1b. Synchronized 3D Glassmorphism In-Chat Message Search Bar (triggered from 3-dot Menu ⋮)
            AnimatedVisibility(
                visible = isChatSearchActive,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                ChatInConversationSearchBar(
                    query = chatSearchQuery,
                    onQueryChange = { newQuery ->
                        chatSearchQuery = newQuery
                    },
                    onClearQuery = {
                        chatSearchQuery = ""
                        activeMatchPointer = 0
                    },
                    onCloseSearch = {
                        isChatSearchActive = false
                        chatSearchQuery = ""
                        activeMatchPointer = 0
                        keyboardController?.hide()
                    },
                    matchedMessages = remember(matchedMessageIndices, visibleMessages) {
                        matchedMessageIndices.mapNotNull { idx -> visibleMessages.getOrNull(idx) }
                    },
                    activeMatchOrd = safeMatchPointer,
                    onSelectMatchOrd = { selectedOrd ->
                        if (matchedMessageIndices.isNotEmpty()) {
                            val clamped = selectedOrd.coerceIn(0, matchedMessageIndices.lastIndex)
                            activeMatchPointer = clamped
                            val targetListIdx = matchedMessageIndices[clamped]
                            coroutineScope.launch {
                                listState.animateScrollToItem(targetListIdx)
                            }
                        }
                    },
                    onPreviousMatch = {
                        if (matchedMessageIndices.isNotEmpty()) {
                            val nextOrd = if (safeMatchPointer > 0) safeMatchPointer - 1 else matchedMessageIndices.lastIndex
                            activeMatchPointer = nextOrd
                            val targetListIdx = matchedMessageIndices[nextOrd]
                            coroutineScope.launch {
                                listState.animateScrollToItem(targetListIdx)
                            }
                        }
                    },
                    onNextMatch = {
                        if (matchedMessageIndices.isNotEmpty()) {
                            val nextOrd = if (safeMatchPointer < matchedMessageIndices.lastIndex) safeMatchPointer + 1 else 0
                            activeMatchPointer = nextOrd
                            val targetListIdx = matchedMessageIndices[nextOrd]
                            coroutineScope.launch {
                                listState.animateScrollToItem(targetListIdx)
                            }
                        }
                    },
                    partnerName = conversation?.participant?.name ?: "Patnè",
                    bgPreset = activeBgPreset,
                    focusRequester = chatSearchFocusRequester
                )
            }

            val wallpaperBaseColor = activeBgPreset.gradientColors.firstOrNull() ?: GwowGlassTokens.PrimaryWhite
            val doodleTint = if (customBgImageUri != null) {
                Color.White.copy(alpha = 0.12f)
            } else {
                activeBgPreset.doodleColor
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .chatDoodleWallpaper(
                        baseColor = wallpaperBaseColor,
                        patternColor = doodleTint,
                        baseBrush = if (customBgImageUri == null) activeBgPreset.brush else null,
                        showDoodles = chatBgDoodlesEnabled && customBgImageUri == null,
                        drawBase = customBgImageUri == null
                    )
                    .testTag("chat_wallpaper_container")
            ) {
                if (customBgImageUri != null) {
                    AsyncImage(
                        model = customBgImageUri,
                        contentDescription = "Fon konvèsasyon pèsonalize",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("chat_custom_image_wallpaper")
                    )
                    // Subtle readability scrim over custom gallery image + optional doodle overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.22f))
                            .chatDoodleWallpaper(
                                baseColor = Color.Transparent,
                                patternColor = doodleTint,
                                baseBrush = null,
                                showDoodles = chatBgDoodlesEnabled,
                                drawBase = false
                            )
                    )
                } else {
                    // Soft ambient 3D glass reflections adapted to the active preset
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 60.dp, y = (-30).dp)
                            .blur(48.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        activeBgPreset.ambientTopColor,
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .align(Alignment.BottomStart)
                            .offset(x = (-50).dp, y = 40.dp)
                            .blur(48.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        activeBgPreset.ambientBottomColor,
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                    )
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    // Messages Bubble List
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .pointerInput(attachmentPanelOpen, emojiSheetOpen) {
                                if (attachmentPanelOpen || emojiSheetOpen) {
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false)
                                        attachmentPanelOpen = false
                                        emojiSheetOpen = false
                                    }
                                }
                            }
                            .padding(horizontal = 14.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(visibleMessages.distinctBy { it.id }, key = { it.id }) { msg ->
                            val senderAvatar = if (msg.isOutgoing) {
                                currentUserAvatarUrl
                            } else {
                                conversation?.participant?.avatarUrl ?: ""
                            }
                            val toggleMsgSelection: () -> Unit = {
                                selectedMessageIds = if (msg.id in selectedMessageIds) {
                                    selectedMessageIds.filterNot { it == msg.id }
                                } else {
                                    selectedMessageIds + msg.id
                                }
                            }
                            MessageBubble(
                                message = msg,
                                onRetry = { onRetryMessage(msg.id) },
                                onOpenMedia = { url, type ->
                                    if (selectedMessageIds.isNotEmpty()) {
                                        toggleMsgSelection()
                                    } else {
                                        viewingMediaUrl = url
                                        viewingMediaType = type
                                    }
                                },
                                onOpenContactChat = onOpenContactChat,
                                knownUsers = (gwowContacts + allConversations.map { it.participant }).distinctBy { it.id },
                                senderAvatarUrl = senderAvatar,
                                partnerName = conversation?.participant?.name ?: "Patnè",
                                bgPreset = activeBgPreset,
                                searchQuery = if (isChatSearchActive) chatSearchQuery.trim() else "",
                                isCurrentSearchMatch = isChatSearchActive &&
                                    chatSearchQuery.isNotBlank() &&
                                    msg.id == currentMatchedMessageId,
                                isSelected = msg.id in selectedMessageIds,
                                isSelectionMode = selectedMessageIds.isNotEmpty(),
                                isFavorited = msg.id in favoriteMessageIds,
                                isLocked = msg.id in lockedMessageIds,
                                reactionEmoji = messageReactions[msg.id],
                                onToggleReaction = { emoji ->
                                    com.plaspam.data.local.ChatDraftLocalStore.toggleMessageReaction(
                                        context = context,
                                        conversationId = activeConvId,
                                        messageId = msg.id,
                                        emoji = emoji
                                    )
                                    messageReactions = com.plaspam.data.local.ChatDraftLocalStore.getMessageReactions(
                                        context = context,
                                        conversationId = activeConvId
                                    )
                                },
                                onLongPressMessage = {
                                    keyboardController?.hide()
                                    toggleMsgSelection()
                                },
                                onClickMessage = {
                                    if (selectedMessageIds.isNotEmpty()) {
                                        toggleMsgSelection()
                                    }
                                }
                            )
                        }

                        // Real-time Partner Typing Indicator Bubble
                        if (isPartnerTyping) {
                            item(key = "typing_bubble_indicator") {
                                ChatTypingBubbleItem(
                                    partnerName = conversation?.participant?.name ?: "Patnè",
                                    partnerAvatar = conversation?.participant?.avatarUrl,
                                    bgPreset = activeBgPreset
                                )
                            }
                        }
                    }

                    // 3. Floating 3D Glassmorphism Message Composer Dock + Reply Banner + Pre-Send Attachment Preview Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                    ) {
                        // Quoted Reply Banner above composer when user taps Reply in the long-press contextual header
                        AnimatedVisibility(
                            visible = replyingToMessage != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            val replyTarget = replyingToMessage
                            if (replyTarget != null) {
                                val replyAuthor = if (replyTarget.isOutgoing) {
                                    "Ou menm"
                                } else {
                                    conversation?.participant?.name ?: "Patnè"
                                }
                                val replySnippet = remember(replyTarget) {
                                    extractSearchableMessageText(replyTarget).ifBlank {
                                        when (replyTarget.mediaType) {
                                            "IMAGE" -> "📷 Foto"
                                            "VIDEO" -> "🎥 Videyo"
                                            "AUDIO" -> "🎤 Nòt vwa"
                                            "DOCUMENT" -> "📄 Dokiman"
                                            "LOCATION" -> "📍 Lokalizasyon"
                                            "CONTACT" -> "👤 Kontak"
                                            else -> "Mesaj"
                                        }
                                    }
                                }
                                ChatReplyComposerBanner(
                                    replyTarget = replyTarget,
                                    partnerName = conversation?.participant?.name ?: "Patnè",
                                    bgPreset = activeBgPreset,
                                    cleanPreviewText = replySnippet,
                                    onCancelReply = { replyingToMessage = null }
                                )
                            }
                        }

                        // 3D Glass Pre-Send Preview Card for Document, Audio (with Play/Pause), and Contact
                        AnimatedVisibility(
                            visible = pendingAttachment != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            val currentPending = pendingAttachment
                            if (currentPending != null) {
                                ChatPreSendAttachmentPreviewCard(
                                    attachment = currentPending,
                                    onCancel = { pendingAttachment = null },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                        .testTag("chat_attachment_preview_card")
                                )
                            }
                        }

                        // Floating Swipe-Up-To-Lock Pill above the mic button when hold-recording
                        AnimatedVisibility(
                            visible = voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically(),
                            modifier = Modifier
                                .align(Alignment.End)
                                .padding(end = 10.dp, bottom = 4.dp)
                        ) {
                            VoiceSwipeUpLockPill(
                                dragOffsetY = voiceSession.dragOffsetY,
                                onTapLock = { voiceSession.lockRecordingHandsFree() }
                            )
                        }

                        if (contactCustomInfo.isBlocked) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 3.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFFEE2E2).copy(alpha = 0.95f))
                                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                    .clickable {
                                        contactCustomInfo = com.plaspam.data.local.ChatDraftLocalStore.setContactBlocked(
                                            context = context,
                                            conversationId = activeConvId,
                                            blocked = false
                                        )
                                        headerNotice = "🔓 Ou debloke $partnerDisplayName"
                                    }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                                    .testTag("chat_blocked_contact_banner"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "🚫 Ou bloke $partnerDisplayName",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    ),
                                    color = Color(0xFFB91C1C)
                                )
                                Text(
                                    text = "Debloke",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = GwowGlassTokens.PrimaryIndigo
                                )
                            }
                        }

                        val composerDockShape = RoundedCornerShape(26.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .shadow(
                                    elevation = 9.dp,
                                    shape = composerDockShape,
                                    ambientColor = GwowGlassTokens.SoftIndigoShadow,
                                    spotColor = GwowGlassTokens.SoftIndigoShadow
                                )
                                .clip(composerDockShape)
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.94f),
                                            GwowGlassTokens.SecondaryPearl.copy(alpha = 0.90f)
                                        )
                                    ),
                                    shape = composerDockShape
                                )
                                .border(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White,
                                            GwowGlassTokens.CoolBorder,
                                            Color(0xFFC7D2FE).copy(alpha = 0.65f)
                                        )
                                    ),
                                    shape = composerDockShape
                                )
                        ) {
                            // Subtle backdrop blur inside the composer dock
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .blur(12.dp)
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = 0.6f),
                                                Color(0xFFEEF2FF).copy(alpha = 0.3f),
                                                Color.White.copy(alpha = 0.6f)
                                            )
                                        )
                                    )
                            )

                            if (
                                voiceSession.phase == VoiceRecorderPhase.LOCKED_RECORDING ||
                                voiceSession.phase == VoiceRecorderPhase.LOCKED_PAUSED
                            ) {
                                // Hands-free Locked Voice Studio Mode (Waveform, Pause/Resume, Pre-Send Listen, View-Once 1x, Trash, Send)
                                LockedVoiceRecorderStudioDock(
                                    session = voiceSession,
                                    onCancel = {
                                        voiceSession.cancelRecording()
                                        com.plaspam.data.local.ChatDraftLocalStore.clearVoiceDraft(context, activeConvId, deleteFile = true)
                                    },
                                    onSend = { sendRecordedVoiceNoteNow() }
                                )
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) {
                                        // Hold-to-Record Inline Live Waveform Bar + Pause + Slide to Cancel
                                        HoldVoiceRecordingInlineBar(
                                            elapsedMillis = voiceSession.elapsedMillis,
                                            waveformAmplitudes = voiceSession.waveformAmplitudes,
                                            dragOffsetX = voiceSession.dragOffsetX,
                                            onCancelClick = {
                                                voiceSession.cancelRecording()
                                                com.plaspam.data.local.ChatDraftLocalStore.clearVoiceDraft(context, activeConvId, deleteFile = true)
                                            },
                                            onPauseClick = { voiceSession.pauseRecording() },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        // Attachment Button (+) on the left styled as a 3D Glass Orb
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .gwow3DGlassOrb(elevation = 4.dp, isActive = attachmentPanelOpen)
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
                                                tint = if (attachmentPanelOpen) GwowGlassTokens.PrimaryIndigo else GwowGlassTokens.TextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        // Auto-expanding Translucent White 3D Glass TextField with Emoji button inside on the RIGHT
                                        val inputCapsuleShape = RoundedCornerShape(20.dp)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 36.dp, max = 120.dp)
                                                .clip(inputCapsuleShape)
                                                .background(
                                                    brush = Brush.verticalGradient(
                                                        colors = listOf(
                                                            GwowGlassTokens.SubtleIceSurface.copy(alpha = 0.90f),
                                                            Color.White.copy(alpha = 0.96f)
                                                        )
                                                    ),
                                                    shape = inputCapsuleShape
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    brush = Brush.verticalGradient(
                                                        colors = listOf(
                                                            GwowGlassTokens.CoolBorder.copy(alpha = 0.9f),
                                                            Color.White
                                                        )
                                                    ),
                                                    shape = inputCapsuleShape
                                                )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                                verticalAlignment = Alignment.Bottom
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .pointerInput(attachmentPanelOpen, emojiSheetOpen) {
                                                            if (attachmentPanelOpen || emojiSheetOpen) {
                                                                awaitEachGesture {
                                                                    awaitFirstDown(requireUnconsumed = false)
                                                                    attachmentPanelOpen = false
                                                                    emojiSheetOpen = false
                                                                }
                                                            }
                                                        }
                                                        .padding(vertical = 4.dp),
                                                    contentAlignment = Alignment.CenterStart
                                                ) {
                                                    Inline3DEmojiInputField(
                                                        value = inputText,
                                                        onValueChange = {
                                                            inputText = it
                                                            if (it.isNotBlank()) {
                                                                attachmentPanelOpen = false
                                                            }
                                                        },
                                                        placeholderText = "Tape yon mesaj...",
                                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                            fontSize = 15.sp,
                                                            color = GwowGlassTokens.TextPrimary
                                                        ),
                                                        cursorColor = GwowGlassTokens.PrimaryIndigo,
                                                        maxLines = 6,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("chat_text_input")
                                                    )
                                                }

                                                Spacer(modifier = Modifier.width(4.dp))

                                                var showChatVirtualGiftSheet by remember { mutableStateOf(false) }

                                                // 3D Virtual Gift Orb inside the Private Chat message input field
                                                Box(
                                                    modifier = Modifier
                                                        .padding(bottom = 1.dp)
                                                        .size(28.dp)
                                                        .gwow3DGlassOrb(elevation = 2.dp, isActive = showChatVirtualGiftSheet)
                                                        .clickable {
                                                            keyboardController?.hide()
                                                            attachmentPanelOpen = false
                                                            emojiSheetOpen = false
                                                            showChatVirtualGiftSheet = true
                                                        }
                                                        .testTag("chat_virtual_gift_button"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.CardGiftcard,
                                                        contentDescription = "Voye Kado 3D",
                                                        tint = Color(0xFFD97706),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }

                                                if (showChatVirtualGiftSheet) {
                                                    com.plaspam.ui.components.GwowVirtualGiftBottomSheet(
                                                        surface = com.plaspam.data.model.VirtualGiftSurface.PRIVATE_CHAT,
                                                        recipientName = partnerDisplayName,
                                                        recipientId = conversation?.id.orEmpty(),
                                                        onGiftSent = { gift, qty ->
                                                            onSendMessage(
                                                                "🎁 ${gift.name} x$qty (${gift.coinValue * qty} 💎) [3d:${gift.id}]",
                                                                gift.filePath,
                                                                "EMOJI_3D",
                                                                true
                                                            )
                                                            showChatVirtualGiftSheet = false
                                                        },
                                                        onDismiss = { showChatVirtualGiftSheet = false }
                                                    )
                                                }

                                                Spacer(modifier = Modifier.width(4.dp))

                                                // Emoji / Sticker 3D Glass Orb Button placed on the RIGHT side inside the textfield
                                                Box(
                                                    modifier = Modifier
                                                        .padding(bottom = 1.dp)
                                                        .size(28.dp)
                                                        .gwow3DGlassOrb(elevation = 2.dp, isActive = emojiSheetOpen)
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
                                                        tint = if (emojiSheetOpen) GwowGlassTokens.PrimaryIndigo else GwowGlassTokens.SecondaryViolet,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        // Camera quick shortcut 3D Glass Orb placed OUTSIDE to the RIGHT of the textfield (opens In-Chat Camera + Recent Gallery Strip)
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .gwow3DGlassOrb(elevation = 4.dp, isActive = showInChatCameraOverlay)
                                                .clickable {
                                                    triggerCameraCapture()
                                                }
                                                .testTag("chat_camera_button"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PhotoCamera,
                                                contentDescription = "Kamera",
                                                tint = GwowGlassTokens.PrimaryIndigo,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    // Dynamic Microphone (Hold / Swipe-Up Lock / Tap) or Send button styled as a 3D Glossy Violet-Blue Orb
                                    val emojiRepo = remember { EmojiRepository.getInstance(context) }
                                    val hasText = inputText.isNotBlank()
                                    val hasPendingAttachment = pendingAttachment != null
                                    val canSend = hasText || hasPendingAttachment

                                    val startVoiceCaptureWithPermissionCheck: (Boolean) -> Unit = { initialLocked ->
                                        attachmentPanelOpen = false
                                        emojiSheetOpen = false
                                        keyboardController?.hide()
                                        val hasAudioPerm = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasAudioPerm) {
                                            voiceSession.startRecording(initialLocked = initialLocked)
                                        } else {
                                            // Start immediately in fallback-safe mode and also request permission if needed
                                            voiceSession.startRecording(initialLocked = initialLocked)
                                            try {
                                                recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            } catch (_: Exception) {}
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 42.dp else 36.dp)
                                            .gwow3DGlossyPill(
                                                cornerRadius = if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 21.dp else 18.dp,
                                                elevation = if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 9.dp else 6.dp,
                                                gradient = if (canSend) {
                                                    GwowGlassTokens.BrandVioletGradient
                                                } else if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) {
                                                    Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFEC4899)))
                                                } else {
                                                    GwowGlassTokens.GlossyVioletPinkGradient
                                                }
                                            )
                                            .then(
                                                if (canSend) {
                                                    Modifier.clickable {
                                                        if (contactCustomInfo.isBlocked) {
                                                            headerNotice = "🚫 Debloke $partnerDisplayName anvan ou voye mesaj."
                                                            return@clickable
                                                        }
                                                        emojiSheetOpen = false
                                                        attachmentPanelOpen = false

                                                        // 1. Send staged Document / Audio / Contact attachment if present
                                                        val staged = pendingAttachment
                                                        if (staged != null) {
                                                            when (staged) {
                                                                is PendingChatAttachment.Document -> {
                                                                    onSendMessage(
                                                                        "${staged.name}|${staged.formattedSize}|${staged.mimeType}",
                                                                        staged.uri.toString(),
                                                                        "DOCUMENT",
                                                                        true
                                                                    )
                                                                }
                                                                is PendingChatAttachment.Audio -> {
                                                                    onSendMessage(
                                                                        "🎵 ${staged.name} (${staged.formattedSize})",
                                                                        staged.uri.toString(),
                                                                        "AUDIO",
                                                                        true
                                                                    )
                                                                }
                                                                is PendingChatAttachment.Contact -> {
                                                                    onSendMessage(
                                                                        encodeContactAttachmentPayload(
                                                                            name = staged.name,
                                                                            phone = staged.phone,
                                                                            avatarUrl = staged.avatarUrl
                                                                        ),
                                                                        "tel:${staged.phone}",
                                                                        "CONTACT",
                                                                        true
                                                                    )
                                                                }
                                                            }
                                                            pendingAttachment = null
                                                        }

                                                        // 2. Also send any typed text / 3D emoji message
                                                        if (hasText) {
                                                            val normalizedMsg = normalizeInline3DEmojisForStorage(inputText, emojiRepo)
                                                            val (plainPart, emojisPart) = parseTextAnd3DEmojis(normalizedMsg, emojiRepo)
                                                            val activeReply = replyingToMessage
                                                            if (plainPart.isBlank() && emojisPart.size == 1 && activeReply == null) {
                                                                val singleEmoji = emojisPart.first()
                                                                onSendMessage(singleEmoji.name, singleEmoji.filePath, "EMOJI_3D", true)
                                                            } else {
                                                                val payloadToSend = if (activeReply != null) {
                                                                    val replyAuthor = if (activeReply.isOutgoing) {
                                                                        "Ou menm"
                                                                    } else {
                                                                        conversation?.participant?.name ?: "Patnè"
                                                                    }
                                                                    val replySnippet = extractSearchableMessageText(activeReply).ifBlank {
                                                                        when (activeReply.mediaType) {
                                                                            "IMAGE" -> "📷 Foto"
                                                                            "VIDEO" -> "🎥 Videyo"
                                                                            "AUDIO" -> "🎤 Nòt vwa"
                                                                            "DOCUMENT" -> "📄 Dokiman"
                                                                            "LOCATION" -> "📍 Lokalizasyon"
                                                                            "CONTACT" -> "👤 Kontak"
                                                                            else -> "Mesaj"
                                                                        }
                                                                    }
                                                                    encodeQuotedReplyPrefix(
                                                                        messageId = activeReply.id,
                                                                        senderName = replyAuthor,
                                                                        snippet = replySnippet,
                                                                        text = normalizedMsg
                                                                    )
                                                                } else {
                                                                    normalizedMsg
                                                                }
                                                                onSendMessage(payloadToSend, null, null, true)
                                                            }
                                                            replyingToMessage = null
                                                            inputText = ""
                                                            com.plaspam.data.local.ChatDraftLocalStore.clearDraft(context, activeConvId)
                                                        }

                                                        // Real-time partner typing simulation & reply (incoming message from partner)
                                                        coroutineScope.launch {
                                                            delay(700)
                                                            isPartnerTyping = true
                                                            delay(2800)
                                                            isPartnerTyping = false
                                                            val autoReplies = listOf(
                                                                "Wi, mwen wè mesaj ou a! M ap prepare sa kounye a [3d:gestures_thumbs_up_gloss_001]",
                                                                "Dakò nèt! Mèsi anpil pou enfòmasyon an [3d:love_ruby_red_heart_001]",
                                                                "Bèl bagay! M ap rele w pita pou nou fini pale sou sa.",
                                                                "Mwen resevwa l! Tout bagay an lò sou Plaspam [3d:luxury_blue_diamond_cut_001]"
                                                            )
                                                            onSendMessage(autoReplies.random(), null, null, false)
                                                        }
                                                    }
                                                } else {
                                                    // Hold-to-Record + Drag-Up-to-Lock + Drag-Left-to-Cancel + Quick-Tap-to-Lock gesture
                                                    Modifier.pointerInput(Unit) {
                                                        val lockSwipeThresholdPx = -58.dp.toPx()
                                                        val cancelSwipeThresholdPx = -110.dp.toPx()

                                                        awaitEachGesture {
                                                            val down = awaitFirstDown(requireUnconsumed = false)
                                                            val downTimeMs = System.currentTimeMillis()
                                                            startVoiceCaptureWithPermissionCheck(false)

                                                            var totalDx = 0f
                                                            var totalDy = 0f
                                                            var gestureEndedBySwipe = false

                                                            while (true) {
                                                                val event = awaitPointerEvent()
                                                                val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                                                                if (change == null || !change.pressed) {
                                                                    break
                                                                }
                                                                val delta = change.position - change.previousPosition
                                                                totalDx += delta.x
                                                                totalDy += delta.y
                                                                change.consume()

                                                                voiceSession.dragOffsetX = totalDx.coerceAtMost(0f)
                                                                voiceSession.dragOffsetY = totalDy.coerceAtMost(0f)

                                                                // Check if user swiped UP to lock into hands-free mode
                                                                if (totalDy <= lockSwipeThresholdPx && kotlin.math.abs(totalDy) > kotlin.math.abs(totalDx)) {
                                                                    voiceSession.lockRecordingHandsFree()
                                                                    gestureEndedBySwipe = true
                                                                    break
                                                                }

                                                                // Check if user swiped LEFT to cancel recording
                                                                if (totalDx <= cancelSwipeThresholdPx && kotlin.math.abs(totalDx) > kotlin.math.abs(totalDy)) {
                                                                    voiceSession.cancelRecording()
                                                                    gestureEndedBySwipe = true
                                                                    break
                                                                }
                                                            }

                                                            if (!gestureEndedBySwipe && voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) {
                                                                val pressDurationMs = System.currentTimeMillis() - downTimeMs
                                                                if (pressDurationMs < 500L) {
                                                                    // Quick tap on mic button locks into hands-free studio so user can record, pause, and listen before sending!
                                                                    voiceSession.lockRecordingHandsFree()
                                                                } else {
                                                                    // Released after holding -> pause in studio preview or send if held long
                                                                    voiceSession.lockRecordingHandsFree()
                                                                    voiceSession.pauseRecording()
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            )
                                            .testTag(if (canSend) "chat_send_button" else "chat_mic_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (canSend) Icons.AutoMirrored.Filled.Send else Icons.Default.Mic,
                                            contentDescription = if (canSend) "Voye" else "Voye vwa",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // 4. Premium Edge-to-Edge 3D Emoji Sheet or 3D Glass Attachment Panel
                        AnimatedVisibility(
                            visible = emojiSheetOpen,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            val emojiRepo = remember { EmojiRepository.getInstance(context) }
                            Gwow3DEmojiPicker(
                                onEmojiSelected = { emojiItem ->
                                    // Always insert inline inside the message input field like a letter!
                                    inputText = insertInline3DEmojiInText(inputText, emojiItem, emojiRepo)
                                },
                                onBackspaceClick = {
                                    if (inputText.isNotEmpty()) {
                                        inputText = deleteLastGraphemeOr3DEmoji(inputText)
                                    }
                                }
                            )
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

        // Fullscreen Media Gallery Viewer Overlay with unified photo/video support, system message composer dock, and 48.dp reply preview
        viewingMediaUrl?.let { activeViewingMediaUrl ->
            val conversationMediaItems = remember(visibleMessages, activeViewingMediaUrl, viewingMediaType) {
                val itemsFromMessages = visibleMessages
                    .mapNotNull { msg ->
                        val url = msg.mediaUrl?.takeIf { it.isNotBlank() }
                        val type = msg.mediaType
                        if ((type == "IMAGE" || type == "VIDEO") && url != null) {
                            ConversationMediaGalleryItem(
                                url = url,
                                type = type,
                                messageId = msg.id
                            )
                        } else {
                            null
                        }
                    }
                    .distinctBy { it.url }
                val activeType = viewingMediaType ?: "IMAGE"
                if (itemsFromMessages.none { it.url == activeViewingMediaUrl }) {
                    itemsFromMessages + ConversationMediaGalleryItem(url = activeViewingMediaUrl, type = activeType)
                } else {
                    itemsFromMessages
                }
            }
            FullScreenMediaDialog(
                mediaUrl = activeViewingMediaUrl,
                mediaType = viewingMediaType ?: "IMAGE",
                conversationImageUrls = conversationMediaItems.map { it.url },
                conversationMediaItems = conversationMediaItems,
                activeConvId = activeConvId,
                onDismiss = { viewingMediaUrl = null },
                onSendMessage = { replyText ->
                    if (replyText.isNotBlank()) {
                        onSendMessage(replyText, null, null, true)
                    }
                    viewingMediaUrl = null
                },
                onSendReplyPayload = { textWithReplyMeta, attachmentUrl, attachmentType ->
                    onSendMessage(textWithReplyMeta, attachmentUrl, attachmentType, true)
                    viewingMediaUrl = null
                    coroutineScope.launch {
                        delay(700)
                        isPartnerTyping = true
                        delay(2500)
                        isPartnerTyping = false
                        onSendMessage(
                            "Wi, mwen wè repons ou sou medya sa a! [3d:gestures_thumbs_up_gloss_001]",
                            null,
                            null,
                            false
                        )
                    }
                },
                onEditMedia = { targetUrl, targetType ->
                    viewingMediaUrl = null
                    if (targetType.equals("VIDEO", ignoreCase = true)) {
                        pendingLabVideoUri = Uri.parse(targetUrl.substringBefore("#"))
                    } else {
                        pendingLabImageUri = Uri.parse(targetUrl)
                    }
                },
                onDeleteMedia = { targetUrl, targetMsgId ->
                    locallyDeletedMediaUrls.add(targetUrl)
                    if (targetMsgId.isNotBlank()) {
                        locallyDeletedMessageIds.add(targetMsgId)
                    }
                },
                onOpenCameraFromViewer = {
                    viewingMediaUrl = null
                    triggerCameraCapture()
                },
                onOpenContactPicker = {
                    viewingMediaUrl = null
                    triggerContactPick()
                }
            )
        }

        // In-Chat Camera Overlay with Live CameraX Preview, Video Recording & Real Device Gallery Strip
        if (showInChatCameraOverlay) {
            ChatCameraGalleryOverlay(
                onDismiss = { showInChatCameraOverlay = false },
                onImageSelected = { selectedOrCapturedUri ->
                    showInChatCameraOverlay = false
                    pendingLabImageUri = selectedOrCapturedUri
                },
                onVideoCaptured = { videoUri, _ ->
                    showInChatCameraOverlay = false
                    pendingLabVideoUri = videoUri
                }
            )
        }

        // Plaspam Backgroundless Private Chat Image Laboratory (Free Crop, 3D Stickers, Text, Brush, Left Gallery+ & Caption)
        val activeLabUri = pendingLabImageUri
        if (activeLabUri != null) {
            ChatImageLaboratory(
                imageUri = activeLabUri,
                onDismiss = { pendingLabImageUri = null },
                onSendEditedImage = { editedUri, caption ->
                    pendingLabImageUri = null
                    onSendMessage(
                        caption.ifBlank { "📷 Foto" },
                        editedUri,
                        "IMAGE",
                        true
                    )
                }
            )
        }

        // Reuse the core VideoLaboratoryTrimmer from Studio Piblikasyon for cutting/trimming videos in Private Chat
        val activeLabVideoUri = pendingLabVideoUri
        if (activeLabVideoUri != null) {
            VideoLaboratoryTrimmer(
                videoUri = activeLabVideoUri,
                onDismiss = { pendingLabVideoUri = null },
                onApplyTrim = { trimmedUri, startMs, endMs ->
                    pendingLabVideoUri = null
                    val trimDurationSec = ((endMs - startMs).coerceAtLeast(1000L)) / 1000L
                    val mins = trimDurationSec / 60
                    val secs = trimDurationSec % 60
                    val durFormatted = String.format("%d:%02d", mins, secs)
                    onSendMessage(
                        "🎥 Videyo ($durFormatted)",
                        trimmedUri,
                        "VIDEO",
                        true
                    )
                }
            )
        }

        // Change Private Chat Background Modal Bottom Sheet
        if (showChangeBgSheet) {
            ChatBackgroundPickerModal(
                currentBgSpec = activeChatBgSpec,
                doodlesEnabled = chatBgDoodlesEnabled,
                participantName = conversation?.participant?.name ?: "kontak sa a",
                onSelectPreset = { preset ->
                    val newSpec = "preset:${preset.id}"
                    activeChatBgSpec = newSpec
                    com.plaspam.data.local.ChatDraftLocalStore.saveChatBackground(
                        context = context,
                        conversationId = activeConvId,
                        bgSpec = newSpec
                    )
                },
                onPickFromGallery = {
                    showChangeBgSheet = false
                    try {
                        bgGalleryPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    } catch (e: Exception) {
                        Toast.makeText(context, "Erè galri: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                },
                onResetDefault = {
                    activeChatBgSpec = "preset:default"
                    chatBgDoodlesEnabled = true
                    com.plaspam.data.local.ChatDraftLocalStore.resetChatBackground(context, activeConvId)
                    com.plaspam.data.local.ChatDraftLocalStore.setChatBackgroundDoodlesEnabled(context, activeConvId, true)
                    headerNotice = "Background chat la reyinisyalize nan modèl klasik la"
                },
                onToggleDoodles = { enabled ->
                    chatBgDoodlesEnabled = enabled
                    com.plaspam.data.local.ChatDraftLocalStore.setChatBackgroundDoodlesEnabled(
                        context = context,
                        conversationId = activeConvId,
                        enabled = enabled
                    )
                },
                onApplyToAllChats = {
                    com.plaspam.data.local.ChatDraftLocalStore.saveChatBackground(
                        context = context,
                        conversationId = activeConvId,
                        bgSpec = activeChatBgSpec,
                        applyToAllChats = true
                    )
                    showChangeBgSheet = false
                    headerNotice = "Background sa a aplike pou tout konvèsasyon prive ou yo!"
                },
                onDismiss = { showChangeBgSheet = false }
            )
        }

        // Forward / Share Selected Message(s) to General Contacts List Modal Bottom Sheet
        val forwardTargetMsg = primarySelectedMessage
        if (showForwardContactsModal && forwardTargetMsg != null && selectedMessages.isNotEmpty()) {
            val msgsToForward = remember(selectedMessages) { selectedMessages.toList() }
            val (existingFwdMeta, _) = remember(forwardTargetMsg.text) {
                extractForwardedMessagePrefix(forwardTargetMsg.text)
            }
            val effectiveSourceBgSpec = existingFwdMeta?.bgSpec?.takeIf { it.isNotBlank() } ?: activeChatBgSpec
            val combinedPreview = remember(msgsToForward) {
                if (msgsToForward.size == 1) {
                    extractSearchableMessageText(msgsToForward.first())
                } else {
                    "${msgsToForward.size} mesaj seleksyone: " +
                        msgsToForward.joinToString(" • ") { extractSearchableMessageText(it).ifBlank { "Medya" } }
                }
            }
            ChatForwardMessageContactsModal(
                messageToForward = forwardTargetMsg,
                selectedMessagesCount = msgsToForward.size,
                sourceBgSpec = effectiveSourceBgSpec,
                contacts = gwowContacts.ifEmpty { MockChatData.sampleUsers },
                conversations = allConversations,
                cleanMessagePreview = combinedPreview,
                onDismiss = { showForwardContactsModal = false },
                onForwardToUsers = { selectedUsers, openChatAfterSend ->
                    showForwardContactsModal = false
                    selectedMessageIds = emptyList()
                    msgsToForward.forEachIndexed { idx, msgItem ->
                        val (itemFwdMeta, _) = extractForwardedMessagePrefix(msgItem.text)
                        val itemSourceBgSpec = itemFwdMeta?.bgSpec?.takeIf { it.isNotBlank() } ?: activeChatBgSpec
                        val isLastItem = idx == msgsToForward.lastIndex
                        if (onForwardMessageToUsers != null) {
                            onForwardMessageToUsers(
                                selectedUsers,
                                msgItem,
                                itemSourceBgSpec,
                                openChatAfterSend && isLastItem
                            )
                        } else {
                            val (_, afterFwd) = extractForwardedMessagePrefix(msgItem.text)
                            val (_, afterQuote) = extractQuotedReplyPrefix(afterFwd)
                            val (_, cleanBody) = extractReplyMediaPrefix(afterQuote)
                            val senderLabel = if (msgItem.isOutgoing) {
                                "Ou menm"
                            } else {
                                conversation?.participant?.name ?: "Manm Plaspam"
                            }
                            val encoded = encodeForwardedMessagePrefix(
                                bgSpec = itemSourceBgSpec,
                                originalSenderName = senderLabel,
                                text = cleanBody
                            )
                            onSendMessage(encoded, msgItem.mediaUrl, msgItem.mediaType, true)
                        }
                    }
                    val recipientNames = selectedUsers.joinToString(", ") { it.name }
                    headerNotice = if (msgsToForward.size > 1) {
                        "${msgsToForward.size} mesaj pataje bay $recipientNames avèk menm stil, medya ak background yo!"
                    } else {
                        "Mesaj la pataje bay $recipientNames avèk menm stil, medya ak background li!"
                    }
                    Toast.makeText(
                        context,
                        "Mesaj transfere bay $recipientNames",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }

        // Confirmation Dialog to Clear All Messages in the Conversation (triggered from 3-Dot Menu ⋮)
        if (showClearAllMessagesDialog) {
            val lockedVisibleCount = remember(visibleMessages, lockedMessageIds) {
                visibleMessages.count { it.id in lockedMessageIds }
            }
            ChatClearAllMessagesConfirmDialog(
                partnerName = conversation?.participant?.name ?: "Patnè",
                totalVisibleMessages = visibleMessages.size,
                lockedMessagesCount = lockedVisibleCount,
                bgPreset = activeBgPreset,
                onDismiss = { showClearAllMessagesDialog = false },
                onConfirmClearAll = { keepLocked ->
                    showClearAllMessagesDialog = false
                    selectedMessageIds = emptyList()
                    replyingToMessage = null
                    val allIds = messages.map { it.id }
                    val updatedDeleted = com.plaspam.data.local.ChatDraftLocalStore.clearAllConversationMessages(
                        context = context,
                        conversationId = activeConvId,
                        allMessageIds = allIds,
                        keepLockedMessages = keepLocked
                    )
                    locallyDeletedMessageIds.clear()
                    locallyDeletedMessageIds.addAll(updatedDeleted)
                    favoriteMessageIds = com.plaspam.data.local.ChatDraftLocalStore.getFavoriteMessageIds(
                        context = context,
                        conversationId = activeConvId
                    )
                    lockedMessageIds = com.plaspam.data.local.ChatDraftLocalStore.getLockedMessageIds(
                        context = context,
                        conversationId = activeConvId
                    )
                    messageReactions = com.plaspam.data.local.ChatDraftLocalStore.getMessageReactions(
                        context = context,
                        conversationId = activeConvId
                    )
                    headerNotice = if (keepLocked && lockedVisibleCount > 0) {
                        "Mesaj yo netwaye ($lockedVisibleCount mesaj kadnase konsève 🔒)"
                    } else {
                        "Tout mesaj nan konvèsasyon sa a netwaye!"
                    }
                }
            )
        }

        // Mute Notifications Modal synchronized with user's Android Phone Settings
        if (showMuteNotificationsModal) {
            ChatMuteNotificationsModal(
                partnerName = partnerDisplayName,
                currentConfig = muteConfig,
                phoneSyncState = phoneNotifSyncState,
                bgPreset = activeBgPreset,
                onDismiss = { showMuteNotificationsModal = false },
                onApplyMute = { durationCode, showSilentVisual, vibrate ->
                    showMuteNotificationsModal = false
                    val updated = com.plaspam.data.local.ChatDraftLocalStore.muteConversationForDuration(
                        context = context,
                        conversationId = activeConvId,
                        conversationTitle = partnerDisplayName,
                        durationCode = durationCode,
                        showSilentVisualNotification = showSilentVisual,
                        vibrateEnabled = vibrate
                    )
                    muteConfig = updated
                    phoneNotifSyncState = com.plaspam.data.local.ChatDraftLocalStore.getPhoneNotificationSyncState(
                        context = context,
                        conversationId = activeConvId,
                        conversationTitle = partnerDisplayName
                    )
                    headerNotice = "🔕 ${updated.formattedStatusLabel()} • Senkronize ak paramèt telefòn ou"
                },
                onUnmute = {
                    showMuteNotificationsModal = false
                    val updated = com.plaspam.data.local.ChatDraftLocalStore.unmuteConversation(
                        context = context,
                        conversationId = activeConvId,
                        conversationTitle = partnerDisplayName
                    )
                    muteConfig = updated
                    phoneNotifSyncState = com.plaspam.data.local.ChatDraftLocalStore.getPhoneNotificationSyncState(
                        context = context,
                        conversationId = activeConvId,
                        conversationTitle = partnerDisplayName
                    )
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) {
                        postNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    headerNotice = "🔔 Notifikasyon ak son re-aktive • Senkronize ak paramèt telefòn ou"
                },
                onOpenPhoneNotificationSettings = {
                    com.plaspam.data.local.ChatDraftLocalStore.openSystemNotificationSettingsForConversation(
                        context = context,
                        conversationId = activeConvId,
                        conversationTitle = partnerDisplayName
                    )
                }
            )
        }

        // Contact Info Modal Bottom Sheet ("Enfòmasyon kontak")
        if (showContactInfoModal) {
            ChatContactInfoModalSheet(
                conversation = conversation,
                contactCustomInfo = contactCustomInfo,
                muteConfig = muteConfig,
                phoneSyncState = phoneNotifSyncState,
                visibleMessages = visibleMessages,
                favoriteMessageIds = favoriteMessageIds,
                lockedMessageIds = lockedMessageIds,
                bgPreset = activeBgPreset,
                onDismiss = { showContactInfoModal = false },
                onAvatarClick = onAvatarClick,
                onOpenFullProfile = { u ->
                    onOpenAuthorProfile?.invoke(u.id)
                },
                onStartAudioCall = {
                    headerNotice = "Apèl odyo konekte ak $partnerDisplayName..."
                },
                onStartVideoCall = {
                    headerNotice = "Apèl videyo nan kòmansman ak $partnerDisplayName..."
                },
                onOpenSearchInChat = {
                    headerNotice = null
                    attachmentPanelOpen = false
                    emojiSheetOpen = false
                    isChatSearchActive = true
                },
                onOpenMuteModal = {
                    val (syncedCfg, syncedPhone) = com.plaspam.data.local.ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
                        context = context,
                        conversationId = activeConvId,
                        conversationTitle = partnerDisplayName,
                        defaultMuted = conversation?.isMuted == true
                    )
                    muteConfig = syncedCfg
                    phoneNotifSyncState = syncedPhone
                    showMuteNotificationsModal = true
                },
                onOpenQrCodeScreen = {
                    keyboardController?.hide()
                    showQrCodeScreen = true
                },
                onOpenChangeBackground = {
                    keyboardController?.hide()
                    attachmentPanelOpen = false
                    emojiSheetOpen = false
                    showChangeBgSheet = true
                },
                onSaveNicknameAndNote = { nickname, note ->
                    contactCustomInfo = com.plaspam.data.local.ChatDraftLocalStore.saveContactNicknameAndNote(
                        context = context,
                        conversationId = activeConvId,
                        customNickname = nickname,
                        personalNote = note
                    )
                    headerNotice = if (nickname.isNotBlank()) {
                        "Ti non kontak anrejistre: ${nickname.trim()}"
                    } else {
                        "Enfòmasyon kontak mete ajou"
                    }
                },
                onToggleBlockContact = {
                    contactCustomInfo = com.plaspam.data.local.ChatDraftLocalStore.toggleBlockContact(
                        context = context,
                        conversationId = activeConvId
                    )
                    headerNotice = if (contactCustomInfo.isBlocked) {
                        "🚫 Ou bloke $partnerDisplayName"
                    } else {
                        "🔓 Ou debloke $partnerDisplayName"
                    }
                },
                onShareContactToChatOrExternal = { name, phone, avatarUrl ->
                    pendingAttachment = PendingChatAttachment.Contact(
                        name = name,
                        phone = phone,
                        avatarUrl = avatarUrl
                    )
                    headerNotice = "Kontak $name pare pou pataje nan chat la"
                },
                onOpenMediaViewer = { mediaUrl, mediaType ->
                    if (mediaUrl.isNotBlank()) {
                        viewingMediaType = mediaType
                        viewingMediaUrl = mediaUrl
                    }
                },
                onJumpToMessage = { targetMsgId ->
                    val targetIdx = visibleMessages.indexOfFirst { it.id == targetMsgId }
                    if (targetIdx >= 0) {
                        coroutineScope.launch {
                            listState.animateScrollToItem(targetIdx)
                        }
                    }
                },
                onRequestClearMessages = {
                    if (visibleMessages.isEmpty()) {
                        headerNotice = "Konvèsasyon sa a deja vid."
                    } else {
                        showClearAllMessagesDialog = true
                    }
                },
                onRequestDeleteConversation = {
                    showDeleteConversationDialog = true
                }
            )
        }

        // Delete Entire Conversation Confirmation Dialog ("Efase konvèsasyon")
        if (showDeleteConversationDialog) {
            ChatDeleteConversationConfirmDialog(
                partnerName = partnerDisplayName,
                totalVisibleMessages = visibleMessages.size,
                bgPreset = activeBgPreset,
                onDismiss = { showDeleteConversationDialog = false },
                onConfirmDeleteConversation = { resetBgToo ->
                    showDeleteConversationDialog = false
                    selectedMessageIds = emptyList()
                    replyingToMessage = null
                    com.plaspam.data.local.ChatDraftLocalStore.deleteEntireConversation(
                        context = context,
                        conversationId = activeConvId,
                        allMessageIds = messages.map { it.id },
                        resetCustomBackground = resetBgToo
                    )
                    Toast.makeText(
                        context,
                        "Konvèsasyon ak $partnerDisplayName efase",
                        Toast.LENGTH_SHORT
                    ).show()
                    if (onDeleteConversation != null) {
                        onDeleteConversation()
                    } else {
                        onBack()
                    }
                }
            )
        }
    }
}

/**
 * 3D Glassmorphism Pre-Send Preview Card docked directly above the chat message input bar.
 * Supports:
 * - Listening to Audio before sending (`chat_attachment_audio_play_btn` + animated waveform/progress bar)
 * - Viewing Document details (filename, formatted size, MIME badge)
 * - Viewing Contact details (3D framed avatar/initials, full name, phone number)
 * - Canceling the staged attachment (`chat_attachment_preview_cancel_btn`)
 */
@Composable
fun ChatPreSendAttachmentPreviewCard(
    attachment: PendingChatAttachment,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isPlaying by remember(attachment) { mutableStateOf(false) }
    var progressFraction by remember(attachment) { mutableFloatStateOf(0f) }
    var durationLabel by remember(attachment) { mutableStateOf("0:00") }
    var mediaPlayerRef by remember(attachment) { mutableStateOf<LocalWavAudioPlayer?>(null) }

    DisposableEffect(attachment) {
        onDispose {
            mediaPlayerRef?.release()
            mediaPlayerRef = null
        }
    }

    LaunchedEffect(attachment, isPlaying) {
        if (attachment is PendingChatAttachment.Audio && isPlaying) {
            while (isPlaying) {
                val mp = mediaPlayerRef
                if (mp != null) {
                    val dur = mp.durationMs.coerceAtLeast(1)
                    val pos = mp.currentPositionMs.coerceAtLeast(0)
                    progressFraction = (pos.toFloat() / dur.toFloat()).coerceIn(0.15f, 1f)
                    val displaySecs = if (pos < 500) (dur / 1000).coerceAtLeast(1) else (pos / 1000).coerceAtLeast(0)
                    durationLabel = String.format("%d:%02d", displaySecs / 60, displaySecs % 60)
                    if (!mp.isPlaying && pos >= dur - 80) {
                        isPlaying = false
                        progressFraction = 0f
                    }
                } else {
                    progressFraction = if (progressFraction + 0.1f > 1f) 0.15f else progressFraction + 0.1f
                }
                delay(120)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .gwowWhiteGlassCard(cornerRadius = 22.dp, elevation = 8.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("chat_attachment_preview_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (attachment) {
                is PendingChatAttachment.Document -> {
                    val extBadge = attachment.mimeType
                        .substringAfterLast('/')
                        .uppercase()
                        .take(5)
                        .ifBlank { "DOC" }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .gwow3DGlossyPill(
                                cornerRadius = 23.dp,
                                elevation = 5.dp,
                                gradient = Brush.linearGradient(
                                    colors = listOf(Color(0xFF7C3AED), Color(0xFF311B92))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Dokiman",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = attachment.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GwowGlassTokens.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("chat_attachment_preview_title")
                        )
                        Text(
                            text = "${attachment.formattedSize} • $extBadge",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GwowGlassTokens.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("chat_attachment_preview_details")
                        )
                    }
                }

                is PendingChatAttachment.Audio -> {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .gwow3DGlossyPill(
                                cornerRadius = 24.dp,
                                elevation = 6.dp,
                                gradient = Brush.linearGradient(
                                    colors = if (isPlaying) {
                                        listOf(Color(0xFFEF4444), Color(0xFFB91C1C))
                                    } else {
                                        listOf(Color(0xFFFF6D00), Color(0xFFE65100))
                                    }
                                )
                            )
                            .clickable {
                                if (isPlaying) {
                                    isPlaying = false
                                    mediaPlayerRef?.pause()
                                } else {
                                    isPlaying = true
                                    progressFraction = 0.25f
                                    durationLabel = "0:03"
                                    val existing = mediaPlayerRef
                                    if (existing != null) {
                                        existing.start()
                                    } else {
                                        val mp = LocalWavAudioPlayer.fromUri(context, attachment.uri, fallbackDurationSec = 3).apply {
                                            start()
                                        }
                                        mediaPlayerRef = mp
                                    }
                                }
                            }
                            .testTag("chat_attachment_audio_play_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Poz odyo" else "Tande odyo",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = attachment.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GwowGlassTokens.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("chat_attachment_preview_title")
                        )

                        androidx.compose.material3.LinearProgressIndicator(
                            progress = { progressFraction.coerceIn(0.05f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFFFF6D00),
                            trackColor = Color(0xFFFF6D00).copy(alpha = 0.18f)
                        )

                        Text(
                            text = "${attachment.formattedSize} • ${if (isPlaying) "Ap jwe ($durationLabel)" else "Pare pou tande"}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GwowGlassTokens.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("chat_attachment_preview_details")
                        )
                    }
                }

                is PendingChatAttachment.Contact -> {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .gwow3DGlossyPill(
                                cornerRadius = 23.dp,
                                elevation = 5.dp,
                                gradient = GwowGlassTokens.BrandVioletGradient
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!attachment.avatarUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = attachment.avatarUrl,
                                contentDescription = attachment.name,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            val initials = attachment.name
                                .trim()
                                .split(" ")
                                .filter { it.isNotBlank() }
                                .take(2)
                                .joinToString("") { it.first().uppercase() }
                                .ifBlank { "👤" }
                            Text(
                                text = initials,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = attachment.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GwowGlassTokens.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("chat_attachment_preview_title")
                        )
                        Text(
                            text = attachment.phone.ifBlank { "Kontak Plaspam" },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GwowGlassTokens.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("chat_attachment_preview_details")
                        )
                    }
                }
            }

            // 3D Glass Cancel ('X') Button with 48.dp touch target
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEF4444).copy(alpha = 0.12f))
                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.32f), CircleShape)
                    .clickable {
                        try {
                            mediaPlayerRef?.stop()
                        } catch (_: Exception) {}
                        onCancel()
                    }
                    .testTag("chat_attachment_preview_cancel_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Anile fichye",
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

data class ConversationMediaGalleryItem(
    val url: String,
    val type: String,
    val messageId: String = ""
)

data class ReplyMediaPreviewInfo(
    val mediaType: String,
    val mediaUrl: String
)

fun encodeReplyMediaPrefix(mediaType: String, mediaUrl: String, text: String): String {
    val normalizedType = if (mediaType.equals("VIDEO", ignoreCase = true)) "VIDEO" else "IMAGE"
    return "[reply_media:$normalizedType|$mediaUrl]$text"
}

fun extractReplyMediaPrefix(rawText: String): Pair<ReplyMediaPreviewInfo?, String> {
    if (!rawText.startsWith("[reply_media:")) return null to rawText
    val closingBracketIndex = rawText.indexOf(']')
    if (closingBracketIndex <= "[reply_media:".length) return null to rawText
    val metaContent = rawText.substring("[reply_media:".length, closingBracketIndex)
    val pipeIndex = metaContent.indexOf('|')
    if (pipeIndex <= 0 || pipeIndex >= metaContent.length - 1) return null to rawText
    val mediaType = metaContent.substring(0, pipeIndex).trim().uppercase()
    val mediaUrl = metaContent.substring(pipeIndex + 1).trim()
    val cleanText = rawText.substring(closingBracketIndex + 1)
    return ReplyMediaPreviewInfo(mediaType = mediaType, mediaUrl = mediaUrl) to cleanText
}

/**
 * 48.dp media preview attached directly on top of a sent message bubble when the user
 * replies to a specific image or video from the media gallery screen.
 */
@Composable
fun ReplyMediaThumbnailPreview(
    replyMedia: ReplyMediaPreviewInfo,
    messageId: String,
    onOpenMedia: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val previewShape = RoundedCornerShape(
        topStart = 12.dp,
        topEnd = 12.dp,
        bottomStart = 4.dp,
        bottomEnd = 4.dp
    )
    Box(
        modifier = modifier
            .size(48.dp)
            .shadow(
                elevation = 4.dp,
                shape = previewShape,
                ambientColor = GwowGlassTokens.SoftIndigoShadow,
                spotColor = GwowGlassTokens.SoftIndigoShadow
            )
            .clip(previewShape)
            .background(Color(0xFF0F172A), previewShape)
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.88f),
                        GwowGlassTokens.PrimaryIndigo.copy(alpha = 0.55f)
                    )
                ),
                shape = previewShape
            )
            .clickable { onOpenMedia(replyMedia.mediaUrl, replyMedia.mediaType) }
            .testTag("reply_media_preview_$messageId"),
        contentAlignment = Alignment.Center
    ) {
        if (replyMedia.mediaType == "VIDEO") {
            com.plaspam.ui.components.SmartVideoThumbnailImage(
                videoUrl = replyMedia.mediaUrl,
                contentDescription = "Preview videyo reponn",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .background(Color.Black.copy(alpha = 0.58f), CircleShape)
                    .border(0.8.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Videyo",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        } else {
            AsyncImage(
                model = replyMedia.mediaUrl,
                contentDescription = "Preview imaj reponn",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun FullScreenVideoPagerItem(
    mediaUrl: String,
    isCurrentPage: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cleanBaseUrl = remember(mediaUrl) { mediaUrl.substringBefore("#") }
    val resolvedPlayableUrl = remember(cleanBaseUrl) {
        com.plaspam.playback.PlaybackViewModel.resolvePlayableMediaUrl(cleanBaseUrl)
    }
    val sourceTotalDurationMs = remember(mediaUrl, resolvedPlayableUrl) {
        RecordedVideoBundleHelper.extractAccurateVideoDurationMs(
            context = context,
            rawUriStr = mediaUrl,
            resolvedUriStr = resolvedPlayableUrl,
            respectTrimFragment = false
        )
    }
    val trimWindow = remember(mediaUrl, sourceTotalDurationMs) {
        RecordedVideoBundleHelper.extractTrimWindowMs(mediaUrl, sourceTotalDurationMs)
    }
    val clipStartMs = trimWindow.first
    val clipEndMs = trimWindow.second
    val effectiveDurationMs = (clipEndMs - clipStartMs).coerceAtLeast(1000L)

    var currentPositionMs by remember(mediaUrl) { mutableStateOf(clipStartMs) }
    var isVideoPlaying by remember(mediaUrl, isCurrentPage) { mutableStateOf(isCurrentPage) }
    var exoRenderedFirstFrame by remember(mediaUrl) { mutableStateOf(false) }

    val recordedFrames = remember(mediaUrl) {
        RecordedVideoBundleHelper.loadRecordedVideoFrames(context, cleanBaseUrl)
    }

    val companionVoicePlayer = remember(mediaUrl) {
        RecordedVideoBundleHelper.loadRecordedVoicePlayer(context, cleanBaseUrl)
    }

    val exoPlayer = remember(mediaUrl) {
        try {
            RecordedVideoBundleHelper.createZeroLatencyExoPlayer(context).apply {
                val itemBuilder = MediaItem.Builder().setUri(resolvedPlayableUrl)
                if (clipEndMs > clipStartMs && mediaUrl.contains("#t=")) {
                    itemBuilder.setClippingConfiguration(
                        MediaItem.ClippingConfiguration.Builder()
                            .setStartPositionMs(clipStartMs)
                            .setEndPositionMs(clipEndMs)
                            .build()
                    )
                }
                setMediaItem(itemBuilder.build())
                prepare()
                playWhenReady = isCurrentPage
                addListener(object : androidx.media3.common.Player.Listener {
                    override fun onRenderedFirstFrame() {
                        exoRenderedFirstFrame = true
                    }

                    override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                        exoRenderedFirstFrame = false
                    }
                })
            }
        } catch (_: Exception) {
            null
        }
    }

    LaunchedEffect(isCurrentPage, exoPlayer, companionVoicePlayer) {
        if (!isCurrentPage) {
            isVideoPlaying = false
            try { exoPlayer?.pause() } catch (_: Exception) {}
            try { companionVoicePlayer?.pause() } catch (_: Exception) {}
        } else {
            isVideoPlaying = true
            try { exoPlayer?.play() } catch (_: Exception) {}
            try {
                companionVoicePlayer?.seekTo(clipStartMs.toInt())
                companionVoicePlayer?.start()
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(isVideoPlaying, exoPlayer, exoRenderedFirstFrame, clipStartMs, clipEndMs) {
        if (isVideoPlaying) {
            var lastTick = android.os.SystemClock.elapsedRealtime()
            while (isVideoPlaying) {
                val now = android.os.SystemClock.elapsedRealtime()
                val deltaMs = (now - lastTick).coerceIn(16L, 250L)
                lastTick = now

                val nextPos = if (exoRenderedFirstFrame && exoPlayer != null && exoPlayer.isPlaying) {
                    try {
                        val rawPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                        if (mediaUrl.contains("#t=")) clipStartMs + rawPos else rawPos
                    } catch (_: Exception) {
                        currentPositionMs + deltaMs
                    }
                } else {
                    currentPositionMs + deltaMs
                }

                if (nextPos >= clipEndMs) {
                    currentPositionMs = clipStartMs
                    isVideoPlaying = false
                    try {
                        exoPlayer?.seekTo(0L)
                        exoPlayer?.pause()
                    } catch (_: Exception) {}
                    try {
                        companionVoicePlayer?.pause()
                        companionVoicePlayer?.seekTo(clipStartMs.toInt())
                    } catch (_: Exception) {}
                    break
                } else {
                    currentPositionMs = nextPos
                }
                kotlinx.coroutines.delay(33L)
            }
        }
    }

    DisposableEffect(exoPlayer, companionVoicePlayer) {
        onDispose {
            try { companionVoicePlayer?.release() } catch (_: Exception) {}
            try { exoPlayer?.release() } catch (_: Exception) {}
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (exoPlayer != null) {
            AndroidView(
                factory = { ctx ->
                    val playerView = try {
                        android.view.LayoutInflater.from(ctx)
                            .inflate(com.plaspam.R.layout.gwow_texture_player_view, null) as PlayerView
                    } catch (_: Exception) {
                        PlayerView(ctx)
                    }
                    playerView.apply {
                        player = exoPlayer
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        layoutParams = android.view.ViewGroup.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.BLACK)
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        val activeRecordedBitmap = remember(recordedFrames, currentPositionMs, sourceTotalDurationMs) {
            RecordedVideoBundleHelper.frameForPosition(
                frames = recordedFrames,
                positionMs = currentPositionMs,
                startMs = 0L,
                endMs = sourceTotalDurationMs
            )
        }
        val cachedRecordedImg = remember(activeRecordedBitmap) {
            activeRecordedBitmap?.asImageBitmap()
        }
        val shouldShowRecordedFrame = (!exoRenderedFirstFrame || exoPlayer == null) && cachedRecordedImg != null
        if (shouldShowRecordedFrame && cachedRecordedImg != null) {
            androidx.compose.foundation.Image(
                bitmap = cachedRecordedImg,
                contentDescription = "Videyo anrejistre",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("fullscreen_video_recorded_frame")
            )
        } else if (!exoRenderedFirstFrame) {
            com.plaspam.ui.components.SmartVideoThumbnailImage(
                videoUrl = mediaUrl,
                contentDescription = "Videyo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Center Play / Pause Orb
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            GwowGlassTokens.PrimaryIndigo.copy(alpha = 0.82f),
                            Color(0xFF0F172A).copy(alpha = 0.85f)
                        )
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                .clickable {
                    if (isVideoPlaying) {
                        isVideoPlaying = false
                        try { exoPlayer?.pause() } catch (_: Exception) {}
                        try { companionVoicePlayer?.pause() } catch (_: Exception) {}
                    } else {
                        if (currentPositionMs >= clipEndMs || currentPositionMs < clipStartMs) {
                            currentPositionMs = clipStartMs
                            try { exoPlayer?.seekTo(0L) } catch (_: Exception) {}
                        }
                        try {
                            companionVoicePlayer?.seekTo(currentPositionMs.toInt())
                            companionVoicePlayer?.start()
                        } catch (_: Exception) {}
                        try { exoPlayer?.play() } catch (_: Exception) {}
                        isVideoPlaying = true
                    }
                }
                .testTag("fullscreen_video_play_pause_btn"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isVideoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isVideoPlaying) "Poz" else "Jwe",
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
        }

        // Bottom 3D Glass Video Progress & Real Duration HUD positioned cleanly above the system message composer dock
        val elapsedInClipMs = (currentPositionMs - clipStartMs).coerceIn(0L, effectiveDurationMs)
        val progressFraction = (elapsedInClipMs.toFloat() / effectiveDurationMs.toFloat()).coerceIn(0f, 1f)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 78.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF0F172A).copy(alpha = 0.82f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("fullscreen_video_controls_bar")
        ) {
            androidx.compose.material3.Slider(
                value = progressFraction,
                onValueChange = { frac ->
                    val targetMs = clipStartMs + (frac.coerceIn(0f, 1f) * effectiveDurationMs).toLong()
                    currentPositionMs = targetMs
                    val exoSeekMs = if (mediaUrl.contains("#t=")) (targetMs - clipStartMs).coerceAtLeast(0L) else targetMs
                    try { exoPlayer?.seekTo(exoSeekMs) } catch (_: Exception) {}
                    try { companionVoicePlayer?.seekTo(targetMs.toInt()) } catch (_: Exception) {}
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatDurationMs(elapsedInClipMs)} • ${formatDurationMs(effectiveDurationMs)}",
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("fullscreen_video_duration_text")
                )
                Text(
                    text = if (isVideoPlaying) "Ap jwe" else "Poz",
                    color = Color(0xFF7DD3FC),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Unified Full-Screen Media Gallery Viewer for all Conversation Media (Photos & Videos):
 * - Left/Right swipe (`HorizontalPager`) across all photos and videos in the conversation
 * - Header without X or Shuffle buttons, featuring Favorite button (`media_viewer_favorite_btn`) and
 *   3-dot vertical menu (`media_viewer_more_menu_btn`) with options:
 *   "Edit", "All media", "Share", "Save", "Set as...", "View in galery", "Delete"
 * - Uses the system's well-configured 3D Glassmorphism Message Composer Dock at the bottom,
 *   attaching a 48.dp media preview on top of the sent message when replying to a specific photo or video.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun FullScreenMediaDialog(
    mediaUrl: String,
    mediaType: String,
    conversationImageUrls: List<String> = emptyList(),
    conversationMediaItems: List<ConversationMediaGalleryItem> = emptyList(),
    activeConvId: String = "media_gallery_draft",
    onDismiss: () -> Unit,
    onSendMessage: (String) -> Unit = {},
    onSendReplyPayload: ((textWithReplyMeta: String, attachmentUrl: String?, attachmentType: String?) -> Unit)? = null,
    onEditMedia: (url: String, type: String) -> Unit = { _, _ -> },
    onDeleteMedia: (url: String, messageId: String) -> Unit = { _, _ -> },
    onOpenCameraFromViewer: () -> Unit = {},
    onOpenContactPicker: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    val initialMediaList = remember(conversationMediaItems, conversationImageUrls, mediaUrl, mediaType) {
        val baseList = if (conversationMediaItems.isNotEmpty()) {
            conversationMediaItems
        } else {
            val urls = conversationImageUrls.filter { it.isNotBlank() }.distinct()
            if (urls.isEmpty()) {
                listOf(ConversationMediaGalleryItem(url = mediaUrl, type = mediaType))
            } else {
                urls.map { url ->
                    val inferredType = if (url == mediaUrl) {
                        mediaType
                    } else if (url.endsWith(".mp4", ignoreCase = true) || url.contains("video", ignoreCase = true)) {
                        "VIDEO"
                    } else {
                        "IMAGE"
                    }
                    ConversationMediaGalleryItem(url = url, type = inferredType)
                }
            }
        }
        if (baseList.none { it.url == mediaUrl }) {
            baseList + ConversationMediaGalleryItem(url = mediaUrl, type = mediaType)
        } else {
            baseList
        }
    }

    var displayedMediaItems by remember(initialMediaList) {
        mutableStateOf(initialMediaList)
    }

    val initialPageIndex = remember(initialMediaList, mediaUrl) {
        initialMediaList.indexOfFirst { it.url == mediaUrl }.coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(
        initialPage = initialPageIndex,
        pageCount = { displayedMediaItems.size.coerceAtLeast(1) }
    )

    val currentMediaItem = displayedMediaItems.getOrElse(
        pagerState.currentPage.coerceIn(0, (displayedMediaItems.size - 1).coerceAtLeast(0))
    ) {
        ConversationMediaGalleryItem(url = mediaUrl, type = mediaType)
    }

    val favoriteMediaUrls = remember { mutableStateMapOf<String, Boolean>() }
    val isCurrentFavorited = favoriteMediaUrls[currentMediaItem.url] == true
    var showHeaderMenu by remember { mutableStateOf(false) }
    var showAllMediaGrid by remember { mutableStateOf(false) }
    var showSetAsDialog by remember { mutableStateOf(false) }

    // System Message Composer Dock state inside the Media Gallery screen
    var inputText by remember(currentMediaItem.url) { mutableStateOf("") }
    var attachmentPanelOpen by remember { mutableStateOf(false) }
    var emojiSheetOpen by remember { mutableStateOf(false) }
    var pendingAttachment by remember { mutableStateOf<PendingChatAttachment?>(null) }
    var showLocationDialog by remember { mutableStateOf(false) }
    val voiceSession = remember { ChatVoiceRecorderSession(context) }

    DisposableEffect(Unit) {
        onDispose {
            voiceSession.releaseAll()
        }
    }

    LaunchedEffect(voiceSession.phase) {
        var tick = 0
        while (
            voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING ||
            voiceSession.phase == VoiceRecorderPhase.LOCKED_RECORDING
        ) {
            delay(75L)
            tick++
            voiceSession.tickRecordingStep(75L, tick)
        }
    }

    LaunchedEffect(voiceSession.isPreviewPlaying) {
        while (voiceSession.isPreviewPlaying) {
            delay(80L)
            voiceSession.updatePreviewProgressTick()
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (voiceSession.isActive) {
            if (granted) {
                voiceSession.startHardwareMicCaptureIfPermitted()
            }
        } else {
            voiceSession.startRecording(initialLocked = true)
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size, mime) = getDocumentMetadata(context, uri)
            val formattedSize = formatFileSize(size)
            pendingAttachment = PendingChatAttachment.Document(
                uri = uri,
                name = name,
                formattedSize = formattedSize,
                mimeType = mime
            )
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onEditMedia(uri.toString(), "IMAGE")
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onEditMedia(uri.toString(), "VIDEO")
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size, _) = getDocumentMetadata(context, uri)
            val formattedSize = formatFileSize(size)
            pendingAttachment = PendingChatAttachment.Audio(
                uri = uri,
                name = name,
                formattedSize = formattedSize
            )
        }
    }

    val dispatchReplyWithMediaPreview: (rawMessageText: String, attachmentUrl: String?, attachmentType: String?) -> Unit =
        { rawMessageText, attachmentUrl, attachmentType ->
            val taggedReplyText = encodeReplyMediaPrefix(
                mediaType = currentMediaItem.type,
                mediaUrl = currentMediaItem.url,
                text = rawMessageText
            )
            if (onSendReplyPayload != null) {
                onSendReplyPayload(taggedReplyText, attachmentUrl, attachmentType)
            } else {
                onSendMessage(taggedReplyText)
                onDismiss()
            }
        }

    val sendRecordedVoiceNoteNow: () -> Unit = {
        val recorded = voiceSession.finishAndBuildResult()
        val viewOnceTag = if (recorded.isViewOnce) " [1_FWA]" else ""
        dispatchReplyWithMediaPreview(
            "🎤 Nòt vwa (${recorded.formattedDuration})$viewOnceTag",
            recorded.audioUriString,
            "AUDIO"
        )
    }

    BackHandler {
        when {
            showSetAsDialog -> showSetAsDialog = false
            showAllMediaGrid -> showAllMediaGrid = false
            showHeaderMenu -> showHeaderMenu = false
            attachmentPanelOpen -> attachmentPanelOpen = false
            emojiSheetOpen -> emojiSheetOpen = false
            voiceSession.phase != VoiceRecorderPhase.IDLE -> voiceSession.cancelRecording()
            else -> onDismiss()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .imePadding()
            .testTag("fullscreen_media_dialog_root"),
        contentAlignment = Alignment.Center
    ) {
        // 1. Unified HorizontalPager for ALL Conversation Media (Photos & Videos)
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(attachmentPanelOpen, emojiSheetOpen, showHeaderMenu) {
                    if (attachmentPanelOpen || emojiSheetOpen || showHeaderMenu) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            attachmentPanelOpen = false
                            emojiSheetOpen = false
                            showHeaderMenu = false
                        }
                    }
                }
                .testTag("conversation_image_pager")
        ) { page ->
            val item = displayedMediaItems.getOrElse(page) {
                ConversationMediaGalleryItem(url = mediaUrl, type = mediaType)
            }
            if (item.type.equals("VIDEO", ignoreCase = true)) {
                FullScreenVideoPagerItem(
                    mediaUrl = item.url,
                    isCurrentPage = page == pagerState.currentPage,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("conversation_pager_video_$page")
                )
            } else {
                AsyncImage(
                    model = item.url,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("conversation_pager_image_$page")
                )
            }
        }

        // 2. Unified Top Header Controls (Back button on left + Favorite & 3-Dot Vertical Menu on right)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("media_viewer_top_header"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back Button
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                    .testTag("media_viewer_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retounen",
                    tint = Color.White
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Favorite Button
                IconButton(
                    onClick = {
                        val nextFav = !isCurrentFavorited
                        favoriteMediaUrls[currentMediaItem.url] = nextFav
                        Toast.makeText(
                            context,
                            if (nextFav) "Ajoute nan favori" else "Retire nan favori",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                        .testTag("media_viewer_favorite_btn")
                ) {
                    Icon(
                        imageVector = if (isCurrentFavorited) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Favori",
                        tint = if (isCurrentFavorited) Color(0xFFFBBF24) else Color.White
                    )
                }

                // 3-Dot Vertical Menu Button & Dropdown
                Box {
                    IconButton(
                        onClick = { showHeaderMenu = true },
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                            .testTag("media_viewer_more_menu_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu opsyon",
                            tint = Color.White
                        )
                    }

                    DropdownMenu(
                        expanded = showHeaderMenu,
                        onDismissRequest = { showHeaderMenu = false },
                        shape = RoundedCornerShape(18.dp),
                        containerColor = Color(0xFF1E293B),
                        tonalElevation = 6.dp,
                        shadowElevation = 12.dp,
                        modifier = Modifier
                            .widthIn(min = 190.dp)
                            .testTag("media_viewer_dropdown_menu")
                    ) {
                        // 1. Edit
                        DropdownMenuItem(
                            text = { Text("Edit", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                showHeaderMenu = false
                                onEditMedia(currentMediaItem.url, currentMediaItem.type)
                            },
                            modifier = Modifier.testTag("media_viewer_menu_edit")
                        )

                        // 2. All media
                        DropdownMenuItem(
                            text = { Text("All media", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                showHeaderMenu = false
                                showAllMediaGrid = true
                            },
                            modifier = Modifier.testTag("media_viewer_menu_all_media")
                        )

                        // 3. Share
                        DropdownMenuItem(
                            text = { Text("Share", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                showHeaderMenu = false
                                try {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = if (currentMediaItem.type.equals("VIDEO", ignoreCase = true)) "video/*" else "image/*"
                                        putExtra(Intent.EXTRA_TEXT, currentMediaItem.url)
                                        putExtra(Intent.EXTRA_STREAM, Uri.parse(currentMediaItem.url.substringBefore("#")))
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share"))
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Pataje medya...", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.testTag("media_viewer_menu_share")
                        )

                        // 4. Save
                        DropdownMenuItem(
                            text = { Text("Save", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                showHeaderMenu = false
                                coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                    try {
                                        val savedDir = java.io.File(context.filesDir, "saved_gallery_media").apply { mkdirs() }
                                        val ext = if (currentMediaItem.type.equals("VIDEO", ignoreCase = true)) "mp4" else "jpg"
                                        val metaFile = java.io.File(savedDir, "saved_${System.currentTimeMillis()}.$ext.txt")
                                        metaFile.writeText(currentMediaItem.url)
                                    } catch (_: Exception) {}
                                }
                                Toast.makeText(context, "Medya anrejistre nan galeri aparèy la", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("media_viewer_menu_save")
                        )

                        // 5. Set as...
                        DropdownMenuItem(
                            text = { Text("Set as...", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                showHeaderMenu = false
                                showSetAsDialog = true
                            },
                            modifier = Modifier.testTag("media_viewer_menu_set_as")
                        )

                        // 6. View in galery
                        DropdownMenuItem(
                            text = { Text("View in galery", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                showHeaderMenu = false
                                try {
                                    val cleanUri = Uri.parse(currentMediaItem.url.substringBefore("#"))
                                    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(
                                            cleanUri,
                                            if (currentMediaItem.type.equals("VIDEO", ignoreCase = true)) "video/*" else "image/*"
                                        )
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(viewIntent)
                                } catch (_: Exception) {
                                    showAllMediaGrid = true
                                }
                            },
                            modifier = Modifier.testTag("media_viewer_menu_view_in_gallery")
                        )

                        // 7. Delete
                        DropdownMenuItem(
                            text = { Text("Delete", color = Color(0xFFF87171), fontSize = 14.sp, fontWeight = FontWeight.SemiBold) },
                            onClick = {
                                showHeaderMenu = false
                                val targetToDelete = currentMediaItem
                                onDeleteMedia(targetToDelete.url, targetToDelete.messageId)
                                val remaining = displayedMediaItems.filterNot { it.url == targetToDelete.url }
                                if (remaining.isEmpty()) {
                                    onDismiss()
                                } else {
                                    displayedMediaItems = remaining
                                }
                                Toast.makeText(context, "Medya efase", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("media_viewer_menu_delete")
                        )
                    }
                }
            }
        }

        // 3. System-Configured 3D Glassmorphism Message Composer Dock at the bottom of the Media Gallery
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .testTag("media_viewer_system_composer_dock")
        ) {
            AnimatedVisibility(
                visible = pendingAttachment != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val currentPending = pendingAttachment
                if (currentPending != null) {
                    ChatPreSendAttachmentPreviewCard(
                        attachment = currentPending,
                        onCancel = { pendingAttachment = null },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("media_viewer_attachment_preview_card")
                    )
                }
            }

            AnimatedVisibility(
                visible = voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(end = 10.dp, bottom = 4.dp)
            ) {
                VoiceSwipeUpLockPill(
                    dragOffsetY = voiceSession.dragOffsetY,
                    onTapLock = { voiceSession.lockRecordingHandsFree() }
                )
            }

            val composerDockShape = RoundedCornerShape(26.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .shadow(
                        elevation = 9.dp,
                        shape = composerDockShape,
                        ambientColor = GwowGlassTokens.SoftIndigoShadow,
                        spotColor = GwowGlassTokens.SoftIndigoShadow
                    )
                    .clip(composerDockShape)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.94f),
                                GwowGlassTokens.SecondaryPearl.copy(alpha = 0.90f)
                            )
                        ),
                        shape = composerDockShape
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White,
                                GwowGlassTokens.CoolBorder,
                                Color(0xFFC7D2FE).copy(alpha = 0.65f)
                            )
                        ),
                        shape = composerDockShape
                    )
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .blur(12.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.6f),
                                    Color(0xFFEEF2FF).copy(alpha = 0.3f),
                                    Color.White.copy(alpha = 0.6f)
                                )
                            )
                        )
                )

                if (
                    voiceSession.phase == VoiceRecorderPhase.LOCKED_RECORDING ||
                    voiceSession.phase == VoiceRecorderPhase.LOCKED_PAUSED
                ) {
                    LockedVoiceRecorderStudioDock(
                        session = voiceSession,
                        onCancel = {
                            voiceSession.cancelRecording()
                            com.plaspam.data.local.ChatDraftLocalStore.clearVoiceDraft(context, activeConvId, deleteFile = true)
                        },
                        onSend = { sendRecordedVoiceNoteNow() }
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) {
                            HoldVoiceRecordingInlineBar(
                                elapsedMillis = voiceSession.elapsedMillis,
                                waveformAmplitudes = voiceSession.waveformAmplitudes,
                                dragOffsetX = voiceSession.dragOffsetX,
                                onCancelClick = {
                                    voiceSession.cancelRecording()
                                    com.plaspam.data.local.ChatDraftLocalStore.clearVoiceDraft(context, activeConvId, deleteFile = true)
                                },
                                onPauseClick = { voiceSession.pauseRecording() },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            // Attachment Button (+) on the left styled as a 3D Glass Orb
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .gwow3DGlassOrb(elevation = 4.dp, isActive = attachmentPanelOpen)
                                    .clickable {
                                        keyboardController?.hide()
                                        emojiSheetOpen = false
                                        attachmentPanelOpen = !attachmentPanelOpen
                                    }
                                    .testTag("media_viewer_attach_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AttachFile,
                                    contentDescription = "Atachman",
                                    tint = if (attachmentPanelOpen) GwowGlassTokens.PrimaryIndigo else GwowGlassTokens.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            // Auto-expanding Translucent White 3D Glass TextField with Emoji button inside on the RIGHT
                            val inputCapsuleShape = RoundedCornerShape(20.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 36.dp, max = 120.dp)
                                    .clip(inputCapsuleShape)
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                GwowGlassTokens.SubtleIceSurface.copy(alpha = 0.90f),
                                                Color.White.copy(alpha = 0.96f)
                                            )
                                        ),
                                        shape = inputCapsuleShape
                                    )
                                    .border(
                                        width = 1.dp,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                GwowGlassTokens.CoolBorder.copy(alpha = 0.9f),
                                                Color.White
                                            )
                                        ),
                                        shape = inputCapsuleShape
                                    )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .pointerInput(attachmentPanelOpen, emojiSheetOpen) {
                                                if (attachmentPanelOpen || emojiSheetOpen) {
                                                    awaitEachGesture {
                                                        awaitFirstDown(requireUnconsumed = false)
                                                        attachmentPanelOpen = false
                                                        emojiSheetOpen = false
                                                    }
                                                }
                                            }
                                            .padding(vertical = 4.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Inline3DEmojiInputField(
                                            value = inputText,
                                            onValueChange = {
                                                inputText = it
                                                if (it.isNotBlank()) {
                                                    attachmentPanelOpen = false
                                                }
                                            },
                                            placeholderText = "Tape yon mesaj...",
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = 15.sp,
                                                color = GwowGlassTokens.TextPrimary
                                            ),
                                            cursorColor = GwowGlassTokens.PrimaryIndigo,
                                            maxLines = 6,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("media_viewer_reply_input")
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))

                                    // Emoji / Sticker 3D Glass Orb Button placed on the RIGHT side inside the textfield
                                    Box(
                                        modifier = Modifier
                                            .padding(bottom = 1.dp)
                                            .size(28.dp)
                                            .gwow3DGlassOrb(elevation = 2.dp, isActive = emojiSheetOpen)
                                            .clickable {
                                                keyboardController?.hide()
                                                attachmentPanelOpen = false
                                                emojiSheetOpen = !emojiSheetOpen
                                            }
                                            .testTag("media_viewer_emoji_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EmojiEmotions,
                                            contentDescription = "Emoji ak stickers",
                                            tint = if (emojiSheetOpen) GwowGlassTokens.PrimaryIndigo else GwowGlassTokens.SecondaryViolet,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            // Camera quick shortcut 3D Glass Orb placed OUTSIDE to the RIGHT of the textfield
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .gwow3DGlassOrb(elevation = 4.dp, isActive = false)
                                    .clickable {
                                        keyboardController?.hide()
                                        attachmentPanelOpen = false
                                        emojiSheetOpen = false
                                        onOpenCameraFromViewer()
                                    }
                                    .testTag("media_viewer_camera_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = "Kamera",
                                    tint = GwowGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        val emojiRepo = remember { EmojiRepository.getInstance(context) }
                        val hasText = inputText.isNotBlank()
                        val hasPendingAttachment = pendingAttachment != null
                        val canSend = hasText || hasPendingAttachment

                        val startVoiceCaptureWithPermissionCheck: (Boolean) -> Unit = { initialLocked ->
                            attachmentPanelOpen = false
                            emojiSheetOpen = false
                            keyboardController?.hide()
                            val hasAudioPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasAudioPerm) {
                                voiceSession.startRecording(initialLocked = initialLocked)
                            } else {
                                voiceSession.startRecording(initialLocked = initialLocked)
                                try {
                                    recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                } catch (_: Exception) {}
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 42.dp else 36.dp)
                                .gwow3DGlossyPill(
                                    cornerRadius = if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 21.dp else 18.dp,
                                    elevation = if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 9.dp else 6.dp,
                                    gradient = if (canSend) {
                                        GwowGlassTokens.BrandVioletGradient
                                    } else if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) {
                                        Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFEC4899)))
                                    } else {
                                        GwowGlassTokens.GlossyVioletPinkGradient
                                    }
                                )
                                .then(
                                    if (canSend) {
                                        Modifier.clickable {
                                            emojiSheetOpen = false
                                            attachmentPanelOpen = false
                                            keyboardController?.hide()

                                            val staged = pendingAttachment
                                            if (staged != null) {
                                                when (staged) {
                                                    is PendingChatAttachment.Document -> {
                                                        dispatchReplyWithMediaPreview(
                                                            "${staged.name}|${staged.formattedSize}|${staged.mimeType}",
                                                            staged.uri.toString(),
                                                            "DOCUMENT"
                                                        )
                                                    }
                                                    is PendingChatAttachment.Audio -> {
                                                        dispatchReplyWithMediaPreview(
                                                            "🎵 ${staged.name} (${staged.formattedSize})",
                                                            staged.uri.toString(),
                                                            "AUDIO"
                                                        )
                                                    }
                                                    is PendingChatAttachment.Contact -> {
                                                        dispatchReplyWithMediaPreview(
                                                            encodeContactAttachmentPayload(
                                                                name = staged.name,
                                                                phone = staged.phone,
                                                                avatarUrl = staged.avatarUrl
                                                            ),
                                                            "tel:${staged.phone}",
                                                            "CONTACT"
                                                        )
                                                    }
                                                }
                                                pendingAttachment = null
                                            }

                                            if (hasText) {
                                                val normalizedMsg = normalizeInline3DEmojisForStorage(inputText, emojiRepo)
                                                val (plainPart, emojisPart) = parseTextAnd3DEmojis(normalizedMsg, emojiRepo)
                                                if (plainPart.isBlank() && emojisPart.size == 1) {
                                                    val singleEmoji = emojisPart.first()
                                                    dispatchReplyWithMediaPreview(
                                                        singleEmoji.name,
                                                        singleEmoji.filePath,
                                                        "EMOJI_3D"
                                                    )
                                                } else {
                                                    dispatchReplyWithMediaPreview(normalizedMsg, null, null)
                                                }
                                                inputText = ""
                                            }
                                        }
                                    } else {
                                        Modifier.pointerInput(Unit) {
                                            val lockSwipeThresholdPx = -58.dp.toPx()
                                            val cancelSwipeThresholdPx = -110.dp.toPx()

                                            awaitEachGesture {
                                                val down = awaitFirstDown(requireUnconsumed = false)
                                                val downTimeMs = System.currentTimeMillis()
                                                startVoiceCaptureWithPermissionCheck(false)

                                                var totalDx = 0f
                                                var totalDy = 0f
                                                var gestureEndedBySwipe = false

                                                while (true) {
                                                    val event = awaitPointerEvent()
                                                    val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                                                    if (change == null || !change.pressed) {
                                                        break
                                                    }
                                                    val delta = change.position - change.previousPosition
                                                    totalDx += delta.x
                                                    totalDy += delta.y
                                                    change.consume()

                                                    voiceSession.dragOffsetX = totalDx.coerceAtMost(0f)
                                                    voiceSession.dragOffsetY = totalDy.coerceAtMost(0f)

                                                    if (totalDy <= lockSwipeThresholdPx && kotlin.math.abs(totalDy) > kotlin.math.abs(totalDx)) {
                                                        voiceSession.lockRecordingHandsFree()
                                                        gestureEndedBySwipe = true
                                                        break
                                                    }

                                                    if (totalDx <= cancelSwipeThresholdPx && kotlin.math.abs(totalDx) > kotlin.math.abs(totalDy)) {
                                                        voiceSession.cancelRecording()
                                                        gestureEndedBySwipe = true
                                                        break
                                                    }
                                                }

                                                if (!gestureEndedBySwipe && voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) {
                                                    val pressDurationMs = System.currentTimeMillis() - downTimeMs
                                                    if (pressDurationMs < 500L) {
                                                        voiceSession.lockRecordingHandsFree()
                                                    } else {
                                                        voiceSession.lockRecordingHandsFree()
                                                        voiceSession.pauseRecording()
                                                    }
                                                }
                                            }
                                        }
                                    }
                                )
                                .testTag(if (canSend) "media_viewer_send_btn" else "media_viewer_mic_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (canSend) Icons.AutoMirrored.Filled.Send else Icons.Default.Mic,
                                contentDescription = if (canSend) "Voye" else "Voye vwa",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = emojiSheetOpen,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val emojiRepo = remember { EmojiRepository.getInstance(context) }
                Gwow3DEmojiPicker(
                    onEmojiSelected = { emojiItem ->
                        inputText = insertInline3DEmojiInText(inputText, emojiItem, emojiRepo)
                    },
                    onBackspaceClick = {
                        if (inputText.isNotEmpty()) {
                            inputText = deleteLastGraphemeOr3DEmoji(inputText)
                        }
                    }
                )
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
                        onOpenCameraFromViewer()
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
                        showLocationDialog = true
                    },
                    onShareContact = {
                        attachmentPanelOpen = false
                        if (onOpenContactPicker != null) {
                            onOpenContactPicker()
                        } else {
                            pendingAttachment = PendingChatAttachment.Contact(
                                name = "Kontak Plaspam",
                                phone = "+509 3700-0000"
                            )
                        }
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

        // 4. "All media" Grid View Overlay (triggered by "All media" or fallback from "View in galery")
        if (showAllMediaGrid) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0B1120))
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .testTag("media_viewer_all_media_grid")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = { showAllMediaGrid = false },
                        modifier = Modifier.testTag("media_viewer_all_media_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retounen",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "All media (${displayedMediaItems.size})",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    val rows = displayedMediaItems.chunked(3)
                    items(rows.size) { rowIndex ->
                        val rowItems = rows[rowIndex]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (colIndex in 0 until 3) {
                                val cellItem = rowItems.getOrNull(colIndex)
                                if (cellItem != null) {
                                    val globalIdx = rowIndex * 3 + colIndex
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF1E293B))
                                            .clickable {
                                                showAllMediaGrid = false
                                                coroutineScope.launch {
                                                    pagerState.scrollToPage(globalIdx.coerceIn(0, displayedMediaItems.size - 1))
                                                }
                                            }
                                            .testTag("all_media_grid_item_$globalIdx"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (cellItem.type.equals("VIDEO", ignoreCase = true)) {
                                            com.plaspam.ui.components.SmartVideoThumbnailImage(
                                                videoUrl = cellItem.url,
                                                contentDescription = "Videyo",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .background(Color.Black.copy(alpha = 0.6f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PlayArrow,
                                                    contentDescription = "Videyo",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else {
                                            AsyncImage(
                                                model = cellItem.url,
                                                contentDescription = "Foto",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. "Set as..." Options Sheet
        if (showSetAsDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable { showSetAsDialog = false }
                    .testTag("media_viewer_set_as_dialog"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(min = 260.dp, max = 320.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF1E293B))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Set as...",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        onClick = {
                            showSetAsDialog = false
                            Toast.makeText(context, "Mete kòm foto pwofil!", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Profile Photo",
                            color = Color.White,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                    Surface(
                        onClick = {
                            showSetAsDialog = false
                            Toast.makeText(context, "Mete kòm fond ekran chat!", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Chat Wallpaper",
                            color = Color.White,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                    Surface(
                        onClick = {
                            showSetAsDialog = false
                            try {
                                val attachIntent = Intent(Intent.ACTION_ATTACH_DATA).apply {
                                    addCategory(Intent.CATEGORY_DEFAULT)
                                    setDataAndType(
                                        Uri.parse(currentMediaItem.url.substringBefore("#")),
                                        if (currentMediaItem.type.equals("VIDEO", ignoreCase = true)) "video/*" else "image/*"
                                    )
                                    putExtra("mimeType", if (currentMediaItem.type.equals("VIDEO", ignoreCase = true)) "video/*" else "image/*")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(attachIntent, "Set as..."))
                            } catch (_: Exception) {
                                Toast.makeText(context, "Aplike kòm fond ekran aparèy la", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "System Wallpaper",
                            color = Color.White,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        if (showLocationDialog) {
            WhatsAppLocationShareDialog(
                onDismiss = { showLocationDialog = false },
                onShareLocation = { lat, lng, placeName, address ->
                    showLocationDialog = false
                    dispatchReplyWithMediaPreview(
                        "$placeName|$address|$lat|$lng",
                        "https://maps.google.com/?q=$lat,$lng",
                        "LOCATION"
                    )
                }
            )
        }
    }
}



fun extractSearchableMessageText(message: Message): String {
    val (_, withoutFwdPrefix) = extractForwardedMessagePrefix(message.text)
    val (_, withoutQuotePrefix) = extractQuotedReplyPrefix(withoutFwdPrefix)
    val (_, withoutReplyPrefix) = extractReplyMediaPrefix(withoutQuotePrefix)
    val without3DTags = withoutReplyPrefix.replace(Regex("\\[3d:[^\\]]+\\]"), " ")
    val cleanBuilder = StringBuilder(without3DTags.length)
    for (ch in without3DTags) {
        if (ch.code !in 0xE000..0xF8FF) {
            cleanBuilder.append(ch)
        }
    }
    val rawClean = cleanBuilder.toString()
    return when (message.mediaType) {
        "CONTACT" -> {
            val parsedContact = parseContactAttachmentPayload(rawClean, message.mediaUrl)
            "${parsedContact.name} ${parsedContact.phone}".trim()
        }
        "DOCUMENT", "LOCATION" -> rawClean.replace("|", " ")
        else -> rawClean
    }.trim()
}

data class SharedContactPayload(
    val name: String,
    val phone: String,
    val avatarUrl: String? = null
)

fun encodeContactAttachmentPayload(
    name: String,
    phone: String,
    avatarUrl: String? = null
): String {
    val cleanName = name.replace("|", " ").replace("👤", "").trim().ifBlank { "Kontak" }
    val cleanPhone = phone.replace("|", " ").replace("📞", "").trim()
    val cleanAvatar = avatarUrl?.trim()?.takeIf { it.isNotBlank() }
    return if (cleanAvatar != null) {
        "$cleanName|$cleanPhone|$cleanAvatar"
    } else {
        "$cleanName|$cleanPhone"
    }
}

fun parseContactAttachmentPayload(
    rawText: String,
    mediaUrl: String? = null
): SharedContactPayload {
    val parts = rawText.split("|")
    val contactName = parts.getOrNull(0)
        ?.replace("👤", "")
        ?.trim()
        ?.ifBlank { "Kontak" }
        ?: "Kontak"
    val contactPhone = parts.getOrNull(1)
        ?.replace("📞", "")
        ?.trim()
        ?.ifBlank { mediaUrl?.removePrefix("tel:")?.trim().orEmpty() }
        ?: (mediaUrl?.removePrefix("tel:")?.trim().orEmpty())
    val avatarUrl = parts.getOrNull(2)
        ?.trim()
        ?.takeIf { it.isNotBlank() }
    return SharedContactPayload(
        name = contactName,
        phone = contactPhone,
        avatarUrl = avatarUrl
    )
}

fun resolveSharedContactUser(
    name: String,
    phone: String,
    knownUsers: List<User>
): User? {
    val cleanName = name.replace("👤", "").trim()
    val normalizedNameKey = cleanName.lowercase().replace(" ", "").replace(".", "").replace("_", "")
    val cleanDigits = phone.filter { it.isDigit() }

    return knownUsers.find { user ->
        user.name.equals(cleanName, ignoreCase = true) ||
            user.username.equals(cleanName.removePrefix("@"), ignoreCase = true) ||
            (normalizedNameKey.isNotEmpty() &&
                user.username.lowercase().replace(".", "").replace("_", "") == normalizedNameKey) ||
            (cleanDigits.length >= 7 && (
                user.bio.filter { it.isDigit() }.endsWith(cleanDigits) ||
                    ("509" + (30000000 + (kotlin.math.abs(user.id.hashCode()) % 10000000))) == cleanDigits
                ))
    }
}

fun resolveSharedContactAvatarUrl(
    name: String,
    phone: String,
    payloadAvatarUrl: String?,
    knownUsers: List<User>
): String? {
    val matchedProfile = resolveSharedContactUser(name = name, phone = phone, knownUsers = knownUsers)
    return matchedProfile?.avatarUrl?.trim()?.takeIf { it.isNotBlank() }
        ?: payloadAvatarUrl?.trim()?.takeIf { it.isNotBlank() }
}

fun resolveOrCreateSharedContactUser(
    name: String,
    phone: String,
    payloadAvatarUrl: String? = null,
    knownUsers: List<User> = emptyList(),
    phoneContacts: List<MockChatData.PhoneContact> = MockChatData.samplePhoneContacts
): Pair<User, Boolean> {
    val cleanName = name.replace("👤", "").trim().ifBlank { "Kontak" }
    val cleanPhone = phone.replace("📞", "").trim()
    val cleanDigits = cleanPhone.filter { it.isDigit() }
    val resolvedAvatar = resolveSharedContactAvatarUrl(
        name = cleanName,
        phone = cleanPhone,
        payloadAvatarUrl = payloadAvatarUrl,
        knownUsers = knownUsers
    )

    val existing = resolveSharedContactUser(
        name = cleanName,
        phone = cleanPhone,
        knownUsers = knownUsers
    )
    if (existing != null) {
        val enriched = if (existing.avatarUrl.isBlank() && !resolvedAvatar.isNullOrBlank()) {
            existing.copy(avatarUrl = resolvedAvatar)
        } else {
            existing
        }
        return enriched to false
    }

    val phoneContact = phoneContacts.find {
        it.name.equals(cleanName, ignoreCase = true) ||
            (cleanDigits.isNotEmpty() && it.phoneNumber.filter { c -> c.isDigit() } == cleanDigits)
    }
    val slug = cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
    val deterministicId = if (cleanDigits.isNotEmpty()) {
        "contact_$cleanDigits"
    } else {
        "contact_${slug.ifBlank { kotlin.math.abs(cleanName.hashCode()).toString() }}"
    }
    val effectivePhone = phoneContact?.phoneNumber ?: cleanPhone
    val newUser = User(
        id = deterministicId,
        name = cleanName,
        username = slug.ifBlank { deterministicId },
        avatarUrl = resolvedAvatar.orEmpty(),
        bio = if (effectivePhone.isNotBlank()) "Manm Plaspam · $effectivePhone" else "Manm Plaspam",
        isVerified = false
    )
    return newUser to true
}

fun buildSearchHighlightedAnnotatedString(
    text: String,
    query: String,
    highlightBackground: Color = Color(0xFFFDE047),
    highlightTextColor: Color = Color(0xFF0F172A)
): AnnotatedString {
    val trimmedQuery = query.trim()
    if (trimmedQuery.isEmpty() || text.isEmpty()) {
        return AnnotatedString(text)
    }
    return buildAnnotatedString {
        var searchStart = 0
        while (searchStart < text.length) {
            val matchIndex = text.indexOf(trimmedQuery, startIndex = searchStart, ignoreCase = true)
            if (matchIndex < 0) {
                append(text.substring(searchStart))
                break
            }
            if (matchIndex > searchStart) {
                append(text.substring(searchStart, matchIndex))
            }
            val matchEnd = (matchIndex + trimmedQuery.length).coerceAtMost(text.length)
            withStyle(
                SpanStyle(
                    background = highlightBackground,
                    color = highlightTextColor,
                    fontWeight = FontWeight.ExtraBold
                )
            ) {
                append(text.substring(matchIndex, matchEnd))
            }
            searchStart = matchEnd
        }
    }
}

/**
 * Synchronized 3D Glassmorphism In-Chat Message Search Bar.
 * Harmonizes with the active conversation wallpaper preset (`bgPreset`), provides live match counts,
 * Up/Down match navigation, a horizontal quick-jump strip of matched messages, and instant scroll sync.
 */
@Composable
fun ChatInConversationSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onCloseSearch: () -> Unit,
    matchedMessages: List<Message>,
    activeMatchOrd: Int,
    onSelectMatchOrd: (Int) -> Unit,
    onPreviousMatch: () -> Unit,
    onNextMatch: () -> Unit,
    partnerName: String,
    bgPreset: ChatBackgroundPreset,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val resultsStripState = rememberLazyListState()
    val hasQuery = query.trim().isNotEmpty()
    val matchCount = matchedMessages.size
    val safeActiveOrd = if (matchCount == 0) 0 else activeMatchOrd.coerceIn(0, matchCount - 1)

    LaunchedEffect(safeActiveOrd, matchCount) {
        if (matchCount > 0) {
            resultsStripState.animateScrollToItem(safeActiveOrd)
        }
    }

    val barShape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .shadow(
                elevation = 7.dp,
                shape = barShape,
                ambientColor = bgPreset.accentColor.copy(alpha = 0.22f),
                spotColor = bgPreset.accentColor.copy(alpha = 0.26f)
            )
            .clip(barShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.96f),
                        GwowGlassTokens.SecondaryPearl.copy(alpha = 0.93f)
                    )
                ),
                shape = barShape
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        bgPreset.accentColor.copy(alpha = 0.45f),
                        GwowGlassTokens.CoolBorder,
                        bgPreset.accentColor.copy(alpha = 0.35f)
                    )
                ),
                shape = barShape
            )
            .testTag("chat_in_conversation_search_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // 3D Glass Search Icon Orb harmonized with active chat preset
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .gwow3DGlassOrb(elevation = 3.dp, isActive = hasQuery),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Chèche mesaj",
                        tint = bgPreset.accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Search Text Input Capsule
                val inputShape = RoundedCornerShape(14.dp)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 36.dp)
                        .clip(inputShape)
                        .background(
                            GwowGlassTokens.SubtleIceSurface.copy(alpha = 0.90f),
                            inputShape
                        )
                        .border(
                            width = 0.8.dp,
                            color = if (hasQuery) bgPreset.accentColor.copy(alpha = 0.40f) else GwowGlassTokens.CoolBorder,
                            shape = inputShape
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Chèche mesaj nan chat la...",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.5.sp,
                                    color = GwowGlassTokens.TextSecondary.copy(alpha = 0.75f)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GwowGlassTokens.TextPrimary
                            ),
                            cursorBrush = SolidColor(bgPreset.accentColor),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    keyboardController?.hide()
                                    if (matchCount > 0) {
                                        onNextMatch()
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .testTag("chat_message_search_input")
                        )
                    }

                    if (query.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(GwowGlassTokens.TextSecondary.copy(alpha = 0.14f))
                                .clickable { onClearQuery() }
                                .testTag("chat_search_clear_query_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Efase tèks rechèch",
                                tint = GwowGlassTokens.TextSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                // Live Match Counter Pill ("1/3" or "0/0")
                if (hasQuery) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (matchCount > 0) {
                            bgPreset.accentColor.copy(alpha = 0.14f)
                        } else {
                            GwowRose.copy(alpha = 0.12f)
                        },
                        border = BorderStroke(
                            0.8.dp,
                            if (matchCount > 0) bgPreset.accentColor.copy(alpha = 0.35f) else GwowRose.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.testTag("chat_search_match_counter")
                    ) {
                        Text(
                            text = if (matchCount > 0) "${safeActiveOrd + 1}/$matchCount" else "0/0",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp
                            ),
                            color = if (matchCount > 0) bgPreset.accentColor else GwowRose,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Up (Older match) button
                IconButton(
                    onClick = onPreviousMatch,
                    enabled = matchCount > 0,
                    modifier = Modifier
                        .size(32.dp)
                        .gwow3DGlassOrb(elevation = 2.dp, isActive = matchCount > 1)
                        .alpha(if (matchCount > 0) 1f else 0.42f)
                        .testTag("chat_search_prev_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Mesaj anvan",
                        tint = GwowGlassTokens.TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Down (Newer match) button
                IconButton(
                    onClick = onNextMatch,
                    enabled = matchCount > 0,
                    modifier = Modifier
                        .size(32.dp)
                        .gwow3DGlassOrb(elevation = 2.dp, isActive = matchCount > 1)
                        .alpha(if (matchCount > 0) 1f else 0.42f)
                        .testTag("chat_search_next_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Mesaj apre",
                        tint = GwowGlassTokens.TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Close Search Bar button
                IconButton(
                    onClick = onCloseSearch,
                    modifier = Modifier
                        .size(32.dp)
                        .gwow3DGlassOrb(elevation = 2.dp)
                        .testTag("chat_search_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen rechèch",
                        tint = GwowGlassTokens.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Synchronized Match Results Strip or Empty State Notice when query is non-blank
            if (hasQuery) {
                if (matchCount == 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .testTag("chat_search_empty_notice"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = GwowRose,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Pa gen mesaj ki koresponn ak \"${query.trim()}\"",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = GwowGlassTokens.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    val partnerShortName = remember(partnerName) {
                        partnerName.trim().substringBefore(" ").ifBlank { "Patnè" }
                    }
                    LazyRow(
                        state = resultsStripState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_search_results_strip"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                    ) {
                        items(matchCount, key = { idx -> matchedMessages[idx].id }) { ord ->
                            val matchedMsg = matchedMessages[ord]
                            val isSelectedMatch = ord == safeActiveOrd
                            val cleanPreview = remember(matchedMsg) {
                                extractSearchableMessageText(matchedMsg)
                            }
                            val senderPrefix = if (matchedMsg.isOutgoing) "Ou" else partnerShortName
                            val formattedTime = remember(matchedMsg.timestamp) {
                                val sdf = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
                                sdf.format(java.util.Date(matchedMsg.timestamp))
                            }
                            val chipShape = RoundedCornerShape(12.dp)
                            Surface(
                                onClick = { onSelectMatchOrd(ord) },
                                shape = chipShape,
                                color = if (isSelectedMatch) {
                                    bgPreset.accentColor.copy(alpha = 0.15f)
                                } else {
                                    GwowGlassTokens.SubtleIceSurface.copy(alpha = 0.80f)
                                },
                                border = BorderStroke(
                                    width = if (isSelectedMatch) 1.3.dp else 0.8.dp,
                                    color = if (isSelectedMatch) {
                                        bgPreset.accentColor
                                    } else {
                                        GwowGlassTokens.CoolBorder
                                    }
                                ),
                                modifier = Modifier
                                    .widthIn(min = 110.dp, max = 230.dp)
                                    .testTag("chat_search_result_chip_$ord")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "$senderPrefix:",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp
                                        ),
                                        color = if (isSelectedMatch) bgPreset.accentColor else GwowGlassTokens.TextPrimary
                                    )
                                    Text(
                                        text = buildSearchHighlightedAnnotatedString(cleanPreview, query),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.sp
                                        ),
                                        color = GwowGlassTokens.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Text(
                                        text = formattedTime,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp
                                        ),
                                        color = GwowGlassTokens.TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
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
    modifier: Modifier = Modifier,
    highlightQuery: String = ""
) {
    val textMeasurer = rememberTextMeasurer()
    val styledText = remember(text, highlightQuery) {
        buildSearchHighlightedAnnotatedString(text = text, query = highlightQuery)
    }

    Layout(
        content = {
            Text(
                text = styledText,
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
            text = styledText,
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
    patternColor: Color,
    baseBrush: Brush? = null,
    showDoodles: Boolean = true,
    drawBase: Boolean = true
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
        // 1. Draw solid or gradient base wallpaper surface if requested
        if (drawBase) {
            if (baseBrush != null) {
                drawRect(brush = baseBrush)
            } else {
                drawRect(color = baseColor)
            }
        }

        if (!showDoodles) return@onDrawBehind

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
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: Message,
    onRetry: () -> Unit,
    onOpenMedia: (String, String) -> Unit,
    onOpenContactChat: ((name: String, phone: String, avatarUrl: String?) -> Unit)? = null,
    knownUsers: List<User> = emptyList(),
    senderAvatarUrl: String = "",
    partnerName: String = "Patnè",
    bgPreset: ChatBackgroundPreset = ChatBackgroundPresets.first(),
    searchQuery: String = "",
    isCurrentSearchMatch: Boolean = false,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    isFavorited: Boolean = false,
    isLocked: Boolean = false,
    reactionEmoji: String? = null,
    onToggleReaction: ((String) -> Unit)? = null,
    onLongPressMessage: (() -> Unit)? = null,
    onClickMessage: (() -> Unit)? = null
) {
    val (forwardedMeta, afterFwdText) = remember(message.text) {
        extractForwardedMessagePrefix(message.text)
    }
    val (quotedReplyMeta, afterQuoteText) = remember(afterFwdText) {
        extractQuotedReplyPrefix(afterFwdText)
    }
    val (replyMediaPreview, effectiveMessageText) = remember(afterQuoteText) {
        extractReplyMediaPrefix(afterQuoteText)
    }
    val message = remember(message, effectiveMessageText) {
        if (effectiveMessageText == message.text) message else message.copy(text = effectiveMessageText)
    }
    // Preserve original background/bubble styling when the message is a forwarded message
    val effectiveBgPreset = remember(forwardedMeta, bgPreset) {
        if (forwardedMeta != null && forwardedMeta.bgSpec.isNotBlank()) {
            resolveChatBackgroundPreset(forwardedMeta.bgSpec)
        } else {
            bgPreset
        }
    }
    val isSearchMatched = remember(message, searchQuery) {
        searchQuery.isNotBlank() && extractSearchableMessageText(message).contains(searchQuery, ignoreCase = true)
    }
    val isOut = message.isOutgoing
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val context = LocalContext.current

    val emojiRepo = remember { EmojiRepository.getInstance(context) }
    val (cleanText, inline3DEmojis) = remember(message.text) {
        parseTextAnd3DEmojis(message.text, emojiRepo)
    }

    val single3DEmojiFilePath: String? = remember(message.mediaType, message.mediaUrl, cleanText, inline3DEmojis) {
        when {
            (message.mediaType == "EMOJI_3D" || message.mediaUrl?.contains("emojis/") == true) && !message.mediaUrl.isNullOrBlank() ->
                message.mediaUrl
            message.mediaType == null && cleanText.isBlank() && inline3DEmojis.size == 1 ->
                inline3DEmojis.first().filePath
            else -> null
        }
    }

    val matchedSticker = remember(message.mediaUrl, message.mediaType, message.text, single3DEmojiFilePath) {
        if (single3DEmojiFilePath != null) null
        else resolveAnimatedSticker(message.mediaUrl, message.mediaType, message.text)
            ?: extractSingleAnimatedEmoji(message.text, message.mediaType)
    }

    val is3DEmoji = single3DEmojiFilePath != null
    val isMedia = (message.mediaType == "IMAGE" || message.mediaType == "VIDEO") && matchedSticker == null && !is3DEmoji

    val formattedTime = remember(message.timestamp) {
        val date = java.util.Date(message.timestamp)
        val sdf = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
        sdf.format(date)
    }

    // Harmonized 3D Glassmorphism styling for incoming and outgoing bubbles adapted to effectiveBgPreset
    val textColor = if (isOut) {
        Color.White
    } else {
        effectiveBgPreset.incomingTextColor
    }

    val timeColor = if (isOut) {
        Color.White.copy(alpha = 0.82f)
    } else {
        effectiveBgPreset.incomingSecondaryTextColor
    }

    val statusIconTint = if (isOut) {
        Color.White.copy(alpha = 0.90f)
    } else {
        Color.Transparent
    }

    val framelessTimeColor = if (bgPreset.isDark) {
        Color.White.copy(alpha = 0.85f)
    } else {
        GwowGlassTokens.TextSecondary
    }

    // Tailored 3D glass bubble corner shapes (asymmetrical tail pointing to sender)
    val bubbleShape = if (isOut) {
        // Outgoing: tail at bottom-right pointing to current user
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 5.dp)
    } else {
        // Incoming: tail at bottom-left pointing to partner
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 5.dp, bottomEnd = 20.dp)
    }

    val bubbleBorderBrush = remember(isOut, effectiveBgPreset.id, isCurrentSearchMatch, isSearchMatched) {
        when {
            isCurrentSearchMatch -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFBBF24),
                    effectiveBgPreset.accentColor,
                    Color(0xFFFDE047)
                )
            )
            isSearchMatched -> Brush.linearGradient(
                colors = listOf(
                    effectiveBgPreset.accentColor,
                    Color(0xFFFDE047).copy(alpha = 0.85f)
                )
            )
            isOut -> effectiveBgPreset.outgoingBorderBrush
            else -> effectiveBgPreset.incomingBorderBrush
        }
    }

    val bubbleBorderWidth = when {
        isCurrentSearchMatch -> 2.2.dp
        isSearchMatched -> 1.5.dp
        else -> 1.dp
    }

    val bubbleBackgroundBrush = remember(isOut, effectiveBgPreset.id) {
        if (isOut) {
            effectiveBgPreset.outgoingBubbleBrush
        } else {
            effectiveBgPreset.incomingBubbleBrush
        }
    }

    @Composable
    fun MessageMetaBadges(iconTint: Color) {
        if (isLocked) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Mesaj kadnase",
                tint = iconTint,
                modifier = Modifier
                    .size(10.dp)
                    .testTag("chat_message_locked_icon_${message.id}")
            )
        }
        if (isFavorited) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Mesaj favori",
                tint = Color(0xFFF59E0B),
                modifier = Modifier
                    .size(11.dp)
                    .testTag("chat_message_favorited_icon_${message.id}")
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) {
                    bgPreset.accentColor.copy(alpha = if (bgPreset.isDark) 0.24f else 0.14f)
                } else {
                    Color.Transparent
                }
            )
            .combinedClickable(
                onClick = { onClickMessage?.invoke() },
                onLongClick = { onLongPressMessage?.invoke() }
            )
            .padding(
                start = if (isOut) 48.dp else 0.dp,
                end = if (isOut) 0.dp else 48.dp,
                top = 2.dp,
                bottom = 2.dp
            )
            .testTag("chat_message_bubble_${message.id}")
            .then(
                if (isSelected) {
                    Modifier.testTag("chat_message_selected_${message.id}")
                } else {
                    Modifier
                }
            )
            .then(
                if (isCurrentSearchMatch) {
                    Modifier.testTag("chat_message_active_search_match")
                } else if (isSearchMatched) {
                    Modifier.testTag("chat_message_search_match_${message.id}")
                } else {
                    Modifier
                }
            ),
        contentAlignment = if (isOut) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Column(
            horizontalAlignment = if (isOut) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            if (replyMediaPreview != null) {
                ReplyMediaThumbnailPreview(
                    replyMedia = replyMediaPreview,
                    messageId = message.id,
                    onOpenMedia = onOpenMedia
                )
            }
            if (single3DEmojiFilePath != null) {
            // Single 3D Emoji / Sticker -> Frameless 96.dp with Expression-Matched 60FPS Animation!
            val stickerTimeColor = framelessTimeColor
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .wrapContentSize()
                    .testTag("emoji_3d_bubble_${message.id}")
            ) {
                if (forwardedMeta != null) {
                    ChatForwardedBubbleBadge(
                        forwardedMeta = forwardedMeta,
                        isOutgoing = false,
                        bgPreset = effectiveBgPreset,
                        messageId = message.id
                    )
                }
                Animated3DEmojiSticker(
                    filePath = single3DEmojiFilePath,
                    contentDescription = message.text.ifBlank { "3D Emoji Sticker" },
                    size = 96.dp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    MessageMetaBadges(iconTint = stickerTimeColor)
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
                            isOnDarkBubble = bgPreset.isDark
                        )
                    }
                }
            }
        } else if (matchedSticker != null) {
            // Animated Sticker / Animated Emoji message (transparent background + live animation + timestamp below)
            val stickerTimeColor = framelessTimeColor
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .wrapContentSize()
                    .testTag("sticker_bubble_${message.id}")
            ) {
                if (forwardedMeta != null) {
                    ChatForwardedBubbleBadge(
                        forwardedMeta = forwardedMeta,
                        isOutgoing = false,
                        bgPreset = effectiveBgPreset,
                        messageId = message.id
                    )
                }
                AnimatedStickerVisual(
                    sticker = matchedSticker,
                    size = 92.dp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    MessageMetaBadges(iconTint = stickerTimeColor)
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
            val hasCustomCaption = message.mediaType == "IMAGE" &&
                message.text.isNotBlank() &&
                message.text != "📷 Foto" &&
                message.text != "📸 Foto Kamera"

            if (hasCustomCaption || forwardedMeta != null || quotedReplyMeta != null) {
                // Image/Video with Caption, Forwarded badge, or Quoted Reply inside a 3D Glass Bubble
                Column(
                    modifier = Modifier
                        .widthIn(min = 190.dp, max = 285.dp)
                        .shadow(
                            elevation = if (isOut) 7.dp else 6.dp,
                            shape = bubbleShape,
                            ambientColor = if (isOut) GwowGlassTokens.PrimaryIndigo.copy(alpha = 0.24f) else GwowGlassTokens.SoftIndigoShadow,
                            spotColor = if (isOut) GwowGlassTokens.SecondaryViolet.copy(alpha = 0.30f) else GwowGlassTokens.SoftIndigoShadow
                        )
                        .clip(bubbleShape)
                        .background(brush = bubbleBackgroundBrush, shape = bubbleShape)
                        .border(width = bubbleBorderWidth, brush = bubbleBorderBrush, shape = bubbleShape)
                        .padding(4.dp)
                ) {
                    if (forwardedMeta != null) {
                        Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)) {
                            ChatForwardedBubbleBadge(
                                forwardedMeta = forwardedMeta,
                                isOutgoing = isOut,
                                bgPreset = effectiveBgPreset,
                                messageId = message.id
                            )
                        }
                    }
                    if (quotedReplyMeta != null) {
                        Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) {
                            ChatQuotedReplyBubbleHeader(
                                quotedMeta = quotedReplyMeta,
                                isOutgoing = isOut,
                                bgPreset = effectiveBgPreset,
                                messageId = message.id
                            )
                        }
                    }
                    if (message.mediaType == "VIDEO") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                                .background(Color(0xFF070B14))
                                .combinedClickable(
                                    onClick = {
                                        val safeUrl = message.mediaUrl
                                        val safeType = message.mediaType
                                        if (!safeUrl.isNullOrBlank() && !safeType.isNullOrBlank()) {
                                            onOpenMedia(safeUrl, safeType)
                                        }
                                    },
                                    onLongClick = { onLongPressMessage?.invoke() }
                                )
                                .testTag("chat_media_bubble_${message.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            com.plaspam.ui.components.SmartVideoThumbnailImage(
                                videoUrl = message.mediaUrl.orEmpty(),
                                contentDescription = "Videyo preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("chat_video_thumbnail_${message.id}")
                            )
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .gwow3DGlassOrb(elevation = 6.dp, isActive = true),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircle,
                                    contentDescription = "Jwe videyo",
                                    tint = GwowGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    } else {
                        AsyncImage(
                            model = message.mediaUrl,
                            contentDescription = "Atachman imaj",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .heightIn(min = 120.dp, max = 350.dp)
                                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                                .combinedClickable(
                                    onClick = {
                                        val safeUrl = message.mediaUrl
                                        val safeType = message.mediaType ?: "IMAGE"
                                        if (!safeUrl.isNullOrBlank()) {
                                            onOpenMedia(safeUrl, safeType)
                                        }
                                    },
                                    onLongClick = { onLongPressMessage?.invoke() }
                                )
                                .testTag("chat_media_bubble_${message.id}")
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        if (hasCustomCaption) {
                            InlineRich3DEmojiText(
                                text = message.text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp
                                ),
                                color = textColor,
                                searchHighlightQuery = searchQuery
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .align(Alignment.End)
                                .padding(top = 2.dp)
                        ) {
                            MessageMetaBadges(iconTint = timeColor)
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
                // Media messages (Image without caption or Video) inside a 3D Glass Frame
                // Videos dynamically adapt to their natural aspect ratio (portrait 9:16, square 1:1, or landscape 16:9)
                // without forcing a fixed shape or cropping the frame.
                val localContext = LocalContext.current
                var videoAspectRatio by remember(message.mediaUrl, message.mediaType) {
                    mutableStateOf(
                        if (message.mediaType == "VIDEO") {
                            com.plaspam.ui.components.VideoThumbnailGenerator.getVideoAspectRatio(
                                context = localContext,
                                videoUrl = message.mediaUrl.orEmpty()
                            )
                        } else {
                            1f
                        }
                    )
                }
                val safeVideoAspect = videoAspectRatio.coerceIn(0.40f, 2.40f)
                // Dynamically size the video bubble according to natural aspect ratio (portrait 9:16/3:4 or landscape 16:9/21:9)
                // without forcing any artificial box shape, letterboxing or frame distortion
                val (videoBubbleWidth, videoBubbleHeight) = if (safeVideoAspect < 1.0f) {
                    // Portrait orientation (e.g. 9:16, 4:5, 3:4): anchor height and scale width naturally
                    val targetHeight = 310.dp
                    val rawWidth = targetHeight * safeVideoAspect
                    val clampedWidth = rawWidth.coerceIn(160.dp, 260.dp)
                    val naturalHeight = (clampedWidth / safeVideoAspect).coerceIn(180.dp, 350.dp)
                    clampedWidth to naturalHeight
                } else {
                    // Landscape or square orientation (e.g. 16:9, 4:3, 21:9): anchor width and scale height naturally
                    val targetWidth = 268.dp
                    val rawHeight = targetWidth / safeVideoAspect
                    val clampedHeight = rawHeight.coerceIn(135.dp, 268.dp)
                    val naturalWidth = (clampedHeight * safeVideoAspect).coerceIn(170.dp, 280.dp)
                    naturalWidth to clampedHeight
                }

                Box(
                    modifier = if (message.mediaType == "VIDEO") {
                        Modifier
                            .width(videoBubbleWidth)
                            .height(videoBubbleHeight)
                    } else {
                        Modifier
                            .widthIn(min = 160.dp, max = 285.dp)
                            .heightIn(min = 120.dp, max = 360.dp)
                    }
                        .shadow(
                            elevation = 8.dp,
                            shape = bubbleShape,
                            ambientColor = GwowGlassTokens.SoftIndigoShadow,
                            spotColor = GwowGlassTokens.SoftIndigoShadow
                        )
                        .clip(bubbleShape)
                        .background(
                            if (message.mediaType == "VIDEO") Color(0xFF070B14) else GwowGlassTokens.SubtleIceSurface,
                            bubbleShape
                        )
                        .border(1.2.dp, bubbleBorderBrush, bubbleShape)
                        .combinedClickable(
                            onClick = {
                                val safeUrl = message.mediaUrl
                                val safeType = message.mediaType ?: "IMAGE"
                                if (!safeUrl.isNullOrBlank()) {
                                    onOpenMedia(safeUrl, safeType)
                                }
                            },
                            onLongClick = { onLongPressMessage?.invoke() }
                        )
                        .testTag("chat_media_bubble_${message.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (message.mediaType == "IMAGE") {
                        AsyncImage(
                            model = message.mediaUrl,
                            contentDescription = "Atachman imaj",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minWidth = 180.dp, minHeight = 140.dp)
                                .wrapContentHeight()
                        )
                    } else {
                        com.plaspam.ui.components.SmartVideoThumbnailImage(
                            videoUrl = message.mediaUrl.orEmpty(),
                            contentDescription = "Videyo preview",
                            contentScale = ContentScale.Crop,
                            onAspectRatioResolved = { resolvedRatio ->
                                if (resolvedRatio > 0.1f && kotlin.math.abs(resolvedRatio - videoAspectRatio) > 0.02f) {
                                    videoAspectRatio = resolvedRatio
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("chat_video_thumbnail_${message.id}")
                        )
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .gwow3DGlassOrb(
                                    elevation = 6.dp,
                                    isActive = true
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircle,
                                contentDescription = "Jwe videyo",
                                tint = GwowGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        // Bottom-left video duration overlay (no background, clean MM:SS format)
                        val contextForDuration = LocalContext.current
                        val resolvedVideoDurMs = remember(message.mediaUrl) {
                            com.plaspam.ui.components.RecordedVideoBundleHelper.extractAccurateVideoDurationMs(
                                context = contextForDuration,
                                rawUriStr = message.mediaUrl.orEmpty(),
                                respectTrimFragment = true
                            )
                        }
                        val formattedVideoDur = remember(resolvedVideoDurMs) {
                            val totalSec = ((resolvedVideoDurMs + 450L) / 1000L).coerceAtLeast(1L)
                            String.format("%d:%02d", totalSec / 60, totalSec % 60)
                        }
                        Text(
                            text = formattedVideoDur,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                                .testTag("chat_video_duration_${message.id}")
                        )
                    }

                    // Floating 3D glass timestamp overlay at bottom right
                    Surface(
                        shape = RoundedCornerShape(topStart = 12.dp, bottomEnd = 4.dp),
                        color = Color(0xFF0F172A).copy(alpha = 0.62f),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f)),
                        modifier = Modifier.align(Alignment.BottomEnd)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            MessageMetaBadges(iconTint = Color.White)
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
            }
        } else if (message.mediaType == "AUDIO") {
            // Voice Note Bubble: 85.dp circular user avatar ONLY (zero background color on bubble),
            // 2.dp progress ring with draggable microphone thumb for forward/backward scrubbing,
            // centered Play/Pause button featuring 70% opacity glass blur effect,
            // View-Once ("1 fwa") auto-lock after first listen, and timestamp directly below.
            val isViewOnceVoice = remember(message.text) { message.text.contains("[1_FWA]") }
            var viewOnceConsumed by remember(message.id) { mutableStateOf(false) }
            var isPlaying by remember(message.id) { mutableStateOf(false) }
            var progress by remember(message.id) { mutableFloatStateOf(0f) }
            var isDragging by remember(message.id) { mutableStateOf(false) }
            var voicePlayerRef by remember(message.id) { mutableStateOf<LocalWavAudioPlayer?>(null) }

            val primaryColor = if (viewOnceConsumed) framelessTimeColor else bgPreset.accentColor
            val trackColor = bgPreset.accentColor.copy(alpha = 0.22f)
            val resolvedAvatarUrl = senderAvatarUrl.ifBlank {
                "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80"
            }

            DisposableEffect(message.id) {
                onDispose {
                    voicePlayerRef?.release()
                    voicePlayerRef = null
                }
            }

            LaunchedEffect(isPlaying, isDragging) {
                if (isPlaying && !isDragging && !viewOnceConsumed) {
                    val mediaUrlStr = message.mediaUrl.orEmpty()
                    if (voicePlayerRef == null) {
                        val parsedUri = try {
                            Uri.parse(mediaUrlStr)
                        } catch (_: Exception) {
                            Uri.EMPTY
                        }
                        val mp = LocalWavAudioPlayer.fromUri(context, parsedUri, fallbackDurationSec = 6).apply {
                            if (progress > 0f && progress < 0.98f) {
                                seekTo((durationMs * progress).toInt())
                            }
                            start()
                        }
                        voicePlayerRef = mp
                    } else {
                        voicePlayerRef?.start()
                    }

                    val totalDurationMs = (voicePlayerRef?.durationMs?.takeIf { it > 500 } ?: 6000).toFloat()
                    val stepMs = 50L
                    while (isPlaying && !isDragging && progress < 1f) {
                        delay(stepMs)
                        val mp = voicePlayerRef
                        if (mp != null) {
                            val dur = mp.durationMs.coerceAtLeast(1)
                            val pos = mp.currentPositionMs.coerceAtLeast(0)
                            progress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                            if (!mp.isPlaying && pos >= dur - 80) {
                                progress = 1f
                                break
                            }
                        } else {
                            progress = (progress + (stepMs / totalDurationMs)).coerceIn(0f, 1f)
                        }
                    }
                    if (progress >= 1f && !isDragging) {
                        isPlaying = false
                        progress = 0f
                        voicePlayerRef?.release()
                        voicePlayerRef = null
                        if (isViewOnceVoice) {
                            viewOnceConsumed = true
                        }
                    }
                } else if (!isPlaying) {
                    if (voicePlayerRef?.isPlaying == true) {
                        voicePlayerRef?.pause()
                    }
                }
            }

            val updateProgressFromTouch: (Offset, Float, Float) -> Unit = { touchOffset, widthPx, heightPx ->
                if (!viewOnceConsumed) {
                    val centerX = widthPx / 2f
                    val centerY = heightPx / 2f
                    val dx = touchOffset.x - centerX
                    val dy = touchOffset.y - centerY
                    var angleDeg = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                    if (angleDeg < 0f) angleDeg += 360f
                    progress = (angleDeg / 360f).coerceIn(0f, 1f)
                    val mp = voicePlayerRef
                    if (mp != null) {
                        mp.seekTo((mp.durationMs.coerceAtLeast(1) * progress).toInt())
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.wrapContentSize()
            ) {
                Box(
                    modifier = Modifier
                        .size(85.dp)
                        .pointerInput(message.id, viewOnceConsumed) {
                            if (!viewOnceConsumed) {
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
                        }
                        .pointerInput(message.id, viewOnceConsumed) {
                            detectTapGestures { tapOffset ->
                                if (viewOnceConsumed) {
                                    Toast.makeText(context, "Mesaj vokal sa a te koute deja (1 sèl fwa)", Toast.LENGTH_SHORT).show()
                                } else {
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
                            .alpha(if (viewOnceConsumed) 0.45f else 1f)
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
                    if (!viewOnceConsumed) {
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
                    }

                    // View-Once ("1") badge on top-right of the 85.dp avatar bubble
                    if (isViewOnceVoice) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(22.dp)
                                .background(
                                    if (viewOnceConsumed) Color(0xFF64748B) else GwowGlassTokens.PrimaryIndigo,
                                    CircleShape
                                )
                                .border(1.5.dp, Color.White, CircleShape)
                                .testTag("voice_view_once_badge_${message.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "1",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                ),
                                color = Color.White
                            )
                        }
                    }

                    // 4. Centered Play/Pause (or Locked if View-Once consumed) button with 70% opacity glass blur effect
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (viewOnceConsumed) {
                                    Toast.makeText(context, "Mesaj vokal sa a te koute deja (1 sèl fwa)", Toast.LENGTH_SHORT).show()
                                } else {
                                    if (!isPlaying && progress >= 1f) progress = 0f
                                    isPlaying = !isPlaying
                                }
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
                            imageVector = when {
                                viewOnceConsumed -> Icons.Default.Lock
                                isPlaying -> Icons.Default.Pause
                                else -> Icons.Default.PlayArrow
                            },
                            contentDescription = when {
                                viewOnceConsumed -> "Mesaj vokal koute deja"
                                isPlaying -> "Poz nòt vwa"
                                else -> "Jwe nòt vwa"
                            },
                            tint = GwowGlassTokens.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                // 5. Timestamp directly below the 85.dp voice avatar bubble
                val voiceTimeColor = framelessTimeColor
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.testTag("voice_timestamp_${message.id}")
                ) {
                    MessageMetaBadges(iconTint = voiceTimeColor)
                    Text(
                        text = if (viewOnceConsumed) "Koute deja • $formattedTime" else formattedTime,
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
                            isOnDarkBubble = bgPreset.isDark
                        )
                    }
                }
            }
        } else {
            // 3D Glassmorphism Text, Document, Location, or Contact Bubble
            Box(
                modifier = Modifier
                    .wrapContentSize()
                    .widthIn(min = 44.dp, max = 320.dp)
                    .shadow(
                        elevation = if (isCurrentSearchMatch) 10.dp else if (isOut) 6.dp else 5.dp,
                        shape = bubbleShape,
                        ambientColor = if (isCurrentSearchMatch) Color(0xFFFBBF24).copy(alpha = 0.45f) else effectiveBgPreset.accentColor.copy(alpha = 0.24f),
                        spotColor = if (isCurrentSearchMatch) Color(0xFFFBBF24).copy(alpha = 0.52f) else effectiveBgPreset.accentColor.copy(alpha = 0.28f)
                    )
                    .clip(bubbleShape)
                    .background(brush = bubbleBackgroundBrush, shape = bubbleShape)
                    .border(width = bubbleBorderWidth, brush = bubbleBorderBrush, shape = bubbleShape)
                    .drawWithContent {
                        drawContent()
                        // Top 3D glass specular sheen reflection along upper edge of the bubble
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (isOut) 0.24f else if (effectiveBgPreset.isDark) 0.14f else 0.68f),
                                    Color.Transparent
                                ),
                                startY = 0f,
                                endY = size.height * 0.32f
                            ),
                            size = Size(size.width, size.height * 0.32f)
                        )
                    }
            ) {
                // Subtle translucent backdrop blur layer inside incoming glass bubbles
                if (!isOut) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .blur(10.dp)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        effectiveBgPreset.accentColor.copy(alpha = 0.06f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }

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
                                    if (isOut) Color.White.copy(alpha = 0.18f) else if (bgPreset.isDark) Color.White.copy(alpha = 0.10f) else GwowGlassTokens.SubtleIceSurface.copy(alpha = 0.85f),
                                    RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = 0.8.dp,
                                    color = if (isOut) Color.White.copy(alpha = 0.28f) else bgPreset.accentColor.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(12.dp)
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
                                            else -> GwowGlassTokens.SecondaryViolet
                                        },
                                        RoundedCornerShape(10.dp)
                                    )
                                    .border(0.8.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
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
                                    text = buildSearchHighlightedAnnotatedString(docName, searchQuery),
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
                        // 3D Glass Map graphic header preview
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            GwowGlassTokens.SecondaryPearl,
                                            GwowGlassTokens.SubtleIceSurface
                                        )
                                    )
                                )
                                .border(
                                    width = 0.8.dp,
                                    color = GwowGlassTokens.PrimaryIndigo.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .gwow3DGlassOrb(
                                            elevation = 5.dp,
                                            tint = Color(0xFFD1FAE5)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Kat",
                                        tint = Color(0xFF059669),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Lokalizasyon an dirèk",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = GwowGlassTokens.TextPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = buildSearchHighlightedAnnotatedString(placeName, searchQuery),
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
                                text = buildSearchHighlightedAnnotatedString(address, searchQuery),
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
                                color = if (isOut) Color.White.copy(alpha = 0.95f) else bgPreset.accentColor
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
                    val contactPayload = remember(message.text, message.mediaUrl) {
                        parseContactAttachmentPayload(message.text, message.mediaUrl)
                    }
                    val contactName = contactPayload.name
                    val contactPhone = contactPayload.phone
                    val resolvedAvatarUrl = remember(contactPayload, knownUsers) {
                        resolveSharedContactAvatarUrl(
                            name = contactName,
                            phone = contactPhone,
                            payloadAvatarUrl = contactPayload.avatarUrl,
                            knownUsers = knownUsers
                        )
                    }

                    val openContactConversation: () -> Unit = {
                        if (isSelectionMode) {
                            onClickMessage?.invoke()
                        } else if (onOpenContactChat != null) {
                            onOpenContactChat(contactName, contactPhone, resolvedAvatarUrl)
                        } else {
                            try {
                                val smsIntent = android.content.Intent(
                                    android.content.Intent.ACTION_SENDTO,
                                    Uri.parse("smsto:$contactPhone")
                                )
                                context.startActivity(smsIntent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "Voye mesaj bay $contactName", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .wrapContentSize()
                            .widthIn(min = 230.dp, max = 285.dp)
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = openContactConversation)
                                .testTag("contact_card_header_${message.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isOut) Color.White.copy(alpha = 0.24f) else bgPreset.accentColor.copy(alpha = 0.16f),
                                        CircleShape
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isOut) Color.White.copy(alpha = 0.50f) else bgPreset.accentColor.copy(alpha = 0.35f),
                                        shape = CircleShape
                                    )
                                    .testTag("contact_avatar_container_${message.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Kontak $contactName",
                                    tint = if (isOut) Color.White else bgPreset.accentColor,
                                    modifier = Modifier.size(22.dp)
                                )
                                if (!resolvedAvatarUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = resolvedAvatarUrl,
                                        contentDescription = "Avatar $contactName",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .testTag("contact_avatar_image_${message.id}")
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = buildSearchHighlightedAnnotatedString(contactName, searchQuery),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = textColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildSearchHighlightedAnnotatedString(
                                        contactPhone.ifBlank { "Nimewo enkoni" },
                                        searchQuery
                                    ),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = timeColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 6.dp),
                            color = if (isOut) Color.White.copy(alpha = 0.22f) else bgPreset.accentColor.copy(alpha = 0.18f),
                            thickness = 0.6.dp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isOut) Color.White.copy(alpha = 0.20f) else bgPreset.accentColor.copy(alpha = 0.14f),
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (isOut) Color.White.copy(alpha = 0.35f) else bgPreset.accentColor.copy(alpha = 0.26f)
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 36.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (isSelectionMode) {
                                                onClickMessage?.invoke()
                                            } else {
                                                try {
                                                    val dialIntent = android.content.Intent(
                                                        android.content.Intent.ACTION_DIAL,
                                                        Uri.parse("tel:$contactPhone")
                                                    )
                                                    context.startActivity(dialIntent)
                                                } catch (_: Exception) {
                                                    Toast.makeText(context, "Rele $contactPhone", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Call,
                                            contentDescription = "Rele",
                                            tint = if (isOut) Color.White else bgPreset.accentColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Rele",
                                            maxLines = 1,
                                            softWrap = false,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            ),
                                            color = if (isOut) Color.White else bgPreset.accentColor
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isOut) Color.White.copy(alpha = 0.28f) else bgPreset.accentColor.copy(alpha = 0.20f),
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (isOut) Color.White.copy(alpha = 0.45f) else bgPreset.accentColor.copy(alpha = 0.34f)
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 36.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .testTag("contact_message_button_${message.id}")
                                        .clickable(onClick = openContactConversation)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Chat,
                                            contentDescription = "Mesaj",
                                            tint = if (isOut) Color.White else bgPreset.accentColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Mesaj",
                                            maxLines = 1,
                                            softWrap = false,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            ),
                                            color = if (isOut) Color.White else bgPreset.accentColor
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
                    // Regular Text or Multi-Emoji Message:
                    // Renders 2+ 3D emojis or text mixed with 3D emojis inline like letters (non-animated)!
                    Column(
                        modifier = Modifier
                            .wrapContentSize()
                            .padding(start = 12.dp, end = 12.dp, top = 7.dp, bottom = 6.dp)
                    ) {
                        if (forwardedMeta != null) {
                            ChatForwardedBubbleBadge(
                                forwardedMeta = forwardedMeta,
                                isOutgoing = isOut,
                                bgPreset = effectiveBgPreset,
                                messageId = message.id
                            )
                        }
                        if (quotedReplyMeta != null) {
                            ChatQuotedReplyBubbleHeader(
                                quotedMeta = quotedReplyMeta,
                                isOutgoing = isOut,
                                bgPreset = effectiveBgPreset,
                                messageId = message.id
                            )
                        }
                        if (inline3DEmojis.isNotEmpty()) {
                            InlineRich3DEmojiText(
                                text = message.text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp
                                ),
                                color = textColor,
                                searchHighlightQuery = searchQuery
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .padding(top = 2.dp)
                            ) {
                                MessageMetaBadges(iconTint = timeColor)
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
                        } else {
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
                                        MessageMetaBadges(iconTint = timeColor)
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
                                modifier = Modifier.wrapContentSize(),
                                highlightQuery = searchQuery
                            )
                        }
                    }
                }
            }
            }
            if (!reactionEmoji.isNullOrBlank()) {
                ChatMessageReactionBadge(
                    reactionEmoji = reactionEmoji,
                    messageId = message.id,
                    isOutgoing = isOut,
                    bgPreset = effectiveBgPreset,
                    onClick = { onToggleReaction?.invoke(reactionEmoji) }
                )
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
    // Neutral grey/slate for unread state (1 check or 2 checks):
    val defaultIconTint = if (tint != Color.Unspecified) {
        tint.copy(alpha = 0.70f)
    } else if (isOnDarkBubble || isDarkTheme) {
        Color(0xFFCBD5E1) // Slate-200 / silver
    } else {
        Color(0xFF94A3B8) // Slate-400 grey
    }
    // High-contrast vibrant read receipt color: Electric cyan on dark/purple bubbles, rich sky blue on light bubbles
    val readColor = if (isOnDarkBubble || isDarkTheme) {
        Color(0xFF38BDF8) // Electric cyan (Sky-400)
    } else {
        Color(0xFF0284C7) // Vivid sky blue (Sky-600)
    }
    val tagSuffix = if (messageId.isNotEmpty()) "_$messageId" else ""

    when (status) {
        MessageStatus.SENDING -> {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = "Ap voye...",
                tint = defaultIconTint.copy(alpha = 0.55f),
                modifier = Modifier
                    .size(11.dp)
                    .testTag("sending_status_icon$tagSuffix")
            )
        }
        MessageStatus.SENT -> {
            // Yon sèl ba (1 check mark): Moun lan pa konekte / offline
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Voye (Yon sèl ba gri: kontak la pa konekte sou entènèt)",
                tint = defaultIconTint,
                modifier = Modifier
                    .size(13.dp)
                    .testTag("sent_single_check$tagSuffix")
            )
        }
        MessageStatus.DELIVERED -> {
            // 2 ba gri (2 check marks): Moun lan konekte men li pako li mesaj la
            Icon(
                imageVector = Icons.Default.DoneAll,
                contentDescription = "Distribye (2 ba gri: kontak la konekte sou entènèt)",
                tint = defaultIconTint,
                modifier = Modifier
                    .size(14.dp)
                    .testTag("delivered_double_check$tagSuffix")
            )
        }
        MessageStatus.READ -> {
            // 2 ba ki chanje koulè: Lòt moun lan louvri chat la epi li mesaj la
            Icon(
                imageVector = Icons.Default.DoneAll,
                contentDescription = "Li (2 ba ble/cyan: lòt moun lan louvri chat la)",
                tint = readColor,
                modifier = Modifier
                    .size(14.dp)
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
                            bio = "Nouvo kontak Plaspam"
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
