package com.zoutiw.plaspam.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.LiveBattleJudge
import com.zoutiw.plaspam.data.model.LiveChatMessage
import com.zoutiw.plaspam.data.model.LiveChatMessageType
import com.zoutiw.plaspam.data.model.LiveCoinTransactionResult
import com.zoutiw.plaspam.data.model.LiveGiftItem
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.LiveStreamConnectionState
import com.zoutiw.plaspam.data.model.LiveStreamEffect
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.ui.components.ActiveGiftShowcaseEvent
import com.zoutiw.plaspam.ui.components.SharePostBottomSheet
import com.zoutiw.plaspam.ui.components.BattleVSContenders
import com.zoutiw.plaspam.ui.components.BattleWinnerResultData
import com.zoutiw.plaspam.ui.components.FloatingReactionParticle
import com.zoutiw.plaspam.ui.components.LiveBattleFloatingLeaderboardOverlay
import com.zoutiw.plaspam.ui.components.LiveBattlePersistentScoreboard
import com.zoutiw.plaspam.ui.components.LiveBattleVersusOverlay
import com.zoutiw.plaspam.ui.components.LiveBattleWinnerOverlay
import com.zoutiw.plaspam.ui.components.LiveCoHostBattleSetupBottomSheet
import com.zoutiw.plaspam.ui.components.LiveCoHostBattleStageArena
import com.zoutiw.plaspam.ui.components.LiveOrganizerStudioScreen
import com.zoutiw.plaspam.ui.components.LiveDeepViolet
import com.zoutiw.plaspam.ui.components.LiveElectricBlue
import com.zoutiw.plaspam.ui.components.LiveFloatingReactionsColumn
import com.zoutiw.plaspam.ui.components.LiveGift3DArtwork
import com.zoutiw.plaspam.ui.components.LiveGiftBottomSheetPanel
import com.zoutiw.plaspam.ui.components.LiveGlassBorder
import com.zoutiw.plaspam.ui.components.LiveGlassSurface
import com.zoutiw.plaspam.ui.components.LiveGuestManagementBottomSheet
import com.zoutiw.plaspam.ui.components.LiveImmersive3DGiftOverlay
import com.zoutiw.plaspam.ui.components.LiveImperialGold
import com.zoutiw.plaspam.ui.components.LiveJudgeScoringBottomSheet
import com.zoutiw.plaspam.ui.components.LiveMultiGuestStageColumn
import com.zoutiw.plaspam.ui.components.LiveNeonPink
import com.zoutiw.plaspam.ui.components.LiveObsidianBlack
import com.zoutiw.plaspam.ui.components.LivePKBattleScoreBar
import com.zoutiw.plaspam.ui.components.LiveSupporterRankingBottomSheet
import com.zoutiw.plaspam.ui.components.formatCompactNumber
import com.zoutiw.plaspam.ui.components.formatElapsedDuration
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

    // Camera & Microphone Permissions and Hardware State
    var hasCameraPermission by remember {
        mutableStateOf(
            RuntimePermissionUtils.hasPermission(context, Manifest.permission.CAMERA)
        )
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO)
        )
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

    // Keep runtime permission state synced when user returns from Android App Settings
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val camNow = RuntimePermissionUtils.hasPermission(context, Manifest.permission.CAMERA)
                val audioNow = RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO)
                val gainedAudio = !hasAudioPermission && audioNow
                hasCameraPermission = camNow
                hasAudioPermission = audioNow
                if (gainedAudio) {
                    isHostMicEnabled = true
                }
                if (camNow && audioNow) {
                    permissionDeniedNotice = null
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val camGranted = result[Manifest.permission.CAMERA] ?: hasCameraPermission
        val audioGranted = result[Manifest.permission.RECORD_AUDIO] ?: hasAudioPermission
        hasCameraPermission = camGranted
        hasAudioPermission = audioGranted
        if (result.containsKey(Manifest.permission.RECORD_AUDIO)) {
            isHostMicEnabled = audioGranted
        }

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

    // Join the live room; request Camera & Mic just-in-time ONLY when entering as Host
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

    // Active panels & dialogs state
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

    // 3D Full-screen gift showcase queue
    var active3DGiftShowcase by remember { mutableStateOf<ActiveGiftShowcaseEvent?>(null) }

    // Full-screen Versus (VS) Lottie Battle Sequence Intro state
    var activeBattleVSIntro by remember { mutableStateOf<BattleVSContenders?>(null) }

    // Full-screen End-of-Battle Winner Lottie Celebration state
    var activeBattleWinnerResult by remember { mutableStateOf<BattleWinnerResultData?>(null) }

    fun triggerEndOfBattleWinnerScreen(state: com.zoutiw.plaspam.data.model.LivePKBattleState?) {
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

    // Controlled Floating Reactions Particle List (max 18 concurrent particles for low-end performance)
    val reactionParticles = remember { mutableStateListOf<FloatingReactionParticle>() }
    val reactionColors = remember {
        listOf(0xFFFF1E8A, 0xFF00E5FF, 0xFFFFD54F, 0xFF7C4DFF, 0xFFFF4081)
    }

    fun spawnReactionParticle(sendToRepo: Boolean = true) {
        val now = System.currentTimeMillis()
        // Prune expired particles first
        reactionParticles.removeAll { now - it.createdAtMs > 2200L }
        if (reactionParticles.size >= 18) {
            reactionParticles.removeAt(0)
        }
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
        if (sendToRepo) {
            repository.sendLiveReactions(session.id, 1)
        }
    }

    // Live elapsed clock & real-time room activity ticker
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
            if (tickCount % 4 == 0) {
                spawnReactionParticle(sendToRepo = false)
            }
        }
    }

    // Auto-scroll chat list when new message arrives
    val chatListState = rememberLazyListState()
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            chatListState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    // Safe close / Back handler:
    // - If Host: asks for confirmation before ending the broadcast or leaving room
    // - If Viewer: leaves the room cleanly without terminating the host's live session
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

            // ==================== LAYER 1: FULL-SCREEN LIVE VIDEO STREAM ====================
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
                onConnectionStateChanged = { connectionState = it },
                onCameraHardwareStatus = { cameraHardwareAvailable = it },
                permissionDeniedNotice = permissionDeniedNotice,
                onRequestPermissions = {
                    requestLivePermissionsSafely(
                        listOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                    )
                },
                onRetryConnection = {
                    connectionState = LiveStreamConnectionState.CONNECTING
                    coroutineScope.launch {
                        delay(600L)
                        connectionState = LiveStreamConnectionState.LIVE_OPTIMAL
                    }
                },
                onDoubleOrSingleTapReaction = {
                    spawnReactionParticle(sendToRepo = true)
                },
                modifier = Modifier.fillMaxSize()
            )

            // ==================== LAYER 2: RIGHT-SIDE MULTI-GUEST TILES & FLOATING REACTIONS ====================
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(top = 92.dp, end = 10.dp, bottom = 74.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Multi-Guest Live Video Tiles (filter out co-hosts currently battling in the central arena)
                val sideStageGuests = if (pkBattleState?.isActive == true && pkBattleState.isCoHostBattle) {
                    guests.filterNot {
                        it.user.id == pkBattleState.contenderA?.id || it.user.id == pkBattleState.contenderB?.id
                    }
                } else {
                    guests
                }
                LiveMultiGuestStageColumn(
                    guests = sideStageGuests,
                    isHostOrModerator = isHost,
                    currentUserId = currentUser.id,
                    onToggleGuestMic = { uid -> repository.toggleGuestMic(session.id, uid) },
                    onToggleGuestCamera = { uid -> repository.toggleGuestCamera(session.id, uid) },
                    onRemoveGuest = { uid -> repository.removeGuestParticipant(session.id, uid) }
                )

                // Floating Hearts, Gems & Like Counter
                LiveFloatingReactionsColumn(
                    particles = reactionParticles,
                    likesCount = session.likesCount,
                    onTriggerReaction = { spawnReactionParticle(sendToRepo = true) }
                )
            }

            // ==================== LAYER 3: FLOATING REAL-TIME CHAT OVERLAY (BOTTOM-LEFT) ====================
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
                            onClickMessage = { selectedChatMessageForModeration = msg }
                        )
                    }
                }
            }

            // ==================== LAYER 4: TOP GLASSMORPHIC HEADER & VIP STRIP ====================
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
                    onOpenHostProfile = { showHostProfileCardDialog = true },
                    onToggleFollowHost = {
                        coroutineScope.launch {
                            repository.toggleFollowAuthor(session.host.id, session.host.isFollowing)
                            snackbarHostState.showSnackbar(
                                if (!session.host.isFollowing) "Swiv @${session.host.username} aktive!" else "Ou sispann swiv @${session.host.username}"
                            )
                        }
                    },
                    onOpenLeaderboard = { showLeaderboardSheet = true },
                    onCloseRoom = handleRequestCloseRoom
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Second compact row: VIP Rank Pill + Diamond Goal Progress + Topic Badge + Host Mic/Cam Status
                LiveCompactSubHeaderStrip(
                    session = session,
                    isHost = isHost,
                    isHostMicEnabled = isHostMicEnabled,
                    isHostCameraEnabled = isHostCameraEnabled,
                    onOpenLeaderboard = { showLeaderboardSheet = true },
                    onOpenGifts = { showGiftSheet = true }
                )

                // PK Battle Persistent Scoreboard, Floating Gift Leaderboard & Co-Host Battle Stage Arena (When Battle is active)
                if (pkBattleState != null && pkBattleState.isActive) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LivePKBattleScoreBar(
                        pkState = pkBattleState,
                        hostName = session.host.username
                    )
                    LiveBattleFloatingLeaderboardOverlay(
                        pkState = pkBattleState,
                        hostUser = session.host,
                        onGiftContenderA = {
                            giftTargetContenderSide = 1
                            showGiftSheet = true
                        },
                        onGiftContenderB = {
                            giftTargetContenderSide = 2
                            showGiftSheet = true
                        },
                        onOpenFullLeaderboard = {
                            showOrganizerStudioScreen = true
                        },
                        onAnnounceWinner = {
                            triggerEndOfBattleWinnerScreen(pkBattleState)
                        }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (pkBattleState.isCoHostBattle) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LiveCoHostBattleStageArena(
                            pkState = pkBattleState,
                            hostUser = session.host,
                            onGiftContenderA = {
                                giftTargetContenderSide = 1
                                showGiftSheet = true
                            },
                            onGiftContenderB = {
                                giftTargetContenderSide = 2
                                showGiftSheet = true
                            },
                            onOpenJudgeScoring = { judge ->
                                selectedJudgeForScoring = judge
                                showJudgeScoringSheet = true
                            },
                            onEndBattle = {
                                triggerEndOfBattleWinnerScreen(pkBattleState)
                                repository.togglePKBattle(session.id, false)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Battle Co-Host fini.")
                                }
                            },
                            onReplayVSIntro = {
                                activeBattleVSIntro = BattleVSContenders(
                                    contenderA = pkBattleState.contenderA ?: session.host,
                                    contenderB = pkBattleState.contenderB ?: pkBattleState.opponentUser,
                                    organizer = pkBattleState.organizerHost ?: session.host,
                                    judgesCount = pkBattleState.judges.size,
                                    battleTitle = "BATTLE CO-HOST"
                                )
                            }
                        )
                    }
                }
            }

            // ==================== LAYER 5: COMPACT BOTTOM ACTION BAR OR KEYBOARD CHAT INPUT ====================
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
                        onTextChange = { chatInputText = it },
                        onQuickEmoji = { emoji -> chatInputText += emoji },
                        onSend = {
                            val sent = repository.sendLiveChatMessage(session.id, chatInputText)
                            if (sent) {
                                chatInputText = ""
                                showChatComposerBar = false
                            } else if (mutedUserIds.contains(currentUser.id)) {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Ou anba mòd silans nan sal sa a.")
                                }
                            }
                        },
                        onInviteCoHost = {
                            showGuestSheet = true
                        },
                        onCloseComposer = { showChatComposerBar = false }
                    )
                } else {
                    LiveBottomActionBar(
                        isHost = isHost,
                        guestCount = guests.size,
                        pendingInvitesCount = invitations.size,
                        isPkActive = pkBattleState?.isActive == true,
                        onOpenChatInput = { showChatComposerBar = true },
                        onOpenGuests = { showGuestSheet = true },
                        onTogglePKBattle = {
                            if (pkBattleState?.isActive == true && pkBattleState.isCoHostBattle) {
                                selectedJudgeForScoring = pkBattleState.judges.firstOrNull()
                                showJudgeScoringSheet = true
                            } else if (pkBattleState?.isActive == true) {
                                triggerEndOfBattleWinnerScreen(pkBattleState)
                                repository.togglePKBattle(session.id, false)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("PK Battle fini.")
                                }
                            } else {
                                showCoHostBattleSetupSheet = true
                            }
                        },
                        onOpenGifts = { showGiftSheet = true },
                        onShareRoom = {
                            showShareSheet = true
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
                        onOpenMore = { showMoreControlsSheet = true }
                    )
                }
            }

            // ==================== LAYER 6: FULL-SCREEN 3D GIFT SHOWCASE OVERLAY ====================
            LiveImmersive3DGiftOverlay(
                showcaseEvent = active3DGiftShowcase,
                onAnimationFinished = { active3DGiftShowcase = null }
            )

            // ==================== LAYER 7: FULL-SCREEN BATTLE VERSUS (VS) LOTTIE SEQUENCE OVERLAY ====================
            activeBattleVSIntro?.let { vsData ->
                LiveBattleVersusOverlay(
                    vsData = vsData,
                    onDismiss = { activeBattleVSIntro = null }
                )
            }

            // ==================== LAYER 8: FULL-SCREEN END-OF-BATTLE WINNER LOTTIE CELEBRATION OVERLAY ====================
            activeBattleWinnerResult?.let { winnerResult ->
                LiveBattleWinnerOverlay(
                    result = winnerResult,
                    onRematchBattle = {
                        activeBattleWinnerResult = null
                        if (winnerResult.isCoHostBattle) {
                            repository.startCoHostPKBattle(
                                roomId = session.id,
                                contenderA = winnerResult.contenderA,
                                contenderB = winnerResult.contenderB,
                                selectedJudges = winnerResult.judges.map { it.user }
                            )
                            activeBattleVSIntro = BattleVSContenders(
                                contenderA = winnerResult.contenderA,
                                contenderB = winnerResult.contenderB,
                                organizer = winnerResult.organizer ?: session.host,
                                judgesCount = winnerResult.judges.size,
                                battleTitle = "BATTLE CO-HOST"
                            )
                        } else {
                            repository.togglePKBattle(session.id, true)
                            activeBattleVSIntro = BattleVSContenders(
                                contenderA = winnerResult.contenderA,
                                contenderB = winnerResult.contenderB,
                                organizer = session.host,
                                judgesCount = 0,
                                battleTitle = "PK BATTLE"
                            )
                        }
                    },
                    onDismiss = { activeBattleWinnerResult = null }
                )
            }

            if (showOrganizerStudioScreen) {
                LiveOrganizerStudioScreen(
                    pkState = pkBattleState,
                    hostUser = session.host,
                    onBack = { showOrganizerStudioScreen = false },
                    onTriggerRematch = {
                        showOrganizerStudioScreen = false
                        pkBattleState?.let { triggerEndOfBattleWinnerScreen(it) }
                    },
                    onPublishOfficialStandings = {
                        showOrganizerStudioScreen = false
                    }
                )
            }
        }
    }

    // ==================== INTERACTIVE SHEETS & MODALS ====================

    // 1. 3D Virtual Gifts Bottom Sheet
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
                    showGiftSheet = false
                    if (pkBattleState?.isActive != true) {
                        active3DGiftShowcase = ActiveGiftShowcaseEvent(
                            id = result.transactionId,
                            sender = currentUser,
                            gift = result.gift,
                            comboCount = result.comboCount
                        )
                    }
                    spawnReactionParticle(sendToRepo = false)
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
            onSendGift = { gift: LiveGiftItem, combo: Int ->
                handleSendGiftWithTarget(gift, combo, giftTargetContenderSide)
            },
            onSendGiftToTarget = { gift: LiveGiftItem, combo: Int, targetSide: Int ->
                giftTargetContenderSide = targetSide
                handleSendGiftWithTarget(gift, combo, targetSide)
            },
            onRechargeCoins = { amount ->
                repository.rechargeCoinWallet(amount)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("+%,d Coins ajoute nan bous verifye ou!".format(amount))
                }
            },
            onDismiss = { showGiftSheet = false }
        )
    }

    // 2. VIP Leaderboard & Viewer Ranking Bottom Sheet
    if (showLeaderboardSheet) {
        LiveSupporterRankingBottomSheet(
            supporters = supporters,
            viewerCount = session.viewerCount,
            totalDiamonds = session.totalDiamondsEarned,
            onOpenUserProfile = { userId ->
                showLeaderboardSheet = false
                onOpenUserProfile(userId)
            },
            onInviteToStage = { targetUser ->
                repository.inviteGuestToLiveRoom(session.id, targetUser)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Envitasyon Multi-Guest voye bay @${targetUser.username}")
                }
            },
            isHost = isHost,
            onDismiss = { showLeaderboardSheet = false }
        )
    }

    // 3. Multi-Guest Stage & Invitations Bottom Sheet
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
            onDismiss = { showGuestSheet = false }
        )
    }

    // 4. Host Studio Controls, Effects & Room Options Bottom Sheet
    if (showMoreControlsSheet) {
        LiveStudioControlsAndSettingsSheet(
            session = session,
            isHost = isHost,
            isHostMicEnabled = isHostMicEnabled,
            isHostCameraEnabled = isHostCameraEnabled,
            isFrontCamera = isFrontCamera,
            onToggleHostMic = {
                if (!isHostMicEnabled && !hasAudioPermission) {
                    requestLivePermissionsSafely(listOf(Manifest.permission.RECORD_AUDIO))
                } else {
                    isHostMicEnabled = !isHostMicEnabled
                }
            },
            onToggleHostCamera = {
                if (!isHostCameraEnabled && !hasCameraPermission) {
                    requestLivePermissionsSafely(listOf(Manifest.permission.CAMERA))
                } else {
                    isHostCameraEnabled = !isHostCameraEnabled
                }
            },
            onFlipCamera = { isFrontCamera = !isFrontCamera },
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
                showMoreControlsSheet = false
                coroutineScope.launch {
                    repository.reportLiveRoomOrUser(session.id, session.host.id, "Signalman Sal Live")
                    snackbarHostState.showSnackbar("Sal an dirèk la siyale bay ekip moderasyon Plaspam.")
                }
            },
            onRequestEndOrLeave = {
                showMoreControlsSheet = false
                handleRequestCloseRoom()
            },
            onOpenOrganizerStudio = {
                showMoreControlsSheet = false
                showOrganizerStudioScreen = true
            },
            onDismiss = { showMoreControlsSheet = false }
        )
    }

    // 5. Chat Message User Profile & Moderation Dialog
    selectedChatMessageForModeration?.let { msg ->
        val isTargetMuted = mutedUserIds.contains(msg.sender.id)
        AlertDialog(
            onDismissRequest = { selectedChatMessageForModeration = null },
            containerColor = Color(0xFF140B29),
            titleContentColor = Color.White,
            textContentColor = Color.White,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = msg.sender.avatarUrl,
                        contentDescription = msg.sender.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, LiveImperialGold, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(msg.sender.name, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text("@${msg.sender.username} • VIP ${msg.vipLevel}", color = LiveImperialGold, fontSize = 12.sp)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "\"${msg.text}\"",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            val uid = msg.sender.id
                            selectedChatMessageForModeration = null
                            onOpenUserProfile(uid)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LiveDeepViolet),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View Full Profile", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    if (isHost && msg.sender.id != currentUser.id) {
                        Button(
                            onClick = {
                                repository.inviteGuestToLiveRoom(session.id, msg.sender)
                                selectedChatMessageForModeration = null
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Envitasyon ko-animateur voye bay @${msg.sender.username}")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = LiveElectricBlue.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, tint = LiveElectricBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Invite to Co-Host Stage", color = LiveElectricBlue, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                repository.muteUserInLiveRoom(session.id, msg.sender.id, !isTargetMuted)
                                selectedChatMessageForModeration = null
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (!isTargetMuted) "@${msg.sender.username} mete an silans nan sal la."
                                        else "@${msg.sender.username} ka ekri ankò."
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null, tint = LiveImperialGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isTargetMuted) "Unmute User in Room" else "Mute User in Room",
                                color = LiveImperialGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (msg.sender.id != currentUser.id) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val targetId = msg.sender.id
                                    val uname = msg.sender.username
                                    selectedChatMessageForModeration = null
                                    coroutineScope.launch {
                                        repository.reportLiveRoomOrUser(session.id, targetId, "Chat Message Report")
                                        snackbarHostState.showSnackbar("Mesaj @$uname siyale bay moderasyon.")
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Flag, contentDescription = null, tint = LiveNeonPink, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Report", color = LiveNeonPink, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    val targetId = msg.sender.id
                                    val uname = msg.sender.username
                                    repository.blockUserFromLive(targetId)
                                    selectedChatMessageForModeration = null
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("@$uname bloke.")
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Block, contentDescription = null, tint = LiveNeonPink, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Block", color = LiveNeonPink, fontSize = 12.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedChatMessageForModeration = null }) {
                    Text("Close", color = Color.White)
                }
            }
        )
    }

    // 6. Host Profile Quick Modal Card
    if (showHostProfileCardDialog) {
        AlertDialog(
            onDismissRequest = { showHostProfileCardDialog = false },
            containerColor = Color(0xFF140B29),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = session.host.avatarUrl,
                        contentDescription = session.host.username,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("@${session.host.username}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        if (session.host.isVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.Verified, contentDescription = "Verified", tint = LiveElectricBlue, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = session.host.bio.ifBlank { "Plaspam Verified Live Creator & Knowledge Host" },
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(formatCompactNumber(session.host.followersCount), color = Color.White, fontWeight = FontWeight.Black)
                            Text("Followers", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(formatCompactNumber(session.totalDiamondsEarned), color = LiveImperialGold, fontWeight = FontWeight.Black)
                            Text("Diamonds", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(formatCompactNumber(session.viewerCount), color = LiveElectricBlue, fontWeight = FontWeight.Black)
                            Text("Watching", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showHostProfileCardDialog = false
                        onOpenUserProfile(session.host.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LiveNeonPink)
                ) {
                    Text("Open Creator Profile", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showHostProfileCardDialog = false }) {
                    Text("Close", color = Color.White)
                }
            }
        )
    }

    // 7. End Live Broadcast Confirmation Dialog (Only shown to Authorized Host)
    if (showEndOrLeaveConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showEndOrLeaveConfirmDialog = false },
            containerColor = Color(0xFF140B29),
            title = {
                Text(
                    text = "End Live Broadcast?",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    text = "You currently have ${session.viewerCount} viewers and ${session.totalDiamondsEarned} diamonds earned in this live session.",
                    color = Color.White.copy(alpha = 0.85f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showEndOrLeaveConfirmDialog = false
                        coroutineScope.launch {
                            val summary = repository.endHostLiveSession(session.id)
                            if (summary != null) {
                                endedSessionSummary = summary
                            } else {
                                onCloseRoom()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LiveNeonPink),
                    modifier = Modifier.testTag("confirm_end_live_broadcast_button")
                ) {
                    Text("End Live Now", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndOrLeaveConfirmDialog = false }) {
                    Text("Keep Broadcasting", color = LiveElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // 8. Post-Broadcast Summary Modal (When Host Ends Live Session)
    endedSessionSummary?.let { summary ->
        AlertDialog(
            onDismissRequest = {
                endedSessionSummary = null
                onCloseRoom()
            },
            containerColor = Color(0xFF120826),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LiveImperialGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Live Broadcast Summary", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(summary.title, color = LiveElectricBlue, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Peak Viewers:", color = Color.White.copy(alpha = 0.7f))
                        Text("${summary.peakViewerCount}", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Likes:", color = Color.White.copy(alpha = 0.7f))
                        Text("%,d ❤️".format(summary.likesCount), color = LiveNeonPink, fontWeight = FontWeight.ExtraBold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Diamonds Earned:", color = Color.White.copy(alpha = 0.7f))
                        Text("%,d 💎".format(summary.totalDiamondsEarned), color = LiveImperialGold, fontWeight = FontWeight.ExtraBold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        endedSessionSummary = null
                        onCloseRoom()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LiveElectricBlue),
                    modifier = Modifier.testTag("close_live_summary_button")
                ) {
                    Text("Return to Plaspam", color = Color.Black, fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }

    // 9. General App Internal Share Sheet for Live Room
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
                commentsCount = chatMessages.size,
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
            onNavigateToChat = { convId ->
                showShareSheet = false
            },
            onShareToStatus = { title, content ->
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Pataje sou estati w avèk siksè! 🚀")
                }
            },
            onDismiss = { showShareSheet = false }
        )
    }

    // 10. Co-Host Battle Setup Bottom Sheet (Host as Organizer chooses 2 Co-Hosts & up to 3 Judges)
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
                showCoHostBattleSetupSheet = false
                activeBattleWinnerResult = null
                activeBattleVSIntro = BattleVSContenders(
                    contenderA = contenderA,
                    contenderB = contenderB,
                    organizer = session.host,
                    judgesCount = selectedJudges.size,
                    battleTitle = "BATTLE CO-HOST"
                )
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        "Battle Co-Host lanse: @${contenderA.username} vs @${contenderB.username} (${selectedJudges.size} Jij)!"
                    )
                }
            },
            onStartStandardPK = {
                repository.togglePKBattle(session.id, true)
                showCoHostBattleSetupSheet = false
                val opponentUser = guests.firstOrNull { it.user.id != session.host.id }?.user
                    ?: pkBattleState?.opponentUser
                    ?: User(
                        id = "pk_opp_marcus",
                        name = "Marcus Saint-Jean",
                        username = "marcus_live",
                        avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=300",
                        bio = "Live Creator & PK Challenger"
                    )
                activeBattleWinnerResult = null
                activeBattleVSIntro = BattleVSContenders(
                    contenderA = session.host,
                    contenderB = opponentUser,
                    organizer = session.host,
                    judgesCount = 0,
                    battleTitle = "PK BATTLE"
                )
            },
            onDismiss = { showCoHostBattleSetupSheet = false }
        )
    }

    // 11. Judge Scoring & Battle Control Bottom Sheet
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
                giftTargetContenderSide = side
                showJudgeScoringSheet = false
                showGiftSheet = true
            },
            onEndBattle = {
                triggerEndOfBattleWinnerScreen(pkBattleState)
                repository.togglePKBattle(session.id, false)
            },
            onDismiss = { showJudgeScoringSheet = false }
        )
    }
}

// ==================== FULL-SCREEN VIDEO & CAMERAX STAGE ====================
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
private fun LiveVideoStageBackground(
    session: LiveRoomSession,
    isHost: Boolean,
    hasCameraPermission: Boolean,
    isFrontCamera: Boolean,
    isHostCameraEnabled: Boolean,
    pkBattleState: com.zoutiw.plaspam.data.model.LivePKBattleState?,
    connectionState: LiveStreamConnectionState,
    cameraHardwareAvailable: Boolean,
    isInspectionOrTest: Boolean,
    onConnectionStateChanged: (LiveStreamConnectionState) -> Unit,
    onCameraHardwareStatus: (Boolean) -> Unit,
    permissionDeniedNotice: String? = null,
    onRequestPermissions: () -> Unit,
    onRetryConnection: () -> Unit,
    onDoubleOrSingleTapReaction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { onDoubleOrSingleTapReaction() },
                    onTap = { onDoubleOrSingleTapReaction() }
                )
            }
            .testTag("live_video_stage_background")
    ) {
        if (isHost) {
            // HOST REAL-TIME CAMERAX STREAMING ENGINE
            if (!hasCameraPermission && !isInspectionOrTest) {
                // Permission-denied clear state with instant action CTA
                LiveAmbientAnimatedStageBackground(effect = session.activeEffect)
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 32.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(LiveObsidianBlack.copy(alpha = 0.86f))
                        .border(1.dp, LiveElectricBlue.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Videocam,
                        contentDescription = null,
                        tint = LiveElectricBlue,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Camera & Microphone Access",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = permissionDeniedNotice
                            ?: "Grant camera and audio permissions to stream live video from your device.",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onRequestPermissions,
                        colors = ButtonDefaults.buttonColors(containerColor = LiveNeonPink),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("grant_live_permissions_button")
                    ) {
                        Text("Enable Camera & Mic", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            } else if (!isHostCameraEnabled) {
                // Host paused camera -> show glowing avatar visualizer
                LiveAmbientAnimatedStageBackground(effect = session.activeEffect)
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(
                        model = session.host.avatarUrl,
                        contentDescription = session.host.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .border(3.dp, LiveElectricBlue, CircleShape)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Host Camera Paused • Audio Live",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            } else if (isInspectionOrTest || !cameraHardwareAvailable) {
                // Fallback when running under JVM Robolectric or virtual device without camera sensor
                LiveAmbientAnimatedStageBackground(effect = session.activeEffect)
            } else {
                // Real CameraX PreviewView bound to LifecycleOwner with Front/Rear lens switching
                val previewView = remember {
                    PreviewView(context).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                }

                DisposableEffect(lifecycleOwner, isFrontCamera) {
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                    val executor = ContextCompat.getMainExecutor(context)
                    val listener = Runnable {
                        try {
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }
                            val selector = if (isFrontCamera && cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                                CameraSelector.DEFAULT_FRONT_CAMERA
                            } else if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                                CameraSelector.DEFAULT_BACK_CAMERA
                            } else {
                                null
                            }

                            if (selector != null) {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
                                onConnectionStateChanged(LiveStreamConnectionState.LIVE_OPTIMAL)
                            } else {
                                onCameraHardwareStatus(false)
                            }
                        } catch (_: Exception) {
                            onCameraHardwareStatus(false)
                        }
                    }
                    cameraProviderFuture.addListener(listener, executor)

                    onDispose {
                        try {
                            if (cameraProviderFuture.isDone) {
                                cameraProviderFuture.get().unbindAll()
                            }
                        } catch (_: Exception) {
                        }
                    }
                }

                AndroidView(
                    factory = { previewView },
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            // VIEWER REAL-TIME MEDIA3 EXOPLAYER VIDEO STREAM
            LiveAmbientAnimatedStageBackground(effect = session.activeEffect)

            if (!isInspectionOrTest && session.streamUrl.isNotBlank()) {
                val exoPlayer = remember(session.streamUrl) {
                    val resolvedStreamUrl = com.zoutiw.plaspam.playback.PlaybackViewModel.resolvePlayableMediaUrl(session.streamUrl)
                    ExoPlayer.Builder(context).build().apply {
                        setMediaItem(MediaItem.fromUri(resolvedStreamUrl))
                        repeatMode = Player.REPEAT_MODE_ALL
                        playWhenReady = true
                        prepare()
                    }
                }

                DisposableEffect(lifecycleOwner, exoPlayer) {
                    val listener = object : Player.Listener {
                        override fun onPlaybackStateChanged(playbackState: Int) {
                            when (playbackState) {
                                Player.STATE_BUFFERING -> onConnectionStateChanged(LiveStreamConnectionState.CONNECTING)
                                Player.STATE_READY -> onConnectionStateChanged(LiveStreamConnectionState.LIVE_OPTIMAL)
                                Player.STATE_ENDED -> onConnectionStateChanged(LiveStreamConnectionState.STREAM_ENDED)
                                else -> Unit
                            }
                        }
                    }
                    exoPlayer.addListener(listener)
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE -> exoPlayer.pause()
                            Lifecycle.Event.ON_RESUME -> exoPlayer.play()
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                        exoPlayer.removeListener(listener)
                        exoPlayer.release()
                    }
                }

                if (pkBattleState != null && pkBattleState.isActive && !pkBattleState.isCoHostBattle) {
                    // Split-screen PK Battle Video Stage (Host Left vs Opponent Right)
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 135.dp, bottom = 140.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .border(1.dp, LiveElectricBlue.copy(alpha = 0.6f))
                        ) {
                            AndroidView(
                                factory = { ctx ->
                                    PlayerView(ctx).apply {
                                        useController = false
                                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                        player = exoPlayer
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .border(1.dp, LiveNeonPink.copy(alpha = 0.6f))
                        ) {
                            AsyncImage(
                                model = pkBattleState.opponentUser.avatarUrl,
                                contentDescription = pkBattleState.opponentUser.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.25f))
                            )
                        }
                    }
                } else {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                useController = false
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                player = exoPlayer
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Studio Color-Grading Effect Shader & Readability Scrims (Top & Bottom)
        val effectColors = when (session.activeEffect) {
            LiveStreamEffect.NONE -> listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent, Color.Black.copy(alpha = 0.72f))
            LiveStreamEffect.CYBER_VIOLET -> listOf(
                Color(0xFF1A063B).copy(alpha = 0.55f),
                Color(0xFF00E5FF).copy(alpha = 0.08f),
                Color(0xFF070312).copy(alpha = 0.80f)
            )
            LiveStreamEffect.VELVET_GOLD -> listOf(
                Color(0xFF2B1906).copy(alpha = 0.50f),
                Color(0xFFFFD54F).copy(alpha = 0.08f),
                Color(0xFF09040E).copy(alpha = 0.80f)
            )
            LiveStreamEffect.CRYSTAL_FROST -> listOf(
                Color(0xFF041E2B).copy(alpha = 0.50f),
                Color(0xFF80D8FF).copy(alpha = 0.10f),
                Color(0xFF050814).copy(alpha = 0.80f)
            )
            LiveStreamEffect.MIDNIGHT_PULSE -> listOf(
                Color(0xFF310726).copy(alpha = 0.52f),
                Color(0xFFFF1E8A).copy(alpha = 0.10f),
                Color(0xFF06040E).copy(alpha = 0.82f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(effectColors))
        )

        // Smooth Reconnecting / Buffering Indicator
        if (connectionState == LiveStreamConnectionState.CONNECTING || connectionState == LiveStreamConnectionState.RECONNECTING) {
            Surface(
                shape = RoundedCornerShape(50),
                color = LiveObsidianBlack.copy(alpha = 0.82f),
                border = androidx.compose.foundation.BorderStroke(1.dp, LiveElectricBlue),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = LiveElectricBlue,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Syncing Live HD Stream...",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onRetryConnection, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Refresh, contentDescription = "Retry", tint = LiveImperialGold, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveAmbientAnimatedStageBackground(effect: LiveStreamEffect) {
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_stage")
    val glowShift by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow_shift"
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(color = LiveObsidianBlack)
        if (size.minDimension <= 1f) return@Canvas
        val primaryRadius = (size.minDimension * 0.75f).coerceAtLeast(1f)
        val secondaryRadius = (size.minDimension * 0.65f).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LiveNeonPink.copy(alpha = 0.28f),
                    LiveDeepViolet.copy(alpha = 0.45f),
                    Color.Transparent
                ),
                center = Offset(size.width * glowShift, size.height * 0.32f),
                radius = primaryRadius
            ),
            radius = primaryRadius,
            center = Offset(size.width * glowShift, size.height * 0.32f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LiveElectricBlue.copy(alpha = 0.24f),
                    Color.Transparent
                ),
                center = Offset(size.width * (1f - glowShift), size.height * 0.65f),
                radius = secondaryRadius
            ),
            radius = secondaryRadius,
            center = Offset(size.width * (1f - glowShift), size.height * 0.65f)
        )
    }
}

// ==================== COMPACT GLASSMORPHISM HEADER ====================
@Composable
private fun LiveRoomCompactHeader(
    session: LiveRoomSession,
    elapsedFormatted: String,
    topSupporters: List<com.zoutiw.plaspam.data.model.LiveSupporter>,
    onOpenHostProfile: () -> Unit,
    onToggleFollowHost: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onCloseRoom: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "live_dot")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "dot_alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Glass Capsule: Host Avatar + Username + Verified + VIP Crown + Live Timer + Compact '+' -> 'f' Follow Button (Single row layout)
        Surface(
            shape = RoundedCornerShape(50),
            color = LiveGlassSurface,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clickable { onOpenHostProfile() }
                        .testTag("live_header_host_avatar")
                ) {
                    AsyncImage(
                        model = session.host.avatarUrl,
                        contentDescription = session.host.username,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                    )
                    // Subtle VIP Crown badge on Host Avatar
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = LiveImperialGold,
                        modifier = Modifier
                            .size(9.dp)
                            .align(Alignment.TopEnd)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onOpenHostProfile() }
                        .widthIn(max = 75.dp)
                        .testTag("live_header_host_username")
                ) {
                    Text(
                        text = session.host.username,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (session.host.isVerified) {
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified Host",
                            tint = LiveElectricBlue,
                            modifier = Modifier.size(9.dp)
                        )
                    }
                }

                // Live Dot + Elapsed Timer in the middle between username and follow button
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(LiveNeonPink.copy(alpha = dotAlpha))
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = elapsedFormatted,
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 8.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("live_header_elapsed_timer")
                    )
                }

                // Compact '+' button that transforms into 'f' (Follow) when clicked
                var isFollowingLocally by remember(session.host.id) { mutableStateOf<Boolean?>(null) }
                val isFollowing = isFollowingLocally ?: session.host.isFollowing
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            if (isFollowing) {
                                Brush.linearGradient(
                                    listOf(LiveElectricBlue.copy(alpha = 0.28f), LiveDeepViolet)
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(LiveNeonPink, Color(0xFF9C27B0))
                                )
                            }
                        )
                        .clickable {
                            isFollowingLocally = !isFollowing
                            onToggleFollowHost()
                        }
                        .semantics {
                            contentDescription = if (isFollowing) "Following Host" else "Follow Host"
                        }
                        .testTag("live_header_follow_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isFollowing) "f" else "+",
                        color = if (isFollowing) LiveElectricBlue else Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = if (isFollowing) 10.5.sp else 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Right Cluster: Top Supporters Avatars + Viewer Count Pill + Close Button (Duplicate 3-dots button removed)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Top Ranked Supporters Avatars
            Row(
                horizontalArrangement = Arrangement.spacedBy((-8).dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable { onOpenLeaderboard() }
                    .testTag("live_header_supporters_strip")
            ) {
                topSupporters.take(3).forEachIndexed { idx, sup ->
                    val ringColor = when (idx) {
                        0 -> LiveImperialGold
                        1 -> LiveElectricBlue
                        else -> LiveNeonPink
                    }
                    AsyncImage(
                        model = sup.user.avatarUrl,
                        contentDescription = sup.user.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, ringColor, CircleShape)
                    )
                }
            }

            // Current Viewer Count Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = LiveGlassSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, LiveGlassBorder),
                modifier = Modifier
                    .clickable { onOpenLeaderboard() }
                    .testTag("live_header_viewer_count_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.RemoveRedEye,
                        contentDescription = null,
                        tint = LiveElectricBlue,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatCompactNumber(session.viewerCount),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                }
            }

            // Room Close Button
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(LiveGlassSurface)
                    .border(1.dp, LiveGlassBorder, CircleShape)
                    .clickable { onCloseRoom() }
                    .semantics { contentDescription = "Close Live Room" }
                    .testTag("live_header_close_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun LiveCompactSubHeaderStrip(
    session: LiveRoomSession,
    isHost: Boolean,
    isHostMicEnabled: Boolean,
    isHostCameraEnabled: Boolean,
    onOpenLeaderboard: () -> Unit,
    onOpenGifts: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // VIP Diamonds Leaderboard Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = LiveObsidianBlack.copy(alpha = 0.72f),
                border = androidx.compose.foundation.BorderStroke(1.dp, LiveImperialGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .clickable { onOpenLeaderboard() }
                    .testTag("live_subheader_vip_rank_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = LiveImperialGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "%,d 💎".format(session.totalDiamondsEarned),
                        color = LiveImperialGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                }
            }

            // Room Goal Progress Pill
            val progressPct = ((session.totalDiamondsEarned.toFloat() / session.roomGoalTargetCoins.coerceAtLeast(1)) * 100).toInt().coerceAtMost(100)
            Surface(
                shape = RoundedCornerShape(50),
                color = LiveObsidianBlack.copy(alpha = 0.72f),
                border = androidx.compose.foundation.BorderStroke(1.dp, LiveNeonPink.copy(alpha = 0.45f)),
                modifier = Modifier.clickable { onOpenGifts() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = LiveNeonPink,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${session.roomGoalTitle} • $progressPct%",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    )
                }
            }
        }

        // Right pill: Show Topic Tag ONLY for viewers, completely hidden from Host screen for clean focus
        if (!isHost) {
            Surface(
                shape = RoundedCornerShape(50),
                color = LiveObsidianBlack.copy(alpha = 0.72f),
                border = androidx.compose.foundation.BorderStroke(1.dp, LiveElectricBlue.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = session.topicTag,
                        color = LiveElectricBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

// ==================== FLOATING CHAT MESSAGE BUBBLE ====================
@Composable
private fun LiveChatFloatingBubble(
    message: LiveChatMessage,
    isMuted: Boolean,
    onClickMessage: () -> Unit
) {
    val bgBrush = when (message.type) {
        LiveChatMessageType.GIFT_SENT -> Brush.horizontalGradient(
            listOf(LiveNeonPink.copy(alpha = 0.78f), LiveDeepViolet.copy(alpha = 0.85f))
        )
        LiveChatMessageType.HOST_ANNOUNCEMENT -> Brush.horizontalGradient(
            listOf(LiveDeepViolet.copy(alpha = 0.88f), Color(0xFF0A2446).copy(alpha = 0.85f))
        )
        LiveChatMessageType.SYSTEM_JOIN -> Brush.horizontalGradient(
            listOf(Color.Black.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.35f))
        )
        else -> Brush.horizontalGradient(
            listOf(Color.Black.copy(alpha = 0.65f), Color(0xFF140B28).copy(alpha = 0.65f))
        )
    }

    val borderStrokeColor = when (message.type) {
        LiveChatMessageType.GIFT_SENT -> LiveImperialGold.copy(alpha = 0.85f)
        LiveChatMessageType.HOST_ANNOUNCEMENT -> LiveElectricBlue.copy(alpha = 0.7f)
        else -> Color.White.copy(alpha = 0.12f)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .clickable { onClickMessage() }
            .testTag("live_chat_bubble_${message.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = message.sender.avatarUrl,
                contentDescription = message.sender.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .border(1.dp, if (message.isTopSupporter) LiveImperialGold else LiveElectricBlue, CircleShape)
            )

            Spacer(modifier = Modifier.width(7.dp))

            Column(modifier = Modifier.weight(1f, fill = false)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // VIP Level Pill
                    if (message.vipLevel > 0) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (message.isTopSupporter) LiveImperialGold else LiveElectricBlue.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = "VIP ${message.vipLevel}",
                                color = if (message.isTopSupporter) Color.Black else LiveElectricBlue,
                                fontWeight = FontWeight.Black,
                                fontSize = 8.sp,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    if (message.isModerator) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = LiveNeonPink
                        ) {
                            Text(
                                text = "HOST",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 8.sp,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    Text(
                        text = message.sender.username,
                        color = if (message.isTopSupporter) LiveImperialGold else LiveElectricBlue,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                }

                Text(
                    text = if (isMuted) "[Muted]" else message.text,
                    color = if (message.type == LiveChatMessageType.GIFT_SENT) LiveImperialGold else Color.White,
                    fontWeight = if (message.type == LiveChatMessageType.GIFT_SENT) FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// ==================== COMPACT BOTTOM ACTION BAR & KEYBOARD CHAT COMPOSER ====================
@Composable
private fun LiveBottomActionBar(
    isHost: Boolean,
    guestCount: Int,
    pendingInvitesCount: Int,
    isPkActive: Boolean,
    onOpenChatInput: () -> Unit,
    onOpenGuests: () -> Unit,
    onTogglePKBattle: () -> Unit,
    onOpenGifts: () -> Unit,
    onShareRoom: () -> Unit,
    onOpenMore: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_bottom_action_bar"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Chat Input Pill Trigger (with integrated Invite Co-Host action on the right when input is empty)
        Surface(
            shape = RoundedCornerShape(50),
            color = LiveGlassSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, LiveGlassBorder),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clickable { onOpenChatInput() }
                .testTag("live_action_chat_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 12.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = "Chat",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Ekri yon kòmantè...",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                // Visual Invite Co-Host indicator inside the empty comment bar
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(LiveElectricBlue, Color(0xFF7C4DFF)))
                        )
                        .testTag("live_inline_invite_cohost_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = "Envite Co-Host",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        // 2. Conditional PK Battle Button: ONLY shown when there is at least 1 Co-Host (or an active battle)
        if (guestCount >= 1 || isPkActive) {
            Spacer(modifier = Modifier.width(6.dp))
            LiveActionIconOrb(
                icon = Icons.Default.Bolt,
                label = "PK Battle",
                badgeText = if (isPkActive) "ON" else if (guestCount >= 2) "2v2" else "VS",
                tint = if (isPkActive) LiveImperialGold else LiveNeonPink,
                testTag = "live_action_pk_button",
                onClick = onTogglePKBattle
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // 3. 3D Virtual Gifts
        LiveActionIconOrb(
            icon = Icons.Default.CardGiftcard,
            label = "Gifts",
            badgeText = "3D",
            tint = LiveImperialGold,
            isHighlighted = true,
            testTag = "live_action_gifts_button",
            onClick = onOpenGifts
        )

        Spacer(modifier = Modifier.width(6.dp))

        // 4. Share Live Room
        LiveActionIconOrb(
            icon = Icons.Default.Share,
            label = "Share",
            tint = Color.White,
            testTag = "live_action_share_button",
            onClick = onShareRoom
        )

        Spacer(modifier = Modifier.width(6.dp))

        // 5. More Controls
        LiveActionIconOrb(
            icon = Icons.Default.MoreHoriz,
            label = "More",
            tint = Color.White,
            testTag = "live_action_more_button",
            onClick = onOpenMore
        )
    }
}

@Composable
private fun LiveActionIconOrb(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    badgeText: String? = null,
    isHighlighted: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clickable { onClick() }
            .semantics { contentDescription = label }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    if (isHighlighted) {
                        Brush.linearGradient(listOf(LiveNeonPink, Color(0xFF7C4DFF)))
                    } else {
                        Brush.linearGradient(listOf(LiveGlassSurface, LiveGlassSurface))
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (isHighlighted) LiveImperialGold else LiveGlassBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }

        if (badgeText != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = LiveNeonPink,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    text = badgeText,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 8.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun LiveKeyboardChatComposerBar(
    text: String,
    onTextChange: (String) -> Unit,
    onQuickEmoji: (String) -> Unit,
    onSend: () -> Unit,
    onInviteCoHost: () -> Unit,
    onCloseComposer: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xEE100720))
            .border(1.dp, LiveElectricBlue.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("live_chat_composer_panel")
    ) {
        // Quick Emoji Strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
        ) {
            items(listOf("🔥", "💎", "👑", "🚀", "❤️", "👏", "⚡", "🎉")) { emoji ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier.clickable { onQuickEmoji(emoji) }
                ) {
                    Text(
                        text = emoji,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isBlank = text.isBlank()

            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = { Text("Ekri yon mesaj an dirèk...", color = Color.White.copy(alpha = 0.5f), fontSize = 12.5.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = if (isBlank) ImeAction.Default else ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (!isBlank) onSend() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = LiveElectricBlue,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .weight(1f)
                    .testTag("live_chat_text_input")
            )

            Spacer(modifier = Modifier.width(6.dp))

            // Dynamic Invite Co-Host / Send button:
            // When comment input is blank -> shows Invite Co-Host button
            // When comment input has text -> shows Send button
            IconButton(
                onClick = {
                    if (isBlank) {
                        onInviteCoHost()
                    } else {
                        onSend()
                    }
                },
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isBlank) {
                            Brush.linearGradient(listOf(LiveElectricBlue, Color(0xFF7C4DFF)))
                        } else {
                            Brush.linearGradient(listOf(LiveNeonPink, Color(0xFFE91E63)))
                        }
                    )
                    .testTag(if (isBlank) "live_chat_invite_cohost_button" else "live_chat_send_button")
            ) {
                if (isBlank) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = "Invite Co-Host",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send Message",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(
                onClick = onCloseComposer,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close Chat Input", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
            }
        }
    }
}

// ==================== HOST STUDIO CONTROLS & MODERATION BOTTOM SHEET ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LiveStudioControlsAndSettingsSheet(
    session: LiveRoomSession,
    isHost: Boolean,
    isHostMicEnabled: Boolean,
    isHostCameraEnabled: Boolean,
    isFrontCamera: Boolean,
    onToggleHostMic: () -> Unit,
    onToggleHostCamera: () -> Unit,
    onFlipCamera: () -> Unit,
    onSelectEffect: (LiveStreamEffect) -> Unit,
    onToggleSlowMode: (Boolean) -> Unit,
    onToggleGiftSound: (Boolean) -> Unit,
    onToggleAllowGuests: (Boolean) -> Unit,
    onReportRoom: () -> Unit,
    onRequestEndOrLeave: () -> Unit,
    onOpenOrganizerStudio: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xF50B061A)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .testTag("live_more_controls_sheet")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = LiveElectricBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isHost) "Host Broadcast Studio & Moderation" else "Live Room Controls & Audio",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Role-gated Host Hardware Controls (Mic, Camera, Lens Flip)
            if (isHost) {
                Text(
                    text = "Camera & Microphone Controls",
                    color = LiveImperialGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleHostMic,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isHostMicEnabled) LiveDeepViolet else LiveNeonPink
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("host_toggle_mic_button")
                    ) {
                        Icon(
                            imageVector = if (isHostMicEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHostMicEnabled) "Mic On" else "Muted", color = Color.White, fontSize = 12.sp)
                    }

                    Button(
                        onClick = onToggleHostCamera,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isHostCameraEnabled) LiveDeepViolet else LiveNeonPink
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("host_toggle_camera_button")
                    ) {
                        Icon(
                            imageVector = if (isHostCameraEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHostCameraEnabled) "Cam On" else "Cam Off", color = Color.White, fontSize = 12.sp)
                    }

                    Button(
                        onClick = onFlipCamera,
                        colors = ButtonDefaults.buttonColors(containerColor = LiveDeepViolet),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("host_flip_camera_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cameraswitch,
                            contentDescription = null,
                            tint = LiveElectricBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isFrontCamera) "Front" else "Rear", color = Color.White, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // Live Visual Shader / Studio Lighting Effects
            Text(
                text = "Live Studio Lighting & Color Effects",
                color = LiveElectricBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LiveStreamEffect.entries) { effect ->
                    val selected = session.activeEffect == effect
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) LiveNeonPink else Color.White.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (selected) LiveImperialGold else Color.White.copy(alpha = 0.14f)
                        ),
                        modifier = Modifier
                            .clickable { onSelectEffect(effect) }
                            .testTag("live_effect_chip_${effect.name.lowercase()}")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(effect.label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(effect.description, color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Room Settings & Moderation Switches
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("3D Gift Sound & Haptics", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("Play dimensional audio cues on luxury gifts", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                }
                Switch(
                    checked = session.isGiftSoundEnabled,
                    onCheckedChange = onToggleGiftSound,
                    colors = SwitchDefaults.colors(checkedThumbColor = LiveElectricBlue)
                )
            }

            if (isHost) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Allow Multi-Guest Co-Host Requests", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("Let viewers apply to join your live video stage", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                    }
                    Switch(
                        checked = session.allowGuestRequests,
                        onCheckedChange = onToggleAllowGuests,
                        colors = SwitchDefaults.colors(checkedThumbColor = LiveElectricBlue)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Chat Slow Mode Protection", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("Prevent spam in high-traffic broadcasts", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                    }
                    Switch(
                        checked = session.isSlowModeEnabled,
                        onCheckedChange = onToggleSlowMode,
                        colors = SwitchDefaults.colors(checkedThumbColor = LiveElectricBlue)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onOpenOrganizerStudio,
                colors = ButtonDefaults.buttonColors(containerColor = LiveImperialGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("open_organizer_studio_btn")
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Estidyo Oganizatè: Rezilta Match & Klasman", color = Color.Black, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Footer Actions: Report Room (for Viewers) & End/Leave Live Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isHost) {
                    OutlinedButton(
                        onClick = onReportRoom,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("live_report_room_button")
                    ) {
                        Icon(Icons.Default.Flag, contentDescription = null, tint = LiveImperialGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Report Room", color = LiveImperialGold, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = onRequestEndOrLeave,
                    colors = ButtonDefaults.buttonColors(containerColor = LiveNeonPink),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("live_sheet_end_or_leave_button")
                ) {
                    Text(
                        text = if (isHost) "End Live Broadcast" else "Leave Live Room",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
