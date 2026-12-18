package com.zoutiw.plaspam.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zoutiw.plaspam.data.model.LiveBattleJudge
import com.zoutiw.plaspam.data.model.LiveChatMessage
import com.zoutiw.plaspam.data.model.LiveChatMessageType
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.LiveStreamConnectionState
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.ui.components.ActiveGiftShowcaseEvent
import com.zoutiw.plaspam.ui.components.BattleVSContenders
import com.zoutiw.plaspam.ui.components.BattleWinnerResultData
import com.zoutiw.plaspam.ui.components.FloatingReactionParticle
import com.zoutiw.plaspam.util.RuntimePermissionUtils
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Complete, unified, production-quality Plaspam LIVE ROOM screen.
 * Supports both Host Broadcasting (CameraX real-time stream + mic/camera/stage controls)
 * and Viewer Live Streaming (Media3 ExoPlayer low-latency stream + real-time chat + 3D gifts + PK + Multi-Guest).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveStudioRoomScreen(
    roomId: String,
    repository: PlaspamRepository,
    onCloseRoom: () -> Unit,
    onOpenUserProfile: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isInspectionOrTest = LocalInspectionMode.current ||
        (try { Class.forName("org.robolectric.Robolectric") != null } catch (_: Throwable) { false }) ||
        android.os.Build.FINGERPRINT.contains("robolectric", ignoreCase = true)
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val liveSessions by repository.liveSessionsFlow.collectAsState()
    val currentUser by repository.currentUser.collectAsState()
    val userCoinBalance by repository.userCoinBalance.collectAsState()
    val conversations by repository.conversationsFlow.collectAsState()
    val allChatByRoom by repository.liveChatByRoom.collectAsState()
    val allSupportersByRoom by repository.liveSupportersByRoom.collectAsState()
    val allGuestsByRoom by repository.liveGuestsByRoom.collectAsState()
    val allInvitationsByRoom by repository.liveInvitationsByRoom.collectAsState()
    val allPKByRoom by repository.livePKBattleByRoom.collectAsState()
    val mutedUsersMap by repository.mutedUsersByRoom.collectAsState()

    val session = remember(liveSessions, roomId) {
        liveSessions.find { it.id == roomId } ?: liveSessions.firstOrNull() ?: LiveRoomSession(
            id = roomId,
            postId = "p_video_1",
            host = currentUser,
            title = "Plaspam Live Studio",
            isHostBroadcast = true
        )
    }

    val isHost = session.isHostBroadcast || session.host.id == currentUser.id
    val chatMessages = allChatByRoom[session.id] ?: emptyList()
    val supporters = allSupportersByRoom[session.id] ?: emptyList()
    val guests = allGuestsByRoom[session.id] ?: emptyList()
    val invitations = allInvitationsByRoom[session.id] ?: emptyList()
    val pkBattleState = allPKByRoom[session.id]
    val mutedUserIds = mutedUsersMap[session.id] ?: emptySet()

    var hasCameraPermission by remember {
        mutableStateOf(RuntimePermissionUtils.hasPermission(context, Manifest.permission.CAMERA))
    }
    var hasAudioPermission by remember {
        mutableStateOf(RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO))
    }
    var permissionDeniedNotice by remember { mutableStateOf<String?>(null) }
    var hasPromptedLivePermissions by rememberSaveable { mutableStateOf(false) }

    var isFrontCamera by rememberSaveable { mutableStateOf(true) }
    var isHostCameraEnabled by rememberSaveable { mutableStateOf(true) }
    var isHostMicEnabled by rememberSaveable {
        mutableStateOf(
            isInspectionOrTest || RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO)
        )
    }
    var connectionState by remember { mutableStateOf(LiveStreamConnectionState.LIVE_OPTIMAL) }
    var cameraHardwareAvailable by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val camNow = RuntimePermissionUtils.hasPermission(context, Manifest.permission.CAMERA)
                val audioNow = RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO)
                val gainedAudio = !hasAudioPermission && audioNow
                hasCameraPermission = camNow
                hasAudioPermission = audioNow
                if (gainedAudio) isHostMicEnabled = true
                if (camNow && audioNow) permissionDeniedNotice = null
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val camGranted = result[Manifest.permission.CAMERA] ?: hasCameraPermission
        val audioGranted = result[Manifest.permission.RECORD_AUDIO] ?: hasAudioPermission
        hasCameraPermission = camGranted
        hasAudioPermission = audioGranted
        if (result.containsKey(Manifest.permission.RECORD_AUDIO)) isHostMicEnabled = audioGranted

        val deniedAny = (result.containsKey(Manifest.permission.CAMERA) && !camGranted) ||
            (result.containsKey(Manifest.permission.RECORD_AUDIO) && !audioGranted)
        if (deniedAny) {
            val permanentlyDenied =
                (!camGranted && RuntimePermissionUtils.isPermissionPermanentlyDenied(
                    context, Manifest.permission.CAMERA, hasPromptedLivePermissions
                )) ||
                    (!audioGranted && RuntimePermissionUtils.isPermissionPermanentlyDenied(
                        context, Manifest.permission.RECORD_AUDIO, hasPromptedLivePermissions
                    ))
            val msg = if (permanentlyDenied) {
                "Otorizasyon kamera/mikwo bloke. Ouvè Paramèt pou aktive yo."
            } else {
                "Otorizasyon kamera oswa mikwo refize. Peze bouton ki anba a lè w pare pou difize."
            }
            permissionDeniedNotice = msg
            coroutineScope.launch {
                val snackRes = snackbarHostState.showSnackbar(
                    message = msg,
                    actionLabel = if (permanentlyDenied) "Paramèt" else null,
                    duration = SnackbarDuration.Long
                )
                if (snackRes == SnackbarResult.ActionPerformed) {
                    RuntimePermissionUtils.openAppPermissionSettings(context)
                }
            }
        } else {
            permissionDeniedNotice = null
        }
    }

    val requestLivePermissionsSafely: (List<String>) -> Unit = { perms ->
        val missing = perms.filterNot { RuntimePermissionUtils.hasPermission(context, it) }
        if (missing.isNotEmpty()) {
            val allPermanentlyDenied = missing.all {
                RuntimePermissionUtils.isPermissionPermanentlyDenied(context, it, hasPromptedLivePermissions)
            }
            if (allPermanentlyDenied) {
                RuntimePermissionUtils.openAppPermissionSettings(context)
            } else {
                hasPromptedLivePermissions = true
                try {
                    permissionLauncher.launch(missing.toTypedArray())
                } catch (_: Exception) {
                    permissionDeniedNotice = "Otorizasyon kamera ak mikwo nesesè pou difize an dirèk."
                }
            }
        }
    }

    LaunchedEffect(isHost) {
        repository.joinLiveRoom(session.id)
        if (isHost && !isInspectionOrTest && !hasPromptedLivePermissions) {
            val missing = buildList {
                if (!hasCameraPermission) add(Manifest.permission.CAMERA)
                if (!hasAudioPermission) add(Manifest.permission.RECORD_AUDIO)
            }
            if (missing.isNotEmpty()) {
                hasPromptedLivePermissions = true
                try {
                    permissionLauncher.launch(missing.toTypedArray())
                } catch (_: Exception) {}
            }
        }
    }

    var showChatComposerBar by rememberSaveable { mutableStateOf(false) }
    var chatInputText by rememberSaveable { mutableStateOf("") }
    var showGiftSheet by rememberSaveable { mutableStateOf(false) }
    var giftTargetContenderSide by rememberSaveable { mutableIntStateOf(1) }
    var showLeaderboardSheet by rememberSaveable { mutableStateOf(false) }
    var showGuestSheet by rememberSaveable { mutableStateOf(false) }
    var showCoHostBattleSetupSheet by rememberSaveable { mutableStateOf(false) }
    var showJudgeScoringSheet by rememberSaveable { mutableStateOf(false) }
    var selectedJudgeForScoring by remember { mutableStateOf<LiveBattleJudge?>(null) }
    var showShareSheet by rememberSaveable { mutableStateOf(false) }
    var showMoreControlsSheet by rememberSaveable { mutableStateOf(false) }
    var showOrganizerStudioScreen by rememberSaveable { mutableStateOf(false) }
    var showHostProfileCardDialog by rememberSaveable { mutableStateOf(false) }
    var selectedChatMessageForModeration by remember { mutableStateOf<LiveChatMessage?>(null) }
    var showEndOrLeaveConfirmDialog by rememberSaveable { mutableStateOf(false) }
    var endedSessionSummary by remember { mutableStateOf<LiveRoomSession?>(null) }

    var active3DGiftShowcase by remember { mutableStateOf<ActiveGiftShowcaseEvent?>(null) }
    var activeBattleVSIntro by remember { mutableStateOf<BattleVSContenders?>(null) }
    var activeBattleWinnerResult by remember { mutableStateOf<BattleWinnerResultData?>(null) }

    fun triggerEndOfBattleWinnerScreen(state: LivePKBattleState?) {
        val currentBattle = state ?: return
        val result = BattleWinnerResultData.fromPKBattleState(currentBattle, session.host)
        activeBattleVSIntro = null
        activeBattleWinnerResult = result
        val announcementMsg = if (result.isTie) {
            "⚡ BATTLE FINI AN EGALITE! @${result.contenderA.username} (${result.giftScoreA} 💎) = @${result.contenderB.username} (${result.giftScoreB} 💎)"
        } else {
            "🏆 GAYAN BATTLE LA: @${result.winnerUser.username} genyen avèk ${result.winnerGiftScore} 💎 (${result.winnerTotalScore} PTS) nan Klasman an!"
        }
        repository.appendLiveChatMessage(
            roomId = session.id,
            message = LiveChatMessage(
                id = "lmsg_battle_win_${System.currentTimeMillis()}",
                roomId = session.id,
                sender = session.host,
                text = announcementMsg,
                type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                vipLevel = 10,
                isModerator = true
            )
        )
    }

    val reactionParticles = remember { mutableStateListOf<FloatingReactionParticle>() }
    val reactionColors = remember { listOf(0xFFFF1E8A, 0xFF00E5FF, 0xFFFFD54F, 0xFF7C4DFF, 0xFFFF4081) }

    fun spawnReactionParticle(sendToRepo: Boolean = true) {
        val now = System.currentTimeMillis()
        reactionParticles.removeAll { now - it.createdAtMs > 2200L }
        if (reactionParticles.size >= 18) reactionParticles.removeAt(0)
        reactionParticles.add(
            FloatingReactionParticle(
                id = now + Random.nextLong(10000),
                colorHex = reactionColors.random(),
                startXFraction = Random.nextFloat().coerceIn(0.22f, 0.78f),
                driftAmplitude = Random.nextFloat() * 14f + 6f,
                createdAtMs = now,
                symbolType = Random.nextInt(3)
            )
        )
        if (sendToRepo) repository.sendLiveReactions(session.id, 1)
    }

    var currentTimeMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(session.id, session.isLive, pkBattleState?.isActive) {
        var tickCount = 0
        while (session.isLive && !isInspectionOrTest) {
            delay(1000L)
            currentTimeMs = System.currentTimeMillis()
            tickCount++
            if (pkBattleState?.isActive == true) {
                val oppBoost = if (tickCount % 3 == 0) Random.nextInt(15, 65) else 0
                repository.tickPKBattle(session.id, hostBoost = 0, opponentBoost = oppBoost)
            }
            if (tickCount % 4 == 0) spawnReactionParticle(sendToRepo = false)
        }
    }

    val chatListState = rememberLazyListState()
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) chatListState.animateScrollToItem(chatMessages.size - 1)
    }

    val handleRequestCloseRoom = {
        if (isHost && session.isLive) {
            showEndOrLeaveConfirmDialog = true
        } else {
            repository.leaveLiveRoom(session.id)
            onCloseRoom()
        }
    }

    BackHandler {
        when {
            showJudgeScoringSheet -> showJudgeScoringSheet = false
            showCoHostBattleSetupSheet -> showCoHostBattleSetupSheet = false
            showShareSheet -> showShareSheet = false
            showGiftSheet -> showGiftSheet = false
            showLeaderboardSheet -> showLeaderboardSheet = false
            showGuestSheet -> showGuestSheet = false
            showMoreControlsSheet -> showMoreControlsSheet = false
            showChatComposerBar -> showChatComposerBar = false
            else -> handleRequestCloseRoom()
        }
    }

    LiveStudioRoomScaffoldContent(
        session = session,
        repository = repository,
        currentUser = currentUser,
        isHost = isHost,
        hasCameraPermission = hasCameraPermission,
        isFrontCamera = isFrontCamera,
        isHostCameraEnabled = isHostCameraEnabled,
        isHostMicEnabled = isHostMicEnabled,
        pkBattleState = pkBattleState,
        connectionState = connectionState,
        onConnectionStateChanged = { connectionState = it },
        cameraHardwareAvailable = cameraHardwareAvailable,
        onCameraHardwareStatus = { cameraHardwareAvailable = it },
        isInspectionOrTest = isInspectionOrTest,
        permissionDeniedNotice = permissionDeniedNotice,
        onRequestPermissions = requestLivePermissionsSafely,
        guests = guests,
        invitations = invitations,
        supporters = supporters,
        chatMessages = chatMessages,
        mutedUserIds = mutedUserIds,
        chatListState = chatListState,
        reactionParticles = reactionParticles,
        onSpawnReaction = { sendToRepo -> spawnReactionParticle(sendToRepo) },
        currentTimeMs = currentTimeMs,
        showChatComposerBar = showChatComposerBar,
        onShowChatComposerBar = { showChatComposerBar = it },
        chatInputText = chatInputText,
        onChatInputTextChange = { chatInputText = it },
        onSelectMessageForModeration = { selectedChatMessageForModeration = it },
        onOpenHostProfile = { showHostProfileCardDialog = true },
        onOpenLeaderboard = { showLeaderboardSheet = true },
        onOpenGiftsForSide = { side ->
            if (side != null) giftTargetContenderSide = side
            showGiftSheet = true
        },
        onOpenGuests = { showGuestSheet = true },
        onOpenShareSheet = { showShareSheet = true },
        onOpenMoreControls = { showMoreControlsSheet = true },
        onOpenOrganizerStudio = { showOrganizerStudioScreen = true },
        onOpenCoHostBattleSetup = { showCoHostBattleSetupSheet = true },
        onOpenJudgeScoring = { judge ->
            selectedJudgeForScoring = judge
            showJudgeScoringSheet = true
        },
        onTriggerEndOfBattleWinner = { triggerEndOfBattleWinnerScreen(it) },
        onRequestCloseRoom = handleRequestCloseRoom,
        active3DGiftShowcase = active3DGiftShowcase,
        onGiftShowcaseFinished = { active3DGiftShowcase = null },
        activeBattleVSIntro = activeBattleVSIntro,
        onSetBattleVSIntro = { activeBattleVSIntro = it },
        activeBattleWinnerResult = activeBattleWinnerResult,
        onSetBattleWinnerResult = { activeBattleWinnerResult = it },
        showOrganizerStudioScreen = showOrganizerStudioScreen,
        onSetOrganizerStudioScreen = { showOrganizerStudioScreen = it },
        coroutineScope = coroutineScope,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )

    LiveStudioModalSheetsHost(
        session = session,
        repository = repository,
        currentUser = currentUser,
        isHost = isHost,
        userCoinBalance = userCoinBalance,
        conversations = conversations,
        chatMessagesCount = chatMessages.size,
        supporters = supporters,
        guests = guests,
        invitations = invitations,
        pkBattleState = pkBattleState,
        mutedUserIds = mutedUserIds,
        hasCameraPermission = hasCameraPermission,
        hasAudioPermission = hasAudioPermission,
        isHostMicEnabled = isHostMicEnabled,
        isHostCameraEnabled = isHostCameraEnabled,
        isFrontCamera = isFrontCamera,
        onToggleMic = { isHostMicEnabled = it },
        onToggleCamera = { isHostCameraEnabled = it },
        onFlipCamera = { isFrontCamera = !isFrontCamera },
        onRequestPermissions = requestLivePermissionsSafely,
        showGiftSheet = showGiftSheet,
        giftTargetContenderSide = giftTargetContenderSide,
        onGiftTargetChanged = { giftTargetContenderSide = it },
        onDismissGiftSheet = { showGiftSheet = false },
        onOpenGiftSheet = { showGiftSheet = true },
        onGiftShowcaseEvent = { active3DGiftShowcase = it },
        onSpawnReaction = { spawnReactionParticle(sendToRepo = false) },
        showLeaderboardSheet = showLeaderboardSheet,
        onDismissLeaderboardSheet = { showLeaderboardSheet = false },
        showGuestSheet = showGuestSheet,
        onDismissGuestSheet = { showGuestSheet = false },
        showMoreControlsSheet = showMoreControlsSheet,
        onDismissMoreControlsSheet = { showMoreControlsSheet = false },
        onOpenOrganizerStudio = { showOrganizerStudioScreen = true },
        onRequestCloseRoom = handleRequestCloseRoom,
        selectedChatMessageForModeration = selectedChatMessageForModeration,
        onDismissModerationDialog = { selectedChatMessageForModeration = null },
        showHostProfileCardDialog = showHostProfileCardDialog,
        onDismissHostProfileCard = { showHostProfileCardDialog = false },
        showEndOrLeaveConfirmDialog = showEndOrLeaveConfirmDialog,
        onDismissEndOrLeaveConfirm = { showEndOrLeaveConfirmDialog = false },
        endedSessionSummary = endedSessionSummary,
        onSetEndedSessionSummary = { endedSessionSummary = it },
        showShareSheet = showShareSheet,
        onDismissShareSheet = { showShareSheet = false },
        showCoHostBattleSetupSheet = showCoHostBattleSetupSheet,
        onDismissCoHostBattleSetupSheet = { showCoHostBattleSetupSheet = false },
        onLaunchBattleVSIntro = {
            activeBattleWinnerResult = null
            activeBattleVSIntro = it
        },
        showJudgeScoringSheet = showJudgeScoringSheet,
        selectedJudgeForScoring = selectedJudgeForScoring,
        onDismissJudgeScoringSheet = { showJudgeScoringSheet = false },
        onTriggerEndOfBattleWinner = { triggerEndOfBattleWinnerScreen(it) },
        onOpenUserProfile = onOpenUserProfile,
        onCloseRoom = onCloseRoom,
        coroutineScope = coroutineScope,
        snackbarHostState = snackbarHostState
    )
}
