package com.zoutiw.plaspam.ui.screens

import android.Manifest
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.LiveBattleJudge
import com.zoutiw.plaspam.data.model.LiveChatMessage
import com.zoutiw.plaspam.data.model.LiveCoinTransactionResult
import com.zoutiw.plaspam.data.model.LiveGiftItem
import com.zoutiw.plaspam.data.model.LiveGuestInvitation
import com.zoutiw.plaspam.data.model.LiveGuestParticipant
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.LiveSupporter
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.ui.components.ActiveGiftShowcaseEvent
import com.zoutiw.plaspam.ui.components.BattleVSContenders
import com.zoutiw.plaspam.ui.components.LiveCoHostBattleSetupBottomSheet
import com.zoutiw.plaspam.ui.components.LiveGiftBottomSheetPanel
import com.zoutiw.plaspam.ui.components.LiveGuestManagementBottomSheet
import com.zoutiw.plaspam.ui.components.LiveJudgeScoringBottomSheet
import com.zoutiw.plaspam.ui.components.LiveSupporterRankingBottomSheet
import com.zoutiw.plaspam.ui.components.SharePostBottomSheet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun LiveStudioModalSheetsHost(
    session: LiveRoomSession,
    repository: PlaspamRepository,
    currentUser: User,
    isHost: Boolean,
    userCoinBalance: Int,
    conversations: List<Conversation>,
    chatMessagesCount: Int,
    supporters: List<LiveSupporter>,
    guests: List<LiveGuestParticipant>,
    invitations: List<LiveGuestInvitation>,
    pkBattleState: LivePKBattleState?,
    mutedUserIds: Set<String>,
    hasCameraPermission: Boolean,
    hasAudioPermission: Boolean,
    isHostMicEnabled: Boolean,
    isHostCameraEnabled: Boolean,
    isFrontCamera: Boolean,
    onToggleMic: (Boolean) -> Unit,
    onToggleCamera: (Boolean) -> Unit,
    onFlipCamera: () -> Unit,
    onRequestPermissions: (List<String>) -> Unit,
    showGiftSheet: Boolean,
    giftTargetContenderSide: Int,
    onGiftTargetChanged: (Int) -> Unit,
    onDismissGiftSheet: () -> Unit,
    onOpenGiftSheet: () -> Unit,
    onGiftShowcaseEvent: (ActiveGiftShowcaseEvent) -> Unit,
    onSpawnReaction: () -> Unit,
    showLeaderboardSheet: Boolean,
    onDismissLeaderboardSheet: () -> Unit,
    showGuestSheet: Boolean,
    onDismissGuestSheet: () -> Unit,
    showMoreControlsSheet: Boolean,
    onDismissMoreControlsSheet: () -> Unit,
    onOpenOrganizerStudio: () -> Unit,
    onRequestCloseRoom: () -> Unit,
    selectedChatMessageForModeration: LiveChatMessage?,
    onDismissModerationDialog: () -> Unit,
    showHostProfileCardDialog: Boolean,
    onDismissHostProfileCard: () -> Unit,
    showEndOrLeaveConfirmDialog: Boolean,
    onDismissEndOrLeaveConfirm: () -> Unit,
    endedSessionSummary: LiveRoomSession?,
    onSetEndedSessionSummary: (LiveRoomSession?) -> Unit,
    showShareSheet: Boolean,
    onDismissShareSheet: () -> Unit,
    showCoHostBattleSetupSheet: Boolean,
    onDismissCoHostBattleSetupSheet: () -> Unit,
    onLaunchBattleVSIntro: (BattleVSContenders) -> Unit,
    showJudgeScoringSheet: Boolean,
    selectedJudgeForScoring: LiveBattleJudge?,
    onDismissJudgeScoringSheet: () -> Unit,
    onTriggerEndOfBattleWinner: (LivePKBattleState?) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onCloseRoom: () -> Unit,
    coroutineScope: CoroutineScope,
    snackbarHostState: SnackbarHostState
) {
    if (showGiftSheet) {
        val handleSendGiftWithTarget: (LiveGiftItem, Int, Int) -> Unit = { gift, combo, targetSide ->
            val requestId = "req_${session.id}_${gift.id}_${System.currentTimeMillis()}"
            when (
                val result = repository.sendLiveGiftVerified(
                    roomId = session.id,
                    giftId = gift.id,
                    comboCount = combo,
                    clientRequestId = requestId,
                    targetContenderSide = targetSide
                )
            ) {
                is LiveCoinTransactionResult.Success -> {
                    onDismissGiftSheet()
                    if (pkBattleState?.isActive != true) {
                        onGiftShowcaseEvent(
                            ActiveGiftShowcaseEvent(
                                id = result.transactionId,
                                sender = currentUser,
                                gift = result.gift,
                                comboCount = result.comboCount
                            )
                        )
                    }
                    onSpawnReaction()
                }
                is LiveCoinTransactionResult.InsufficientCoins -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            "Balans ou (${result.currentBalance} coins) pa sifi pou ${result.requiredCoins} coins. Klike sou + pou rechaje."
                        )
                    }
                }
                is LiveCoinTransactionResult.DuplicateOrRejected -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(result.reason)
                    }
                }
            }
        }
        LiveGiftBottomSheetPanel(
            catalog = repository.liveGiftCatalog,
            userCoinBalance = userCoinBalance,
            pkBattleState = pkBattleState,
            initialTargetContenderSide = giftTargetContenderSide,
            onSendGift = { gift, combo ->
                handleSendGiftWithTarget(gift, combo, giftTargetContenderSide)
            },
            onSendGiftToTarget = { gift, combo, targetSide ->
                onGiftTargetChanged(targetSide)
                handleSendGiftWithTarget(gift, combo, targetSide)
            },
            onRechargeCoins = { amount ->
                repository.rechargeCoinWallet(amount)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("+%,d Coins ajoute nan bous verifye ou!".format(amount))
                }
            },
            onDismiss = onDismissGiftSheet
        )
    }

    if (showLeaderboardSheet) {
        LiveSupporterRankingBottomSheet(
            supporters = supporters,
            viewerCount = session.viewerCount,
            totalDiamonds = session.totalDiamondsEarned,
            onOpenUserProfile = { userId ->
                onDismissLeaderboardSheet()
                onOpenUserProfile(userId)
            },
            onInviteToStage = { targetUser ->
                repository.inviteGuestToLiveRoom(session.id, targetUser)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Envitasyon Multi-Guest voye bay @${targetUser.username}")
                }
            },
            isHost = isHost,
            onDismiss = onDismissLeaderboardSheet
        )
    }

    if (showGuestSheet) {
        LiveGuestManagementBottomSheet(
            guests = guests,
            invitations = invitations,
            supporters = supporters,
            isHost = isHost,
            allowGuestRequests = session.allowGuestRequests,
            onAcceptInvitation = { invId ->
                repository.respondToGuestInvitation(session.id, invId, accept = true)
            },
            onRejectInvitation = { invId ->
                repository.respondToGuestInvitation(session.id, invId, accept = false)
            },
            onInviteUser = { user ->
                repository.inviteGuestToLiveRoom(session.id, user)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Envitasyon voye bay @${user.username}")
                }
            },
            onRequestToJoinStage = {
                repository.requestToJoinAsGuest(session.id)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Demann ou pou monte sou sèn Live la voye bay animateur a!")
                }
            },
            onToggleGuestMic = { uid -> repository.toggleGuestMic(session.id, uid) },
            onRemoveGuest = { uid -> repository.removeGuestParticipant(session.id, uid) },
            onDismiss = onDismissGuestSheet
        )
    }

    if (showMoreControlsSheet) {
        LiveStudioControlsAndSettingsSheet(
            session = session,
            isHost = isHost,
            isHostMicEnabled = isHostMicEnabled,
            isHostCameraEnabled = isHostCameraEnabled,
            isFrontCamera = isFrontCamera,
            onToggleHostMic = {
                if (!isHostMicEnabled && !hasAudioPermission) {
                    onRequestPermissions(listOf(Manifest.permission.RECORD_AUDIO))
                } else {
                    onToggleMic(!isHostMicEnabled)
                }
            },
            onToggleHostCamera = {
                if (!isHostCameraEnabled && !hasCameraPermission) {
                    onRequestPermissions(listOf(Manifest.permission.CAMERA))
                } else {
                    onToggleCamera(!isHostCameraEnabled)
                }
            },
            onFlipCamera = onFlipCamera,
            onSelectEffect = { effect ->
                repository.updateLiveRoomSettings(session.id, effect = effect)
            },
            onToggleSlowMode = { enabled ->
                repository.updateLiveRoomSettings(session.id, slowMode = enabled)
            },
            onToggleGiftSound = { enabled ->
                repository.updateLiveRoomSettings(session.id, giftSound = enabled)
            },
            onToggleAllowGuests = { enabled ->
                repository.updateLiveRoomSettings(session.id, allowGuests = enabled)
            },
            onReportRoom = {
                onDismissMoreControlsSheet()
                coroutineScope.launch {
                    repository.reportLiveRoomOrUser(session.id, session.host.id, "Signalman Sal Live")
                    snackbarHostState.showSnackbar("Sal an dirèk la siyale bay ekip moderasyon Plaspam.")
                }
            },
            onRequestEndOrLeave = {
                onDismissMoreControlsSheet()
                onRequestCloseRoom()
            },
            onOpenOrganizerStudio = {
                onDismissMoreControlsSheet()
                onOpenOrganizerStudio()
            },
            onDismiss = onDismissMoreControlsSheet
        )
    }

    selectedChatMessageForModeration?.let { msg ->
        val isTargetMuted = mutedUserIds.contains(msg.sender.id)
        LiveChatModerationDialog(
            message = msg,
            isHost = isHost,
            isSelf = msg.sender.id == currentUser.id,
            isTargetMuted = isTargetMuted,
            onDismiss = onDismissModerationDialog,
            onOpenProfile = { uid ->
                onDismissModerationDialog()
                onOpenUserProfile(uid)
            },
            onInviteCoHost = {
                repository.inviteGuestToLiveRoom(session.id, msg.sender)
                onDismissModerationDialog()
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Envitasyon ko-animateur voye bay @${msg.sender.username}")
                }
            },
            onToggleMute = {
                repository.muteUserInLiveRoom(session.id, msg.sender.id, !isTargetMuted)
                onDismissModerationDialog()
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        if (!isTargetMuted) "@${msg.sender.username} mete an silans nan sal la."
                        else "@${msg.sender.username} ka ekri ankò."
                    )
                }
            },
            onReport = {
                val targetId = msg.sender.id
                val uname = msg.sender.username
                onDismissModerationDialog()
                coroutineScope.launch {
                    repository.reportLiveRoomOrUser(session.id, targetId, "Chat Message Report")
                    snackbarHostState.showSnackbar("Mesaj @$uname siyale bay moderasyon.")
                }
            },
            onBlock = {
                val targetId = msg.sender.id
                val uname = msg.sender.username
                repository.blockUserFromLive(targetId)
                onDismissModerationDialog()
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("@$uname bloke.")
                }
            }
        )
    }

    if (showHostProfileCardDialog) {
        LiveHostProfileQuickDialog(
            session = session,
            onDismiss = onDismissHostProfileCard,
            onOpenProfile = { uid ->
                onDismissHostProfileCard()
                onOpenUserProfile(uid)
            }
        )
    }

    if (showEndOrLeaveConfirmDialog) {
        LiveEndBroadcastConfirmDialog(
            session = session,
            onDismiss = onDismissEndOrLeaveConfirm,
            onConfirmEnd = {
                onDismissEndOrLeaveConfirm()
                coroutineScope.launch {
                    val summary = repository.endHostLiveSession(session.id)
                    if (summary != null) onSetEndedSessionSummary(summary) else onCloseRoom()
                }
            }
        )
    }

    endedSessionSummary?.let { summary ->
        LiveBroadcastSummaryDialog(
            summary = summary,
            onReturnToPlaspam = {
                onSetEndedSessionSummary(null)
                onCloseRoom()
            }
        )
    }

    if (showShareSheet) {
        val sharePost = remember(session) {
            Post(
                id = session.postId.ifBlank { "live_${session.id}" },
                author = session.host,
                type = PostType.LIVE,
                title = session.title,
                content = "Rejwenn @${session.host.username} an dirèk sou Plaspam Live: \"${session.title}\" 🔥 https://plaspam.live/room/${session.id}",
                mediaUrl = session.streamUrl,
                likesCount = session.likesCount,
                commentsCount = chatMessagesCount,
                viewsCount = session.viewerCount,
                tags = listOf("Live", "Plaspam", "Direct")
            )
        }
        SharePostBottomSheet(
            post = sharePost,
            conversations = conversations,
            onSendToChat = { convId, text ->
                coroutineScope.launch {
                    repository.sendMessage(convId, text, null, null)
                    snackbarHostState.showSnackbar("Pataje nan konvèsasyon an avèk siksè!")
                }
            },
            onNavigateToChat = { onDismissShareSheet() },
            onShareToStatus = { _, _ ->
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Pataje sou estati w avèk siksè! 🚀")
                }
            },
            onDismiss = onDismissShareSheet
        )
    }

    if (showCoHostBattleSetupSheet) {
        LiveCoHostBattleSetupBottomSheet(
            hostUser = session.host,
            guests = guests,
            invitations = invitations,
            supporters = supporters,
            onAcceptPendingGuest = { invId ->
                repository.respondToGuestInvitation(session.id, invId, accept = true)
            },
            onStartCoHostBattle = { contenderA, contenderB, selectedJudges ->
                repository.startCoHostPKBattle(
                    roomId = session.id,
                    contenderA = contenderA,
                    contenderB = contenderB,
                    selectedJudges = selectedJudges
                )
                onDismissCoHostBattleSetupSheet()
                onLaunchBattleVSIntro(
                    BattleVSContenders(
                        contenderA = contenderA,
                        contenderB = contenderB,
                        organizer = session.host,
                        judgesCount = selectedJudges.size,
                        battleTitle = "BATTLE CO-HOST"
                    )
                )
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        "Battle Co-Host lanse: @${contenderA.username} vs @${contenderB.username} (${selectedJudges.size} Jij)!"
                    )
                }
            },
            onStartStandardPK = {
                repository.togglePKBattle(session.id, true)
                onDismissCoHostBattleSetupSheet()
                val opponentUser = guests.firstOrNull { it.user.id != session.host.id }?.user
                    ?: pkBattleState?.opponentUser
                    ?: User(id = "", name = "Opozan", username = "", avatarUrl = "", bio = "")
                onLaunchBattleVSIntro(
                    BattleVSContenders(
                        contenderA = session.host,
                        contenderB = opponentUser,
                        organizer = session.host,
                        judgesCount = 0,
                        battleTitle = "PK BATTLE"
                    )
                )
            },
            onDismiss = onDismissCoHostBattleSetupSheet
        )
    }

    if (showJudgeScoringSheet && pkBattleState != null && pkBattleState.isActive) {
        LiveJudgeScoringBottomSheet(
            pkState = pkBattleState,
            initialJudge = selectedJudgeForScoring,
            onSubmitJudgeScore = { judgeUserId, scoreA, scoreB ->
                repository.submitJudgeScoreForBattle(session.id, judgeUserId, scoreA, scoreB)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Nòt Jij la anrejistre nan total Battle la! ⚖️")
                }
            },
            onOpenGiftForContender = { side ->
                onGiftTargetChanged(side)
                onDismissJudgeScoringSheet()
                onOpenGiftSheet()
            },
            onEndBattle = {
                onTriggerEndOfBattleWinner(pkBattleState)
                repository.togglePKBattle(session.id, false)
            },
            onDismiss = onDismissJudgeScoringSheet
        )
    }
}
