package com.zoutiw.plaspam.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.remote.CloudPublicProfile
import com.zoutiw.plaspam.data.remote.PlaspamRealMessagingRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatContactInfoModalSheet(
    conversation: Conversation?,
    contactCustomInfo: ContactCustomInfo,
    muteConfig: ConversationMuteConfig,
    phoneSyncState: PhoneNotificationSyncState,
    visibleMessages: List<Message>,
    favoriteMessageIds: Set<String>,
    lockedMessageIds: Set<String>,
    bgPreset: ChatBackgroundPreset,
    onDismiss: () -> Unit,
    onAvatarClick: ((User) -> Unit)? = null,
    onOpenFullProfile: ((User) -> Unit)? = null,
    onStartChat: ((User) -> Unit)? = null,
    onStartAudioCall: () -> Unit,
    onStartVideoCall: () -> Unit,
    onOpenSearchInChat: () -> Unit,
    onOpenMuteModal: () -> Unit,
    onOpenQrCodeScreen: () -> Unit,
    onOpenChangeBackground: () -> Unit,
    onSaveNicknameAndNote: (nickname: String, note: String) -> Unit,
    onToggleBlockContact: () -> Unit,
    onShareContactToChatOrExternal: (name: String, phone: String, avatarUrl: String) -> Unit,
    onOpenMediaViewer: (mediaUrl: String, mediaType: String) -> Unit,
    onJumpToMessage: (messageId: String) -> Unit,
    onRequestClearMessages: () -> Unit,
    onRequestDeleteConversation: () -> Unit,
    coverUrlOverride: String? = null,
    onFollowToggle: ((User, Boolean) -> Unit)? = null,
    currentUserId: String = ""
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val participant = conversation?.participant
    val localSavedCover = remember(participant?.id) {
        val pid = participant?.id.orEmpty()
        if (pid.isNotBlank()) {
            SettingsManager(context.applicationContext).getCustomCoverUrl(pid).orEmpty()
        } else {
            ""
        }
    }
    var syncedPublicProfile by remember(participant?.id, participant?.username) {
        mutableStateOf<CloudPublicProfile?>(null)
    }
    LaunchedEffect(participant?.id, participant?.username) {
        val repo = runCatching {
            PlaspamRealMessagingRepository(context.applicationContext)
        }.getOrNull() ?: return@LaunchedEffect
        val pid = participant?.id.orEmpty()
        val safeUsername = participant?.username?.takeIf { it.isNotBlank() }
        val resolvedUid = if (pid.isNotBlank() && !pid.startsWith("contact_") && !pid.startsWith("local_") && !pid.startsWith("saved_")) {
            pid
        } else if (safeUsername != null) {
            runCatching { repo.resolveUserByUsername(safeUsername)?.id }.getOrNull().orEmpty()
        } else {
            ""
        }
        if (resolvedUid.isNotBlank()) {
            repo.observePublicProfile(resolvedUid).collect { fetched ->
                if (fetched != null) {
                    syncedPublicProfile = fetched
                }
            }
        }
    }

    val defaultName = syncedPublicProfile?.displayName?.ifBlank { null }
        ?: participant?.name
        ?: "Kontak Plaspam"
    val effectiveName = contactCustomInfo.effectiveDisplayName(defaultName)

    val username = syncedPublicProfile?.username?.removePrefix("@")?.ifBlank { null }
        ?: participant?.username
        ?: "itilizate"
    val avatarUrl = syncedPublicProfile?.avatarUrl?.ifBlank { null }
        ?: participant?.avatarUrl.orEmpty()
    val coverUrl = syncedPublicProfile?.coverUrl?.ifBlank { null }
        ?: coverUrlOverride?.ifBlank { null }
        ?: participant?.coverUrl?.ifBlank { null }
        ?: localSavedCover
    val bioText = syncedPublicProfile?.bio?.ifBlank { null }
        ?: participant?.bio?.ifBlank { "Manm Plaspam • Disponib pou diskisyon prive" }
        ?: "Manm Plaspam • Disponib pou diskisyon prive"
    val contactPhone = remember(participant?.id, bioText) {
        Regex("\\+?\\d[\\d\\s-]{6,}").find(bioText)?.value?.trim().orEmpty()
    }

    var isFollowingLocal by remember(participant?.id) {
        mutableStateOf(participant?.isFollowing ?: false)
    }
    LaunchedEffect(participant?.id, participant?.isFollowing) {
        isFollowingLocal = participant?.isFollowing ?: false
    }
    var viewingAvatarFull by remember { mutableStateOf(false) }

    var isEditingNickname by remember { mutableStateOf(false) }
    var draftNickname by remember(contactCustomInfo.customNickname) {
        mutableStateOf(contactCustomInfo.customNickname)
    }
    var draftNote by remember(contactCustomInfo.personalNote) {
        mutableStateOf(contactCustomInfo.personalNote)
    }
    var selectedMediaTab by remember { mutableStateOf(0) }

    val mediaMessages = remember(visibleMessages) {
        visibleMessages.filter {
            (it.mediaType == "IMAGE" || it.mediaType == "VIDEO") && !it.mediaUrl.isNullOrBlank()
        }.reversed()
    }
    val docAudioMessages = remember(visibleMessages) {
        visibleMessages.filter { it.mediaType == "DOCUMENT" || it.mediaType == "AUDIO" }.reversed()
    }
    val urlRegex = remember { Regex("https?://[^\\s]+", RegexOption.IGNORE_CASE) }
    val linkMessages = remember(visibleMessages) {
        visibleMessages.filter { urlRegex.containsMatchIn(it.text) }.reversed()
    }
    val favoriteMessages = remember(visibleMessages, favoriteMessageIds) {
        visibleMessages.filter { it.id in favoriteMessageIds }.reversed()
    }
    val lockedMessages = remember(visibleMessages, lockedMessageIds) {
        visibleMessages.filter { it.id in lockedMessageIds }.reversed()
    }

    val isMutedNow = muteConfig.isCurrentlyActive() || phoneSyncState.effectiveMuted
    val isDark = LocalIsDarkTheme.current

    val baseFollowers = maxOf(
        syncedPublicProfile?.followersCount?.toInt()?.coerceAtLeast(0) ?: 0,
        participant?.followersCount ?: 0
    )
    val optimisticDelta = when {
        isFollowingLocal && participant?.isFollowing != true && syncedPublicProfile == null -> 1
        !isFollowingLocal && participant?.isFollowing == true && syncedPublicProfile == null -> -1
        else -> 0
    }
    val displayedFollowersCount = (baseFollowers + optimisticDelta).coerceAtLeast(0)
    val displayedFollowingCount = maxOf(
        syncedPublicProfile?.followingCount?.toInt()?.coerceAtLeast(0) ?: 0,
        participant?.followingCount ?: 0
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = PlaspamGlassTokens.SheetScrim,
        dragHandle = null,
        modifier = Modifier.testTag("chat_contact_info_modal")
    ) {
        val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chat_contact_info_sheet_content")
                .shadow(
                    elevation = if (isDark) 0.dp else 16.dp,
                    shape = sheetShape,
                    ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                    spotColor = PlaspamGlassTokens.SoftIndigoShadow
                )
                .clip(sheetShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(Color(0xFF111B2E), Color(0xFF0E1626), Color(0xFF0A101E))
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.98f),
                                PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.96f),
                                PlaspamGlassTokens.PrimaryWhite
                            )
                        }
                    ),
                    shape = sheetShape
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(
                                Color(0xFF475A77),
                                bgPreset.accentColor.copy(alpha = 0.34f),
                                Color(0xFF1E2D45)
                            )
                        } else {
                            listOf(
                                Color.White,
                                bgPreset.accentColor.copy(alpha = 0.28f),
                                PlaspamGlassTokens.LightCoolBorder
                            )
                        }
                    ),
                    shape = sheetShape
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 760.dp)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp)
            ) {
                ChatContactInfoCoverBanner(
                    coverUrl = coverUrl,
                    effectiveName = effectiveName,
                    isGroup = conversation?.isGroup == true,
                    onDismiss = onDismiss
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ChatContactInfoAvatarAndBio(
                        effectiveName = effectiveName,
                        defaultName = defaultName,
                        username = username,
                        avatarUrl = avatarUrl,
                        contactPhone = contactPhone,
                        bioText = bioText,
                        isVerified = conversation?.isVerified == true || participant?.isVerified == true || syncedPublicProfile?.isVerified == true,
                        contactCustomInfo = contactCustomInfo,
                        bgPreset = bgPreset,
                        isDark = isDark,
                        onAvatarTap = { viewingAvatarFull = true }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ChatContactInfoStatsAndActions(
                        displayedFollowersCount = displayedFollowersCount,
                        displayedFollowingCount = displayedFollowingCount,
                        visibleMessagesCount = visibleMessages.size,
                        participant = participant,
                        currentUserId = currentUserId,
                        isFollowingLocal = isFollowingLocal,
                        isMutedNow = isMutedNow,
                        bgPreset = bgPreset,
                        onStartChat = onStartChat,
                        onDismiss = onDismiss,
                        onViewProfileClick = {
                            val resolvedUser = participant?.copy(
                                id = syncedPublicProfile?.uid?.ifBlank { null } ?: participant.id,
                                username = username,
                                name = defaultName,
                                avatarUrl = avatarUrl,
                                coverUrl = coverUrl,
                                bio = bioText,
                                isVerified = syncedPublicProfile?.isVerified ?: participant.isVerified,
                                followersCount = displayedFollowersCount,
                                followingCount = displayedFollowingCount,
                                isFollowing = isFollowingLocal
                            )
                            if (resolvedUser != null && onOpenFullProfile != null) {
                                onDismiss()
                                onOpenFullProfile(resolvedUser)
                            } else if (resolvedUser != null && onAvatarClick != null) {
                                onDismiss()
                                onAvatarClick(resolvedUser)
                            } else {
                                viewingAvatarFull = true
                            }
                        },
                        onFollowClick = {
                            if (participant != null) {
                                val previousFollowing = isFollowingLocal
                                isFollowingLocal = !previousFollowing
                                val targetForFollow = participant.copy(
                                    id = syncedPublicProfile?.uid?.ifBlank { null } ?: participant.id
                                )
                                onFollowToggle?.invoke(targetForFollow, previousFollowing)
                                val statusText = if (isFollowingLocal) {
                                    "Kounye a ou ap swiv $effectiveName"
                                } else {
                                    "Ou pa swiv $effectiveName ankò"
                                }
                                Toast.makeText(context, statusText, Toast.LENGTH_SHORT).show()
                            }
                        },
                        onStartAudioCall = onStartAudioCall,
                        onStartVideoCall = onStartVideoCall,
                        onOpenSearchInChat = onOpenSearchInChat,
                        onOpenMuteModal = onOpenMuteModal,
                        onOpenQrCodeScreen = onOpenQrCodeScreen
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ChatContactNicknameNoteCard(
                        isEditingNickname = isEditingNickname,
                        onToggleEditing = { isEditingNickname = !isEditingNickname },
                        draftNickname = draftNickname,
                        onNicknameChange = { draftNickname = it },
                        draftNote = draftNote,
                        onNoteChange = { draftNote = it },
                        bgPreset = bgPreset,
                        onReset = {
                            draftNickname = ""
                            draftNote = ""
                            onSaveNicknameAndNote("", "")
                            isEditingNickname = false
                        },
                        onSave = {
                            onSaveNicknameAndNote(draftNickname, draftNote)
                            isEditingNickname = false
                        }
                    )

                    ChatContactSharedMediaTabsCard(
                        selectedMediaTab = selectedMediaTab,
                        onSelectMediaTab = { selectedMediaTab = it },
                        mediaMessages = mediaMessages,
                        docAudioMessages = docAudioMessages,
                        linkMessages = linkMessages,
                        urlRegex = urlRegex,
                        bgPreset = bgPreset,
                        onDismiss = onDismiss,
                        onOpenMediaViewer = onOpenMediaViewer,
                        onJumpToMessage = onJumpToMessage
                    )

                    if (favoriteMessages.isNotEmpty() || lockedMessages.isNotEmpty()) {
                        ChatContactSpecialMessagesCard(
                            favoriteMessages = favoriteMessages,
                            lockedMessages = lockedMessages,
                            favoriteMessageIds = favoriteMessageIds,
                            lockedMessageIds = lockedMessageIds,
                            bgPreset = bgPreset,
                            onDismiss = onDismiss,
                            onJumpToMessage = onJumpToMessage
                        )
                    }

                    ChatContactPrivacyActionsCard(
                        effectiveName = effectiveName,
                        contactPhone = contactPhone,
                        avatarUrl = avatarUrl,
                        isBlocked = contactCustomInfo.isBlocked,
                        visibleMessagesCount = visibleMessages.size,
                        bgPreset = bgPreset,
                        isDark = isDark,
                        onDismiss = onDismiss,
                        onOpenQrCodeScreen = onOpenQrCodeScreen,
                        onOpenChangeBackground = onOpenChangeBackground,
                        onShareContactToChatOrExternal = onShareContactToChatOrExternal,
                        onToggleBlockContact = onToggleBlockContact,
                        onRequestClearMessages = onRequestClearMessages,
                        onRequestDeleteConversation = onRequestDeleteConversation
                    )
                }
            }
        }
    }

    if (viewingAvatarFull) {
        ChatContactAvatarFullscreenDialog(
            avatarUrl = avatarUrl,
            effectiveName = effectiveName,
            onDismiss = { viewingAvatarFull = false }
        )
    }
}
