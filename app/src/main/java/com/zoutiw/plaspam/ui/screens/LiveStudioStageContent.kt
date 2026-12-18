package com.zoutiw.plaspam.ui.screens

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.LiveBattleJudge
import com.zoutiw.plaspam.data.model.LiveChatMessage
import com.zoutiw.plaspam.data.model.LiveChatMessageType
import com.zoutiw.plaspam.data.model.LiveGuestInvitation
import com.zoutiw.plaspam.data.model.LiveGuestParticipant
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.LiveStreamConnectionState
import com.zoutiw.plaspam.data.model.LiveSupporter
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.ui.components.ActiveGiftShowcaseEvent
import com.zoutiw.plaspam.ui.components.BattleVSContenders
import com.zoutiw.plaspam.ui.components.BattleWinnerResultData
import com.zoutiw.plaspam.ui.components.FloatingReactionParticle
import com.zoutiw.plaspam.ui.components.LiveFloatingReactionsColumn
import com.zoutiw.plaspam.ui.components.LiveMultiGuestStageColumn
import com.zoutiw.plaspam.ui.components.LiveObsidianBlack
import com.zoutiw.plaspam.ui.components.formatElapsedDuration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun LiveStudioRoomScaffoldContent(
    session: LiveRoomSession,
    repository: PlaspamRepository,
    currentUser: User,
    isHost: Boolean,
    hasCameraPermission: Boolean,
    isFrontCamera: Boolean,
    isHostCameraEnabled: Boolean,
    isHostMicEnabled: Boolean,
    pkBattleState: LivePKBattleState?,
    connectionState: LiveStreamConnectionState,
    onConnectionStateChanged: (LiveStreamConnectionState) -> Unit,
    cameraHardwareAvailable: Boolean,
    onCameraHardwareStatus: (Boolean) -> Unit,
    isInspectionOrTest: Boolean,
    permissionDeniedNotice: String?,
    onRequestPermissions: (List<String>) -> Unit,
    guests: List<LiveGuestParticipant>,
    invitations: List<LiveGuestInvitation>,
    supporters: List<LiveSupporter>,
    chatMessages: List<LiveChatMessage>,
    mutedUserIds: Set<String>,
    chatListState: LazyListState,
    reactionParticles: List<FloatingReactionParticle>,
    onSpawnReaction: (Boolean) -> Unit,
    currentTimeMs: Long,
    showChatComposerBar: Boolean,
    onShowChatComposerBar: (Boolean) -> Unit,
    chatInputText: String,
    onChatInputTextChange: (String) -> Unit,
    onSelectMessageForModeration: (LiveChatMessage) -> Unit,
    onOpenHostProfile: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenGiftsForSide: (Int?) -> Unit,
    onOpenGuests: () -> Unit,
    onOpenShareSheet: () -> Unit,
    onOpenMoreControls: () -> Unit,
    onOpenOrganizerStudio: () -> Unit,
    onOpenCoHostBattleSetup: () -> Unit,
    onOpenJudgeScoring: (LiveBattleJudge?) -> Unit,
    onTriggerEndOfBattleWinner: (LivePKBattleState?) -> Unit,
    onRequestCloseRoom: () -> Unit,
    active3DGiftShowcase: ActiveGiftShowcaseEvent?,
    onGiftShowcaseFinished: () -> Unit,
    activeBattleVSIntro: BattleVSContenders?,
    onSetBattleVSIntro: (BattleVSContenders?) -> Unit,
    activeBattleWinnerResult: BattleWinnerResultData?,
    onSetBattleWinnerResult: (BattleWinnerResultData?) -> Unit,
    showOrganizerStudioScreen: Boolean,
    onSetOrganizerStudioScreen: (Boolean) -> Unit,
    coroutineScope: CoroutineScope,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(start = 12.dp, end = 88.dp, bottom = 140.dp)
            )
        },
        containerColor = LiveObsidianBlack,
        modifier = modifier
            .fillMaxSize()
            .testTag("live_studio_room_screen")
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(LiveObsidianBlack)
        ) {
            val isWideScreen = maxWidth > 640.dp

            LiveVideoStageBackground(
                session = session,
                isHost = isHost,
                hasCameraPermission = hasCameraPermission,
                isFrontCamera = isFrontCamera,
                isHostCameraEnabled = isHostCameraEnabled,
                pkBattleState = pkBattleState,
                connectionState = connectionState,
                cameraHardwareAvailable = cameraHardwareAvailable,
                isInspectionOrTest = isInspectionOrTest,
                onConnectionStateChanged = onConnectionStateChanged,
                onCameraHardwareStatus = onCameraHardwareStatus,
                permissionDeniedNotice = permissionDeniedNotice,
                onRequestPermissions = {
                    onRequestPermissions(listOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
                },
                onRetryConnection = {
                    onConnectionStateChanged(LiveStreamConnectionState.CONNECTING)
                    coroutineScope.launch {
                        delay(600L)
                        onConnectionStateChanged(LiveStreamConnectionState.LIVE_OPTIMAL)
                    }
                },
                onDoubleOrSingleTapReaction = { onSpawnReaction(true) },
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(top = 92.dp, end = 10.dp, bottom = 74.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val sideStageGuests = if (pkBattleState?.isActive == true && pkBattleState.isCoHostBattle) {
                    guests.filterNot {
                        it.user.id == pkBattleState.contenderA?.id || it.user.id == pkBattleState.contenderB?.id
                    }
                } else guests
                LiveMultiGuestStageColumn(
                    guests = sideStageGuests,
                    isHostOrModerator = isHost,
                    currentUserId = currentUser.id,
                    onToggleGuestMic = { uid -> repository.toggleGuestMic(session.id, uid) },
                    onToggleGuestCamera = { uid -> repository.toggleGuestCamera(session.id, uid) },
                    onRemoveGuest = { uid -> repository.removeGuestParticipant(session.id, uid) }
                )
                LiveFloatingReactionsColumn(
                    particles = reactionParticles,
                    likesCount = session.likesCount,
                    onTriggerReaction = { onSpawnReaction(true) }
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .navigationBarsPadding()
                    .padding(
                        start = 12.dp,
                        end = if (isWideScreen) 180.dp else 92.dp,
                        bottom = 72.dp
                    )
                    .widthIn(max = if (isWideScreen) 460.dp else 340.dp)
            ) {
                LazyColumn(
                    state = chatListState,
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .testTag("live_chat_message_list")
                ) {
                    items(chatMessages, key = { it.id }) { msg ->
                        LiveChatFloatingBubble(
                            message = msg,
                            isMuted = mutedUserIds.contains(msg.sender.id),
                            onClickMessage = { onSelectMessageForModeration(msg) }
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 8.dp)
            ) {
                LiveRoomCompactHeader(
                    session = session,
                    elapsedFormatted = formatElapsedDuration(session.startedAtMs, currentTimeMs),
                    topSupporters = supporters.take(3),
                    onOpenHostProfile = onOpenHostProfile,
                    onToggleFollowHost = {
                        coroutineScope.launch {
                            repository.toggleFollowAuthor(session.host.id, session.host.isFollowing)
                            snackbarHostState.showSnackbar(
                                if (!session.host.isFollowing) "Swiv @${session.host.username} aktive!" else "Ou sispann swiv @${session.host.username}"
                            )
                        }
                    },
                    onOpenLeaderboard = onOpenLeaderboard,
                    onCloseRoom = onRequestCloseRoom
                )
                Spacer(modifier = Modifier.height(6.dp))
                LiveCompactSubHeaderStrip(
                    session = session,
                    isHost = isHost,
                    isHostMicEnabled = isHostMicEnabled,
                    isHostCameraEnabled = isHostCameraEnabled,
                    onOpenLeaderboard = onOpenLeaderboard,
                    onOpenGifts = { onOpenGiftsForSide(null) }
                )
                LiveStudioBattleHeaderSection(
                    session = session,
                    pkBattleState = pkBattleState,
                    onGiftContender = { side -> onOpenGiftsForSide(side) },
                    onOpenOrganizerStudio = onOpenOrganizerStudio,
                    onOpenJudgeScoring = onOpenJudgeScoring,
                    onAnnounceWinner = { onTriggerEndOfBattleWinner(it) },
                    onEndCoHostBattle = { state ->
                        onTriggerEndOfBattleWinner(state)
                        repository.togglePKBattle(session.id, false)
                        coroutineScope.launch { snackbarHostState.showSnackbar("Battle Co-Host fini.") }
                    },
                    onReplayVSIntro = { onSetBattleVSIntro(it) }
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                if (showChatComposerBar) {
                    LiveKeyboardChatComposerBar(
                        text = chatInputText,
                        onTextChange = onChatInputTextChange,
                        onQuickEmoji = { emoji -> onChatInputTextChange(chatInputText + emoji) },
                        onSend = {
                            val sent = repository.sendLiveChatMessage(session.id, chatInputText)
                            if (sent) {
                                onChatInputTextChange("")
                                onShowChatComposerBar(false)
                            } else if (mutedUserIds.contains(currentUser.id)) {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Ou anba mòd silans nan sal sa a.")
                                }
                            }
                        },
                        onInviteCoHost = onOpenGuests,
                        onCloseComposer = { onShowChatComposerBar(false) }
                    )
                } else {
                    LiveBottomActionBar(
                        isHost = isHost,
                        guestCount = guests.size,
                        pendingInvitesCount = invitations.size,
                        isPkActive = pkBattleState?.isActive == true,
                        onOpenChatInput = { onShowChatComposerBar(true) },
                        onOpenGuests = onOpenGuests,
                        onTogglePKBattle = {
                            if (pkBattleState?.isActive == true && pkBattleState.isCoHostBattle) {
                                onOpenJudgeScoring(pkBattleState.judges.firstOrNull())
                            } else if (pkBattleState?.isActive == true) {
                                onTriggerEndOfBattleWinner(pkBattleState)
                                repository.togglePKBattle(session.id, false)
                                coroutineScope.launch { snackbarHostState.showSnackbar("PK Battle fini.") }
                            } else {
                                onOpenCoHostBattleSetup()
                            }
                        },
                        onOpenGifts = { onOpenGiftsForSide(null) },
                        onShareRoom = {
                            onOpenShareSheet()
                            repository.appendLiveChatMessage(
                                roomId = session.id,
                                message = LiveChatMessage(
                                    id = "lmsg_share_${System.currentTimeMillis()}",
                                    roomId = session.id,
                                    sender = currentUser,
                                    text = "pataje sal an dirèk la avèk zanmi li yo 🔗",
                                    type = LiveChatMessageType.SYSTEM_JOIN,
                                    vipLevel = 5
                                )
                            )
                        },
                        onOpenMore = onOpenMoreControls
                    )
                }
            }

            LiveStudioFullScreenOverlays(
                session = session,
                pkBattleState = pkBattleState,
                active3DGiftShowcase = active3DGiftShowcase,
                onGiftShowcaseFinished = onGiftShowcaseFinished,
                activeBattleVSIntro = activeBattleVSIntro,
                onDismissVSIntro = { onSetBattleVSIntro(null) },
                activeBattleWinnerResult = activeBattleWinnerResult,
                onRematchBattle = { winnerResult ->
                    onSetBattleWinnerResult(null)
                    if (winnerResult.isCoHostBattle) {
                        repository.startCoHostPKBattle(
                            roomId = session.id,
                            contenderA = winnerResult.contenderA,
                            contenderB = winnerResult.contenderB,
                            selectedJudges = winnerResult.judges.map { it.user }
                        )
                        onSetBattleVSIntro(
                            BattleVSContenders(
                                contenderA = winnerResult.contenderA,
                                contenderB = winnerResult.contenderB,
                                organizer = winnerResult.organizer ?: session.host,
                                judgesCount = winnerResult.judges.size,
                                battleTitle = "BATTLE CO-HOST"
                            )
                        )
                    } else {
                        repository.togglePKBattle(session.id, true)
                        onSetBattleVSIntro(
                            BattleVSContenders(
                                contenderA = winnerResult.contenderA,
                                contenderB = winnerResult.contenderB,
                                organizer = session.host,
                                judgesCount = 0,
                                battleTitle = "PK BATTLE"
                            )
                        )
                    }
                },
                onDismissWinnerResult = { onSetBattleWinnerResult(null) },
                showOrganizerStudioScreen = showOrganizerStudioScreen,
                onDismissOrganizerStudio = { onSetOrganizerStudioScreen(false) },
                onTriggerOrganizerRematch = {
                    onSetOrganizerStudioScreen(false)
                    pkBattleState?.let { onTriggerEndOfBattleWinner(it) }
                }
            )
        }
    }
}
