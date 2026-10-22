package com.gwowapp.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.PresentToAll
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsInputAntenna
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbIncandescent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import android.app.Activity
import android.app.PictureInPictureParams
import android.content.ContextWrapper
import android.os.Build
import android.util.Rational
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlin.math.roundToInt
import com.gwowapp.data.model.PostType
import com.gwowapp.data.model.User
import com.gwowapp.ui.theme.GwowAmber
import com.gwowapp.ui.theme.GwowCyanAccent
import com.gwowapp.ui.theme.GwowEmerald
import com.gwowapp.ui.theme.GwowIndigoPrimary
import kotlinx.coroutines.delay
import kotlin.math.sin

private fun android.content.Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}


// ============================================================================
// DATA MODELS & CONFIGURATION FOR LIVE STUDIO & LIVE ROOM
// ============================================================================

enum class LiveStageMode(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val accentColor: Color
) {
    SOLO_STUDIO(
        id = "solo",
        title = "Solo Studio",
        subtitle = "1 Animatè Principal 4K HDR",
        badge = "HD Pro",
        icon = Icons.Default.Videocam,
        accentColor = Color(0xFFEF4444)
    ),
    MULTI_GUEST(
        id = "cohost",
        title = "Co-Host (2-4)",
        subtitle = "Panel deba & envite an dirèk",
        badge = "Multi-Guest",
        icon = Icons.Default.Groups,
        accentColor = Color(0xFF8B5CF6)
    ),
    SCREEN_MASTERCLASS(
        id = "masterclass",
        title = "Ekrann + Kamera",
        subtitle = "Slides Konesans & PiP Studio",
        badge = "Masterclass",
        icon = Icons.Default.PresentToAll,
        accentColor = Color(0xFF06B6D4)
    ),
    AUDIO_SPACE(
        id = "audio_space",
        title = "Audio Space VIP",
        subtitle = "Podcast & Salon vokal",
        badge = "Hi-Fi Audio",
        icon = Icons.Default.Podcasts,
        accentColor = Color(0xFF10B981)
    )
}

enum class LiveLightingPreset(
    val id: String,
    val label: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val previewImageUrl: String
) {
    CINEMA_NEON(
        id = "cinema_neon",
        label = "Sinema Neon",
        primaryColor = Color(0xFF6366F1),
        secondaryColor = Color(0xFFEC4899),
        previewImageUrl = "https://images.unsplash.com/photo-1590602847861-f357a9332bbc?auto=format&fit=crop&w=900&q=80"
    ),
    WARM_GOLD(
        id = "warm_gold",
        label = "Lò Chò VIP",
        primaryColor = Color(0xFFF59E0B),
        secondaryColor = Color(0xFFEF4444),
        previewImageUrl = "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=900&q=80"
    ),
    CYBER_CYAN(
        id = "cyber_cyan",
        label = "Cyber Konesans",
        primaryColor = Color(0xFF06B6D4),
        secondaryColor = Color(0xFF3B82F6),
        previewImageUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=900&q=80"
    ),
    NATURAL_PRO(
        id = "natural_pro",
        label = "Natirèl HD",
        primaryColor = Color(0xFF10B981),
        secondaryColor = Color(0xFF0EA5E9),
        previewImageUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=900&q=80"
    )
}

enum class LiveAccessType(
    val id: String,
    val label: String,
    val description: String,
    val icon: ImageVector
) {
    PUBLIC_FREE(
        id = "public",
        label = "Piblik (Gratis)",
        description = "Tout moun sou Gwow ka rantre nan Live Room lan",
        icon = Icons.Default.Public
    ),
    VIP_SUBSCRIBERS(
        id = "vip",
        label = "Abòne VIP Sèlman",
        description = "Rezève pou manm ki abòne ak kont ou",
        icon = Icons.Default.Star
    ),
    PAY_PER_VIEW(
        id = "ppv",
        label = "Tikè Peye (Pay-Per-View)",
        description = "Itilizatè yo peye yon tikè pou debloke aksè a Live la",
        icon = Icons.Default.MonetizationOn
    )
}

data class LiveStudioConfiguration(
    val title: String = "Masterclass Live: Kijan pou Bati & Monetize Konesans sou Gwow",
    val category: String = "Konesans & Masterclass",
    val hashtags: List<String> = listOf("#GwowLive", "#Masterclass", "#KonesansVIP"),
    val stageMode: LiveStageMode = LiveStageMode.SOLO_STUDIO,
    val lightingPreset: LiveLightingPreset = LiveLightingPreset.CINEMA_NEON,
    val accessType: LiveAccessType = LiveAccessType.PUBLIC_FREE,
    val ticketPriceUsd: Double = 9.99,
    val isCameraEnabled: Boolean = true,
    val isMicEnabled: Boolean = true,
    val isFrontCamera: Boolean = true,
    val aiNoiseCancellation: Boolean = true,
    val ultraHd60Fps: Boolean = true,
    val enableVipGifts: Boolean = true,
    val giftGoalTarget: Int = 50,
    val enableLivePolls: Boolean = true,
    val enableQaBox: Boolean = true,
    val autoPublishReplay: Boolean = true
)

data class LiveCoHostGuest(
    val id: String,
    val name: String,
    val handle: String,
    val roleLabel: String,
    val avatarUrl: String,
    val isOnStage: Boolean,
    val isMuted: Boolean = false,
    val isSpeaking: Boolean = true
)

data class LiveChatMessage(
    val id: String,
    val senderName: String,
    val senderHandle: String,
    val badge: String?,
    val badgeColor: Color,
    val message: String,
    val isGiftEvent: Boolean = false
)

data class LiveQuestionItem(
    val id: String,
    val askerName: String,
    val askerHandle: String,
    val question: String,
    val upvotes: Int,
    val isPinned: Boolean = false
)

data class LivePollOption(
    val id: String,
    val label: String,
    val votes: Int
)

// ============================================================================
// SCREEN 1: LIVE STUDIO SCREEN (Pre-Broadcast Organization & Setup)
// Button "Kontinye" -> Transitions to SCREEN 2: LIVE ROOM SCREEN
// ============================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiveStudioScreen(
    currentUser: User?,
    initialTitle: String = "",
    onBack: () -> Unit,
    onContinueToLiveRoom: (LiveStudioConfiguration) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    BackHandler {
        onBack()
    }

    var liveTitle by remember {
        mutableStateOf(
            initialTitle.takeIf { it.isNotBlank() }
                ?: "Masterclass Live: Kijan pou Bati & Monetize Konesans sou Gwow"
        )
    }
    var selectedCategory by remember { mutableStateOf("Konesans & Masterclass") }
    val selectedHashtags = remember {
        mutableStateListOf("#GwowLive", "#Masterclass", "#KonesansVIP")
    }
    var selectedStageMode by remember { mutableStateOf(LiveStageMode.SOLO_STUDIO) }
    var selectedLighting by remember { mutableStateOf(LiveLightingPreset.CINEMA_NEON) }
    var selectedAccess by remember { mutableStateOf(LiveAccessType.PUBLIC_FREE) }
    var ticketPriceUsd by remember { mutableDoubleStateOf(9.99) }

    var isCameraEnabled by remember { mutableStateOf(true) }
    var isMicEnabled by remember { mutableStateOf(true) }
    var isFrontCamera by remember { mutableStateOf(true) }
    var aiNoiseCancellation by remember { mutableStateOf(true) }
    var ultraHd60Fps by remember { mutableStateOf(true) }
    var enableVipGifts by remember { mutableStateOf(true) }
    var giftGoalTarget by remember { mutableIntStateOf(50) }
    var enableLivePolls by remember { mutableStateOf(true) }
    var enableQaBox by remember { mutableStateOf(true) }
    var autoPublishReplay by remember { mutableStateOf(true) }

    // Organized Studio Setup Tabs: 0 = Enfòmasyon & Tèm, 1 = Scène & Ekipman, 2 = Monetizasyon & Zouti
    var activeStudioTab by remember { mutableIntStateOf(0) }

    val infiniteTransition = rememberInfiniteTransition(label = "live_studio_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "studio_dot_pulse"
    )
    val audioWavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "audio_wave_phase"
    )

    val buildConfig = {
        LiveStudioConfiguration(
            title = liveTitle.ifBlank { "Emisyon Live Gwow Pro" },
            category = selectedCategory,
            hashtags = selectedHashtags.toList(),
            stageMode = selectedStageMode,
            lightingPreset = selectedLighting,
            accessType = selectedAccess,
            ticketPriceUsd = if (selectedAccess == LiveAccessType.PAY_PER_VIEW) ticketPriceUsd else 0.0,
            isCameraEnabled = isCameraEnabled,
            isMicEnabled = isMicEnabled,
            isFrontCamera = isFrontCamera,
            aiNoiseCancellation = aiNoiseCancellation,
            ultraHd60Fps = ultraHd60Fps,
            enableVipGifts = enableVipGifts,
            giftGoalTarget = giftGoalTarget,
            enableLivePolls = enableLivePolls,
            enableQaBox = enableQaBox,
            autoPublishReplay = autoPublishReplay
        )
    }

    val studioCategories = remember {
        listOf(
            "Nouvo Lang",
            "Levanjil",
            "Teknoloji & AI",
            "Biznis & Finans",
            "Konesans & Masterclass",
            "Podcast & Deba",
            "Mizik & Kilti",
            "Gaming & E-sport",
            "Sante & Byennèt",
            "Q&A VIP"
        )
    }

    val availableHashtags = remember {
        listOf(
            "#GwowLive",
            "#Masterclass",
            "#KonesansVIP",
            "#AyitiTech",
            "#Biznis2026",
            "# Inovasyon",
            "#CoachingPro",
            "#KominoteGwow"
        )
    }

    val quickTopicTemplates = remember {
        listOf(
            "🎓 Masterclass Live: Estrateji Kwasans & AI",
            "🎙️ Deba Live: Kijan pou Envesti avèk Siksè",
            "💡 Q&A VIP: Repons an Dirèk pou Kominote a",
            "🚀 Demo Teknoloji: Bati Pwojè Pwochen Jenerasyon"
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF070B14),
                        Color(0xFF0F172A),
                        Color(0xFF090D18)
                    )
                )
            )
            .statusBarsPadding()
            .testTag("live_studio_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .padding(bottom = 86.dp)
        ) {
            // ================================================================
            // 1. TOP LIVE STUDIO HEADER BAR WITH "KONTINYE" BUTTON
            // ================================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .testTag("live_studio_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Tounen nan Kreye Piblikasyon",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Center Studio Title & Telemetry Badge
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444).copy(alpha = pulseAlpha))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Live Studio",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                color = Color.White
                            )
                        )
                    }
                    Text(
                        text = if (ultraHd60Fps) "GWOW PRO • 4K 60FPS • LOW LATENCY" else "GWOW STUDIO • 1080P HD",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GwowCyanAccent
                    )
                }

                // Header "Kontinye" Button -> Opens Live Room!
                Button(
                    onClick = { onContinueToLiveRoom(buildConfig()) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEF4444),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("live_studio_kontinye_btn")
                ) {
                    Text(
                        text = "Kontinye",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ================================================================
            // 2. INTERACTIVE LIVE CAMERA & STAGE MONITOR PREVIEW
            // ================================================================
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF111827),
                border = BorderStroke(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            selectedLighting.primaryColor.copy(alpha = 0.8f),
                            selectedLighting.secondaryColor.copy(alpha = 0.6f)
                        )
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(225.dp)
                    .testTag("live_studio_preview_card")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Camera Feed / Stage Background
                    if (isCameraEnabled && selectedStageMode != LiveStageMode.AUDIO_SPACE) {
                        AsyncImage(
                            model = selectedLighting.previewImageUrl,
                            contentDescription = "Preview Kamera Live Studio",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Studio Lighting Aura Overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        selectedLighting.primaryColor.copy(alpha = if (isCameraEnabled) 0.28f else 0.45f),
                                        selectedLighting.secondaryColor.copy(alpha = 0.35f),
                                        Color(0xDD070B14)
                                    ),
                                    radius = 650f
                                )
                            )
                    )

                    // Top Preview Overlay: Network Health, Lens & Mode Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Stage Mode & Lens Badge
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xAA070B14),
                            border = BorderStroke(1.dp, selectedStageMode.accentColor.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = selectedStageMode.icon,
                                    contentDescription = null,
                                    tint = selectedStageMode.accentColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "${selectedStageMode.title} • ${if (isFrontCamera) "Avant" else "Dèyè"}",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        // Network & Bitrate Pill
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xAA070B14),
                            border = BorderStroke(1.dp, GwowEmerald.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(GwowEmerald)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "5G • 6.8 Mbps • 15ms",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GwowEmerald
                                )
                            }
                        }
                    }

                    // Center Stage Mode Visual Preview
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when (selectedStageMode) {
                            LiveStageMode.SOLO_STUDIO -> {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(CircleShape)
                                                .border(
                                                    width = 2.dp,
                                                    brush = Brush.sweepGradient(
                                                        listOf(
                                                            selectedLighting.primaryColor,
                                                            selectedLighting.secondaryColor,
                                                            selectedLighting.primaryColor
                                                        )
                                                    ),
                                                    shape = CircleShape
                                                )
                                                .padding(3.dp)
                                        ) {
                                            AsyncImage(
                                                model = currentUser?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = liveTitle.ifBlank { "Tit Emisyon Live ou a" },
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$selectedCategory • ${selectedLighting.label}",
                                        fontSize = 10.5.sp,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                            }

                            LiveStageMode.MULTI_GUEST -> {
                                // Mini 4-slot Co-Host Grid Preview
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf(
                                        currentUser?.name?.take(10) ?: "Host (Ou)",
                                        "Marie L.",
                                        "Jean-Marc",
                                        "+ Envite"
                                    ).forEachIndexed { idx, label ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color(0xBB0F172A),
                                            border = BorderStroke(
                                                1.dp,
                                                if (idx == 0) Color(0xFFEF4444) else Color(0xFF8B5CF6).copy(alpha = 0.6f)
                                            ),
                                            modifier = Modifier
                                                .width(72.dp)
                                                .height(82.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxSize().padding(6.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (idx == 3) Icons.Default.GroupAdd else Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = if (idx == 0) Color(0xFFEF4444) else Color(0xFFC084FC),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = label,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            LiveStageMode.SCREEN_MASTERCLASS -> {
                                // Masterclass Slide + PiP Host Preview
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xCC0F172A),
                                    border = BorderStroke(1.dp, GwowCyanAccent.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .fillMaxWidth(0.88f)
                                        .height(92.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "SLIDE 1 • MASTERCLASS LIVE",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = GwowCyanAccent
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = liveTitle.ifBlank { "Prezantasyon Konesans an Dirèk" },
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .border(1.5.dp, Color(0xFFEF4444), RoundedCornerShape(10.dp))
                                        ) {
                                            AsyncImage(
                                                model = currentUser?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                            }

                            LiveStageMode.AUDIO_SPACE -> {
                                // Audio Space Waveform Preview
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Podcasts,
                                            contentDescription = null,
                                            tint = GwowEmerald,
                                            modifier = Modifier.size(34.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Salon Audio VIP • Hi-Fi 320kbps",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "Mòd radyo & podcast ak mizik sou fon",
                                                fontSize = 10.sp,
                                                color = GwowEmerald
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Preview Overlay: Audio VU Meter + Hardware Quick Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xEE070B14))
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Animated Multi-Bar Microphone Equalizer
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (isMicEnabled) Icons.Default.GraphicEq else Icons.Default.MicOff,
                                contentDescription = null,
                                tint = if (isMicEnabled) GwowEmerald else Color(0xFFEF4444),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Canvas(
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(16.dp)
                            ) {
                                val bars = 8
                                val barWidth = size.width / (bars * 1.8f)
                                for (i in 0 until bars) {
                                    val ratio = if (isMicEnabled) {
                                        (0.3f + 0.7f * kotlin.math.abs(sin(audioWavePhase + i * 0.7f))).coerceIn(0.2f, 1f)
                                    } else {
                                        0.18f
                                    }
                                    val barHeight = size.height * ratio
                                    val x = i * (barWidth * 1.75f)
                                    drawLine(
                                        color = if (!isMicEnabled) Color.Gray else if (i > 5) Color(0xFFFBBF24) else GwowEmerald,
                                        start = Offset(x, (size.height - barHeight) / 2f),
                                        end = Offset(x, (size.height + barHeight) / 2f),
                                        strokeWidth = barWidth,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isMicEnabled) "-6 dB" else "Muet",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMicEnabled) GwowEmerald else Color(0xFFEF4444)
                            )
                        }

                        // Quick Hardware Pill Controls
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StudioHardwareQuickPill(
                                icon = if (isMicEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                                label = if (isMicEnabled) "Mikwo" else "Muet",
                                isActive = isMicEnabled,
                                activeColor = GwowEmerald,
                                onClick = { isMicEnabled = !isMicEnabled },
                                testTag = "live_studio_toggle_mic_btn"
                            )
                            StudioHardwareQuickPill(
                                icon = if (isCameraEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                                label = if (isCameraEnabled) "Kamera" else "Off",
                                isActive = isCameraEnabled,
                                activeColor = GwowCyanAccent,
                                onClick = { isCameraEnabled = !isCameraEnabled },
                                testTag = "live_studio_toggle_cam_btn"
                            )
                            StudioHardwareQuickPill(
                                icon = Icons.Default.Cached,
                                label = if (isFrontCamera) "Avant" else "Dèyè",
                                isActive = true,
                                activeColor = Color(0xFFA855F7),
                                onClick = { isFrontCamera = !isFrontCamera },
                                testTag = "live_studio_flip_cam_btn"
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ================================================================
            // 3. ORGANIZED STUDIO CONFIGURATION TABS
            // ================================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF111827))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    "1. Tèm & Enfòmasyon",
                    "2. Scène & Limyè",
                    "3. Monetizasyon & Zouti"
                ).forEachIndexed { idx, tabTitle ->
                    val isSelected = activeStudioTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) {
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFEF4444), Color(0xFF8B5CF6))
                                    )
                                } else {
                                    SolidColor(Color.Transparent)
                                }
                            )
                            .clickable { activeStudioTab = idx }
                            .padding(vertical = 9.dp, horizontal = 4.dp)
                            .testTag("live_studio_tab_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tabTitle,
                            fontSize = 10.5.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.65f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ================================================================
            // 4. TAB CONTENT PANELS (Clean, Modular, Zero Clutter)
            // ================================================================
            AnimatedContent(
                targetState = activeStudioTab,
                transitionSpec = {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                },
                label = "studio_tab_content"
            ) { tabIndex ->
                when (tabIndex) {
                    // --------------------------------------------------------
                    // TAB 0: ENFÒMASYON, TIT, KATEGORI & HASHTAGS
                    // --------------------------------------------------------
                    0 -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Live Title Card
                            StudioSectionContainer(
                                title = "Tit & Sijè Emisyon Live la",
                                subtitle = "Chwazi yon tit klè ki atire odyans ou nan feed la",
                                icon = Icons.Default.AutoAwesome
                            ) {
                                Column {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF0B1120),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        BasicTextField(
                                            value = liveTitle,
                                            onValueChange = { liveTitle = it },
                                            textStyle = TextStyle(
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                lineHeight = 20.sp
                                            ),
                                            cursorBrush = SolidColor(Color(0xFFEF4444)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp)
                                                .testTag("live_studio_title_input")
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = "Sijesyon Tèm Entelijan (1-Tap) :",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GwowCyanAccent
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        quickTopicTemplates.forEach { tpl ->
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color.White.copy(alpha = 0.06f),
                                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                                                modifier = Modifier.clickable { liveTitle = tpl }
                                            ) {
                                                Text(
                                                    text = tpl,
                                                    fontSize = 10.5.sp,
                                                    color = Color.White.copy(alpha = 0.9f),
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Category Selection Card (Grid Style)
                            StudioSectionContainer(
                                title = "Kategori Emisyon an",
                                subtitle = "Ede algoritm Gwow la rekòmande Live ou a bay bon odyans lan",
                                icon = Icons.Default.GridView
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    studioCategories.chunked(2).forEach { rowCategories ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowCategories.forEach { cat ->
                                                val isSelected = selectedCategory == cat
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (isSelected) Color(0xFFEF4444).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (isSelected) Color(0xFFEF4444) else Color.White.copy(alpha = 0.12f)
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable { selectedCategory = cat }
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 10.dp, vertical = 9.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center
                                                    ) {
                                                        if (isSelected) {
                                                            Icon(
                                                                imageVector = Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = Color(0xFFEF4444),
                                                                modifier = Modifier.size(13.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                        }
                                                        Text(
                                                            text = cat,
                                                            fontSize = 11.5.sp,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.78f),
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                            if (rowCategories.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }

                            // Smart Hashtags Card
                            StudioSectionContainer(
                                title = "Hashtags & Dekouvèt Live",
                                subtitle = "Chwazi tags pou ogmante vizibilite nan rechèch Gwow",
                                icon = Icons.Default.Bolt
                            ) {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    availableHashtags.forEach { tag ->
                                        val isAdded = selectedHashtags.contains(tag)
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (isAdded) GwowCyanAccent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isAdded) GwowCyanAccent else Color.White.copy(alpha = 0.12f)
                                            ),
                                            modifier = Modifier.clickable {
                                                if (isAdded) selectedHashtags.remove(tag) else selectedHashtags.add(tag)
                                            }
                                        ) {
                                            Text(
                                                text = tag,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isAdded) GwowCyanAccent else Color.White.copy(alpha = 0.7f),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --------------------------------------------------------
                    // TAB 1: SCÈNE, MÒD EMISYON, LIMYÈ & EKIPMAN
                    // --------------------------------------------------------
                    1 -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            StudioSectionContainer(
                                title = "Mòd Scène & Layout Live Room",
                                subtitle = "Chwazi kijan ekran Live Room lan ap òganize",
                                icon = Icons.Default.Tune
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LiveStageMode.entries.forEach { mode ->
                                        val isSelected = selectedStageMode == mode
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isSelected) mode.accentColor.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.04f),
                                            border = BorderStroke(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) mode.accentColor else Color.White.copy(alpha = 0.1f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectedStageMode = mode }
                                                .testTag("live_studio_stage_mode_${mode.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(mode.accentColor.copy(alpha = 0.2f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = mode.icon,
                                                        contentDescription = null,
                                                        tint = mode.accentColor,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = mode.title,
                                                            fontSize = 13.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.White
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Surface(
                                                            shape = RoundedCornerShape(50),
                                                            color = mode.accentColor.copy(alpha = 0.25f)
                                                        ) {
                                                            Text(
                                                                text = mode.badge,
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = mode.accentColor,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = mode.subtitle,
                                                        fontSize = 11.sp,
                                                        color = Color.White.copy(alpha = 0.7f)
                                                    )
                                                }
                                                Icon(
                                                    imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonChecked,
                                                    contentDescription = null,
                                                    tint = if (isSelected) mode.accentColor else Color.White.copy(alpha = 0.2f),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Studio Lighting Filter Presets
                            StudioSectionContainer(
                                title = "Ambyans & Limyè Studio",
                                subtitle = "Aplike yon kalibrasyon koulè sou kamera ak scène nan",
                                icon = Icons.Default.WbIncandescent
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LiveLightingPreset.entries.forEach { preset ->
                                        val isSelected = selectedLighting == preset
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color(0xFF0B1120),
                                            border = BorderStroke(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) preset.primaryColor else Color.White.copy(alpha = 0.12f)
                                            ),
                                            modifier = Modifier.clickable { selectedLighting = preset }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            Brush.linearGradient(
                                                                listOf(preset.primaryColor, preset.secondaryColor)
                                                            )
                                                        )
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = preset.label,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Audio & Video Processing Switches
                            StudioSectionContainer(
                                title = "Kalite Odyo & Videyo Pro",
                                subtitle = "Optimizasyon entelijan pou emisyon san koupi",
                                icon = Icons.Default.Hd
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StudioToggleRow(
                                        title = "4K 60 FPS Ultra-HD Streaming",
                                        subtitle = "Maksimize klète videyo ak pataj ekran an",
                                        checked = ultraHd60Fps,
                                        onCheckedChange = { ultraHd60Fps = it }
                                    )
                                    StudioToggleRow(
                                        title = "ClearVoice AI (Rediksyon Bri)",
                                        subtitle = "Elimine bri van ak eko nan mikwo a otomatikman",
                                        checked = aiNoiseCancellation,
                                        onCheckedChange = { aiNoiseCancellation = it }
                                    )
                                }
                            }
                        }
                    }

                    // --------------------------------------------------------
                    // TAB 2: MONETIZASYON, KADO VIP & ZOUTI ENTÈAKTIF
                    // --------------------------------------------------------
                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Audience & Ticket Monetization
                            StudioSectionContainer(
                                title = "Aksè & Monetizasyon Live Room",
                                subtitle = "Chwazi si Live la gratis oswa si odyans lan peye yon tikè",
                                icon = Icons.Default.MonetizationOn
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LiveAccessType.entries.forEach { acc ->
                                        val isSelected = selectedAccess == acc
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSelected) GwowEmerald.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.04f),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSelected) GwowEmerald else Color.White.copy(alpha = 0.1f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectedAccess = acc }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = acc.icon,
                                                    contentDescription = null,
                                                    tint = if (isSelected) GwowEmerald else Color.White.copy(alpha = 0.7f),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = acc.label,
                                                        fontSize = 12.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                    Text(
                                                        text = acc.description,
                                                        fontSize = 10.5.sp,
                                                        color = Color.White.copy(alpha = 0.68f)
                                                    )
                                                }
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = GwowEmerald,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    AnimatedVisibility(visible = selectedAccess == LiveAccessType.PAY_PER_VIEW) {
                                        Column(modifier = Modifier.padding(top = 6.dp)) {
                                            Text(
                                                text = "Pri Tikè Antre Live la ($ USD) :",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = GwowEmerald
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                listOf(2.99, 4.99, 9.99, 19.99, 29.99).forEach { price ->
                                                    val isPriceSelected = ticketPriceUsd == price
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = if (isPriceSelected) GwowEmerald else Color.White.copy(alpha = 0.08f),
                                                        modifier = Modifier.clickable { ticketPriceUsd = price }
                                                    ) {
                                                        Text(
                                                            text = "$$price",
                                                            fontSize = 11.5.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = if (isPriceSelected) Color.Black else Color.White,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // VIP Gifts & Goal Target
                            StudioSectionContainer(
                                title = "Kado VIP Resplandisan & Objektif",
                                subtitle = "Pèmèt espektatè yo voye Kado VIP an dirèk sou ekran an",
                                icon = Icons.Default.CardGiftcard
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StudioToggleRow(
                                        title = "Aktive Kado & Rekonpans VIP",
                                        subtitle = "Afiche animasyon kado resplandisan nan Live Room lan",
                                        checked = enableVipGifts,
                                        onCheckedChange = { enableVipGifts = it }
                                    )
                                    if (enableVipGifts) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Objektif Kado Live :",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White.copy(alpha = 0.85f)
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf(25, 50, 100, 250).forEach { goal ->
                                                    val isGoalSelected = giftGoalTarget == goal
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = if (isGoalSelected) GwowAmber else Color.White.copy(alpha = 0.08f),
                                                        modifier = Modifier.clickable { giftGoalTarget = goal }
                                                    ) {
                                                        Text(
                                                            text = "$goal 🎁",
                                                            fontSize = 10.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isGoalSelected) Color.Black else Color.White,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Interactive Engagement & Replay Tools
                            StudioSectionContainer(
                                title = "Zouti Entèaktif & Replay",
                                subtitle = "Angaje odyans lan avèk sondaj ak kesyon an dirèk",
                                icon = Icons.Default.Poll
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StudioToggleRow(
                                        title = "Sondaj an Dirèk (Live Polls)",
                                        subtitle = "Fè odyans lan vote an tan reyèl pandan emisyon an",
                                        checked = enableLivePolls,
                                        onCheckedChange = { enableLivePolls = it }
                                    )
                                    StudioToggleRow(
                                        title = "Bwat Kesyon & Repons (Q&A Queue)",
                                        subtitle = "Epingle pi bon kesyon espektatè yo sou scène nan",
                                        checked = enableQaBox,
                                        onCheckedChange = { enableQaBox = it }
                                    )
                                    StudioToggleRow(
                                        title = "Pibliye Replay sou Gwow & Estati 24h",
                                        subtitle = "Sove emisyon an otomatikman lè Live la fini",
                                        checked = autoPublishReplay,
                                        onCheckedChange = { autoPublishReplay = it }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ================================================================
        // 5. BOTTOM STICKY BAR WITH PRIMARY "KONTINYE" CTA -> LIVE ROOM
        // ================================================================
        Surface(
            color = Color(0xF50B1120),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "${selectedStageMode.title} • ${selectedAccess.label}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Pare pou antre nan Ekran Live Room",
                        fontSize = 10.5.sp,
                        color = GwowCyanAccent
                    )
                }

                Button(
                    onClick = { onContinueToLiveRoom(buildConfig()) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEF4444),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier.testTag("live_studio_bottom_kontinye_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Podcasts,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Kontinye • Live Room",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                }
            }
        }
    }
}

// ============================================================================
// SCREEN 2: LIVE ROOM SCREEN (Ultra-Advanced Real-Time Broadcast Room)
// ============================================================================

@Composable
fun LiveRoomScreen(
    currentUser: User?,
    config: LiveStudioConfiguration,
    onBackToStudio: () -> Unit,
    onEndAndPublishReplay: (LiveStudioConfiguration, Int, Int, Double) -> Unit,
    onCloseLiveRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Active Live Room states
    var activeStageMode by remember { mutableStateOf(config.stageMode) }
    var isMicMuted by remember { mutableStateOf(!config.isMicEnabled) }
    var isCamOff by remember { mutableStateOf(!config.isCameraEnabled) }
    var elapsedSeconds by remember { mutableIntStateOf(14) }
    var liveViewerCount by remember { mutableIntStateOf(1284) }
    var liveLikesCount by remember { mutableIntStateOf(18420) }
    var liveRevenueUsd by remember { mutableDoubleStateOf(if (config.accessType == LiveAccessType.PAY_PER_VIEW) 249.75 else 145.00) }
    var giftsReceivedCount by remember { mutableIntStateOf(38) }
    var reactionBurstCounter by remember { mutableIntStateOf(0) }

    // Masterclass slide index when in SCREEN_MASTERCLASS mode
    var currentSlideIndex by remember { mutableIntStateOf(0) }
    val masterclassSlides = remember {
        listOf(
            Triple(
                "MODIL 1 • FONDASYON ESTRATEJIK",
                "Kijan pou estriktire konesans ou an modil ki gen gwo valè",
                "• Idantifye pwoblèm kle odyans lan\n• Kreye yon solisyon pratik etap pa etap\n• Sèvi ak Watermark Dijital Gwow pou pwoteje travay ou"
            ),
            Triple(
                "MODIL 2 • MONETIZASYON & KADO VIP",
                "Konbine Tikè Live, Kado VIP ak Vant Masterclass",
                "• 85% revni dirèk sou balans Gwow ou\n• Kado VIP an tan reyèl pandan Q&A\n• Replay otomatik nan Feed & Estati 24h"
            ),
            Triple(
                "MODIL 3 • PLAN AKSYON 30 JOU",
                "Lanse premye seri emisyon Live ou chak semèn",
                "• Kalandriye kontni regilye\n• Envite Co-Hosts pou elaji odyans lan\n• Analize estatistik angajman an dirèk"
            )
        )
    }

    // Active interactive drawer: null, "attachments", "gifts", "cohosts", "tools", "end_summary"
    var activeDrawer by remember { mutableStateOf<String?>(null) }

    // Picture-in-Picture & Accidental Termination Safeguard
    var isPipModeActive by remember { mutableStateOf(false) }
    var showPowerConfirmationDialog by remember { mutableStateOf(false) }

    fun enterPip() {
        isPipModeActive = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val act = context.findActivity()
            if (act != null) {
                try {
                    val pipParams = PictureInPictureParams.Builder()
                        .setAspectRatio(Rational(9, 16))
                        .build()
                    act.enterPictureInPictureMode(pipParams)
                } catch (_: Exception) {
                }
            }
        }
    }

    // Intercept back gesture so user never accidentally exits active broadcast
    BackHandler(enabled = true) {
        if (isPipModeActive) {
            isPipModeActive = false
        } else {
            showPowerConfirmationDialog = true
        }
    }

    // Tap-anywhere-on-unoccupied-stage Like bursts
    val tapLikeEmojis = remember { listOf("❤️", "💖", "🔥", "💝", "✨") }
    val tapLikeBursts = remember { mutableStateListOf<StageTapLikeBurst>() }
    var nextTapBurstId by remember { mutableIntStateOf(1) }

    val triggerStageTapLike: (Offset?) -> Unit = { tapOffset ->
        liveLikesCount += 1
        reactionBurstCounter += 1
        val id = nextTapBurstId.toLong()
        nextTapBurstId += 1
        val emoji = tapLikeEmojis[reactionBurstCounter % tapLikeEmojis.size]
        tapLikeBursts.add(
            StageTapLikeBurst(
                id = id,
                xPx = tapOffset?.x ?: 360f,
                yPx = tapOffset?.y ?: 520f,
                emoji = emoji
            )
        )
        if (tapLikeBursts.size > 12) {
            tapLikeBursts.removeAt(0)
        }
    }

    // Follow State & Chat Visibility Controls
    var isFollowingHost by remember { mutableStateOf(false) }
    var isChatVisible by remember { mutableStateOf(true) }

    // Resplendent Gift Celebration Banner & 3D Stage Overlay State
    var activeCelebrationGift by remember {
        mutableStateOf<StatusGiftItem?>(StatusGiftCatalog.firstOrNull { it.id == "gift_crown" })
    }
    var activeGiftSenderName by remember { mutableStateOf("@sophie_art") }
    var showGiftCelebration by remember { mutableStateOf(true) }
    var active3dCelebration by remember {
        mutableStateOf<ActiveGiftCelebration?>(
            if (config.enableVipGifts) {
                ActiveGiftCelebration(
                    id = 1L,
                    gift = StatusGiftCatalog.firstOrNull { it.id == "gift_crown" } ?: StatusGiftCatalog.first(),
                    senderName = "Sophie Art",
                    senderHandle = "@sophie_art",
                    quantity = 1
                )
            } else {
                null
            }
        )
    }

    // Gifting Tray state (Categories & Quantity Multiplier)
    var selectedGiftCategory by remember { mutableStateOf("Tout") }
    var selectedGiftForSending by remember {
        mutableStateOf<StatusGiftItem?>(StatusGiftCatalog.firstOrNull { it.id == "gift_crown" } ?: StatusGiftCatalog.first())
    }
    var selectedGiftQuantity by remember { mutableIntStateOf(1) }
    var userCoinBalance by remember { mutableIntStateOf(12450) }

    // Pinned Q&A Question on Stage
    val qaQuestions = remember {
        mutableStateListOf(
            LiveQuestionItem(
                id = "q1",
                askerName = "David K.",
                askerHandle = "@david_k",
                question = "Ki pi bon fason pou fikse pri premye Masterclass mwen sou Gwow?",
                upvotes = 47,
                isPinned = config.enableQaBox
            ),
            LiveQuestionItem(
                id = "q2",
                askerName = "Claire HT",
                askerHandle = "@claire_ht",
                question = "Èske replay Live la ap rete disponib pou abòne VIP yo apre emisyon an?",
                upvotes = 31,
                isPinned = false
            ),
            LiveQuestionItem(
                id = "q3",
                askerName = "Marc Antoine",
                askerHandle = "@marc_dev",
                question = "Kijan nou ka monte kòm Co-Host nan pwochen sesyon an?",
                upvotes = 19,
                isPinned = false
            )
        )
    }
    val pinnedQuestion = qaQuestions.firstOrNull { it.isPinned }

    // Live Poll State on Stage
    var isPollVisibleOnStage by remember { mutableStateOf(config.enableLivePolls) }
    var selectedPollOptionId by remember { mutableStateOf<String?>(null) }
    val pollOptions = remember {
        mutableStateListOf(
            LivePollOption("opt1", "🚀 Monetizasyon & Vant VIP", 64),
            LivePollOption("opt2", "🤖 Zouti AI & Otomatizasyon", 28),
            LivePollOption("opt3", "🎙️ Teknik Branding & Odyans", 18)
        )
    }

    // Co-Host Guests List
    val coHostGuests = remember {
        mutableStateListOf(
            LiveCoHostGuest(
                id = "guest_1",
                name = "Marie Laurent",
                handle = "@marie_laurent",
                roleLabel = "Co-Host VIP",
                avatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=400&q=80",
                isOnStage = true,
                isMuted = false,
                isSpeaking = true
            ),
            LiveCoHostGuest(
                id = "guest_2",
                name = "Jean-Marc Pierre",
                handle = "@jeanmarc_p",
                roleLabel = "Ekspè Tech",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
                isOnStage = true,
                isMuted = false,
                isSpeaking = false
            ),
            LiveCoHostGuest(
                id = "guest_3",
                name = "Sophie Art",
                handle = "@sophie_art",
                roleLabel = "Kreyatris",
                avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=400&q=80",
                isOnStage = false,
                isMuted = false,
                isSpeaking = false
            ),
            LiveCoHostGuest(
                id = "guest_4",
                name = "David K.",
                handle = "@david_k",
                roleLabel = "Analis Biznis",
                avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80",
                isOnStage = false,
                isMuted = false,
                isSpeaking = false
            )
        )
    }

    // Real-Time Chat Messages
    val chatMessages = remember {
        mutableStateListOf(
            LiveChatMessage(
                id = "m1",
                senderName = "Marie Laurent",
                senderHandle = "@marie_laurent",
                badge = "CO-HOST",
                badgeColor = Color(0xFF8B5CF6),
                message = "Byenvini tout moun nan Live Room Gwow la! Prepare kesyon nou yo 🔥"
            ),
            LiveChatMessage(
                id = "m2",
                senderName = "David K.",
                senderHandle = "@david_k",
                badge = "VIP",
                badgeColor = GwowAmber,
                message = "Kalite son ak imaj 4K a ekstraòdinè jodi a! #GwowLive #Masterclass"
            ),
            LiveChatMessage(
                id = "m3",
                senderName = "Sophie Art",
                senderHandle = "@sophie_art",
                badge = "TOP GIFTER",
                badgeColor = Color(0xFFEC4899),
                message = "🎁 Voye Kado VIP: Kouwòn Lò pou sipòte emisyon an!",
                isGiftEvent = true
            ),
            LiveChatMessage(
                id = "m4",
                senderName = "Claire HT",
                senderHandle = "@claire_ht",
                badge = "ABÒNE",
                badgeColor = GwowCyanAccent,
                message = "Mèsi @${currentUser?.username ?: "alexandre"} pou pataj konesans sa a 👏"
            )
        )
    }
    var chatInputText by remember { mutableStateOf("") }

    BackHandler {
        if (activeDrawer != null) {
            activeDrawer = null
        } else {
            onBackToStudio()
        }
    }

    // Increment broadcast timer & live telemetry
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            elapsedSeconds += 1
            if (elapsedSeconds % 3 == 0) {
                liveViewerCount += (1..5).random()
                liveLikesCount += (4..18).random()
            }
        }
    }

    val formattedTimer = remember(elapsedSeconds) {
        val mins = elapsedSeconds / 60
        val secs = elapsedSeconds % 60
        String.format("%02d:%02d", mins, secs)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "live_room_fx")
    val liveBadgePulse by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_badge_pulse"
    )
    val reactionFloatProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "reaction_float"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050811))
            .testTag("live_room_screen")
    ) {
        // ====================================================================
        // 1. FULL-SCREEN STAGE BACKGROUND & UNOCCUPIED TAP-TO-LIKE GESTURE
        // ====================================================================
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { tapOffset ->
                            triggerStageTapLike(tapOffset)
                        }
                    )
                }
                .semantics {
                    onClick(label = "Like Live Room") {
                        triggerStageTapLike(Offset(300f, 500f))
                        true
                    }
                }
                .testTag("live_room_stage")
        ) {
            if (!isCamOff && activeStageMode != LiveStageMode.AUDIO_SPACE) {
                AsyncImage(
                    model = config.lightingPreset.previewImageUrl,
                    contentDescription = "Live Room Stage Feed",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Dynamic Studio Lighting Gradient Scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC050811),
                                config.lightingPreset.primaryColor.copy(alpha = 0.22f),
                                config.lightingPreset.secondaryColor.copy(alpha = 0.28f),
                                Color(0xF2050811)
                            )
                        )
                    )
            )

            // ================================================================
            // 2. STAGE CONTENT BY MODE (Solo / Co-Host Grid / Masterclass / Audio)
            // ================================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 112.dp, start = 14.dp, end = 14.dp)
            ) {
                when (activeStageMode) {
                    LiveStageMode.SOLO_STUDIO -> {
                        // Solo Host Spotlight Card + Audio Aura when speaking
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0x880B1120))
                                .border(
                                    1.dp,
                                    config.lightingPreset.primaryColor.copy(alpha = 0.45f),
                                    RoundedCornerShape(18.dp)
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = 2.dp,
                                            color = if (!isMicMuted) GwowEmerald else Color(0xFFEF4444),
                                            shape = CircleShape
                                        )
                                        .padding(3.dp)
                                ) {
                                    AsyncImage(
                                        model = currentUser?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFFEF4444).copy(alpha = 0.22f)
                                    ) {
                                        Text(
                                            text = "🎙️ SOLO STUDIO 4K",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFF87171),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = config.category,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = GwowCyanAccent
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = config.title,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    LiveStageMode.MULTI_GUEST -> {
                        // Multi-Guest Co-Host Interactive Stage Grid
                        val activeGuests = coHostGuests.filter { it.isOnStage }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xAA0B1120))
                                .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "👥 PANEL CO-HOST AN DIRÈK (${activeGuests.size + 1}/4)",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFC084FC)
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF8B5CF6).copy(alpha = 0.25f),
                                    modifier = Modifier.clickable { activeDrawer = "cohosts" }
                                ) {
                                    Text(
                                        text = "+ Jere Envite yo",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Host Tile
                                CoHostStageTile(
                                    name = currentUser?.name ?: "Alexandre (Host)",
                                    role = "Animatè",
                                    avatarUrl = currentUser?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                                    isSpeaking = !isMicMuted,
                                    isMuted = isMicMuted,
                                    accentColor = Color(0xFFEF4444),
                                    modifier = Modifier.weight(1f)
                                )
                                // Active Guest Tiles
                                activeGuests.take(2).forEach { guest ->
                                    CoHostStageTile(
                                        name = guest.name,
                                        role = guest.roleLabel,
                                        avatarUrl = guest.avatarUrl,
                                        isSpeaking = guest.isSpeaking && !guest.isMuted,
                                        isMuted = guest.isMuted,
                                        accentColor = Color(0xFF8B5CF6),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    LiveStageMode.SCREEN_MASTERCLASS -> {
                        // Interactive Masterclass Slide Deck + Host PiP
                        val slide = masterclassSlides[currentSlideIndex]
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xDD0B1120),
                            border = BorderStroke(1.5.dp, GwowCyanAccent.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = GwowCyanAccent.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "${slide.first} (${currentSlideIndex + 1}/${masterclassSlides.size})",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = GwowCyanAccent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White.copy(alpha = 0.1f),
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clickable {
                                                    currentSlideIndex = (currentSlideIndex - 1 + masterclassSlides.size) % masterclassSlides.size
                                                }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                    contentDescription = "Slide anvan",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = GwowCyanAccent.copy(alpha = 0.25f),
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clickable {
                                                    currentSlideIndex = (currentSlideIndex + 1) % masterclassSlides.size
                                                }
                                                .testTag("live_room_next_slide_btn")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                    contentDescription = " Pwochèn slide",
                                                    tint = GwowCyanAccent,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = slide.second,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = slide.third,
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.82f),
                                            lineHeight = 15.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    // Host PiP Camera Window
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(1.5.dp, Color(0xFFEF4444), RoundedCornerShape(12.dp))
                                    ) {
                                        AsyncImage(
                                            model = currentUser?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    LiveStageMode.AUDIO_SPACE -> {
                        // Spatial Audio VIP Stage
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xCC0B1120),
                            border = BorderStroke(1.dp, GwowEmerald.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(GwowEmerald.copy(alpha = 0.2f))
                                            .border(2.dp, GwowEmerald, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Podcasts,
                                            contentDescription = null,
                                            tint = GwowEmerald,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "SALON AUDIO VIP • 320 KBPS",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = GwowEmerald
                                        )
                                        Text(
                                            text = config.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ================================================================
            // 3. FLOATING RIGHT-SIDE REACTION FOUNTAIN (Hearts / Fire / Stars)
            // ================================================================
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 140.dp)
                    .width(46.dp)
                    .height(210.dp)
            ) {
                val reactionEmojis = listOf("❤️", "🔥", "💎", "👏", "✨")
                reactionEmojis.forEachIndexed { idx, emoji ->
                    val phase = (reactionFloatProgress + idx * 0.2f) % 1f
                    val yOffset = (1f - phase) * 180f
                    val xWave = sin(phase * 6.28f + idx) * 10f
                    val alpha = if (phase < 0.15f) phase / 0.15f else if (phase > 0.8f) (1f - phase) / 0.2f else 1f
                    Text(
                        text = emoji,
                        fontSize = 18.sp,
                        modifier = Modifier
                            .offset(x = xWave.dp, y = yOffset.dp)
                            .padding(2.dp)
                    )
                }
            }

            // ================================================================
            // 3B. TAP-ANYWHERE FLOATING LIKE BURST PARTICLES ON STAGE
            // ================================================================
            tapLikeBursts.forEach { burst ->
                androidx.compose.runtime.key(burst.id) {
                    FloatingStageTapLikeParticle(
                        burst = burst,
                        onFinished = { finishedId ->
                            tapLikeBursts.removeAll { it.id == finishedId }
                        }
                    )
                }
            }
        }

        // ====================================================================
        // 4. TOP BROADCAST HUD (Host Info, LIVE Timer, Viewers, End Button)
        // ====================================================================
        // ====================================================================
        // 4. TOP BROADCAST HUD (Host Info, LIVE Timer, Viewers, PiP, Power Off)
        // ====================================================================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Host Profile Capsule (No border, username only)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xCC090E17)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 3.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = currentUser?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                            contentDescription = "Avatar Host",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column(
                            modifier = Modifier.widthIn(min = 45.dp, max = 110.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = currentUser?.username ?: "alexandre",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = GwowCyanAccent,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                            Text(
                                text = config.title.ifBlank { "+28 abòne" },
                                fontSize = 8.5.sp,
                                color = GwowEmerald,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Compact Follow Button ('+' -> 'f')
                        Surface(
                            shape = CircleShape,
                            color = if (isFollowingHost) GwowCyanAccent.copy(alpha = 0.25f) else Color(0xFFEF4444),
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .clickable { isFollowingHost = !isFollowingHost }
                                .testTag("live_room_follow_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (isFollowingHost) "f" else "+",
                                    color = Color.White,
                                    fontSize = if (isFollowingHost) 10.5.sp else 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // Right HUD: LIVE Timer Pill + Viewers Count + PiP Toggle + Power Off Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Pulsing LIVE + Timer Badge
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFDC2626),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier.testTag("live_room_status_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = liveBadgePulse))
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "LIVE • $formattedTimer",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    // Active Viewers Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xCC090E17),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier
                            .clickable { activeDrawer = if (activeDrawer == "cohosts") null else "cohosts" }
                            .testTag("live_room_viewers_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                tint = GwowCyanAccent,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "$liveViewerCount",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    // PiP Button (General Picture-in-Picture)
                    IconButton(
                        onClick = { enterPip() },
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC0F172A))
                            .border(1.dp, GwowCyanAccent.copy(alpha = 0.35f), CircleShape)
                            .testTag("live_room_pip_btn")
                    ) {
                        Icon(
                            painter = painterResource(id = com.gwowapp.R.drawable.ic_picture_in_picture),
                            contentDescription = "Mete an PiP",
                            tint = GwowCyanAccent,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    // Power Off Button (Replaces X, with confirmation guard to prevent accidental stops)
                    IconButton(
                        onClick = { showPowerConfirmationDialog = true },
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xE03B0D14))
                            .border(1.dp, Color(0xFFF43F5E).copy(alpha = 0.55f), CircleShape)
                            .testTag("live_room_power_btn")
                            .testTag("live_room_end_btn")
                    ) {
                        Icon(
                            painter = painterResource(id = com.gwowapp.R.drawable.ic_power_settings),
                            contentDescription = "Koupe / Fèmen Live Room",
                            tint = Color(0xFFFF4D6D),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(7.dp))

            // Secondary Telemetry Strip: Likes, Revenue, Gift Goal Progress, Access Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Likes Counter Pill (increments immediately when tapping anywhere on unoccupied stage)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xAA0B1120),
                    border = BorderStroke(1.dp, Color(0xFFF43F5E).copy(alpha = 0.45f)),
                    modifier = Modifier
                        .semantics(mergeDescendants = true) {}
                        .testTag("live_room_likes_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "❤️ $liveLikesCount",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Revenue / Diamonds Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xAA0B1120),
                    border = BorderStroke(1.dp, GwowEmerald.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "💎 $${String.format("%.2f", liveRevenueUsd)}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GwowEmerald
                        )
                    }
                }

                // VIP Gift Goal Progress Pill
                if (config.enableVipGifts) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xAA0B1120),
                        border = BorderStroke(1.dp, GwowAmber.copy(alpha = 0.5f)),
                        modifier = Modifier.clickable { activeDrawer = "gifts" }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🎁 Objektif Kado: $giftsReceivedCount/${config.giftGoalTarget}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GwowAmber
                            )
                        }
                    }
                }

                // Access Badge
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xAA0B1120),
                    border = BorderStroke(1.dp, GwowCyanAccent.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = if (config.accessType == LiveAccessType.PAY_PER_VIEW) {
                            "🎟️ Tikè $${config.ticketPriceUsd}"
                        } else {
                            "🌐 ${config.accessType.label}"
                        },
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = GwowCyanAccent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // ====================================================================
        // 5. MIDDLE INTERACTIVE OVERLAYS (Resplendent Gift Showcase, Poll, Q&A)
        // ====================================================================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // A0. Ultra-Cinematic 3D Perspective Gift Celebration Overlay
            GiftAnimationOverlay(
                celebration = active3dCelebration,
                onAnimationFinished = { active3dCelebration = null }
            )

            // A. Resplendent VIP Gift Celebration Banner on Stage
            AnimatedVisibility(
                visible = showGiftCelebration && activeCelebrationGift != null && config.enableVipGifts && active3dCelebration == null,
                enter = scaleIn(spring(dampingRatio = 0.7f)) + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                activeCelebrationGift?.let { gift ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("live_room_gift_celebration")
                    ) {
                        ResplendentStatusGiftShowcase(
                            gift = gift,
                            artworkSize = 62.dp,
                            onRemove = { showGiftCelebration = false }
                        )
                    }
                }
            }

            // B. Pinned Q&A Question Card on Stage
            AnimatedVisibility(
                visible = pinnedQuestion != null,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                pinnedQuestion?.let { q ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xD90F172A),
                        border = BorderStroke(1.dp, GwowCyanAccent.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("live_room_pinned_question_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.QuestionAnswer,
                                contentDescription = null,
                                tint = GwowCyanAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "📌 KESYON EPINGLE • ${q.askerName} (${q.upvotes} votes)",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GwowCyanAccent
                                )
                                Text(
                                    text = q.question,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = {
                                    val idx = qaQuestions.indexOfFirst { it.id == q.id }
                                    if (idx >= 0) qaQuestions[idx] = qaQuestions[idx].copy(isPinned = false)
                                },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Depingle",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // C. Interactive Live Poll Card on Stage
            AnimatedVisibility(
                visible = isPollVisibleOnStage,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val totalVotes = pollOptions.sumOf { it.votes }.coerceAtLeast(1)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xD90F172A),
                    border = BorderStroke(1.dp, Color(0xFFA855F7).copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_room_poll_card")
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📊 SONDAJ AN DIRÈK ($totalVotes vòt) — Klike pou vote",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFC084FC)
                            )
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Fèmen sondaj",
                                tint = Color.White.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .size(15.dp)
                                    .clickable { isPollVisibleOnStage = false }
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pollOptions.forEachIndexed { idx, opt ->
                                val pct = ((opt.votes * 100f) / totalVotes).toInt()
                                val isVoted = selectedPollOptionId == opt.id
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isVoted) Color(0xFF8B5CF6).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.06f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isVoted) Color(0xFFC084FC) else Color.White.copy(alpha = 0.12f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            selectedPollOptionId = opt.id
                                            pollOptions[idx] = opt.copy(votes = opt.votes + 1)
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(6.dp)) {
                                        Text(
                                            text = opt.label,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$pct%",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFC084FC)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ====================================================================
        // 6. BOTTOM REAL-TIME CHAT STREAM, COMMENT BAR & INTEGRATED SHEET PANEL
        // ====================================================================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xCC050811),
                            Color(0xF8050811)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                // Live Chat Stream (Last 4 visible messages for clean readability)
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .testTag("live_room_chat_list"),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                chatMessages.takeLast(4).forEach { msg ->
                    androidx.compose.runtime.key(msg.id) {
                        val isNewMessage = remember(msg.id) { msg.id.startsWith("msg_") || msg.id.startsWith("gift_") || msg.id.startsWith("host_") }
                        val entranceOffsetPx = remember(msg.id) { Animatable(if (isNewMessage) 24f else 0f) }
                        val entranceAlpha = remember(msg.id) { Animatable(if (isNewMessage) 0.25f else 1f) }

                        LaunchedEffect(msg.id) {
                            if (isNewMessage) {
                                entranceOffsetPx.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.72f,
                                        stiffness = 380f
                                    )
                                )
                            }
                        }
                        LaunchedEffect(msg.id, Unit) {
                            if (isNewMessage) {
                                entranceAlpha.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(
                                        dampingRatio = 0.85f,
                                        stiffness = 420f
                                    )
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (msg.isGiftEvent) {
                                Color(0xCC3B1D5E)
                            } else {
                                Color(0x990A101F)
                            },
                            border = if (msg.isGiftEvent) {
                                BorderStroke(1.dp, GwowAmber.copy(alpha = 0.65f))
                            } else {
                                BorderStroke(0.6.dp, Color.White.copy(alpha = 0.10f))
                            },
                            modifier = Modifier
                                .graphicsLayer {
                                    translationY = entranceOffsetPx.value
                                    alpha = entranceAlpha.value
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Compact Luxury Avatar Initial Badge
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = if (msg.isGiftEvent) {
                                                    listOf(GwowAmber, Color(0xFFEC4899))
                                                } else {
                                                    listOf(Color(0xFF6366F1), Color(0xFFA855F7))
                                                }
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = msg.senderName.take(1).uppercase(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                if (msg.badge != null) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = msg.badgeColor.copy(alpha = 0.25f)
                                    ) {
                                        Text(
                                            text = msg.badge,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = msg.badgeColor,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(5.dp))
                                }
                                Text(
                                    text = "${msg.senderName}: ",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White.copy(alpha = 0.94f)
                                )
                                Text(
                                    text = buildStatusSmartStyledText(
                                        rawText = msg.message,
                                        hashtagColor = GwowCyanAccent,
                                        mentionColor = GwowAmber
                                    ),
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.88f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick 1-Tap Host Broadcast Prompts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "🔥 Byenvini nan Live la!",
                    "💡 Poze kesyon nou nan Q&A!",
                    "🎁 Mèsi pou Kado VIP yo!",
                    "🚀 Pataje Live la ak zanmi w!"
                ).forEach { quickMsg ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier.clickable {
                            chatMessages.add(
                                LiveChatMessage(
                                    id = "host_${System.currentTimeMillis()}",
                                    senderName = currentUser?.name ?: "Alexandre (Host)",
                                    senderHandle = "@${currentUser?.username ?: "host"}",
                                    badge = "HOST",
                                    badgeColor = Color(0xFFEF4444),
                                    message = quickMsg
                                )
                            )
                        }
                    ) {
                        Text(
                            text = quickMsg,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ================================================================
            // 7. BOTTOM COMMENT BAR (Dynamic Attachment/Send Icon + Outside Kado)
            // ================================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectTapGestures { /* Consume taps on the bottom bar so they don't trigger stage like */ }
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val isCommentEmpty = chatInputText.isBlank()
                val isAttachmentOpen = activeDrawer == "attachments"

                // Live Chat Input Pill with Dynamic Attachment / Send Button on the Right
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xDD111827),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isAttachmentOpen) GwowCyanAccent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.18f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 14.dp, end = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (chatInputText.isEmpty()) {
                                Text(
                                    text = "Eskri nan Live Room...",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.5f),
                                    maxLines = 1
                                )
                            }
                            BasicTextField(
                                value = chatInputText,
                                onValueChange = { chatInputText = it },
                                textStyle = TextStyle(
                                    color = Color.White,
                                    fontSize = 12.5.sp
                                ),
                                singleLine = true,
                                cursorBrush = SolidColor(GwowCyanAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("live_room_chat_input")
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Dynamic Invite Co-Host / Send Button inside the comment input pill:
                        // - If comment text is empty -> shows Invite Co-Host icon to open/close Co-Hosts Drawer
                        // - If comment text is not empty -> shows Send icon to post the comment
                        Surface(
                            shape = CircleShape,
                            color = when {
                                !isCommentEmpty -> GwowCyanAccent
                                isAttachmentOpen -> GwowCyanAccent.copy(alpha = 0.28f)
                                else -> Color.White.copy(alpha = 0.10f)
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = when {
                                    !isCommentEmpty -> GwowCyanAccent
                                    isAttachmentOpen -> GwowCyanAccent
                                    else -> Color.White.copy(alpha = 0.20f)
                                }
                            ),
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable {
                                    if (isCommentEmpty) {
                                        activeDrawer = if (isAttachmentOpen) null else "attachments"
                                    } else {
                                        chatMessages.add(
                                            LiveChatMessage(
                                                id = "msg_${System.currentTimeMillis()}",
                                                senderName = currentUser?.name ?: "Alexandre Dupont",
                                                senderHandle = "@${currentUser?.username ?: "alexandre"}",
                                                badge = "HOST",
                                                badgeColor = Color(0xFFEF4444),
                                                message = chatInputText.trim()
                                            )
                                        )
                                        chatInputText = ""
                                    }
                                }
                                .testTag("live_room_chat_send_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                AnimatedContent(
                                    targetState = isCommentEmpty,
                                    transitionSpec = {
                                        (scaleIn(spring(dampingRatio = 0.75f)) + fadeIn()) togetherWith
                                            (scaleOut() + fadeOut())
                                    },
                                    label = "cohost_or_send_icon"
                                ) { showInviteCoHostIcon ->
                                    if (showInviteCoHostIcon) {
                                        Icon(
                                            imageVector = Icons.Default.PersonAdd,
                                            contentDescription = "Envite Co-Host",
                                            tint = if (isAttachmentOpen) GwowCyanAccent else Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "Voye mesaj",
                                            tint = Color(0xFF06101E),
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Kado VIP Button kept outside directly to the right of the comment input
                Surface(
                    shape = CircleShape,
                    color = if (activeDrawer == "gifts") GwowAmber else Color(0xDD111827),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (activeDrawer == "gifts") Color.White else GwowAmber.copy(alpha = 0.75f)
                    ),
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable {
                            activeDrawer = if (activeDrawer == "gifts") null else "gifts"
                        }
                        .testTag("live_room_gift_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = "Kado",
                            tint = if (activeDrawer == "gifts") Color(0xFF0B1120) else GwowAmber,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            }

            // ====================================================================
            // 8. WELL-MEASURED BOTTOM SHEET PANELS (Attachments, Gifts, Co-Hosts, Tools, End Summary)
            // ====================================================================
            AnimatedVisibility(
                visible = activeDrawer != null,
                enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = Color(0xFA0B1120),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .pointerInput(Unit) {
                        detectTapGestures { /* Consume sheet taps so they never leak to stage */ }
                    }
            ) {
                when (activeDrawer) {
                    // --------------------------------------------------------
                    // DRAWER 0: TIGHTLY-MEASURED ATTACHMENT PANEL (Mikwo, Scène, Envite, Zouti)
                    // --------------------------------------------------------
                    "attachments" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("live_room_attachment_panel")
                        ) {
                            // Compact Drag Handle + Title Row with zero wasted space
                            Box(
                                modifier = Modifier
                                    .width(30.dp)
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .align(Alignment.CenterHorizontally)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Panèl Atachman • Kontwòl Live",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.08f),
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .clickable { activeDrawer = null }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Fèmen panèl atachman",
                                            tint = Color.White.copy(alpha = 0.8f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // 4 Tightly-Measured Attachment Tiles: Mikwo, Scène, Envite, Zouti
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 1. Mikwo
                                LiveAttachmentSheetTile(
                                    icon = if (isMicMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                    label = "Mikwo",
                                    statusText = if (isMicMuted) "Muet" else "Aktif",
                                    accentColor = if (isMicMuted) Color(0xFFEF4444) else GwowEmerald,
                                    isActive = !isMicMuted,
                                    onClick = { isMicMuted = !isMicMuted },
                                    testTag = "live_room_mic_btn",
                                    modifier = Modifier.weight(1f)
                                )

                                // 2. Scène
                                LiveAttachmentSheetTile(
                                    icon = activeStageMode.icon,
                                    label = "Scène",
                                    statusText = activeStageMode.title,
                                    accentColor = activeStageMode.accentColor,
                                    isActive = true,
                                    onClick = {
                                        val modes = LiveStageMode.entries
                                        activeStageMode = modes[(modes.indexOf(activeStageMode) + 1) % modes.size]
                                    },
                                    testTag = "live_room_stage_mode_btn",
                                    modifier = Modifier.weight(1f)
                                )

                                // 3. Envite
                                LiveAttachmentSheetTile(
                                    icon = Icons.Default.Groups,
                                    label = "Envite",
                                    statusText = "${coHostGuests.count { it.isOnStage }} sou scène",
                                    accentColor = Color(0xFF8B5CF6),
                                    isActive = coHostGuests.any { it.isOnStage },
                                    onClick = { activeDrawer = "cohosts" },
                                    testTag = "live_room_cohost_btn",
                                    modifier = Modifier.weight(1f)
                                )

                                // 4. Zouti
                                LiveAttachmentSheetTile(
                                    icon = Icons.Default.Poll,
                                    label = "Zouti",
                                    statusText = "Sondaj & Q&A",
                                    accentColor = GwowCyanAccent,
                                    isActive = isPollVisibleOnStage || pinnedQuestion != null,
                                    onClick = { activeDrawer = "tools" },
                                    testTag = "live_room_tools_btn",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // --------------------------------------------------------
                    // DRAWER A: BORDERLESS SCROLLABLE VIP GIFTS TRAY
                    // --------------------------------------------------------
                    "gifts" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("live_room_gift_tray")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "🎁 Kado & Rekonpans VIP Live",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GwowAmber
                                    )
                                    Text(
                                        text = "Glise pou wè tout ${StatusGiftCatalog.size} kado VIP yo epi voye sou scène nan",
                                        fontSize = 10.5.sp,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                                IconButton(
                                    onClick = { activeDrawer = null },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Fèmen",
                                        tint = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Scrollable Borderless & Backgroundless VIP Gift Row
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("live_room_gift_lazy_row"),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                items(StatusGiftCatalog, key = { it.id }) { giftItem ->
                                    val isCurrent = activeCelebrationGift?.id == giftItem.id && showGiftCelebration
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .width(84.dp)
                                            .clickable {
                                                activeCelebrationGift = giftItem
                                                activeGiftSenderName = "@${currentUser?.username ?: "vip_member"}"
                                                showGiftCelebration = true
                                                active3dCelebration = ActiveGiftCelebration(
                                                    id = System.currentTimeMillis(),
                                                    gift = giftItem,
                                                    senderName = currentUser?.name ?: "VIP Member",
                                                    senderHandle = "@${currentUser?.username ?: "vip_member"}",
                                                    quantity = 1
                                                )
                                                giftsReceivedCount += 1
                                                liveRevenueUsd += 5.0
                                                chatMessages.add(
                                                    LiveChatMessage(
                                                        id = "gift_${System.currentTimeMillis()}",
                                                        senderName = currentUser?.name ?: "VIP",
                                                        senderHandle = "@${currentUser?.username ?: "vip"}",
                                                        badge = "KADO VIP",
                                                        badgeColor = GwowAmber,
                                                        message = "🎁 Voye ${giftItem.label} (${giftItem.tierBadge}) sou scène nan!",
                                                        isGiftEvent = true
                                                    )
                                                )
                                                activeDrawer = null
                                            }
                                            .testTag("live_room_gift_item_${giftItem.id}")
                                    ) {
                                        StatusGiftArtwork(
                                            gift = giftItem,
                                            modifier = Modifier.size(if (isCurrent) 58.dp else 52.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = giftItem.label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = giftItem.tierBadge,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(giftItem.accentHex)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // --------------------------------------------------------
                    // DRAWER B: CO-HOSTS & SPEAKERS STAGE MANAGER
                    // --------------------------------------------------------
                    "cohosts" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("live_room_cohost_panel")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "👥 Jere Co-Hosts & Envite sou Scène",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Ajoute oswa retire envite nan mòd Multi-Guest an tan reyèl",
                                        fontSize = 10.5.sp,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                                IconButton(
                                    onClick = { activeDrawer = null },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Fèmen",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                coHostGuests.forEachIndexed { idx, guest ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.05f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (guest.isOnStage) Color(0xFF8B5CF6) else Color.White.copy(alpha = 0.1f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            AsyncImage(
                                                model = guest.avatarUrl,
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${guest.name} (${guest.roleLabel})",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = if (guest.isOnStage) "🟢 Sou Scène Live la" else "⏳ Mande pou monte sou scène",
                                                    fontSize = 10.sp,
                                                    color = if (guest.isOnStage) GwowEmerald else GwowAmber
                                                )
                                            }
                                            Button(
                                                onClick = {
                                                    val newOnStage = !guest.isOnStage
                                                    coHostGuests[idx] = guest.copy(isOnStage = newOnStage)
                                                    if (newOnStage) {
                                                        activeStageMode = LiveStageMode.MULTI_GUEST
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (guest.isOnStage) Color(0xFFEF4444) else Color(0xFF8B5CF6),
                                                    contentColor = Color.White
                                                ),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier.height(30.dp)
                                            ) {
                                                Text(
                                                    text = if (guest.isOnStage) "Retire" else "Aksepte sou Scène",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --------------------------------------------------------
                    // DRAWER C: Q&A QUEUE & INTERACTIVE POLL MANAGER
                    // --------------------------------------------------------
                    "tools" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("live_room_tools_panel")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "📊 Bwat Q&A & Sondaj an Dirèk",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GwowCyanAccent
                                )
                                IconButton(
                                    onClick = { activeDrawer = null },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Fèmen",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            StudioToggleRow(
                                title = "Afiche Sondaj an Dirèk sou Scène nan",
                                subtitle = "Odyans lan ka vote an tan reyèl",
                                checked = isPollVisibleOnStage,
                                onCheckedChange = { isPollVisibleOnStage = it }
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Kesyon Odyans lan (Klike pou Epingle sou Scène) :",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                qaQuestions.forEachIndexed { idx, q ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (q.isPinned) GwowCyanAccent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.05f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (q.isPinned) GwowCyanAccent else Color.White.copy(alpha = 0.1f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                for (i in qaQuestions.indices) {
                                                    qaQuestions[i] = qaQuestions[i].copy(isPinned = i == idx && !q.isPinned)
                                                }
                                                activeDrawer = null
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${q.askerName} • 👍 ${q.upvotes}",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GwowCyanAccent
                                                )
                                                Text(
                                                    text = q.question,
                                                    fontSize = 11.5.sp,
                                                    color = Color.White
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (q.isPinned) "Epingle 📌" else "Epingle",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (q.isPinned) GwowAmber else GwowCyanAccent
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --------------------------------------------------------
                    // DRAWER D: END BROADCAST & PUBLISH REPLAY SUMMARY
                    // --------------------------------------------------------
                    "end_summary" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("live_room_end_summary_sheet"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Rezime Emisyon Live Room",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = config.title,
                                fontSize = 11.5.sp,
                                color = GwowCyanAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LiveStatSummaryBox(
                                    label = "Espektatè",
                                    value = "$liveViewerCount",
                                    color = GwowCyanAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                LiveStatSummaryBox(
                                    label = "Likes ❤️",
                                    value = "$liveLikesCount",
                                    color = Color(0xFFF43F5E),
                                    modifier = Modifier.weight(1f)
                                )
                                LiveStatSummaryBox(
                                    label = "Revni 💎",
                                    value = "$${String.format("%.2f", liveRevenueUsd)}",
                                    color = GwowEmerald,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    onEndAndPublishReplay(
                                        config,
                                        liveViewerCount,
                                        liveLikesCount,
                                        liveRevenueUsd
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GwowIndigoPrimary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                                    .testTag("live_room_publish_replay_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Pibliye Replay Live la sou Gwow",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Button(
                                onClick = onCloseLiveRoom,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.08f),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .testTag("live_room_close_without_publish_btn")
                            ) {
                                Text(
                                    text = "Fèmen Live Room",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
        }

        // ====================================================================
        // GENERAL PICTURE-IN-PICTURE (PiP) FLOATING OVERLAY
        // ====================================================================
        AnimatedVisibility(
            visible = isPipModeActive,
            enter = fadeIn(tween(250)),
            exit = fadeOut(tween(200)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xD9040711))
                    .clickable { isPipModeActive = false }
                    .testTag("live_room_pip_backdrop"),
                contentAlignment = Alignment.BottomEnd
            ) {
                // Background contextual message
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(GwowCyanAccent.copy(alpha = 0.15f))
                            .border(1.5.dp, GwowCyanAccent.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = com.gwowapp.R.drawable.ic_picture_in_picture),
                            contentDescription = null,
                            tint = GwowCyanAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Mòd PiP Aktif",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Live la ap kontinye difize nan fenèt flotan anba adwat la. Klike sou li pou retounen.",
                        fontSize = 12.5.sp,
                        color = Color.White.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { isPipModeActive = false },
                        colors = ButtonDefaults.buttonColors(containerColor = GwowIndigoPrimary),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("live_room_pip_restore_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Retounen nan Plein Ekran",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Interactive Live Floating PiP Card
                LiveFloatingPipCard(
                    config = config,
                    currentUser = currentUser,
                    elapsedTimer = formattedTimer,
                    viewersCount = liveViewerCount,
                    likesCount = liveLikesCount,
                    isMicMuted = isMicMuted,
                    onToggleMic = { isMicMuted = !isMicMuted },
                    onExpand = { isPipModeActive = false },
                    onPowerOff = { showPowerConfirmationDialog = true },
                    modifier = Modifier
                        .padding(end = 16.dp, bottom = 48.dp)
                )
            }
        }

        // ====================================================================
        // POWER OFF CONFIRMATION DIALOG (Guards Against Accidental Termination)
        // ====================================================================
        if (showPowerConfirmationDialog) {
            AlertDialog(
                onDismissRequest = { showPowerConfirmationDialog = false },
                shape = RoundedCornerShape(22.dp),
                containerColor = Color(0xF2090E17),
                tonalElevation = 10.dp,
                modifier = Modifier.testTag("live_room_confirm_dialog"),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0x33EF4444)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = com.gwowapp.R.drawable.ic_power_settings),
                                contentDescription = null,
                                tint = Color(0xFFF43F5E),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Fèmen oswa Minimizasyon Live?",
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                },
                text = {
                    Column {
                        Text(
                            text = "Ou gen $liveViewerCount espektatè an dirèk k ap gade w kounye a. Chwazi kijan w vle kontinye pou w pa koupe difizyon an pa erè:",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // 1. Picture-in-Picture Option
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0x991E293B),
                            border = BorderStroke(1.dp, GwowCyanAccent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showPowerConfirmationDialog = false
                                    enterPip()
                                }
                                .testTag("live_room_confirm_pip_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(GwowCyanAccent.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = com.gwowapp.R.drawable.ic_picture_in_picture),
                                        contentDescription = null,
                                        tint = GwowCyanAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "📱 Kontinye an PiP (Fenèt Flotan)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Difizyon an ap kontinye jwe nan yon ti fenèt flotan.",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.68f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // 2. End Stream & Publish Replay Option
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0x992B0C14),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showPowerConfirmationDialog = false
                                    activeDrawer = "end_summary"
                                }
                                .testTag("live_room_confirm_end_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x33EF4444)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = com.gwowapp.R.drawable.ic_power_settings),
                                        contentDescription = null,
                                        tint = Color(0xFFF43F5E),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "🔴 Fini Difizyon an",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFF6B81)
                                    )
                                    Text(
                                        text = "Fèmen emisyon an epi ouvri rezime ak piblikasyon replay.",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.68f)
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(
                        onClick = { showPowerConfirmationDialog = false },
                        modifier = Modifier.testTag("live_room_confirm_cancel_btn")
                    ) {
                        Text(
                            text = "Kontinye Live la (Anile)",
                            color = Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            )
        }
    }
}

// ============================================================================
// GENERAL PICTURE-IN-PICTURE (PiP) FLOATING CARD SUB-COMPONENT
// ============================================================================

@Composable
fun LiveFloatingPipCard(
    config: LiveStudioConfiguration,
    currentUser: User?,
    elapsedTimer: String,
    viewersCount: Int,
    likesCount: Int,
    isMicMuted: Boolean,
    onToggleMic: () -> Unit,
    onExpand: () -> Unit,
    onPowerOff: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(170.dp)
            .height(265.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onExpand() }
            .testTag("live_room_floating_pip_card"),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF090E17),
        border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(Color(0xFFEF4444), GwowCyanAccent))),
        shadowElevation = 14.dp,
        tonalElevation = 8.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Live Stage Preview Image
            AsyncImage(
                model = config.lightingPreset.previewImageUrl,
                contentDescription = "Live PiP Preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xCC060A12),
                                Color(0x44060A12),
                                Color(0xEE060A12)
                            )
                        )
                    )
            )

            // Top Header: LIVE + Timer & Viewers & Expand button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFDC2626),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "LIVE",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xCC090E17)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                tint = GwowCyanAccent,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "$viewersCount",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    // Expand button
                    IconButton(
                        onClick = onExpand,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC0F172A))
                            .testTag("live_room_pip_expand_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = "Elaji Live Room",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Center Host / Title
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AsyncImage(
                    model = currentUser?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, Color(0xFFEF4444), CircleShape)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = config.title,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "❤️ $likesCount",
                    fontSize = 9.sp,
                    color = Color(0xFFFF6B81),
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Bottom controls: Mic toggle and Power Off
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleMic,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (isMicMuted) Color(0xDDDC2626) else Color(0xDD1E293B))
                ) {
                    Icon(
                        imageVector = if (isMicMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Mic",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }

                Text(
                    text = elapsedTimer,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.8f)
                )

                IconButton(
                    onClick = onPowerOff,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(0xE03B0D14))
                        .testTag("live_room_pip_power_btn")
                ) {
                    Icon(
                        painter = painterResource(id = com.gwowapp.R.drawable.ic_power_settings),
                        contentDescription = "Fèmen",
                        tint = Color(0xFFFF4D6D),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}


// ============================================================================
// REUSABLE SUB-COMPONENTS FOR LIVE STUDIO & LIVE ROOM
// ============================================================================

@Composable
private fun StudioHardwareQuickPill(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isActive) activeColor.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f),
        border = BorderStroke(
            1.dp,
            if (isActive) activeColor.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.16f)
        ),
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) activeColor else Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun StudioSectionContainer(
    title: String,
    subtitle: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF111827),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEF4444).copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = subtitle,
                        fontSize = 10.5.sp,
                        color = Color.White.copy(alpha = 0.65f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun StudioToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontSize = 10.5.sp,
                color = Color.White.copy(alpha = 0.65f)
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFFEF4444),
                uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.15f)
            )
        )
    }
}

@Composable
private fun CoHostStageTile(
    name: String,
    role: String,
    avatarUrl: String,
    isSpeaking: Boolean,
    isMuted: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xCC111827),
        border = BorderStroke(
            width = if (isSpeaking) 1.5.dp else 1.dp,
            color = if (isSpeaking) GwowEmerald else accentColor.copy(alpha = 0.45f)
        ),
        modifier = modifier.height(92.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, if (isSpeaking) GwowEmerald else accentColor, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (isMuted) Color(0xFFEF4444) else GwowEmerald),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(9.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = name,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = role,
                fontSize = 9.sp,
                color = accentColor,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LiveAttachmentSheetTile(
    icon: ImageVector,
    label: String,
    statusText: String,
    accentColor: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isActive) accentColor.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) accentColor.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f)
        ),
        modifier = modifier
            .wrapContentHeight()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (isActive) accentColor.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.08f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (isActive) accentColor else Color.White.copy(alpha = 0.18f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isActive) accentColor else Color.White.copy(alpha = 0.75f),
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = statusText,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isActive) accentColor else Color.White.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class StageTapLikeBurst(
    val id: Long,
    val xPx: Float,
    val yPx: Float,
    val emoji: String
)

@Composable
private fun FloatingStageTapLikeParticle(
    burst: StageTapLikeBurst,
    onFinished: (Long) -> Unit
) {
    val progress = remember { Animatable(0f) }
    val density = LocalDensity.current

    LaunchedEffect(burst.id) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
        )
        onFinished(burst.id)
    }

    val p = progress.value
    val scale = if (p < 0.25f) {
        0.6f + (p / 0.25f) * 0.75f
    } else {
        1.35f - ((p - 0.25f) / 0.75f) * 0.35f
    }
    val alpha = if (p < 0.6f) 1f else (1f - (p - 0.6f) / 0.4f).coerceIn(0f, 1f)
    val risePx = with(density) { (p * 96f).dp.toPx() }
    val halfSizePx = with(density) { 18.dp.toPx() }

    Text(
        text = burst.emoji,
        fontSize = 26.sp,
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (burst.xPx - halfSizePx).roundToInt().coerceAtLeast(16),
                    y = (burst.yPx - halfSizePx - risePx).roundToInt().coerceAtLeast(48)
                )
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .testTag("live_room_tap_like_particle_${burst.id}")
    )
}

@Composable
private fun LiveStatSummaryBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
            Text(
                text = label,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.75f)
            )
        }
    }
}
