package com.plaspam.data.repository

import android.content.Context
import androidx.room.Room
import com.plaspam.data.local.GwowDao
import com.plaspam.data.local.GwowDatabase
import com.plaspam.data.local.MessageEntity
import com.plaspam.data.local.NotificationEntity
import com.plaspam.data.local.PostEntity
import com.plaspam.data.local.PurchasedKnowledgeEntity
import com.plaspam.data.local.SavedPostEntity
import com.plaspam.data.model.Comment
import com.plaspam.data.model.Conversation
import com.plaspam.data.model.GuestInviteStatus
import com.plaspam.data.model.KnowledgeContent
import com.plaspam.data.model.KnowledgeModule
import com.plaspam.data.model.LiveChatMessage
import com.plaspam.data.model.LiveChatMessageType
import com.plaspam.data.model.LiveCoinTransactionResult
import com.plaspam.data.model.LiveGiftCategory
import com.plaspam.data.model.LiveGiftItem
import com.plaspam.data.model.LiveBattleGiftContributor
import com.plaspam.data.model.LiveBattleJudge
import com.plaspam.data.model.LiveGuestInvitation
import com.plaspam.data.model.LiveGuestParticipant
import com.plaspam.data.model.LivePKBattleState
import com.plaspam.data.model.LiveRoomSession
import com.plaspam.data.model.LiveStreamEffect
import com.plaspam.data.model.LiveSupporter
import com.plaspam.data.model.Message
import com.plaspam.data.model.MessagePreviewType
import com.plaspam.data.model.MessageStatus
import com.plaspam.data.model.NotificationItem
import com.plaspam.data.model.NotificationType
import com.plaspam.data.model.Post
import com.plaspam.data.model.PostType
import com.plaspam.data.model.StatusItem
import com.plaspam.data.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class GwowRepository(private val context: Context) {

    private val db: GwowDatabase = Room.databaseBuilder(
        context.applicationContext,
        GwowDatabase::class.java,
        "gwow_database.db"
    )
        .fallbackToDestructiveMigration(true)
        .fallbackToDestructiveMigrationOnDowngrade(true)
        .build()

    private val dao: GwowDao = db.gwowDao()
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val idSequence = java.util.concurrent.atomic.AtomicLong(0L)

    private fun uniqueId(prefix: String): String =
        "${prefix}_${System.currentTimeMillis()}_${idSequence.incrementAndGet()}"

    fun close() {
        runCatching {
            val job = coroutineScope.coroutineContext[kotlinx.coroutines.Job]
            coroutineScope.cancel()
            if (job != null) {
                kotlinx.coroutines.runBlocking {
                    kotlinx.coroutines.withTimeoutOrNull(2000L) {
                        job.join()
                    }
                }
            }
        }
        runCatching { db.close() }
    }

    private val initialPersistedSession = runCatching {
        com.plaspam.auth.SessionPersistenceManager(context.applicationContext).reconcileAndLoadSnapshot()
    }.getOrNull()

    // Current Authenticated User state (hydrated immediately from persisted session across app updates)
    val currentUser = MutableStateFlow(
        User(
            id = initialPersistedSession?.uid?.ifBlank { "usr_current_8921" } ?: "usr_current_8921",
            username = initialPersistedSession?.username?.ifBlank { "alex.gwow" } ?: "alex.gwow",
            name = initialPersistedSession?.displayName?.ifBlank { "Alexandre Dupont" } ?: "Alexandre Dupont",
            avatarUrl = initialPersistedSession?.photoUrl?.ifBlank {
                "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80"
            } ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
            bio = initialPersistedSession?.bio?.ifBlank {
                "Antreprenè dijital & kreyatè kontni edikatif. Mwen pataje estrateji AI, kodaj, ak biznis sou entènèt."
            } ?: "Antreprenè dijital & kreyatè kontni edikatif. Mwen pataje estrateji AI, kodaj, ak biznis sou entènèt.",
            interests = listOf("Teknoloji", "AI & Dev", "Finans", "Design UI/UX", "Konesans"),
            followersCount = 1420,
            followingCount = 388,
            isFollowing = false,
            isVerified = initialPersistedSession?.isVerifiedBadge ?: true
        )
    )

    fun clearUserDataOnLogout() {
        currentUser.value = User(
            id = "usr_guest",
            username = "itilizate",
            name = "Itilizatè Plaspam",
            avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
            bio = "Byenveni sou Plaspam!",
            interests = emptyList(),
            followersCount = 0,
            followingCount = 0,
            isFollowing = false,
            isVerified = false
        )
    }

    // In-memory comments cache per postId
    private val _commentsFlow = MutableStateFlow<Map<String, List<Comment>>>(emptyMap())
    val commentsFlow: StateFlow<Map<String, List<Comment>>> = _commentsFlow.asStateFlow()

    // In-memory conversations list
    private val _conversationsFlow = MutableStateFlow<List<Conversation>>(emptyList())
    val conversationsFlow: StateFlow<List<Conversation>> = _conversationsFlow.asStateFlow()

    // Ide itil Statuses (Stati / Stories)
    private val _statusesFlow = MutableStateFlow<List<StatusItem>>(
        listOf(
            StatusItem(
                id = "stat_1",
                author = User("usr_sarah_102", "sarah.tech", "Sarah Jean-Louis", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80", "Android Engineer", isVerified = true),
                title = "Coroutines Flow & StateIn",
                content = "Sèvi ak stateIn ak SharingStarted.Lazily pou evite rekalkile kouran done yo nan ViewModel lè ekran an chanje.",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 45,
                viewsCount = 248,
                mediaUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=800&q=80",
                mediaType = "IMAGE",
                backgroundGradientIndex = 0,
                audioTrackTitle = "Gwow Tech Beats - Ambient",
                categoryBadge = "Android Dev",
                giftId = "gift_trophy"
            ),
            StatusItem(
                id = "stat_2",
                author = User("usr_marcus_205", "marcus.saas", "Marcus Valéry", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80", "SaaS Creator", isVerified = true),
                title = "Monetizasyon SaaS",
                content = "Valide bezwen itilizatè a ak yon MVP nan mwens pase 14 jou anvan ou envesti nan maketing lou.",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 120,
                viewsCount = 415,
                mediaType = "TEXT",
                backgroundGradientIndex = 1,
                audioTrackTitle = "Odyo Pwofesyonèl - Gwow Master Vibes",
                categoryBadge = "SaaS & Biznis",
                giftId = "gift_rocket"
            )
        )
    )
    val statusesFlow: StateFlow<List<StatusItem>> = _statusesFlow.asStateFlow()

    fun postUsefulIdeaAsync(
        title: String,
        content: String,
        mediaUrl: String? = null,
        mediaType: String = "TEXT",
        backgroundGradientIndex: Int = 0,
        audioTrackTitle: String = "Odyo Pwofesyonèl - Gwow Master Vibes",
        categoryBadge: String = "Ide Itil",
        privacyAudience: String = "Tout kontak",
        durationHours: Int = 24,
        fontStyleIndex: Int = 0,
        textAlignIndex: Int = 0,
        giftId: String? = null,
        stickerId: String? = null,
        voiceDurationSeconds: Int = 0
    ) {
        coroutineScope.launch {
            postUsefulIdea(
                title = title,
                content = content,
                mediaUrl = mediaUrl,
                mediaType = mediaType,
                backgroundGradientIndex = backgroundGradientIndex,
                audioTrackTitle = audioTrackTitle,
                categoryBadge = categoryBadge,
                privacyAudience = privacyAudience,
                durationHours = durationHours,
                fontStyleIndex = fontStyleIndex,
                textAlignIndex = textAlignIndex,
                giftId = giftId,
                stickerId = stickerId,
                voiceDurationSeconds = voiceDurationSeconds
            )
        }
    }

    suspend fun postUsefulIdea(
        title: String,
        content: String,
        mediaUrl: String? = null,
        mediaType: String = "TEXT",
        backgroundGradientIndex: Int = 0,
        audioTrackTitle: String = "Odyo Pwofesyonèl - Gwow Master Vibes",
        categoryBadge: String = "Ide Itil",
        privacyAudience: String = "Tout kontak",
        durationHours: Int = 24,
        fontStyleIndex: Int = 0,
        textAlignIndex: Int = 0,
        giftId: String? = null,
        stickerId: String? = null,
        voiceDurationSeconds: Int = 0
    ) {
        val statId = uniqueId("stat")
        var persistedMediaUrl = mediaUrl
        if (!mediaUrl.isNullOrBlank() && !mediaUrl.startsWith("BG_PRESET_")) {
            val cleanMediaUrl = com.plaspam.ui.components.VideoThumbnailGenerator.stripCustomThumbnailFromMediaUrl(mediaUrl)
            val basePart = cleanMediaUrl.substringBefore("#")
            val fragmentPart = if (cleanMediaUrl.contains("#")) "#" + cleanMediaUrl.substringAfter("#") else ""
            if (basePart.startsWith("content://")) {
                try {
                    val ext = if (mediaType.equals("VIDEO", ignoreCase = true)) "mp4" else "jpg"
                    val destFile = java.io.File(context.filesDir, "status_media_$statId.$ext")
                    context.contentResolver.openInputStream(android.net.Uri.parse(basePart))?.use { input ->
                        destFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    if (destFile.exists() && destFile.length() > 0L) {
                        persistedMediaUrl = android.net.Uri.fromFile(destFile).toString() + fragmentPart
                    }
                } catch (_: Exception) {
                }
            }
        }

        val newStatus = StatusItem(
            id = statId,
            author = currentUser.value,
            title = title,
            content = content,
            timestamp = System.currentTimeMillis(),
            mediaUrl = persistedMediaUrl,
            mediaType = mediaType,
            backgroundGradientIndex = backgroundGradientIndex,
            audioTrackTitle = audioTrackTitle,
            categoryBadge = categoryBadge,
            privacyAudience = privacyAudience,
            durationHours = durationHours,
            fontStyleIndex = fontStyleIndex,
            textAlignIndex = textAlignIndex,
            giftId = giftId,
            stickerId = stickerId,
            voiceDurationSeconds = voiceDurationSeconds
        )
        _statusesFlow.value = listOf(newStatus) + _statusesFlow.value
    }

    // Knowledge registry details
    private val knowledgeDetailsMap = mutableMapOf<String, KnowledgeContent>()

    // Intelligent User Affinity State (Learned preferences across topics, formats, and creators)
    data class UserAffinities(
        val tagWeights: Map<String, Float> = mapOf(
            "ai" to 4.5f,
            "saas" to 4.0f,
            "konesans" to 4.0f,
            "compose" to 3.5f,
            "android" to 3.5f,
            "design" to 3.0f,
            "biznis" to 3.0f
        ),
        val typeWeights: Map<String, Float> = mapOf(
            PostType.KNOWLEDGE.name to 4.0f,
            PostType.VIDEO.name to 3.5f,
            PostType.AUDIO.name to 2.5f,
            PostType.TEXT.name to 1.5f
        ),
        val authorWeights: Map<String, Float> = mapOf(
            "usr_marcus_205" to 3.5f,
            "usr_sarah_102" to 3.0f
        )
    )

    private val _userAffinities = MutableStateFlow(UserAffinities())

    init {
        // Pre-register all knowledge package blueprints
        registerKnowledgeBlueprints()
        coroutineScope.launch {
            try {
                seedInitialDataIfNeeded()
            } catch (e: kotlin.coroutines.cancellation.CancellationException) {
                throw e
            } catch (_: Throwable) {
                // Ignore transient DB closure or test teardown interruption
            }
        }
    }

    private fun registerKnowledgeBlueprints() {
        val knowledge1 = KnowledgeContent(
            id = "p_know_1",
            title = "Kou Konplè: Bati SaaS ak AI nan 30 Jou",
            summary = "Gid estratejik ak pratik etap-pa-etap pou monetize konesans teknik ou epi lanse premye pwodwi dijital ou.",
            fullGuide = """
                # Chapit 1: Idantifye yon Pwoblèm Reyèl
                Monetizasyon konesans kòmanse ak jwenn yon friksyon espesifik nan yon nich mache. Pa bati yon zouti anvan w valide ke moun pare pou peye pou solisyon an.
                
                # Chapit 2: Achitekti Teknik & AI Integrasyon
                Itilize zouti rapid tankou Kotlin, Jetpack Compose, ak modèl AI modèn pou prototipe rapidman. Bati yon MVP fonksyonèl nan mwens pase 2 semèn.
                
                # Chapit 3: Pricing & Distribisyon
                Oganize kontni an nan fòma mikwo-modil ak estrateji peyman yon sèl fwa oswa abònman. Kreye demonstrasyon videyo kout pou atire premye 100 kliyan yo.
            """.trimIndent(),
            resourceType = "Masterclass & Code",
            modules = listOf(
                KnowledgeModule("Entwodiksyon & Validasyon Mache", "18 min", "Chwazi nich pwofitab la"),
                KnowledgeModule("Framework & Estrikti Projè a", "35 min", "Mete kanpe achitekti a"),
                KnowledgeModule("Sekirizasyon & Livrezon Kontni", "24 min", "Mete watermark ak kontwòl aksè"),
                KnowledgeModule("Estrateji Vant & Premye Kliyan", "40 min", "Monetize san depans piblisite lou")
            )
        )
        knowledgeDetailsMap[knowledge1.id] = knowledge1

        val knowledge2 = KnowledgeContent(
            id = "p_know_2",
            title = "Gid Avanse: Mobile UI/UX Architecture & Micro-Interactions",
            summary = "Tout prensip konsepsyon, glassmorphism kontwole, ak pèfòmans Compose pou bati eksperyans nivo mondyal.",
            fullGuide = """
                # 1. Glassmorphism & Transparans Kontwole
                Pa janm abize blur oswa efè twò chaje. Asire w ke kontras tèks la toujou respekte WCAG AAA epi pa sèvi ak twòp kouch sipèpoze.
                
                # 2. Touch Targets & Ergonomi
                Chak bouton mobil dwe gen omwen 48dp zòn entèaktif pou evite fristrasyon itilizatè a.
            """.trimIndent(),
            resourceType = "Gid Konsepsyon UI/UX",
            modules = listOf(
                KnowledgeModule("Prensip Design Tokens", "15 min", "M3 ColorSchemes ak Typography"),
                KnowledgeModule("Animasyon Natirèl & Gestures", "22 min", "Spring physics nan Compose"),
                KnowledgeModule("Eksperyans Watch Mode & Video UI", "30 min", "Separasyon player ak metadata")
            )
        )
        knowledgeDetailsMap[knowledge2.id] = knowledge2

        val knowledge3 = KnowledgeContent(
            id = "p_know_3",
            title = "AI Automation & Prompt Engineering pou Devs",
            summary = "Teknik avanse pou entegre ajan AI, jenere kòd optimize, ak bati workflow automatize nan pwodwi mobil ak web.",
            fullGuide = """
                # Chapit 1: Ajan AI & Automation
                Kijan pou itilize Gemini API ak fonksyon calling pou kreye ajan otonòm ki rezoud travay konplèks san latans.
                
                # Chapit 2: Optimizasyon Prompt
                Fòmile envit estriktire pou redwi erè epi garanti sekirite kòd pwodiksyon.
            """.trimIndent(),
            resourceType = "Gid AI & Kodaj",
            modules = listOf(
                KnowledgeModule("Prompt Patterns", "16 min", "Envit estriktire pou devlopè"),
                KnowledgeModule("Ajan Otonòm", "28 min", "Pipelines AI nan Kotlin"),
                KnowledgeModule("Entegrasyon API", "22 min", "Koneksyon API san latans")
            )
        )
        knowledgeDetailsMap[knowledge3.id] = knowledge3

        val knowledge4 = KnowledgeContent(
            id = "p_know_4",
            title = "Sistèm Design 2026: Tokens, Aksesibilite & M3",
            summary = "Kijan pou bati yon Design System solid ak Jetpack Compose, tokens dinamik, ak eksperyans nwa/blan san defo.",
            fullGuide = """
                # Chapit 1: Design Tokens
                Kijan pou òganize koulè, tipografi ak espasman pou tout ekip la ka itilize menm langaj vizyèl.
                
                # Chapit 2: Aksesibilite & Ergonomi
                Touch targets 48dp, kontras WCAG AAA, ak sipò mòd nwa natirèl.
            """.trimIndent(),
            resourceType = "Masterclass UI/UX",
            modules = listOf(
                KnowledgeModule("Tokens & Koulè", "14 min", "M3 ColorSchemes avanse"),
                KnowledgeModule("Tipografi Sistèm", "20 min", "Echel tipografik responsif"),
                KnowledgeModule("Aksesibilite WCAG", "18 min", "Gid konfòmite ak tès")
            )
        )
        knowledgeDetailsMap[knowledge4.id] = knowledge4
    }

    private suspend fun seedInitialDataIfNeeded() {
        val migrationPrefs = context.getSharedPreferences("gwow_migrations", Context.MODE_PRIVATE)
        val existingPosts = dao.getPostById("p_video_1")
        if (existingPosts != null && !migrationPrefs.getBoolean("migration_clear_prerecorded_reactions_v1", false)) {
            dao.clearAllPreRecordedReactions()
            migrationPrefs.edit().putBoolean("migration_clear_prerecorded_reactions_v1", true).apply()
        } else if (existingPosts == null) {
            migrationPrefs.edit().putBoolean("migration_clear_prerecorded_reactions_v1", true).apply()
        }
        if (existingPosts == null) {
            val initialPosts = listOf(
                PostEntity(
                    id = "p_video_1",
                    authorId = "usr_sarah_102",
                    authorName = "Sarah Jean-Louis",
                    authorUsername = "sarah.tech",
                    authorAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                    authorIsFollowing = false,
                    type = PostType.VIDEO.name,
                    title = "Kijan pou bati yon Video Player responsif ak Compose & Media3",
                    content = "Nan videyo sa a, m ap eksplike kijan pou separe metadata card la ak player la, jere tranzisyon nan Miniplayer, epi garanti yon eksperyans fluid san layout shift. Gade tout demonstrasyon an anba a!",
                    mediaUrl = "file:///android_asset/videos/sample_video_1.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=800&q=80",
                    durationMs = 15000L,
                    viewsCount = 4820,
                    likesCount = 0,
                    commentsCount = 28,
                    isLiked = false,
                    isSaved = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 3, // 3 hours ago
                    priceUsd = 0.0,
                    isPurchased = true,
                    tags = "Android,Compose,Media3,Video"
                ),
                PostEntity(
                    id = "p_know_1",
                    authorId = "usr_marcus_205",
                    authorName = "Marcus Valéry",
                    authorUsername = "marcus.saas",
                    authorAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
                    authorIsFollowing = true,
                    type = PostType.KNOWLEDGE.name,
                    title = "Kou Konplè: Bati SaaS ak AI nan 30 Jou",
                    content = "Monetize konesans ou nan bati pwodwi dijital. Pake sa a gen ladan tout modil videyo, gid PDF, ak kòd sous pare pou itilize.",
                    mediaUrl = "https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=800&q=80",
                    thumbnailUrl = "https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=800&q=80",
                    durationMs = 0L,
                    viewsCount = 12400,
                    likesCount = 0,
                    commentsCount = 64,
                    isLiked = false,
                    isSaved = true,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 12,
                    priceUsd = 24.99,
                    isPurchased = false,
                    tags = "SaaS,Konesans,Biznis,AI"
                ),
                PostEntity(
                    id = "p_audio_1",
                    authorId = "usr_elena_303",
                    authorName = "Dr. Elena Paul",
                    authorUsername = "elena.mind",
                    authorAvatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=400&q=80",
                    authorIsFollowing = false,
                    type = PostType.AUDIO.name,
                    title = "Podcast Masterclass: Sikoloji & Desizyon nan Biznis",
                    content = "Yon sesyon audio 15 minit sou kijan lidè yo pran desizyon difisil anba presyon. Koute konsèy sa yo epi aplike yo nan workflow ou jodi a.",
                    mediaUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                    thumbnailUrl = "https://images.unsplash.com/photo-1590602847861-f357a9332bbc?auto=format&fit=crop&w=800&q=80",
                    durationMs = 372000L,
                    viewsCount = 3100,
                    likesCount = 0,
                    commentsCount = 14,
                    isLiked = false,
                    isSaved = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 24,
                    priceUsd = 0.0,
                    isPurchased = true,
                    tags = "Audio,Podcast,Lidèchip,Konesans"
                ),
                PostEntity(
                    id = "p_video_2",
                    authorId = "usr_david_404",
                    authorName = "David Cadet",
                    authorUsername = "david.creative",
                    authorAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80",
                    authorIsFollowing = false,
                    type = PostType.VIDEO.name,
                    title = "Animasyon & Motion Design nan Jetpack Compose san Sakrifye Pèfòmans",
                    content = "Gade kijan pou kreye tranzisyon mikwo-entèaktif, animasyon spring, ak efè glassmorphism fluid pou aplikasyon mobil prim.",
                    mediaUrl = "file:///android_asset/videos/sample_video_2.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f?auto=format&fit=crop&w=800&q=80",
                    durationMs = 18000L,
                    viewsCount = 6120,
                    likesCount = 0,
                    commentsCount = 42,
                    isLiked = false,
                    isSaved = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 48,
                    priceUsd = 0.0,
                    isPurchased = true,
                    tags = "UI/UX,Motion,Design,Compose"
                ),
                PostEntity(
                    id = "p_know_2",
                    authorId = "usr_sarah_102",
                    authorName = "Sarah Jean-Louis",
                    authorUsername = "sarah.tech",
                    authorAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                    authorIsFollowing = false,
                    type = PostType.KNOWLEDGE.name,
                    title = "Gid Avanse: Mobile UI/UX Architecture & Micro-Interactions",
                    content = "Tout sekrè pou bati koòdone Android ki sanble ak travay pi bon ekip nan Silicon Valley.",
                    mediaUrl = "https://images.unsplash.com/photo-1581291518857-4e27b48ff24e?auto=format&fit=crop&w=800&q=80",
                    thumbnailUrl = "https://images.unsplash.com/photo-1581291518857-4e27b48ff24e?auto=format&fit=crop&w=800&q=80",
                    durationMs = 0L,
                    viewsCount = 8950,
                    likesCount = 0,
                    commentsCount = 37,
                    isLiked = false,
                    isSaved = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 72,
                    priceUsd = 14.50,
                    isPurchased = false,
                    tags = "Design,Mobile,Architecture,Guide"
                )
            )
            dao.insertPosts(initialPosts)
        }

        // Seed additional rich topics if missing (AI, Kotlin Dev, Design Tokens, Audio Finance)
        if (dao.getPostById("p_know_3") == null) {
            val extraPosts = listOf(
                PostEntity(
                    id = "p_know_3",
                    authorId = "usr_marcus_205",
                    authorName = "Marcus Valéry",
                    authorUsername = "marcus.saas",
                    authorAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
                    authorIsFollowing = true,
                    type = PostType.KNOWLEDGE.name,
                    title = "AI Automation & Prompt Engineering pou Devs",
                    content = "Teknik avanse pou entegre ajan AI, jenere kòd optimize, ak bati workflow automatize nan pwodwi mobil ak web.",
                    mediaUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=800&q=80",
                    thumbnailUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=800&q=80",
                    durationMs = 0L,
                    viewsCount = 7400,
                    likesCount = 0,
                    commentsCount = 33,
                    isLiked = false,
                    isSaved = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 18,
                    priceUsd = 19.99,
                    isPurchased = false,
                    tags = "AI,Dev,Teknoloji,Konesans,SaaS"
                ),
                PostEntity(
                    id = "p_video_3",
                    authorId = "usr_sarah_102",
                    authorName = "Sarah Jean-Louis",
                    authorUsername = "sarah.tech",
                    authorAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                    authorIsFollowing = false,
                    type = PostType.VIDEO.name,
                    title = "Entegre Modèl AI & Gemini nan Aplikasyon Android",
                    content = "Nan videyo pratik sa a, gade kijan pou entegre API Gemini nan Android ak Jetpack Compose, trete repons rapidman epi asire yon UI san bloke.",
                    mediaUrl = "file:///android_asset/videos/sample_video_3.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=800&q=80",
                    durationMs = 12000L,
                    viewsCount = 9200,
                    likesCount = 0,
                    commentsCount = 56,
                    isLiked = false,
                    isSaved = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 8,
                    priceUsd = 0.0,
                    isPurchased = true,
                    tags = "AI,Android,Compose,Video,Dev"
                ),
                PostEntity(
                    id = "p_know_4",
                    authorId = "usr_david_404",
                    authorName = "David Cadet",
                    authorUsername = "david.creative",
                    authorAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80",
                    authorIsFollowing = false,
                    type = PostType.KNOWLEDGE.name,
                    title = "Sistèm Design 2026: Tokens, Aksesibilite & M3",
                    content = "Tout metòd pou bati yon bibliyotèk konpozan M3 ki senkronize ant Figma ak kòd Jetpack Compose.",
                    mediaUrl = "https://images.unsplash.com/photo-1507238691740-187a5b1d37b8?auto=format&fit=crop&w=800&q=80",
                    thumbnailUrl = "https://images.unsplash.com/photo-1507238691740-187a5b1d37b8?auto=format&fit=crop&w=800&q=80",
                    durationMs = 0L,
                    viewsCount = 5300,
                    likesCount = 0,
                    commentsCount = 19,
                    isLiked = false,
                    isSaved = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 36,
                    priceUsd = 16.00,
                    isPurchased = false,
                    tags = "Design,UI/UX,Compose,Konesans"
                ),
                PostEntity(
                    id = "p_audio_2",
                    authorId = "usr_elena_303",
                    authorName = "Dr. Elena Paul",
                    authorUsername = "elena.mind",
                    authorAvatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=400&q=80",
                    authorIsFollowing = false,
                    type = PostType.AUDIO.name,
                    title = "Estrateji Negosyasyon & Kreye Sous Revni Dijital",
                    content = "Sesyon odyo 20 minit pou aprann kijan pou monetise konpetans dijital ou, fikse bon pri pou pwodwi yo, epi bati yon baz kliyan fidel.",
                    mediaUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                    thumbnailUrl = "https://images.unsplash.com/photo-1478737270239-2f02b77fc618?auto=format&fit=crop&w=800&q=80",
                    durationMs = 420000L,
                    viewsCount = 4100,
                    likesCount = 0,
                    commentsCount = 22,
                    isLiked = false,
                    isSaved = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 52,
                    priceUsd = 0.0,
                    isPurchased = true,
                    tags = "Biznis,Finans,Lidèchip,Audio,Konesans"
                )
            )
            dao.insertPosts(extraPosts)
        }

        // Ensure Image posts and fixed Audio URLs are always upserted even on upgraded installations
        if (dao.getPostById("p_image_1") == null) {
            val imageAndFixedAudioPosts = listOf(
                PostEntity(
                    id = "p_image_1",
                    authorId = "usr_sarah_102",
                    authorName = "Sarah Jean-Louis",
                    authorUsername = "sarah.tech",
                    authorAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                    authorIsFollowing = false,
                    type = PostType.IMAGE.name,
                    title = "Setup Studio & Achitekti Mobile 2026 nan Pòtoprens",
                    content = "Nouvo espas travay nou an pou devlope aplikasyon Android ak AI. Yon anviwònman pwòp ede ekip la livre kòd san defo chak semèn! #AndroidDev #Plaspam #Teknoloji",
                    mediaUrl = "https://images.unsplash.com/photo-1498050108023-c5249f4df085?auto=format&fit=crop&w=1080&q=80",
                    thumbnailUrl = "https://images.unsplash.com/photo-1498050108023-c5249f4df085?auto=format&fit=crop&w=1080&q=80",
                    durationMs = 0L,
                    viewsCount = 5420,
                    likesCount = 0,
                    commentsCount = 31,
                    isLiked = false,
                    isSaved = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 5,
                    priceUsd = 0.0,
                    isPurchased = true,
                    tags = "Teknoloji,Android,Setup,Kominote"
                ),
                PostEntity(
                    id = "p_image_2",
                    authorId = "usr_david_404",
                    authorName = "David Cadet",
                    authorUsername = "david.creative",
                    authorAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80",
                    authorIsFollowing = false,
                    type = PostType.IMAGE.name,
                    title = " Palèt Koulè & Glassmorphism pou Koòdone Mobil",
                    content = "Men apèsi sou sistèm koulè ak kontras nou itilize pou garanti lizibilite maksimòm sou tout ekran AMOLED ak LCD. Kisa nou panse de nouvo kat yo?",
                    mediaUrl = "https://images.unsplash.com/photo-1558655146-d09347e92766?auto=format&fit=crop&w=1080&q=80",
                    thumbnailUrl = "https://images.unsplash.com/photo-1558655146-d09347e92766?auto=format&fit=crop&w=1080&q=80",
                    durationMs = 0L,
                    viewsCount = 3890,
                    likesCount = 0,
                    commentsCount = 24,
                    isLiked = false,
                    isSaved = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 14,
                    priceUsd = 0.0,
                    isPurchased = true,
                    tags = "Design,UI/UX,Glassmorphism,Mobile"
                ),
                PostEntity(
                    id = "p_audio_1",
                    authorId = "usr_elena_303",
                    authorName = "Dr. Elena Paul",
                    authorUsername = "elena.mind",
                    authorAvatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=400&q=80",
                    authorIsFollowing = false,
                    type = PostType.AUDIO.name,
                    title = "Podcast Masterclass: Sikoloji & Desizyon nan Biznis",
                    content = "Yon sesyon audio 15 minit sou kijan lidè yo pran desizyon difisil anba presyon. Koute konsèy sa yo epi aplike yo nan workflow ou jodi a.",
                    mediaUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                    thumbnailUrl = "https://images.unsplash.com/photo-1590602847861-f357a9332bbc?auto=format&fit=crop&w=800&q=80",
                    durationMs = 372000L,
                    viewsCount = 3100,
                    likesCount = 0,
                    commentsCount = 14,
                    isLiked = false,
                    isSaved = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 24,
                    priceUsd = 0.0,
                    isPurchased = true,
                    tags = "Audio,Podcast,Lidèchip,Konesans"
                ),
                PostEntity(
                    id = "p_audio_2",
                    authorId = "usr_elena_303",
                    authorName = "Dr. Elena Paul",
                    authorUsername = "elena.mind",
                    authorAvatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=400&q=80",
                    authorIsFollowing = false,
                    type = PostType.AUDIO.name,
                    title = "Estrateji Negosyasyon & Kreye Sous Revni Dijital",
                    content = "Sesyon odyo 20 minit pou aprann kijan pou monetise konpetans dijital ou, fikse bon pri pou pwodwi yo, epi bati yon baz kliyan fidel.",
                    mediaUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                    thumbnailUrl = "https://images.unsplash.com/photo-1478737270239-2f02b77fc618?auto=format&fit=crop&w=800&q=80",
                    durationMs = 420000L,
                    viewsCount = 4100,
                    likesCount = 0,
                    commentsCount = 22,
                    isLiked = false,
                    isSaved = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 52,
                    priceUsd = 0.0,
                    isPurchased = true,
                    tags = "Biznis,Finans,Lidèchip,Audio,Konesans"
                )
            )
            dao.insertPosts(imageAndFixedAudioPosts)
        }

        val fanJean = User("u_fan_1", "jean.pierre", "Jean Pierre", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80", "Full Stack Developer")
        val fanNadia = User("u_fan_2", "nadia.d", "Nadia Denis", "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=200&q=80", "Mobile Product Designer", isVerified = true)
        val fanKyle = User("u_sup_3", "kyle.chen", "Kyle Chen", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=200&q=80", "AI Startup Founder")
        val fanChloe = User("u_sup_4", "chloe.v", "Chloé Valmont", "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=200&q=80", "UX Researcher")
        val fanOlivier = User("u_sup_1", "olivier.vip", "Olivier Laurent", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=200&q=80", "Tech Investor", isVerified = true)

        // Seed rich sample comments across all posts and statuses
        _commentsFlow.value = mapOf(
            "p_video_1" to listOf(
                Comment(
                    id = "c_1",
                    postId = "p_video_1",
                    author = fanJean,
                    text = "Ekselan eksplikasyon! Separasyon metadata card la ak player la fè lekti videyo a trè konfòtab. [3d:love_pink_crystal_heart_011] [3d:luxury_blue_diamond_cut_001]",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 45,
                    likesCount = 18,
                    reactions = mapOf("❤️" to 10, "🔥" to 6, "💡" to 2, "👏" to 0, "😂" to 0),
                    replies = listOf(
                        Comment(
                            id = "c_1_r1",
                            postId = "p_video_1",
                            author = User("usr_sarah_102", "sarah.tech", "Sarah Jean-Louis", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80", "Android Engineer", isVerified = true),
                            text = "Mèsi anpil Jean! Objektif la se te zewo kousinen ant Feed la ak Watch Mode.",
                            timestamp = System.currentTimeMillis() - 1000 * 60 * 30,
                            likesCount = 7,
                            parentCommentId = "c_1"
                        )
                    )
                ),
                Comment(
                    id = "c_2",
                    postId = "p_video_1",
                    author = fanNadia,
                    text = "Miniplayer anba adwat la vrèman pratik lè w ap kontinye defile kòmantè yo! [3d:emotions_heart_eyes_002]",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 20,
                    likesCount = 11,
                    reactions = mapOf("❤️" to 5, "🔥" to 4, "💡" to 2, "👏" to 0, "😂" to 0)
                )
            ),
            "p_know_1" to listOf(
                Comment(
                    id = "ck_1",
                    postId = "p_know_1",
                    author = fanOlivier,
                    text = "Chapit sou validasyon mache a nan 14 jou sove m plizyè mwa devlopman initil. Tout antreprenè dwe li gid sa a!",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 90,
                    likesCount = 29,
                    reactions = mapOf("❤️" to 12, "🔥" to 11, "💡" to 6, "👏" to 0, "😂" to 0)
                ),
                Comment(
                    id = "ck_2",
                    postId = "p_know_1",
                    author = fanKyle,
                    text = "Achitekti Kotlin + AI ki nan modil 2 a trè klè. Watermark dijital la mache san pwoblèm.",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 50,
                    likesCount = 14
                )
            ),
            "p_audio_1" to listOf(
                Comment(
                    id = "ca_1",
                    postId = "p_audio_1",
                    author = fanChloe,
                    text = "Mwen koute podcast sa a chak maten anvan m kòmanse sprint ekip la. Seksyon sou desizyon anba presyon an ekstraòdinè!",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 110,
                    likesCount = 19
                ),
                Comment(
                    id = "ca_2",
                    postId = "p_audio_1",
                    author = fanJean,
                    text = "Kalite son an klè anpil, e konsèy sikolojik yo pratik pou lidè teknik yo.",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 40,
                    likesCount = 9
                )
            ),
            "p_video_2" to listOf(
                Comment(
                    id = "cv2_1",
                    postId = "p_video_2",
                    author = fanNadia,
                    text = "Animasyon spring physics yo bay aplikasyon an yon santiman natif natal 120Hz. Bèl travay David!",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 180,
                    likesCount = 24
                )
            ),
            "p_know_2" to listOf(
                Comment(
                    id = "ck2_1",
                    postId = "p_know_2",
                    author = fanChloe,
                    text = "Gid UI/UX sa a montre egzakteman kijan pou respekte WCAG AAA ak glassmorphism modèn.",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 240,
                    likesCount = 16
                )
            ),
            "p_know_3" to listOf(
                Comment(
                    id = "ck3_1",
                    postId = "p_know_3",
                    author = fanKyle,
                    text = "Modèl prompt estriktire yo ede nou redwi latans API a pa 40%. Mèsi Marcus!",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 75,
                    likesCount = 21
                )
            ),
            "p_video_3" to listOf(
                Comment(
                    id = "cv3_1",
                    postId = "p_video_3",
                    author = fanJean,
                    text = "Entegrasyon streaming repons Gemini an nan Compose ak StateFlow mache tankou yon cham!",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60,
                    likesCount = 33
                ),
                Comment(
                    id = "cv3_2",
                    postId = "p_video_3",
                    author = fanOlivier,
                    text = "Demonstrasyon an dirèk la klè anpil. Kontinye pataje bèl kontni teknik konsa!",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 25,
                    likesCount = 15
                )
            ),
            "p_know_4" to listOf(
                Comment(
                    id = "ck4_1",
                    postId = "p_know_4",
                    author = fanNadia,
                    text = "Senkronizasyon Design Tokens ant Figma ak Compose sove ekip nou an plizyè èdtan chak semèn.",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 140,
                    likesCount = 12
                )
            ),
            "p_audio_2" to listOf(
                Comment(
                    id = "ca2_1",
                    postId = "p_audio_2",
                    author = fanOlivier,
                    text = "Estrateji pricing ki baze sou valè a se kle pou nenpòt kreyatè dijital ki vle viv de travay li.",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 200,
                    likesCount = 17
                )
            ),
            "p_image_1" to listOf(
                Comment(
                    id = "ci1_1",
                    postId = "p_image_1",
                    author = fanKyle,
                    text = "Setup la super pwòp! Kominote devlopè nan Pòtoprens ap fè gwo pa nan teknoloji modèn.",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 55,
                    likesCount = 22
                ),
                Comment(
                    id = "ci1_2",
                    postId = "p_image_1",
                    author = fanNadia,
                    text = "Limyè natirèl la ak dezyèm ekran vètikal la pafè pou li kòd Compose!",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 18,
                    likesCount = 14
                )
            ),
            "p_image_2" to listOf(
                Comment(
                    id = "ci2_1",
                    postId = "p_image_2",
                    author = fanChloe,
                    text = "Kontras la sou mòd klè ak mòd nwa vrèman balanse. Imaj la parèt klè san okenn koupe!",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 80,
                    likesCount = 19
                )
            ),
            "stat_1" to listOf(
                Comment(
                    id = "cs_1",
                    postId = "stat_1",
                    author = User(id = "u_1", username = "marc.dev", name = "Marc Antoine", avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150", bio = "Kotlin Dev"),
                    text = "Trè bèl pèspektiv! [3d:gestures_clapping_applause_005]",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 30,
                    likesCount = 8
                ),
                Comment(
                    id = "cs_2",
                    postId = "stat_1",
                    author = User(id = "u_2", username = "jessica.ui", name = "Jessica Pierre", avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=150", bio = "UI Engineer"),
                    text = "Mwen aprann anpil bagay nan konsèy sa a sou StateIn.",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 15,
                    likesCount = 5
                )
            ),
            "stat_2" to listOf(
                Comment(
                    id = "cs_3",
                    postId = "stat_2",
                    author = fanKyle,
                    text = "14 jou pou MVP se pi bon règ pou pa gaspiye tan ak bidjè!",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 10,
                    likesCount = 9
                )
            ),
            "stat_marie" to listOf(
                Comment(
                    id = "cs_marie_1",
                    postId = "stat_marie",
                    author = fanJean,
                    text = "Nou pa ka tann lansman Plaspam v2.0 a! Design lan nan yon lòt nivo.",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 12,
                    likesCount = 11
                )
            ),
            "stat_david" to listOf(
                Comment(
                    id = "cs_david_1",
                    postId = "stat_david",
                    author = fanNadia,
                    text = "Videyo estati a jwe san okenn latans, bravo David!",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 25,
                    likesCount = 14
                )
            )
        )

        // Seed initial sample conversations (merged with MockChatData so all conversations and unread badges are reactive)
        _conversationsFlow.value = com.plaspam.data.mock.MockChatData.getEffectiveConversations(
            listOf(
                Conversation(
                    id = "conv_sarah",
                    participant = User(
                        id = "usr_sarah_102",
                        username = "sarah.tech",
                        name = "Sarah Jean-Louis",
                        avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                        bio = "Android Engineer",
                        isVerified = true
                    ),
                    lastMessage = "Mèsi pou fidbak la sou videyo Watch Mode a! M ap poste kòd sous la byento.",
                    lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 8,
                    unreadCount = 1,
                    isOnline = true,
                    isPinned = true,
                    isVerified = true,
                    formattedTime = "12:50"
                ),
                Conversation(
                    id = "conv_marcus",
                    participant = User(
                        id = "usr_marcus_205",
                        username = "marcus.saas",
                        name = "Marcus Valéry",
                        avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
                        bio = "SaaS Creator",
                        isVerified = true
                    ),
                    lastMessage = "Bonjou Alex, èske w te resevwa watermark dijital sou pake konesans lan?",
                    lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 45,
                    unreadCount = 0,
                    isOnline = true,
                    isVerified = true,
                    formattedTime = "11:40"
                )
            )
        )

        // Seed comprehensive realistic messages for ALL conversations so every thread opens with full context
        val initialMessages = listOf(
            // conv_sarah
            MessageEntity(
                id = "m_1",
                conversationId = "conv_sarah",
                senderId = "usr_sarah_102",
                text = "Bonjou Alex! Mwen wè ou enterese nan achitekti videyo Gwow a.",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 30,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            MessageEntity(
                id = "m_2",
                conversationId = "conv_sarah",
                senderId = "usr_current_8921",
                text = "Wi Sarah! Watch Mode la vrèman pwòp, espesyalman fason player la retounen san entèripsyon.",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 25,
                status = MessageStatus.READ.name,
                isOutgoing = true
            ),
            MessageEntity(
                id = "m_3",
                conversationId = "conv_sarah",
                senderId = "usr_sarah_102",
                text = "Mèsi pou fidbak la sou videyo Watch Mode a! M ap poste kòd sous la byento.",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 15,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            MessageEntity(
                id = "m_4",
                conversationId = "conv_sarah",
                senderId = "usr_current_8921",
                text = "Super! M ap tann kòd sous la avèk enpasyans [3d:love_pink_crystal_heart_011]",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 10,
                status = MessageStatus.READ.name,
                isOutgoing = true
            ),
            MessageEntity(
                id = "m_5_3d",
                conversationId = "conv_sarah",
                senderId = "usr_sarah_102",
                text = "Heart Eyes 3D",
                mediaUrl = "file:///android_asset/emojis/emotions/heart_eyes_standard_002.png",
                mediaType = "EMOJI_3D",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 8,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            // conv_marcus
            MessageEntity(
                id = "m_marcus_1",
                conversationId = "conv_marcus",
                senderId = "usr_current_8921",
                text = "Salut Marcus! Mwen sot debloke Masterclass SaaS & AI ou a.",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 90,
                status = MessageStatus.READ.name,
                isOutgoing = true
            ),
            MessageEntity(
                id = "m_marcus_2",
                conversationId = "conv_marcus",
                senderId = "usr_marcus_205",
                text = "Bonjou Alex, èske w te resevwa watermark dijital sou pake konesans lan?",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 45,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            // conv_marie_love
            MessageEntity(
                id = "m_marie_1",
                conversationId = "conv_marie_love",
                senderId = "usr_current_8921",
                text = "Salut Marie! Kijan avansman nouvo design Plaspam la ye?",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 12,
                status = MessageStatus.READ.name,
                isOutgoing = true
            ),
            MessageEntity(
                id = "m_marie_2",
                conversationId = "conv_marie_love",
                senderId = "mock_marie_love",
                text = "M ap travay sou pwojè Plaspam lan [3d:luxury_blue_diamond_cut_001]",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 5,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            MessageEntity(
                id = "m_marie_3_3d",
                conversationId = "conv_marie_love",
                senderId = "mock_marie_love",
                text = "Pink Crystal Heart 3D",
                mediaUrl = "file:///android_asset/emojis/love/pink_crystal_heart_standard_011.png",
                mediaType = "EMOJI_3D",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 3,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            // conv_jhon_peterson
            MessageEntity(
                id = "m_jhon_1",
                conversationId = "conv_jhon_peterson",
                senderId = "usr_current_8921",
                text = "Jhon, voye dènye foto sesyon shooting nan Okap la pou mwen stp!",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 40,
                status = MessageStatus.READ.name,
                isOutgoing = true
            ),
            MessageEntity(
                id = "m_jhon_2",
                conversationId = "conv_jhon_peterson",
                senderId = "mock_jhon_peterson",
                text = "Men pi bèl piki nan sesyon foto Okap la an HD!",
                mediaUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1080&q=80",
                mediaType = "IMAGE",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 25,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            // conv_sophie_martin
            MessageEntity(
                id = "m_sophie_1",
                conversationId = "conv_sophie_martin",
                senderId = "mock_sophie_martin",
                text = "Èske n ap toujou fè reyinyon an jodi a?",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 65,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            MessageEntity(
                id = "m_sophie_2",
                conversationId = "conv_sophie_martin",
                senderId = "usr_current_8921",
                text = "Ok wi, n ap rankontre 3h a.",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60,
                status = MessageStatus.READ.name,
                isOutgoing = true
            ),
            // conv_team_plaspam
            MessageEntity(
                id = "m_team_1",
                conversationId = "conv_team_plaspam",
                senderId = "usr_sarah_102",
                text = "Sarah: Tout tès inite ak tès UI pou nouvo Watch Mode la pase 100%.",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 150,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            MessageEntity(
                id = "m_team_2",
                conversationId = "conv_team_plaspam",
                senderId = "usr_current_8921",
                text = "Super travay ekip! Verifye ke tout videyo vètikal ale sou Estati otomatikman.",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 135,
                status = MessageStatus.READ.name,
                isOutgoing = true
            ),
            MessageEntity(
                id = "m_team_3",
                conversationId = "conv_team_plaspam",
                senderId = "mock_david_tech",
                text = "David: Nouvo fonksyon an pare!",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 120,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            // conv_komite_dev
            MessageEntity(
                id = "m_komite_1",
                conversationId = "conv_komite_dev",
                senderId = "mock_komite_dev",
                text = "📄 Plan_Plaspam.pdf (2.4 MB) — Roadmap Achitekti & Sekirite v2.0",
                mediaUrl = "content://com.plaspam.documents/Plan_Plaspam.pdf",
                mediaType = "DOCUMENT",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 24,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            // conv_david_tech
            MessageEntity(
                id = "m_david_1",
                conversationId = "conv_david_tech",
                senderId = "mock_david_tech",
                text = "Gade dènye demonstrasyon animasyon Compose mwen sot anrejistre a!",
                mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                mediaType = "VIDEO",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 26,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            // conv_anita_charles
            MessageEntity(
                id = "m_anita_1",
                conversationId = "conv_anita_charles",
                senderId = "mock_anita_charles",
                text = "Alex, mèsi pou konsèy sou monetizasyon konesans lan.",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 49,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            MessageEntity(
                id = "m_anita_2",
                conversationId = "conv_anita_charles",
                senderId = "usr_current_8921",
                text = "Mèsi anpil 🙏 Kontinye bati bèl pwodwi pou kominote a!",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 48,
                status = MessageStatus.READ.name,
                isOutgoing = true
            ),
            // conv_support_plaspam
            MessageEntity(
                id = "m_support_1",
                conversationId = "conv_support_plaspam",
                senderId = "mock_support_plaspam",
                text = "Byenvini sou Sèvis Sipò Kliyan Plaspam 24/7! Kont ou verifye epi sekirize.",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 73,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            MessageEntity(
                id = "m_support_2",
                conversationId = "conv_support_plaspam",
                senderId = "mock_support_plaspam",
                text = "N ap ede w pou w pa pèdi kesyon.",
                mediaUrl = null,
                mediaType = null,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 72,
                status = MessageStatus.READ.name,
                isOutgoing = false
            ),
            // conv_christian
            MessageEntity(
                id = "m_christian_1",
                conversationId = "conv_christian",
                senderId = "mock_christian",
                text = "🎤 Mesaj vokal (0:45) — Maquette beat ofisyèl pou entwo podcast Gwow la",
                mediaUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                mediaType = "AUDIO",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 96,
                status = MessageStatus.READ.name,
                isOutgoing = false
            )
        )
        for (msg in initialMessages) {
            dao.insertMessage(msg)
        }

        // Seed initial notifications
        val initialNotifications = listOf(
            NotificationEntity(
                id = "notif_1",
                title = "Nouvo kòmantè",
                message = "Sarah Jean-Louis te kòmante sou post konesans ou a.",
                type = NotificationType.COMMENT.name,
                targetId = "p_video_1",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 25,
                isRead = false
            ),
            NotificationEntity(
                id = "notif_2",
                title = "Nouvo Like",
                message = "Marcus Valéry renmen videyo Compose Watch Mode ou a.",
                type = NotificationType.LIKE.name,
                targetId = "p_video_1",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60,
                isRead = false
            ),
            NotificationEntity(
                id = "notif_3",
                title = "Nouvo abònman",
                message = "Dr. Elena Paul kòmanse swiv ou sou Gwow.",
                type = NotificationType.FOLLOW.name,
                targetId = "usr_elena_303",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 120,
                isRead = true
            )
        )
        for (notif in initialNotifications) {
            dao.insertNotification(notif)
        }
    }

    // Reactive Stream of Posts (Intelligently ranked according to user preferences & learned category affinities)
    val postsFlow: Flow<List<Post>> = combine(
        dao.getAllPosts(),
        dao.getAllSavedPosts(),
        dao.getAllPurchases(),
        _userAffinities,
        currentUser
    ) { postEntities, savedEntities, purchaseEntities, affinities, user ->
        val savedIds = savedEntities.map { it.postId }.toSet()
        val purchasedMap = purchaseEntities.associate { it.knowledgeId to it.watermarkId }

        val rawPosts = postEntities.map { entity ->
            val isSaved = savedIds.contains(entity.id) || entity.isSaved
            val isPurchased = entity.isPurchased || purchasedMap.containsKey(entity.id)
            val knowledge = knowledgeDetailsMap[entity.id]
            val knowledgeWithWatermark = if (isPurchased && knowledge != null) {
                knowledge.copy(buyerWatermarkId = purchasedMap[entity.id] ?: "GWOW-LIC-${user.id.takeLast(4)}")
            } else {
                knowledge
            }

            val postType = try { PostType.valueOf(entity.type) } catch (e: Exception) { PostType.TEXT }
            val tagsList = entity.tags.split(",")
                .map { it.trim().removePrefix("#") }
                .filter { it.isNotEmpty() }
                .map { tag ->
                    when {
                        tag.equals("Gwow", ignoreCase = true) -> "Plaspam"
                        tag.equals("GwowStudio", ignoreCase = true) -> "PlaspamStudio"
                        tag.equals("GwowLive", ignoreCase = true) -> "PlaspamLive"
                        tag.equals("KominoteGwow", ignoreCase = true) -> "KominotePlaspam"
                        else -> tag
                    }
                }
                .distinct()

            Post(
                id = entity.id,
                author = User(
                    id = entity.authorId,
                    username = entity.authorUsername,
                    name = entity.authorName,
                    avatarUrl = entity.authorAvatarUrl,
                    bio = "",
                    isFollowing = entity.authorIsFollowing
                ),
                type = postType,
                title = entity.title,
                content = entity.content,
                mediaUrl = entity.mediaUrl,
                thumbnailUrl = entity.thumbnailUrl,
                durationMs = when {
                    entity.id == "p_video_1" || entity.mediaUrl.contains("BigBuckBunny", ignoreCase = true) -> 15000L
                    entity.id == "p_video_2" || entity.mediaUrl.contains("ElephantsDream", ignoreCase = true) -> 18000L
                    entity.id == "p_video_3" || entity.mediaUrl.contains("ForBiggerBlazes", ignoreCase = true) -> 12000L
                    else -> entity.durationMs
                },
                viewsCount = entity.viewsCount,
                likesCount = entity.likesCount,
                commentsCount = entity.commentsCount,
                isLiked = entity.isLiked,
                isSaved = isSaved,
                timestamp = entity.timestamp,
                priceUsd = entity.priceUsd,
                isPurchased = isPurchased,
                knowledgeDetails = knowledgeWithWatermark,
                tags = tagsList
            )
        }

        // Keep stable chronological ordering so liking/saving/commenting updates PostCard in-place without jumping
        rawPosts.sortedByDescending { it.timestamp }
    }

    private fun adjustAffinities(
        tags: List<String>,
        type: String,
        authorId: String,
        tagBoost: Float,
        typeBoost: Float,
        authorBoost: Float
    ) {
        val current = _userAffinities.value
        val newTagWeights = current.tagWeights.toMutableMap()
        tags.forEach { tag ->
            val key = tag.lowercase().trim()
            if (key.isNotEmpty()) {
                val existing = newTagWeights[key] ?: 0f
                newTagWeights[key] = (existing + tagBoost).coerceAtLeast(0f)
            }
        }

        val newTypeWeights = current.typeWeights.toMutableMap()
        val existingType = newTypeWeights[type] ?: 0f
        newTypeWeights[type] = (existingType + typeBoost).coerceAtLeast(0f)

        val newAuthorWeights = current.authorWeights.toMutableMap()
        val existingAuthor = newAuthorWeights[authorId] ?: 0f
        newAuthorWeights[authorId] = (existingAuthor + authorBoost).coerceAtLeast(0f)

        _userAffinities.value = UserAffinities(
            tagWeights = newTagWeights,
            typeWeights = newTypeWeights,
            authorWeights = newAuthorWeights
        )
    }

    suspend fun recordInteraction(postId: String, boost: Float = 2.5f) {
        val post = dao.getPostById(postId) ?: return
        adjustAffinities(
            tags = post.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
            type = post.type,
            authorId = post.authorId,
            tagBoost = boost,
            typeBoost = boost * 0.8f,
            authorBoost = boost * 0.6f
        )
    }

    suspend fun toggleLike(postId: String, currentLiked: Boolean, currentCount: Int) {
        val newLiked = !currentLiked
        val newCount = if (newLiked) currentCount + 1 else (currentCount - 1).coerceAtLeast(0)
        dao.updateLikeStatus(postId, newLiked, newCount)

        val post = dao.getPostById(postId)
        if (post != null) {
            val multiplier = if (newLiked) 1.0f else -1.0f
            adjustAffinities(
                tags = post.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                type = post.type,
                authorId = post.authorId,
                tagBoost = 4.0f * multiplier,
                typeBoost = 3.0f * multiplier,
                authorBoost = 2.5f * multiplier
            )
        }

        if (newLiked) {
            // Trigger notification
            dao.insertNotification(
                NotificationEntity(
                    id = uniqueId("notif_like"),
                    title = "Nouvo Like",
                    message = "Ou renmen kontni sa a sou Gwow.",
                    type = NotificationType.LIKE.name,
                    targetId = postId,
                    timestamp = System.currentTimeMillis(),
                    isRead = false
                )
            )
        }
    }

    suspend fun toggleSave(postId: String, currentSaved: Boolean) {
        val newSaved = !currentSaved
        dao.updateSavedStatus(postId, newSaved)
        if (newSaved) {
            dao.savePostBookmark(SavedPostEntity(postId))
        } else {
            dao.removePostBookmark(postId)
        }

        val post = dao.getPostById(postId)
        if (post != null) {
            val multiplier = if (newSaved) 1.0f else -1.0f
            adjustAffinities(
                tags = post.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                type = post.type,
                authorId = post.authorId,
                tagBoost = 5.0f * multiplier,
                typeBoost = 4.0f * multiplier,
                authorBoost = 3.0f * multiplier
            )
        }
    }

    suspend fun toggleFollowAuthor(authorId: String, currentFollowing: Boolean) {
        val newFollowing = !currentFollowing
        dao.updateAuthorFollowing(authorId, newFollowing)

        _liveSessionsFlow.value = _liveSessionsFlow.value.map { session ->
            if (session.host.id == authorId) {
                val delta = if (newFollowing) 1 else -1
                session.copy(
                    host = session.host.copy(
                        isFollowing = newFollowing,
                        followersCount = (session.host.followersCount + delta).coerceAtLeast(0)
                    )
                )
            } else {
                session
            }
        }

        val multiplier = if (newFollowing) 1.0f else -1.0f
        val current = _userAffinities.value
        val newAuthorWeights = current.authorWeights.toMutableMap()
        val existing = newAuthorWeights[authorId] ?: 0f
        newAuthorWeights[authorId] = (existing + 5.0f * multiplier).coerceAtLeast(0f)
        _userAffinities.value = current.copy(authorWeights = newAuthorWeights)
    }

    suspend fun purchaseKnowledge(post: Post): Boolean {
        // Generate digital automatic watermark with user identifier
        val watermark = "GWOW-LIC-${currentUser.value.id.takeLast(4)}-${System.currentTimeMillis() % 10000}"
        dao.recordPurchase(PurchasedKnowledgeEntity(post.id, watermark))
        dao.markPostPurchased(post.id)

        adjustAffinities(
            tags = post.tags,
            type = post.type.name,
            authorId = post.author.id,
            tagBoost = 8.0f,
            typeBoost = 6.0f,
            authorBoost = 5.0f
        )

        // Add real notification
        dao.insertNotification(
            NotificationEntity(
                id = uniqueId("notif_pur"),
                title = "Kontni Konesans Debloke!",
                message = "Ou debloke avèk siksè '${post.title}'. Watermark ou se: $watermark.",
                type = NotificationType.PURCHASE.name,
                targetId = post.id,
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
        )
        return true
    }

    suspend fun addComment(postId: String, text: String, parentCommentId: String? = null) {
        if (text.isBlank()) return
        val currentList = _commentsFlow.value[postId] ?: emptyList()
        val newComment = Comment(
            id = uniqueId("c"),
            postId = postId,
            author = currentUser.value,
            text = text.trim(),
            timestamp = System.currentTimeMillis(),
            likesCount = 0,
            parentCommentId = parentCommentId
        )
        if (parentCommentId != null) {
            val updatedList = addReplyRecursive(currentList, parentCommentId, newComment)
            _commentsFlow.value = _commentsFlow.value.toMutableMap().apply {
                put(postId, updatedList)
            }
        } else {
            _commentsFlow.value = _commentsFlow.value.toMutableMap().apply {
                put(postId, listOf(newComment) + currentList)
            }
        }

        val post = dao.getPostById(postId)
        if (post != null) {
            dao.incrementCommentsCount(postId)
            adjustAffinities(
                tags = post.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                type = post.type,
                authorId = post.authorId,
                tagBoost = 3.0f,
                typeBoost = 2.0f,
                authorBoost = 2.0f
            )
            dao.insertNotification(
                NotificationEntity(
                    id = uniqueId("notif_comment"),
                    title = "Nouvo Kòmantè sou Kontni",
                    message = "Nouvo kòmantè sou piblikasyon w lan: \"${text.take(30)}\"",
                    type = NotificationType.COMMENT.name,
                    targetId = postId,
                    timestamp = System.currentTimeMillis(),
                    isRead = false
                )
            )
        }
    }

    private fun addReplyRecursive(comments: List<Comment>, parentId: String, newReply: Comment): List<Comment> {
        return comments.map { comment ->
            if (comment.id == parentId) {
                comment.copy(replies = comment.replies + newReply)
            } else {
                comment.copy(replies = addReplyRecursive(comment.replies, parentId, newReply))
            }
        }
    }

    fun likeComment(postId: String, commentId: String) {
        val currentList = _commentsFlow.value[postId] ?: emptyList()
        val updatedList = updateCommentLikeRecursive(currentList, commentId)
        _commentsFlow.value = _commentsFlow.value.toMutableMap().apply {
            put(postId, updatedList)
        }
    }

    private fun updateCommentLikeRecursive(comments: List<Comment>, commentId: String): List<Comment> {
        return comments.map { comment ->
            if (comment.id == commentId) {
                val newIsLiked = !comment.isLiked
                val newReactions = comment.reactions.toMutableMap()
                if (newIsLiked) {
                    newReactions["❤️"] = (newReactions["❤️"] ?: 0) + 1
                } else {
                    newReactions["❤️"] = maxOf(0, (newReactions["❤️"] ?: 1) - 1)
                }
                comment.copy(
                    isLiked = newIsLiked,
                    userReaction = if (newIsLiked) "❤️" else if (comment.userReaction == "❤️") null else comment.userReaction,
                    latestReaction = if (newIsLiked) "❤️" else newReactions.filter { it.value > 0 }.keys.lastOrNull(),
                    reactions = newReactions,
                    likesCount = if (newIsLiked) comment.likesCount + 1 else maxOf(0, comment.likesCount - 1)
                )
            } else {
                comment.copy(replies = updateCommentLikeRecursive(comment.replies, commentId))
            }
        }
    }

    fun reactToComment(postId: String, commentId: String, reaction: String) {
        val currentList = _commentsFlow.value[postId] ?: emptyList()
        val updatedList = updateCommentReactionRecursive(currentList, commentId, reaction)
        _commentsFlow.value = _commentsFlow.value.toMutableMap().apply {
            put(postId, updatedList)
        }
    }

    private fun updateCommentReactionRecursive(comments: List<Comment>, commentId: String, reaction: String): List<Comment> {
        return comments.map { comment ->
            if (comment.id == commentId) {
                val currentReactions = comment.reactions.toMutableMap()
                val currentUserReaction = comment.userReaction
                
                if (currentUserReaction == reaction) {
                    currentReactions[reaction] = maxOf(0, (currentReactions[reaction] ?: 1) - 1)
                    val remainingLatest = currentReactions.filter { it.value > 0 }.keys.lastOrNull()
                    comment.copy(
                        reactions = currentReactions,
                        userReaction = null,
                        latestReaction = remainingLatest,
                        likesCount = maxOf(0, comment.likesCount - 1),
                        isLiked = false
                    )
                } else {
                    if (currentUserReaction != null) {
                        currentReactions[currentUserReaction] = maxOf(0, (currentReactions[currentUserReaction] ?: 1) - 1)
                    }
                    currentReactions[reaction] = (currentReactions[reaction] ?: 0) + 1
                    val newIsLiked = reaction == "❤️"
                    comment.copy(
                        reactions = currentReactions,
                        userReaction = reaction,
                        latestReaction = reaction,
                        isLiked = newIsLiked,
                        likesCount = comment.likesCount + if (currentUserReaction == null) 1 else 0
                    )
                }
            } else {
                comment.copy(replies = updateCommentReactionRecursive(comment.replies, commentId, reaction))
            }
        }
    }

    suspend fun createKnowledgePost(
        title: String,
        content: String,
        priceUsd: Double,
        resourceType: String,
        tags: List<String>,
        mediaUrl: String = ""
    ) {
        val id = uniqueId("p_know")
        val knowledge = KnowledgeContent(
            id = id,
            title = title,
            summary = content.take(150),
            fullGuide = content,
            resourceType = resourceType,
            modules = listOf(
                KnowledgeModule("Modil 1: Prensip kle", "15 min", content.take(300)),
                KnowledgeModule("Modil 2: Aplikasyon pratik", "25 min", "Estrateji ak zouti rekòmande")
            )
        )
        knowledgeDetailsMap[id] = knowledge

        val newPost = PostEntity(
            id = id,
            authorId = currentUser.value.id,
            authorName = currentUser.value.name,
            authorUsername = currentUser.value.username,
            authorAvatarUrl = currentUser.value.avatarUrl,
            authorIsFollowing = false,
            type = PostType.KNOWLEDGE.name,
            title = title,
            content = content,
            mediaUrl = mediaUrl.ifBlank { "https://images.unsplash.com/photo-1434030216411-0b793f4b4173?auto=format&fit=crop&w=800&q=80" },
            thumbnailUrl = mediaUrl.ifBlank { "https://images.unsplash.com/photo-1434030216411-0b793f4b4173?auto=format&fit=crop&w=800&q=80" },
            durationMs = 0L,
            viewsCount = 1,
            likesCount = 0,
            commentsCount = 0,
            isLiked = false,
            isSaved = false,
            timestamp = System.currentTimeMillis(),
            priceUsd = priceUsd,
            isPurchased = true, // Author has access
            tags = tags.joinToString(",")
        )
        dao.insertPost(newPost)
    }

    private fun resolveVideoDurationAndThumbnail(
        postId: String,
        rawMediaUrl: String,
        customThumbnailUrl: String = ""
    ): Pair<Long, String> {
        val strippedMediaUrl = com.plaspam.ui.components.VideoThumbnailGenerator.stripCustomThumbnailFromMediaUrl(rawMediaUrl)
        val cleanUriStr = strippedMediaUrl.substringBefore("#")
        var trimmedDurationMs = 0L
        if (strippedMediaUrl.contains("#t=")) {
            val fragment = strippedMediaUrl.substringAfter("#t=").substringBefore("&")
            val parts = fragment.split(",")
            if (parts.size >= 2) {
                val startVal = parts[0].toDoubleOrNull() ?: 0.0
                val endVal = parts[1].toDoubleOrNull() ?: 0.0
                if (endVal > startVal) {
                    // Support both seconds (e.g. #t=0,10) and milliseconds (if > 1000)
                    val diff = endVal - startVal
                    trimmedDurationMs = if (endVal > 1000.0) diff.toLong() else (diff * 1000.0).toLong()
                }
            }
        }

        var metadataDurationMs = 0L
        if (cleanUriStr.isNotBlank()) {
            var retriever: android.media.MediaMetadataRetriever? = null
            try {
                val uri = android.net.Uri.parse(cleanUriStr)
                retriever = android.media.MediaMetadataRetriever()
                when {
                    cleanUriStr.startsWith("file://") -> {
                        val path = uri.path
                        if (!path.isNullOrBlank() && java.io.File(path).exists()) {
                            retriever.setDataSource(path)
                        } else {
                            retriever.setDataSource(context, uri)
                        }
                    }
                    cleanUriStr.startsWith("content://") || cleanUriStr.startsWith("android.resource://") -> {
                        retriever.setDataSource(context, uri)
                    }
                    cleanUriStr.startsWith("http://") || cleanUriStr.startsWith("https://") -> {
                        retriever.setDataSource(cleanUriStr, HashMap())
                    }
                    else -> {
                        retriever.setDataSource(context, uri)
                    }
                }
                metadataDurationMs = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            } catch (_: Exception) {
            } finally {
                runCatching { retriever?.release() }
            }
        }

        val finalDurationMs = when {
            trimmedDurationMs > 0L && metadataDurationMs > 0L -> minOf(trimmedDurationMs, metadataDurationMs)
            trimmedDurationMs > 0L -> trimmedDurationMs
            metadataDurationMs > 0L -> metadataDurationMs
            else -> 10_000L
        }

        val finalThumb = com.plaspam.ui.components.VideoThumbnailGenerator.resolveOrGenerateVideoThumbnailUri(
            context = context,
            rawVideoUrl = rawMediaUrl,
            customThumbnailUrl = customThumbnailUrl,
            postId = postId
        )
        return finalDurationMs to finalThumb
    }

    suspend fun createGeneralPost(
        title: String,
        content: String,
        mediaUrl: String,
        type: PostType,
        tags: List<String>,
        priceUsd: Double = 0.0,
        customThumbnailUrl: String = ""
    ): String {
        val id = uniqueId("p_gen")
        val embeddedCustomThumb = customThumbnailUrl.ifBlank {
            com.plaspam.ui.components.VideoThumbnailGenerator.parseCustomThumbnailFromMediaUrl(mediaUrl)
        }
        val cleanMediaUrl = com.plaspam.ui.components.VideoThumbnailGenerator.stripCustomThumbnailFromMediaUrl(mediaUrl)
        var persistedMediaUrl = cleanMediaUrl
        val basePart = cleanMediaUrl.substringBefore("#")
        val fragmentPart = if (cleanMediaUrl.contains("#")) "#" + cleanMediaUrl.substringAfter("#") else ""
        if (basePart.startsWith("content://")) {
            try {
                val ext = when (type) {
                    PostType.VIDEO -> "mp4"
                    PostType.AUDIO -> "m4a"
                    else -> "jpg"
                }
                val destFile = java.io.File(context.filesDir, "post_media_$id.$ext")
                context.contentResolver.openInputStream(android.net.Uri.parse(basePart))?.use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                if (destFile.exists() && destFile.length() > 0L) {
                    persistedMediaUrl = android.net.Uri.fromFile(destFile).toString() + fragmentPart
                }
            } catch (_: Exception) {
            }
        }

        var persistedCustomThumb = embeddedCustomThumb
        if (embeddedCustomThumb.startsWith("content://")) {
            try {
                val destThumbFile = java.io.File(context.filesDir, "post_cover_$id.jpg")
                context.contentResolver.openInputStream(android.net.Uri.parse(embeddedCustomThumb))?.use { input ->
                    destThumbFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                if (destThumbFile.exists() && destThumbFile.length() > 0L) {
                    persistedCustomThumb = android.net.Uri.fromFile(destThumbFile).toString()
                }
            } catch (_: Exception) {
            }
        }

        val (resolvedDurationMs, resolvedVideoThumb) = when (type) {
            PostType.VIDEO -> resolveVideoDurationAndThumbnail(id, persistedMediaUrl, persistedCustomThumb)
            PostType.AUDIO -> 180_000L to persistedCustomThumb
            else -> 0L to ""
        }

        val effectiveThumbnail = when (type) {
            PostType.VIDEO -> resolvedVideoThumb
            PostType.AUDIO -> persistedCustomThumb
            PostType.IMAGE -> persistedMediaUrl.substringBefore("#")
            else -> ""
        }
        val newPost = PostEntity(
            id = id,
            authorId = currentUser.value.id,
            authorName = currentUser.value.name,
            authorUsername = currentUser.value.username,
            authorAvatarUrl = currentUser.value.avatarUrl,
            authorIsFollowing = false,
            type = type.name,
            title = title,
            content = content,
            mediaUrl = persistedMediaUrl,
            thumbnailUrl = effectiveThumbnail,
            durationMs = resolvedDurationMs,
            viewsCount = 1,
            likesCount = 0,
            commentsCount = 0,
            isLiked = false,
            isSaved = false,
            timestamp = System.currentTimeMillis(),
            priceUsd = priceUsd,
            isPurchased = true,
            tags = tags.joinToString(",")
        )
        dao.insertPost(newPost)
        return id
    }

    suspend fun updatePost(postId: String, title: String, content: String) {
        dao.updatePostContent(postId, title, content)
    }

    suspend fun updatePostAdvanced(
        postId: String,
        title: String,
        content: String,
        thumbnailUrl: String,
        priceUsd: Double,
        tags: List<String>
    ) {
        dao.updatePostFull(postId, title, content, thumbnailUrl, priceUsd, tags.joinToString(","))
    }

    suspend fun deletePost(postId: String) {
        dao.deletePostById(postId)
        dao.removePostBookmark(postId)
    }

    // Messages
    fun getMessages(conversationId: String): Flow<List<Message>> {
        return dao.getMessagesForConversation(conversationId).map { entities ->
            entities.map { entity ->
                Message(
                    id = entity.id,
                    conversationId = entity.conversationId,
                    senderId = entity.senderId,
                    text = entity.text,
                    mediaUrl = entity.mediaUrl,
                    mediaType = entity.mediaType,
                    timestamp = entity.timestamp,
                    status = try { MessageStatus.valueOf(entity.status) } catch (e: Exception) { MessageStatus.SENT },
                    isOutgoing = entity.isOutgoing
                )
            }
        }
    }

    suspend fun sendMessage(
        conversationId: String,
        text: String,
        mediaUrl: String? = null,
        mediaType: String? = null,
        isOutgoing: Boolean = true
    ) {
        val msgId = uniqueId("msg")
        val initialMsg = MessageEntity(
            id = msgId,
            conversationId = conversationId,
            senderId = if (isOutgoing) currentUser.value.id else "usr_partner_$conversationId",
            text = text,
            mediaUrl = mediaUrl,
            mediaType = mediaType,
            timestamp = System.currentTimeMillis(),
            status = if (isOutgoing) MessageStatus.SENDING.name else MessageStatus.READ.name,
            isOutgoing = isOutgoing
        )
        dao.insertMessage(initialMsg)

        val previewType = when (mediaType) {
            "IMAGE" -> MessagePreviewType.PHOTO
            "VIDEO" -> MessagePreviewType.VIDEO
            "DOCUMENT" -> MessagePreviewType.DOCUMENT
            "AUDIO" -> MessagePreviewType.VOICE
            "LOCATION" -> MessagePreviewType.LOCATION
            "CONTACT" -> MessagePreviewType.CONTACT
            else -> MessagePreviewType.TEXT
        }
        val strippedReplyText = if (text.startsWith("[reply_media:") && text.contains("]")) {
            text.substringAfter("]")
        } else {
            text
        }
        val cleanPreviewText = when (mediaType) {
            "DOCUMENT" -> strippedReplyText.substringBefore("|")
            "LOCATION" -> "📍 " + strippedReplyText.substringBefore("|")
            "CONTACT" -> "👤 " + strippedReplyText.substringBefore("|")
            else -> strippedReplyText
        }

        if (isOutgoing) {
            updateConversationLastMessage(
                conversationId = conversationId,
                lastMessage = cleanPreviewText,
                status = MessageStatus.SENDING,
                isOutgoing = true,
                messageType = previewType
            )
            val isOnline = isPartnerOnline(conversationId)
            // Real-time Read Receipts Progression:
            // 1. Initial transmission to network / server: SENDING -> SENT (1 single check mark ✓)
            coroutineScope.launch {
                delay(300)
                dao.updateMessageStatus(msgId, MessageStatus.SENT.name)
                updateConversationStatus(conversationId, MessageStatus.SENT)

                if (isOnline) {
                    // 2. If recipient is connected / online: delivered to recipient's device -> DELIVERED (2 grey check marks ✓✓)
                    delay(500)
                    dao.updateMessageStatus(msgId, MessageStatus.DELIVERED.name)
                    updateConversationStatus(conversationId, MessageStatus.DELIVERED)

                    // 3. When recipient opens the chat and reads the message in real-time -> READ (2 vibrant blue check marks ✓✓)
                    delay(2200)
                    if (isPartnerOnline(conversationId)) {
                        dao.updateMessageStatus(msgId, MessageStatus.READ.name)
                        updateConversationStatus(conversationId, MessageStatus.READ)
                        com.plaspam.data.local.ChatDraftLocalStore.recordRecipientReadTimestamp(context, conversationId)
                    }
                } else {
                    // Recipient is OFFLINE: message stays strictly as MessageStatus.SENT (yon sèl ba ✓) until recipient comes online!
                }
            }
        } else {
            // Recipient replied, which means all previous outgoing messages were seen by the recipient
            dao.updateOutgoingMessagesStatusForConversation(conversationId, MessageStatus.READ.name)
            updateConversationLastMessage(
                conversationId = conversationId,
                lastMessage = cleanPreviewText,
                status = MessageStatus.READ,
                isOutgoing = false,
                messageType = previewType
            )
        }
    }

    /**
     * Checks whether the conversation partner is currently connected/online.
     */
    fun isPartnerOnline(conversationId: String): Boolean {
        val inMemory = _conversationsFlow.value.find { it.id == conversationId }?.isOnline
        return com.plaspam.data.local.ChatDraftLocalStore.getConversationOnlineStatus(
            context = context,
            conversationId = conversationId,
            defaultOnline = inMemory ?: false
        )
    }

    /**
     * Updates the partner's online presence in real time.
     * When partner transitions from offline to online:
     * All messages in SENT (1 bar ✓) automatically transition in real-time to DELIVERED (2 grey bars ✓✓).
     */
    suspend fun setPartnerOnlineStatus(conversationId: String, isOnline: Boolean) {
        com.plaspam.data.local.ChatDraftLocalStore.setConversationOnlineStatus(context, conversationId, isOnline)
        _conversationsFlow.value = _conversationsFlow.value.map { conv ->
            if (conv.id == conversationId) {
                conv.copy(isOnline = isOnline)
            } else {
                conv
            }
        }
        if (isOnline) {
            // Transition all pending SENT messages to DELIVERED (2 grey bars ✓✓)
            dao.updateOutgoingMessageStatusByCurrent(conversationId, MessageStatus.SENT.name, MessageStatus.DELIVERED.name)
            val currentConv = _conversationsFlow.value.find { it.id == conversationId }
            if (currentConv != null && currentConv.isLastMessageOutgoing && currentConv.lastMessageStatus == MessageStatus.SENT) {
                updateConversationStatus(conversationId, MessageStatus.DELIVERED)
            }
        }
    }

    /**
     * Called in real-time when the recipient opens the chat and reads unread outgoing messages.
     * Transitions all pending SENT and DELIVERED outgoing messages to READ (2 blue/cyan bars ✓✓).
     */
    suspend fun markConversationReadByRecipient(conversationId: String) {
        com.plaspam.data.local.ChatDraftLocalStore.recordRecipientReadTimestamp(context, conversationId)
        dao.updateOutgoingMessagesStatusForConversation(conversationId, MessageStatus.READ.name)
        updateConversationStatus(conversationId, MessageStatus.READ)
    }

    suspend fun markConversationAsRead(conversationId: String) {
        com.plaspam.data.mock.MockChatData.markConversationRead(conversationId)
        dao.markAllConversationMessagesStatus(conversationId, MessageStatus.READ.name)
        val currentList = com.plaspam.data.mock.MockChatData.getEffectiveConversations(_conversationsFlow.value)
        _conversationsFlow.value = currentList.map { conv ->
            if (conv.id == conversationId) {
                conv.copy(
                    unreadCount = 0,
                    lastMessageStatus = if (conv.isLastMessageOutgoing) MessageStatus.READ else conv.lastMessageStatus
                )
            } else {
                conv
            }
        }
    }

    fun ensureDirectConversation(user: User, initialLastMessage: String = ""): Conversation {
        val currentList = com.plaspam.data.mock.MockChatData.getEffectiveConversations(_conversationsFlow.value)
        val cleanName = user.name.trim()
        val existing = currentList.find { conv ->
            !conv.isGroup && (
                conv.participant.id == user.id ||
                conv.id == "conv_${user.id}" ||
                (cleanName.isNotBlank() && conv.participant.name.equals(cleanName, ignoreCase = true))
            )
        }
        if (existing != null) {
            val updatedParticipant = if (user.avatarUrl.isNotBlank() && existing.participant.avatarUrl.isBlank()) {
                existing.participant.copy(avatarUrl = user.avatarUrl)
            } else {
                existing.participant
            }
            val resolved = if (updatedParticipant != existing.participant) {
                existing.copy(participant = updatedParticipant)
            } else {
                existing
            }
            if (resolved != existing || _conversationsFlow.value.none { it.id == resolved.id }) {
                val baseList = _conversationsFlow.value.ifEmpty { currentList }
                _conversationsFlow.value = listOf(resolved) + baseList.filterNot { it.id == resolved.id }
            }
            return resolved
        }

        val newConvId = if (user.id.startsWith("conv_")) user.id else "conv_${user.id}"
        val newConv = Conversation(
            id = newConvId,
            participant = user,
            lastMessage = initialLastMessage.ifBlank { "Kòmanse yon konvèsasyon ak ${user.name}" },
            lastTimestamp = System.currentTimeMillis(),
            unreadCount = 0,
            isOnline = true,
            isVerified = user.isVerified,
            formattedTime = "kounye a"
        )
        val baseList = _conversationsFlow.value.ifEmpty { currentList }
        _conversationsFlow.value = listOf(newConv) + baseList.filterNot { it.id == newConv.id }
        return newConv
    }

    private fun updateConversationLastMessage(
        conversationId: String,
        lastMessage: String,
        status: MessageStatus,
        isOutgoing: Boolean,
        messageType: MessagePreviewType = MessagePreviewType.TEXT
    ) {
        _conversationsFlow.value = _conversationsFlow.value.map { conv ->
            if (conv.id == conversationId) {
                conv.copy(
                    lastMessage = lastMessage,
                    lastTimestamp = System.currentTimeMillis(),
                    unreadCount = 0,
                    lastMessageStatus = status,
                    isLastMessageOutgoing = isOutgoing,
                    formattedTime = "kounye a",
                    messageType = messageType
                )
            } else {
                conv
            }
        }
    }

    private fun updateConversationStatus(conversationId: String, status: MessageStatus) {
        _conversationsFlow.value = _conversationsFlow.value.map { conv ->
            if (conv.id == conversationId && conv.isLastMessageOutgoing) {
                conv.copy(lastMessageStatus = status)
            } else {
                conv
            }
        }
    }

    suspend fun retryMessage(messageId: String, conversationId: String = "") {
        dao.updateMessageStatus(messageId, MessageStatus.SENDING.name)
        delay(300)
        dao.updateMessageStatus(messageId, MessageStatus.SENT.name)
        val isOnline = if (conversationId.isNotBlank()) isPartnerOnline(conversationId) else true
        if (isOnline) {
            delay(500)
            dao.updateMessageStatus(messageId, MessageStatus.DELIVERED.name)
            delay(1800)
            dao.updateMessageStatus(messageId, MessageStatus.READ.name)
        }
    }

    // Notifications
    val notificationsFlow: Flow<List<NotificationItem>> = dao.getAllNotifications().map { entities ->
        entities.map { entity ->
            NotificationItem(
                id = entity.id,
                title = entity.title,
                message = entity.message,
                type = try { NotificationType.valueOf(entity.type) } catch (e: Exception) { NotificationType.MESSAGE },
                targetId = entity.targetId,
                timestamp = entity.timestamp,
                isRead = entity.isRead
            )
        }
    }

    suspend fun markNotificationRead(id: String) {
        dao.markNotificationRead(id)
    }

    suspend fun notifyPayoutProcessed(methodDetails: String) {
        dao.insertNotification(
            NotificationEntity(
                id = uniqueId("notif_payout"),
                title = "Vèsman Pwosese Ak Siksè",
                message = "Demann vèsman lajan w lan nan $methodDetails trete ak siksè. Lajan an nan wout!",
                type = NotificationType.PURCHASE.name,
                targetId = "payout_success",
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
        )
    }

    // ==================== LIVE ROOM & STREAMING BACKEND LAYER ====================

    // Verified User Coin Wallet Balance (Used for 3D Virtual Gifts)
    private val _userCoinBalance = MutableStateFlow(18500)
    val userCoinBalance: StateFlow<Int> = _userCoinBalance.asStateFlow()

    // Anti-duplication transaction ledger for verified coin deductions
    private val processedGiftTransactions = mutableSetOf<String>()
    private val walletLock = Any()

    // Active Live Room Sessions (Host broadcasts & Joinable Live Streams)
    private val _liveSessionsFlow = MutableStateFlow<List<LiveRoomSession>>(
        listOf(
            LiveRoomSession(
                id = "live_room_sarah_102",
                postId = "p_video_1",
                host = User(
                    id = "usr_sarah_102",
                    username = "sarah.tech",
                    name = "Sarah Jean-Louis",
                    avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                    bio = "Senior Android & Compose Architect • Live Coding & Q&A",
                    followersCount = 28400,
                    followingCount = 412,
                    isFollowing = false,
                    isVerified = true
                ),
                title = "LIVE: Building Ultra-Low Latency Android Video & 3D Shaders",
                topicTag = "Android & AI Live",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                thumbnailUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=800&q=80",
                isHostBroadcast = false,
                isLive = true,
                startedAtMs = System.currentTimeMillis() - 1000L * 60 * 14,
                viewerCount = 1482,
                peakViewerCount = 2190,
                likesCount = 24600,
                totalDiamondsEarned = 42800,
                roomGoalTitle = "Galaxy 3D Showcase Goal",
                roomGoalTargetCoins = 60000,
                activeEffect = LiveStreamEffect.NONE
            ),
            LiveRoomSession(
                id = "live_room_marcus_205",
                postId = "p_know_1",
                host = User(
                    id = "usr_marcus_205",
                    username = "marcus.saas",
                    name = "Marcus Valéry",
                    avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
                    bio = "Founder & SaaS Strategist • Scaling AI Products",
                    followersCount = 41900,
                    followingCount = 290,
                    isFollowing = true,
                    isVerified = true
                ),
                title = "SaaS Pitch Night & Live Product Audit 🔥",
                topicTag = "SaaS & FinTech",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                thumbnailUrl = "https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=800&q=80",
                isHostBroadcast = false,
                isLive = true,
                startedAtMs = System.currentTimeMillis() - 1000L * 60 * 27,
                viewerCount = 2340,
                peakViewerCount = 3100,
                likesCount = 39200,
                totalDiamondsEarned = 68500,
                roomGoalTitle = "Imperial Castle Goal",
                roomGoalTargetCoins = 100000,
                activeEffect = LiveStreamEffect.NONE
            ),
            LiveRoomSession(
                id = "live_room_david_404",
                postId = "p_video_2",
                host = User(
                    id = "usr_david_404",
                    username = "david.creative",
                    name = "David Cadet",
                    avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80",
                    bio = "Motion Designer & 3D Creative Director",
                    followersCount = 19300,
                    followingCount = 510,
                    isFollowing = false,
                    isVerified = true
                ),
                title = "Glassmorphism & 3D Realtime Lighting Studio",
                topicTag = "Design Studio",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                thumbnailUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f?auto=format&fit=crop&w=800&q=80",
                isHostBroadcast = false,
                isLive = true,
                startedAtMs = System.currentTimeMillis() - 1000L * 60 * 9,
                viewerCount = 945,
                peakViewerCount = 1290,
                likesCount = 15800,
                totalDiamondsEarned = 19400,
                roomGoalTitle = "Crystal Crown Goal",
                roomGoalTargetCoins = 35000,
                activeEffect = LiveStreamEffect.NONE
            )
        )
    )
    val liveSessionsFlow: StateFlow<List<LiveRoomSession>> = _liveSessionsFlow.asStateFlow()

    // Complete 3D Virtual Gift Catalog across all 7 required categories
    val liveGiftCatalog: List<LiveGiftItem> = listOf(
        // POPULAR
        LiveGiftItem(
            id = "gift_rose",
            name = "Rose",
            subtitle = "Velvet Neon Rose",
            category = LiveGiftCategory.POPULAR,
            coinPrice = 10,
            primaryColorHex = 0xFFFF1744,
            secondaryColorHex = 0xFFFF80AB,
            isFullScreen3DShowcase = false,
            statusArtworkId = "gift_heart"
        ),
        LiveGiftItem(
            id = "gift_heart",
            name = "Heart",
            subtitle = "Pulse Ruby Heart",
            category = LiveGiftCategory.POPULAR,
            coinPrice = 25,
            primaryColorHex = 0xFFFF2E93,
            secondaryColorHex = 0xFF7C4DFF,
            isFullScreen3DShowcase = false,
            statusArtworkId = "gift_heart"
        ),
        LiveGiftItem(
            id = "gift_magic_mic",
            name = "Gold Mic",
            subtitle = "Studio Encore",
            category = LiveGiftCategory.POPULAR,
            coinPrice = 99,
            primaryColorHex = 0xFFFFD54F,
            secondaryColorHex = 0xFFFF6D00,
            isFullScreen3DShowcase = false,
            statusArtworkId = "gift_trophy"
        ),
        // LOVE
        LiveGiftItem(
            id = "gift_love_wings",
            name = "Eternal Heart",
            subtitle = "Seraphim Love Aura",
            category = LiveGiftCategory.LOVE,
            coinPrice = 199,
            primaryColorHex = 0xFFFF4081,
            secondaryColorHex = 0xFFE040FB,
            isFullScreen3DShowcase = true,
            statusArtworkId = "gift_heart"
        ),
        LiveGiftItem(
            id = "gift_love_ring",
            name = "Promise Ring",
            subtitle = "Starlight Solitaire",
            category = LiveGiftCategory.LOVE,
            coinPrice = 520,
            primaryColorHex = 0xFFF50057,
            secondaryColorHex = 0xFF00E5FF,
            isFullScreen3DShowcase = true,
            statusArtworkId = "gift_diamond"
        ),
        // LUXURY
        LiveGiftItem(
            id = "gift_diamond",
            name = "Diamond",
            subtitle = "Imperial Cut Solitaire",
            category = LiveGiftCategory.LUXURY,
            coinPrice = 450,
            primaryColorHex = 0xFF00E5FF,
            secondaryColorHex = 0xFF7C4DFF,
            isFullScreen3DShowcase = true,
            statusArtworkId = "gift_diamond"
        ),
        LiveGiftItem(
            id = "gift_luxury_yacht",
            name = "Royal Yacht",
            subtitle = "Monaco Sovereign",
            category = LiveGiftCategory.LUXURY,
            coinPrice = 1800,
            primaryColorHex = 0xFF00B0FF,
            secondaryColorHex = 0xFFFFD740,
            isFullScreen3DShowcase = true,
            statusArtworkId = "gift_trophy"
        ),
        // CRYSTAL
        LiveGiftItem(
            id = "gift_crystal_crown",
            name = "Crystal Crown",
            subtitle = "Prism Sovereign Diadem",
            category = LiveGiftCategory.CRYSTAL,
            coinPrice = 1200,
            primaryColorHex = 0xFF80D8FF,
            secondaryColorHex = 0xFFB388FF,
            isFullScreen3DShowcase = true,
            statusArtworkId = "gift_crown"
        ),
        LiveGiftItem(
            id = "gift_crystal_lotus",
            name = "Crystal Lotus",
            subtitle = "Refractive Aurora",
            category = LiveGiftCategory.CRYSTAL,
            coinPrice = 680,
            primaryColorHex = 0xFF18FFFF,
            secondaryColorHex = 0xFFEA80FC,
            isFullScreen3DShowcase = true,
            statusArtworkId = "gift_diamond"
        ),
        // VIP
        LiveGiftItem(
            id = "gift_vip_scepter",
            name = "VIP Throne Crown",
            subtitle = "Supreme Emperor Seal",
            category = LiveGiftCategory.VIP,
            coinPrice = 2500,
            primaryColorHex = 0xFFFFD700,
            secondaryColorHex = 0xFFFF3D00,
            isFullScreen3DShowcase = true,
            isVipExclusive = true,
            statusArtworkId = "gift_crown"
        ),
        LiveGiftItem(
            id = "gift_vip_phoenix",
            name = "Golden Phoenix",
            subtitle = "Ascendant VIP Flame",
            category = LiveGiftCategory.VIP,
            coinPrice = 3600,
            primaryColorHex = 0xFFFFAB00,
            secondaryColorHex = 0xFFFF1744,
            isFullScreen3DShowcase = true,
            isVipExclusive = true,
            statusArtworkId = "gift_fire"
        ),
        // CARS
        LiveGiftItem(
            id = "gift_sports_car",
            name = "Sports Car",
            subtitle = "Cyber Hypercar V12",
            category = LiveGiftCategory.CARS,
            coinPrice = 2200,
            primaryColorHex = 0xFFFF1744,
            secondaryColorHex = 0xFF00E5FF,
            isFullScreen3DShowcase = true,
            statusArtworkId = "gift_rocket"
        ),
        LiveGiftItem(
            id = "gift_neon_roadster",
            name = "Neon Roadster",
            subtitle = "Midnight Wing GT",
            category = LiveGiftCategory.CARS,
            coinPrice = 1500,
            primaryColorHex = 0xFF651FFF,
            secondaryColorHex = 0xFF00E5FF,
            isFullScreen3DShowcase = true,
            statusArtworkId = "gift_rocket"
        ),
        // FANTASY
        LiveGiftItem(
            id = "gift_dragon",
            name = "Dragon",
            subtitle = "Celestial Nebula Dragon",
            category = LiveGiftCategory.FANTASY,
            coinPrice = 3999,
            primaryColorHex = 0xFFFF3D00,
            secondaryColorHex = 0xFFAA00FF,
            isFullScreen3DShowcase = true,
            statusArtworkId = "gift_fire"
        ),
        LiveGiftItem(
            id = "gift_galaxy",
            name = "Galaxy",
            subtitle = "Supernova Andromeda",
            category = LiveGiftCategory.FANTASY,
            coinPrice = 4999,
            primaryColorHex = 0xFF7C4DFF,
            secondaryColorHex = 0xFF00E5FF,
            isFullScreen3DShowcase = true,
            statusArtworkId = "gift_galaxy"
        ),
        LiveGiftItem(
            id = "gift_castle",
            name = "Castle",
            subtitle = "Floating Sky Citadel",
            category = LiveGiftCategory.FANTASY,
            coinPrice = 6999,
            primaryColorHex = 0xFFFFD54F,
            secondaryColorHex = 0xFF7C4DFF,
            isFullScreen3DShowcase = true,
            statusArtworkId = "gift_crown",
            assetFilePath = "gifts/luxury_lifestyle/luxury_pool_villa.png"
        )
    ) + VirtualGiftRepository.createMaster28GiftCatalog().map { it.toLiveGiftItem() }

    // Per-room Supporter Leaderboard state
    private val _liveSupportersByRoom = MutableStateFlow<Map<String, List<LiveSupporter>>>(
        mapOf(
            "live_room_sarah_102" to listOf(
                LiveSupporter(
                    user = User("u_sup_1", "olivier.vip", "Olivier Laurent", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80", "Angel Investor", isVerified = true),
                    totalCoinsContributed = 18400,
                    rank = 1,
                    vipLevel = 10,
                    badgeTitle = "VIP 10 • Emperor"
                ),
                LiveSupporter(
                    user = User("u_sup_2", "nadia.d", "Nadia Denis", "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=200&q=80", "Product Director", isVerified = true),
                    totalCoinsContributed = 12200,
                    rank = 2,
                    vipLevel = 8,
                    badgeTitle = "VIP 8 • Duke"
                ),
                LiveSupporter(
                    user = User("u_sup_3", "kyle.chen", "Kyle Chen", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=200&q=80", "AI Founder"),
                    totalCoinsContributed = 7600,
                    rank = 3,
                    vipLevel = 6,
                    badgeTitle = "VIP 6 • Knight"
                ),
                LiveSupporter(
                    user = User("u_sup_4", "chloe.v", "Chloé Valmont", "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=200&q=80", "UX Lead"),
                    totalCoinsContributed = 4600,
                    rank = 4,
                    vipLevel = 4,
                    badgeTitle = "VIP 4"
                )
            ),
            "live_room_marcus_205" to listOf(
                LiveSupporter(
                    user = User("u_sup_2", "nadia.d", "Nadia Denis", "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=200&q=80", "Product Director", isVerified = true),
                    totalCoinsContributed = 29000,
                    rank = 1,
                    vipLevel = 9,
                    badgeTitle = "VIP 9 • Royal"
                ),
                LiveSupporter(
                    user = User("u_sup_1", "olivier.vip", "Olivier Laurent", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80", "Angel Investor", isVerified = true),
                    totalCoinsContributed = 19500,
                    rank = 2,
                    vipLevel = 10,
                    badgeTitle = "VIP 10 • Emperor"
                )
            ),
            "live_room_david_404" to listOf(
                LiveSupporter(
                    user = User("u_sup_3", "kyle.chen", "Kyle Chen", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=200&q=80", "AI Founder"),
                    totalCoinsContributed = 11400,
                    rank = 1,
                    vipLevel = 7,
                    badgeTitle = "VIP 7 • Lord"
                ),
                LiveSupporter(
                    user = User("u_sup_4", "chloe.v", "Chloé Valmont", "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=200&q=80", "UX Lead"),
                    totalCoinsContributed = 8000,
                    rank = 2,
                    vipLevel = 5,
                    badgeTitle = "VIP 5"
                )
            )
        )
    )
    val liveSupportersByRoom: StateFlow<Map<String, List<LiveSupporter>>> = _liveSupportersByRoom.asStateFlow()

    // Per-room Real-Time Chat Messages state
    private val _liveChatByRoom = MutableStateFlow<Map<String, List<LiveChatMessage>>>(
        mapOf(
            "live_room_sarah_102" to listOf(
                LiveChatMessage(
                    id = "lmsg_1",
                    roomId = "live_room_sarah_102",
                    sender = User("usr_sarah_102", "sarah.tech", "Sarah Jean-Louis", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80", "", isVerified = true),
                    text = "Byenvini nan Gwow Live Studio! Aswè a n ap gade achitekti video streaming ak shaders 3D an dirèk.",
                    type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                    vipLevel = 10,
                    isModerator = true
                ),
                LiveChatMessage(
                    id = "lmsg_2",
                    roomId = "live_room_sarah_102",
                    sender = User("u_sup_1", "olivier.vip", "Olivier Laurent", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80", "", isVerified = true),
                    text = "Kalite imaj la ak glassmorphism lan vrèman ekstraòdinè 🔥💎",
                    type = LiveChatMessageType.USER_MESSAGE,
                    vipLevel = 10,
                    isTopSupporter = true
                ),
                LiveChatMessage(
                    id = "lmsg_3",
                    roomId = "live_room_sarah_102",
                    sender = User("u_sup_2", "nadia.d", "Nadia Denis", "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=200&q=80", "", isVerified = true),
                    text = "sent Crystal Crown",
                    type = LiveChatMessageType.GIFT_SENT,
                    vipLevel = 8,
                    isTopSupporter = true,
                    giftId = "gift_crystal_crown",
                    giftName = "Crystal Crown",
                    giftComboCount = 1,
                    giftCoins = 1200
                ),
                LiveChatMessage(
                    id = "lmsg_4",
                    roomId = "live_room_sarah_102",
                    sender = User("u_sup_3", "kyle.chen", "Kyle Chen", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=200&q=80", ""),
                    text = "Èske n ka fè yon PK Battle ak Marcus pita? ⚡",
                    type = LiveChatMessageType.USER_MESSAGE,
                    vipLevel = 6
                )
            ),
            "live_room_marcus_205" to listOf(
                LiveChatMessage(
                    id = "lmsg_m1",
                    roomId = "live_room_marcus_205",
                    sender = User("usr_marcus_205", "marcus.saas", "Marcus Valéry", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80", "", isVerified = true),
                    text = "Byenvini nan SaaS Pitch Night! Prepare pwojè nou yo pou odyans lan evalye an dirèk.",
                    type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                    vipLevel = 10,
                    isModerator = true
                ),
                LiveChatMessage(
                    id = "lmsg_m2",
                    roomId = "live_room_marcus_205",
                    sender = User("u_sup_2", "nadia.d", "Nadia Denis", "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=200&q=80", "", isVerified = true),
                    text = "sent Royal Yacht",
                    type = LiveChatMessageType.GIFT_SENT,
                    vipLevel = 9,
                    isTopSupporter = true,
                    giftId = "gift_luxury_yacht",
                    giftName = "Royal Yacht",
                    giftComboCount = 1,
                    giftCoins = 1800
                ),
                LiveChatMessage(
                    id = "lmsg_m3",
                    roomId = "live_room_marcus_205",
                    sender = User("u_sup_1", "olivier.vip", "Olivier Laurent", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80", "", isVerified = true),
                    text = "Modèl B2B SaaS ki rezoud yon pwoblèm finansye toujou gen pi bon retansyon!",
                    type = LiveChatMessageType.USER_MESSAGE,
                    vipLevel = 10,
                    isTopSupporter = true
                )
            ),
            "live_room_david_404" to listOf(
                LiveChatMessage(
                    id = "lmsg_d1",
                    roomId = "live_room_david_404",
                    sender = User("usr_david_404", "david.creative", "David Cadet", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80", "", isVerified = true),
                    text = "N ap konfigire ekleraj 3D ak glassmorphism an tan reyèl pou nouvo konpozan Gwow yo!",
                    type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                    vipLevel = 10,
                    isModerator = true
                ),
                LiveChatMessage(
                    id = "lmsg_d2",
                    roomId = "live_room_david_404",
                    sender = User("u_sup_4", "chloe.v", "Chloé Valmont", "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=200&q=80", ""),
                    text = "Efè limyè sou kwen kat yo sanble ak reglage Apple VisionOS! Bravo David 🔥",
                    type = LiveChatMessageType.USER_MESSAGE,
                    vipLevel = 5
                )
            )
        )
    )
    val liveChatByRoom: StateFlow<Map<String, List<LiveChatMessage>>> = _liveChatByRoom.asStateFlow()

    // Per-room Multi-Guest Co-Hosts / Participants state
    private val _liveGuestsByRoom = MutableStateFlow<Map<String, List<LiveGuestParticipant>>>(
        mapOf(
            "live_room_sarah_102" to listOf(
                LiveGuestParticipant(
                    user = User("u_sup_2", "nadia.d", "Nadia Denis", "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=200&q=80", "Product Director", isVerified = true),
                    isMicMuted = false,
                    isCameraOff = false,
                    isSpeaking = true,
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4"
                ),
                LiveGuestParticipant(
                    user = User("u_sup_3", "kyle.chen", "Kyle Chen", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=200&q=80", "AI Founder", isVerified = true),
                    isMicMuted = false,
                    isCameraOff = false,
                    isSpeaking = true,
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
                )
            )
        )
    )
    val liveGuestsByRoom: StateFlow<Map<String, List<LiveGuestParticipant>>> = _liveGuestsByRoom.asStateFlow()

    // Per-room Guest Invitations / Requests queue
    private val _liveInvitationsByRoom = MutableStateFlow<Map<String, List<LiveGuestInvitation>>>(
        mapOf(
            "live_room_sarah_102" to listOf(
                LiveGuestInvitation(
                    id = "inv_kyle_1",
                    roomId = "live_room_sarah_102",
                    targetUser = User("u_sup_3", "kyle.chen", "Kyle Chen", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=200&q=80", "AI Founder"),
                    invitedByHost = false,
                    status = GuestInviteStatus.PENDING
                ),
                LiveGuestInvitation(
                    id = "inv_chloe_2",
                    roomId = "live_room_sarah_102",
                    targetUser = User("u_sup_4", "chloe.v", "Chloé Valmont", "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=200&q=80", "UX Lead"),
                    invitedByHost = false,
                    status = GuestInviteStatus.PENDING
                )
            )
        )
    )
    val liveInvitationsByRoom: StateFlow<Map<String, List<LiveGuestInvitation>>> = _liveInvitationsByRoom.asStateFlow()

    // Per-room PK Battle state
    private val _livePKBattleByRoom = MutableStateFlow<Map<String, LivePKBattleState>>(emptyMap())
    val livePKBattleByRoom: StateFlow<Map<String, LivePKBattleState>> = _livePKBattleByRoom.asStateFlow()

    // Moderation: Muted users per room and globally blocked users
    private val _mutedUsersByRoom = MutableStateFlow<Map<String, Set<String>>>(emptyMap())
    val mutedUsersByRoom: StateFlow<Map<String, Set<String>>> = _mutedUsersByRoom.asStateFlow()

    private val _blockedUserIds = MutableStateFlow<Set<String>>(emptySet())
    val blockedUserIds: StateFlow<Set<String>> = _blockedUserIds.asStateFlow()

    fun getOrCreateLiveRoomForPost(post: Post): LiveRoomSession {
        val existing = _liveSessionsFlow.value.find {
            it.id == post.id || it.postId == post.id || it.host.id == post.author.id
        }
        if (existing != null) return existing

        val isHost = post.author.id == currentUser.value.id
        val newSession = LiveRoomSession(
            id = "live_room_${post.id}",
            postId = post.id,
            host = post.author,
            title = post.title.ifBlank { "${post.author.name} • Live Session" },
            topicTag = post.tags.firstOrNull() ?: "Plaspam Live",
            streamUrl = post.mediaUrl.ifBlank {
                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
            },
            thumbnailUrl = post.thumbnailUrl.ifBlank { post.author.avatarUrl },
            isHostBroadcast = isHost,
            isLive = true,
            startedAtMs = System.currentTimeMillis() - 180_000L,
            viewerCount = maxOf(140, post.viewsCount / 4),
            peakViewerCount = maxOf(210, post.viewsCount / 3),
            likesCount = maxOf(1200, post.likesCount * 10),
            totalDiamondsEarned = 15400
        )
        _liveSessionsFlow.value = listOf(newSession) + _liveSessionsFlow.value
        ensureRoomInitialChatAndSupporters(newSession)
        return newSession
    }

    private fun ensureRoomInitialChatAndSupporters(session: LiveRoomSession) {
        if (!_liveChatByRoom.value.containsKey(session.id)) {
            _liveChatByRoom.value = _liveChatByRoom.value.toMutableMap().apply {
                put(
                    session.id,
                    listOf(
                        LiveChatMessage(
                            id = "lmsg_welcome_${session.id}",
                            roomId = session.id,
                            sender = session.host,
                            text = "Byenvini nan sesyon an dirèk '${session.title}'! Pataje kesyon nou yo nan chat la.",
                            type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                            vipLevel = 10,
                            isModerator = true
                        )
                    )
                )
            }
        }
        if (!_liveSupportersByRoom.value.containsKey(session.id)) {
            _liveSupportersByRoom.value = _liveSupportersByRoom.value.toMutableMap().apply {
                put(
                    session.id,
                    _liveSupportersByRoom.value["live_room_sarah_102"] ?: emptyList()
                )
            }
        }
    }

    suspend fun startHostLiveSession(
        title: String,
        description: String,
        topicTag: String,
        activeEffect: LiveStreamEffect = LiveStreamEffect.NONE,
        allowGuests: Boolean = true
    ): LiveRoomSession {
        val now = System.currentTimeMillis()
        val postId = "p_live_$now"
        val roomId = "live_room_host_$now"
        val hostUser = currentUser.value

        val livePostEntity = PostEntity(
            id = postId,
            authorId = hostUser.id,
            authorName = hostUser.name,
            authorUsername = hostUser.username,
            authorAvatarUrl = hostUser.avatarUrl,
            authorIsFollowing = false,
            type = PostType.LIVE.name,
            title = title.ifBlank { "${hostUser.name} • An Dirèk" },
            content = description.ifBlank { "Sesyon an dirèk ak kominote Plaspam la! Antre nan sal la pou chat ak kado 3D." },
            mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            thumbnailUrl = hostUser.avatarUrl,
            durationMs = 0L,
            viewsCount = 1,
            likesCount = 1,
            commentsCount = 0,
            isLiked = false,
            isSaved = false,
            timestamp = now,
            priceUsd = 0.0,
            isPurchased = true,
            tags = listOf(topicTag, "Live", "PlaspamStudio").filter { it.isNotBlank() }.joinToString(",")
        )
        dao.insertPost(livePostEntity)

        val newSession = LiveRoomSession(
            id = roomId,
            postId = postId,
            host = hostUser,
            title = title.ifBlank { "${hostUser.name} • Live Studio" },
            topicTag = topicTag.ifBlank { "Plaspam Live" },
            streamUrl = "",
            thumbnailUrl = hostUser.avatarUrl,
            isHostBroadcast = true,
            isLive = true,
            startedAtMs = now,
            viewerCount = 1,
            peakViewerCount = 1,
            likesCount = 0,
            totalDiamondsEarned = 0,
            roomGoalTitle = "Crystal Crown Goal",
            roomGoalTargetCoins = 25000,
            activeEffect = activeEffect,
            allowGuestRequests = allowGuests
        )

        _liveSessionsFlow.value = listOf(newSession) + _liveSessionsFlow.value
        _liveChatByRoom.value = _liveChatByRoom.value.toMutableMap().apply {
            put(
                roomId,
                listOf(
                    LiveChatMessage(
                        id = "lmsg_init_$now",
                        roomId = roomId,
                        sender = hostUser,
                        text = "Sesyon an dirèk kòmanse! Kamera ak odyo aktif nan Gwow Live Room.",
                        type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                        vipLevel = 10,
                        isModerator = true
                    )
                )
            )
        }
        _liveSupportersByRoom.value = _liveSupportersByRoom.value.toMutableMap().apply {
            put(
                roomId,
                _liveSupportersByRoom.value["live_room_sarah_102"] ?: emptyList()
            )
        }
        _liveInvitationsByRoom.value = _liveInvitationsByRoom.value.toMutableMap().apply {
            put(
                roomId,
                listOf(
                    LiveGuestInvitation(
                        id = "inv_host_sarah_$now",
                        roomId = roomId,
                        targetUser = User(
                            id = "usr_sarah_102",
                            username = "sarah.tech",
                            name = "Sarah Jean-Louis",
                            avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                            bio = "Android Architect",
                            isVerified = true
                        ),
                        invitedByHost = false,
                        status = GuestInviteStatus.PENDING
                    )
                )
            )
        }
        return newSession
    }

    fun joinLiveRoom(roomId: String) {
        val currentSession = _liveSessionsFlow.value.find { it.id == roomId } ?: return
        ensureRoomInitialChatAndSupporters(currentSession)

        val updatedViewerCount = currentSession.viewerCount + 1
        val updatedPeak = maxOf(currentSession.peakViewerCount, updatedViewerCount)
        _liveSessionsFlow.value = _liveSessionsFlow.value.map { session ->
            if (session.id == roomId) {
                session.copy(viewerCount = updatedViewerCount, peakViewerCount = updatedPeak)
            } else {
                session
            }
        }

        // Add system join message if not already recent
        val user = currentUser.value
        val existingMessages = _liveChatByRoom.value[roomId] ?: emptyList()
        if (existingMessages.none { it.type == LiveChatMessageType.SYSTEM_JOIN && it.sender.id == user.id }) {
            appendLiveChatMessage(
                roomId = roomId,
                message = LiveChatMessage(
                    id = uniqueId("lmsg_join"),
                    roomId = roomId,
                    sender = user,
                    text = "antre nan sal an dirèk la 👋",
                    type = LiveChatMessageType.SYSTEM_JOIN,
                    vipLevel = 5
                )
            )
        }
    }

    /**
     * Leaves a live room as a viewer without terminating another user's broadcast.
     */
    fun leaveLiveRoom(roomId: String) {
        _liveSessionsFlow.value = _liveSessionsFlow.value.map { session ->
            if (session.id == roomId && !session.isHostBroadcast) {
                session.copy(viewerCount = (session.viewerCount - 1).coerceAtLeast(1))
            } else {
                session
            }
        }
    }

    /**
     * Ends a live broadcast ONLY when authorized (host of the broadcast).
     * Never terminates another user's live session.
     */
    suspend fun endHostLiveSession(roomId: String): LiveRoomSession? {
        val session = _liveSessionsFlow.value.find { it.id == roomId } ?: return null
        val isAuthorizedHost = session.isHostBroadcast || session.host.id == currentUser.value.id
        if (!isAuthorizedHost) {
            // Viewer cannot terminate another user's broadcast; just leave room
            leaveLiveRoom(roomId)
            return null
        }

        val endedSession = session.copy(isLive = false)
        _liveSessionsFlow.value = _liveSessionsFlow.value.map {
            if (it.id == roomId) endedSession else it
        }
        return endedSession
    }

    fun sendLiveChatMessage(roomId: String, text: String): Boolean {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return false
        val user = currentUser.value
        val mutedSet = _mutedUsersByRoom.value[roomId] ?: emptySet()
        if (mutedSet.contains(user.id)) return false

        val supporters = _liveSupportersByRoom.value[roomId] ?: emptyList()
        val userSupporter = supporters.find { it.user.id == user.id }

        val message = LiveChatMessage(
            id = uniqueId("lmsg"),
            roomId = roomId,
            sender = user,
            text = trimmed,
            type = LiveChatMessageType.USER_MESSAGE,
            vipLevel = userSupporter?.vipLevel ?: 5,
            isTopSupporter = (userSupporter?.rank ?: 99) <= 3,
            isModerator = _liveSessionsFlow.value.find { it.id == roomId }?.host?.id == user.id
        )
        appendLiveChatMessage(roomId, message)
        return true
    }

    fun appendLiveChatMessage(roomId: String, message: LiveChatMessage) {
        if (_blockedUserIds.value.contains(message.sender.id)) return
        val mutedSet = _mutedUsersByRoom.value[roomId] ?: emptySet()
        if (mutedSet.contains(message.sender.id) && message.type == LiveChatMessageType.USER_MESSAGE) return

        val currentList = _liveChatByRoom.value[roomId] ?: emptyList()
        val updated = (currentList + message).takeLast(80)
        _liveChatByRoom.value = _liveChatByRoom.value.toMutableMap().apply {
            put(roomId, updated)
        }
    }

    /**
     * Verified atomic gift transaction:
     * - Checks idempotency token `clientRequestId` to prevent duplicate deductions
     * - Verifies non-negative quantity and valid catalog gift
     * - Verifies sufficient wallet balance before deducting coins
     * - Updates room diamonds, PK score if active, and supporter rankings atomically
     */
    fun sendLiveGiftVerified(
        roomId: String,
        giftId: String,
        comboCount: Int = 1,
        clientRequestId: String,
        targetContenderSide: Int = 1
    ): LiveCoinTransactionResult {
        synchronized(walletLock) {
            if (clientRequestId.isBlank() || processedGiftTransactions.contains(clientRequestId)) {
                return LiveCoinTransactionResult.DuplicateOrRejected("Transaction already processed or invalid token.")
            }
            val safeCombo = comboCount.coerceIn(1, 99)
            val gift = liveGiftCatalog.find { it.id == giftId }
                ?: return LiveCoinTransactionResult.DuplicateOrRejected("Invalid gift identifier.")

            val totalCost = gift.coinPrice * safeCombo
            val currentBalance = _userCoinBalance.value
            if (currentBalance < totalCost) {
                return LiveCoinTransactionResult.InsufficientCoins(
                    currentBalance = currentBalance,
                    requiredCoins = totalCost
                )
            }

            // Deduct verified coins & record transaction id
            processedGiftTransactions.add(clientRequestId)
            val newBalance = currentBalance - totalCost
            _userCoinBalance.value = newBalance

            // Update room total diamonds & likes
            _liveSessionsFlow.value = _liveSessionsFlow.value.map { session ->
                if (session.id == roomId) {
                    session.copy(
                        totalDiamondsEarned = session.totalDiamondsEarned + totalCost,
                        likesCount = session.likesCount + (safeCombo * 5)
                    )
                } else {
                    session
                }
            }

            val sender = currentUser.value

            // Update PK Battle score and real-time gift leaderboard if active
            val currentPk = _livePKBattleByRoom.value[roomId]
            if (currentPk != null && currentPk.isActive) {
                val giftLabel = "${gift.name} x$safeCombo"
                val updatedPk = if (targetContenderSide == 2) {
                    val baseGiftB = if (currentPk.isCoHostBattle || currentPk.giftScoreB > 0) currentPk.giftScoreB else currentPk.opponentScore
                    val nextGiftB = baseGiftB + totalCost
                    val updatedContribB = currentPk.topContributorsB.toMutableList().apply {
                        val idx = indexOfFirst { it.user.id == sender.id }
                        if (idx >= 0) {
                            val existing = this[idx]
                            this[idx] = existing.copy(
                                giftCoinsContributed = existing.giftCoinsContributed + totalCost,
                                lastGiftName = gift.name,
                                giftCount = existing.giftCount + safeCombo
                            )
                        } else {
                            add(
                                LiveBattleGiftContributor(
                                    user = sender,
                                    giftCoinsContributed = totalCost,
                                    lastGiftName = gift.name,
                                    giftCount = safeCombo,
                                    contenderSide = 2
                                )
                            )
                        }
                    }.sortedByDescending { it.giftCoinsContributed }

                    if (currentPk.isCoHostBattle) {
                        currentPk.copy(
                            giftScoreB = nextGiftB,
                            giftsCountB = currentPk.giftsCountB + safeCombo,
                            lastGiftLabelB = giftLabel,
                            topContributorsB = updatedContribB,
                            opponentScore = nextGiftB + currentPk.judgeBonusPointsB
                        )
                    } else {
                        currentPk.copy(
                            giftScoreB = nextGiftB,
                            giftsCountB = currentPk.giftsCountB + safeCombo,
                            lastGiftLabelB = giftLabel,
                            topContributorsB = updatedContribB,
                            opponentScore = currentPk.opponentScore + totalCost
                        )
                    }
                } else {
                    val baseGiftA = if (currentPk.isCoHostBattle || currentPk.giftScoreA > 0) currentPk.giftScoreA else currentPk.hostScore
                    val nextGiftA = baseGiftA + totalCost
                    val updatedContribA = currentPk.topContributorsA.toMutableList().apply {
                        val idx = indexOfFirst { it.user.id == sender.id }
                        if (idx >= 0) {
                            val existing = this[idx]
                            this[idx] = existing.copy(
                                giftCoinsContributed = existing.giftCoinsContributed + totalCost,
                                lastGiftName = gift.name,
                                giftCount = existing.giftCount + safeCombo
                            )
                        } else {
                            add(
                                LiveBattleGiftContributor(
                                    user = sender,
                                    giftCoinsContributed = totalCost,
                                    lastGiftName = gift.name,
                                    giftCount = safeCombo,
                                    contenderSide = 1
                                )
                            )
                        }
                    }.sortedByDescending { it.giftCoinsContributed }

                    if (currentPk.isCoHostBattle) {
                        currentPk.copy(
                            giftScoreA = nextGiftA,
                            giftsCountA = currentPk.giftsCountA + safeCombo,
                            lastGiftLabelA = giftLabel,
                            topContributorsA = updatedContribA,
                            hostScore = nextGiftA + currentPk.judgeBonusPointsA
                        )
                    } else {
                        currentPk.copy(
                            giftScoreA = nextGiftA,
                            giftsCountA = currentPk.giftsCountA + safeCombo,
                            lastGiftLabelA = giftLabel,
                            topContributorsA = updatedContribA,
                            hostScore = currentPk.hostScore + totalCost
                        )
                    }
                }
                _livePKBattleByRoom.value = _livePKBattleByRoom.value.toMutableMap().apply {
                    put(roomId, updatedPk)
                }
            }

            // Update Supporter Leaderboard for room
            val currentSupporters = (_liveSupportersByRoom.value[roomId] ?: emptyList()).toMutableList()
            val existingIdx = currentSupporters.indexOfFirst { it.user.id == sender.id }
            if (existingIdx >= 0) {
                val existing = currentSupporters[existingIdx]
                val updatedCoins = existing.totalCoinsContributed + totalCost
                val newVip = (5 + updatedCoins / 2500).coerceAtMost(10)
                currentSupporters[existingIdx] = existing.copy(
                    totalCoinsContributed = updatedCoins,
                    vipLevel = newVip,
                    badgeTitle = "VIP $newVip • Royal"
                )
            } else {
                val newVip = (5 + totalCost / 2500).coerceAtMost(10)
                currentSupporters.add(
                    LiveSupporter(
                        user = sender,
                        totalCoinsContributed = totalCost,
                        rank = currentSupporters.size + 1,
                        vipLevel = newVip,
                        badgeTitle = "VIP $newVip • Supporter"
                    )
                )
            }

            val rankedSupporters = currentSupporters
                .sortedByDescending { it.totalCoinsContributed }
                .mapIndexed { index, supporter -> supporter.copy(rank = index + 1) }

            _liveSupportersByRoom.value = _liveSupportersByRoom.value.toMutableMap().apply {
                put(roomId, rankedSupporters)
            }

            // Emit gift message in live chat
            val userRank = rankedSupporters.find { it.user.id == sender.id }?.rank ?: 99
            appendLiveChatMessage(
                roomId = roomId,
                message = LiveChatMessage(
                    id = uniqueId("lmsg_gift"),
                    roomId = roomId,
                    sender = sender,
                    text = "voye ${gift.name} x$safeCombo",
                    type = LiveChatMessageType.GIFT_SENT,
                    vipLevel = rankedSupporters.find { it.user.id == sender.id }?.vipLevel ?: 6,
                    isTopSupporter = userRank <= 3,
                    giftId = gift.id,
                    giftName = gift.name,
                    giftComboCount = safeCombo,
                    giftCoins = totalCost
                )
            )

            return LiveCoinTransactionResult.Success(
                transactionId = uniqueId("tx"),
                newCoinBalance = newBalance,
                gift = gift,
                comboCount = safeCombo
            )
        }
    }

    fun rechargeCoinWallet(amount: Int) {
        if (amount <= 0) return
        synchronized(walletLock) {
            _userCoinBalance.value += amount
        }
    }

    fun sendLiveReactions(roomId: String, count: Int = 1) {
        val increment = count.coerceIn(1, 20)
        _liveSessionsFlow.value = _liveSessionsFlow.value.map { session ->
            if (session.id == roomId) {
                session.copy(likesCount = session.likesCount + increment)
            } else {
                session
            }
        }
    }

    fun inviteGuestToLiveRoom(roomId: String, targetUser: User) {
        val currentInvites = (_liveInvitationsByRoom.value[roomId] ?: emptyList()).toMutableList()
        if (currentInvites.none { it.targetUser.id == targetUser.id && it.status == GuestInviteStatus.PENDING }) {
            currentInvites.add(
                0,
                LiveGuestInvitation(
                    id = uniqueId("inv_${targetUser.id}"),
                    roomId = roomId,
                    targetUser = targetUser,
                    invitedByHost = true,
                    status = GuestInviteStatus.PENDING
                )
            )
            _liveInvitationsByRoom.value = _liveInvitationsByRoom.value.toMutableMap().apply {
                put(roomId, currentInvites)
            }
        }
    }

    fun requestToJoinAsGuest(roomId: String) {
        val me = currentUser.value
        val currentInvites = (_liveInvitationsByRoom.value[roomId] ?: emptyList()).toMutableList()
        if (currentInvites.none { it.targetUser.id == me.id }) {
            currentInvites.add(
                0,
                LiveGuestInvitation(
                    id = uniqueId("inv_req_${me.id}"),
                    roomId = roomId,
                    targetUser = me,
                    invitedByHost = false,
                    status = GuestInviteStatus.PENDING
                )
            )
            _liveInvitationsByRoom.value = _liveInvitationsByRoom.value.toMutableMap().apply {
                put(roomId, currentInvites)
            }
            appendLiveChatMessage(
                roomId = roomId,
                message = LiveChatMessage(
                    id = uniqueId("lmsg_req"),
                    roomId = roomId,
                    sender = me,
                    text = "mande pou monte an dirèk kòm ko-animateur 🎙️",
                    type = LiveChatMessageType.SYSTEM_JOIN,
                    vipLevel = 5
                )
            )
        }
    }

    fun respondToGuestInvitation(roomId: String, invitationId: String, accept: Boolean) {
        val currentInvites = _liveInvitationsByRoom.value[roomId] ?: emptyList()
        val invite = currentInvites.find { it.id == invitationId } ?: return

        val updatedInvites = currentInvites.map {
            if (it.id == invitationId) {
                it.copy(status = if (accept) GuestInviteStatus.ACCEPTED else GuestInviteStatus.REJECTED)
            } else {
                it
            }
        }.filter { it.status == GuestInviteStatus.PENDING }

        _liveInvitationsByRoom.value = _liveInvitationsByRoom.value.toMutableMap().apply {
            put(roomId, updatedInvites)
        }

        if (accept) {
            val currentGuests = (_liveGuestsByRoom.value[roomId] ?: emptyList()).toMutableList()
            if (currentGuests.none { it.user.id == invite.targetUser.id } && currentGuests.size < 4) {
                currentGuests.add(
                    LiveGuestParticipant(
                        user = invite.targetUser,
                        isMicMuted = false,
                        isCameraOff = false,
                        isSpeaking = true,
                        streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
                    )
                )
                _liveGuestsByRoom.value = _liveGuestsByRoom.value.toMutableMap().apply {
                    put(roomId, currentGuests)
                }
                appendLiveChatMessage(
                    roomId = roomId,
                    message = LiveChatMessage(
                        id = uniqueId("lmsg_guest_join"),
                        roomId = roomId,
                        sender = invite.targetUser,
                        text = "konekte sou sèn Multi-Guest Live la 🎥",
                        type = LiveChatMessageType.SYSTEM_JOIN,
                        vipLevel = 7
                    )
                )
            }
        }
    }

    fun toggleGuestMic(roomId: String, userId: String) {
        val guests = _liveGuestsByRoom.value[roomId] ?: return
        _liveGuestsByRoom.value = _liveGuestsByRoom.value.toMutableMap().apply {
            put(
                roomId,
                guests.map {
                    if (it.user.id == userId) it.copy(isMicMuted = !it.isMicMuted, isSpeaking = it.isMicMuted) else it
                }
            )
        }
    }

    fun toggleGuestCamera(roomId: String, userId: String) {
        val guests = _liveGuestsByRoom.value[roomId] ?: return
        _liveGuestsByRoom.value = _liveGuestsByRoom.value.toMutableMap().apply {
            put(
                roomId,
                guests.map {
                    if (it.user.id == userId) it.copy(isCameraOff = !it.isCameraOff) else it
                }
            )
        }
    }

    fun removeGuestParticipant(roomId: String, userId: String) {
        val guests = _liveGuestsByRoom.value[roomId] ?: return
        _liveGuestsByRoom.value = _liveGuestsByRoom.value.toMutableMap().apply {
            put(roomId, guests.filterNot { it.user.id == userId })
        }
    }

    fun togglePKBattle(roomId: String, enable: Boolean) {
        if (!enable) {
            _livePKBattleByRoom.value = _livePKBattleByRoom.value.toMutableMap().apply {
                remove(roomId)
            }
            return
        }
        val session = _liveSessionsFlow.value.find { it.id == roomId }
        val guests = _liveGuestsByRoom.value[roomId] ?: emptyList()
        val opponent = guests.firstOrNull()?.user ?: if (session?.host?.id == "usr_marcus_205") {
            User("usr_sarah_102", "sarah.tech", "Sarah Jean-Louis", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80", "Android Architect", isVerified = true)
        } else {
            User("usr_marcus_205", "marcus.saas", "Marcus Valéry", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80", "SaaS Creator", isVerified = true)
        }
        val roomSupporters = _liveSupportersByRoom.value[roomId] ?: emptyList()
        val judgeCandidates = listOf(
            User("usr_judge_1", "jij.pierre", "Pierre Alix", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80", "Mizisyen & Jij VIP", isVerified = true),
            User("usr_judge_2", "jij.nadine", "Nadine Joseph", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=400&q=80", "Kritik Atistik VIP", isVerified = true),
            User("usr_judge_3", "jij.jean", "Jean-Baptiste M.", "https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?auto=format&fit=crop&w=400&q=80", "Pwodiktè Kiltirèl VIP", isVerified = true)
        )
        val selectedJudges = (guests.map { it.user } + judgeCandidates).distinctBy { it.id }.take(3).mapIndexed { idx, u ->
            LiveBattleJudge(
                user = u,
                roleLabel = "VIP Jij #${idx + 1}",
                scoreForA = 8,
                scoreForB = 7,
                hasScored = true
            )
        }
        val judgeBonusA = selectedJudges.sumOf { it.scoreForA } * 100
        val judgeBonusB = selectedJudges.sumOf { it.scoreForB } * 100
        val baseGiftA = 1420
        val baseGiftB = 1180

        val pkState = LivePKBattleState(
            isActive = true,
            opponentUser = opponent,
            opponentStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            hostScore = baseGiftA + judgeBonusA,
            opponentScore = baseGiftB + judgeBonusB,
            remainingSeconds = 180,
            winningStreak = 4,
            isCoHostBattle = false,
            organizerHost = session?.host,
            contenderA = session?.host,
            contenderB = opponent,
            giftScoreA = baseGiftA,
            giftScoreB = baseGiftB,
            giftsCountA = 6,
            giftsCountB = 4,
            lastGiftLabelA = "Crystal Crown x1",
            lastGiftLabelB = "Magic Mic x2",
            judgePointsPerScoreUnit = 100,
            judges = selectedJudges,
            topContributorsA = roomSupporters.take(2).mapIndexed { i, sup ->
                LiveBattleGiftContributor(
                    user = sup.user,
                    giftCoinsContributed = if (i == 0) 920 else 500,
                    lastGiftName = if (i == 0) "Crystal Crown" else "Neon Heart",
                    giftCount = if (i == 0) 1 else 5,
                    contenderSide = 1
                )
            },
            topContributorsB = roomSupporters.drop(1).take(2).mapIndexed { i, sup ->
                LiveBattleGiftContributor(
                    user = sup.user,
                    giftCoinsContributed = if (i == 0) 780 else 400,
                    lastGiftName = if (i == 0) "Magic Mic" else "Gwow Rose",
                    giftCount = if (i == 0) 2 else 4,
                    contenderSide = 2
                )
            }
        )
        _livePKBattleByRoom.value = _livePKBattleByRoom.value.toMutableMap().apply {
            put(roomId, pkState)
        }
        appendLiveChatMessage(
            roomId = roomId,
            message = LiveChatMessage(
                id = uniqueId("lmsg_pk"),
                roomId = roomId,
                sender = opponent,
                text = "PK BATTLE kòmanse kont @${opponent.username}! Voye kado pou sipòte kreyatè ou a ⚡🔥",
                type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                vipLevel = 10
            )
        )
    }

    /**
     * Launches a Co-Host vs Co-Host Battle where the Host acts as Organizer (Òganizatè)
     * and selects 2 Co-Hosts to battle face-to-face plus up to 3 Judges (Jij) from co-hosts & VIP viewers.
     */
    fun startCoHostPKBattle(
        roomId: String,
        contenderA: User,
        contenderB: User,
        selectedJudges: List<User>
    ): LivePKBattleState {
        val session = _liveSessionsFlow.value.find { it.id == roomId }
        val organizer = session?.host ?: currentUser.value
        val guestsInRoom = _liveGuestsByRoom.value[roomId] ?: emptyList()
        val guestIds = guestsInRoom.map { it.user.id }.toSet()

        val streamA = guestsInRoom.find { it.user.id == contenderA.id }?.streamUrl
            ?.ifBlank { "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4" }
            ?: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4"
        val streamB = guestsInRoom.find { it.user.id == contenderB.id }?.streamUrl
            ?.ifBlank { "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4" }
            ?: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"

        val judgeList = selectedJudges.take(3).mapIndexed { idx, judgeUser ->
            val role = if (guestIds.contains(judgeUser.id)) "Co-Host Jij #${idx + 1}" else "VIP Jij #${idx + 1}"
            LiveBattleJudge(
                user = judgeUser,
                roleLabel = role,
                scoreForA = 8,
                scoreForB = 8,
                hasScored = true
            )
        }

        val initialGiftA = 600
        val initialGiftB = 550
        val bonusA = judgeList.sumOf { it.scoreForA } * 100
        val bonusB = judgeList.sumOf { it.scoreForB } * 100
        val roomSupporters = _liveSupportersByRoom.value[roomId] ?: emptyList()

        val pkState = LivePKBattleState(
            isActive = true,
            opponentUser = contenderB,
            opponentStreamUrl = streamB,
            hostScore = initialGiftA + bonusA,
            opponentScore = initialGiftB + bonusB,
            remainingSeconds = 180,
            winningStreak = 1,
            isCoHostBattle = true,
            organizerHost = organizer,
            contenderA = contenderA,
            contenderAStreamUrl = streamA,
            contenderB = contenderB,
            contenderBStreamUrl = streamB,
            giftScoreA = initialGiftA,
            giftScoreB = initialGiftB,
            giftsCountA = 3,
            giftsCountB = 2,
            lastGiftLabelA = "Diamond Ring x1",
            lastGiftLabelB = "Magic Mic x1",
            topContributorsA = roomSupporters.firstOrNull()?.let { sup ->
                listOf(
                    LiveBattleGiftContributor(
                        user = sup.user,
                        giftCoinsContributed = initialGiftA,
                        lastGiftName = "Diamond Ring",
                        giftCount = 3,
                        contenderSide = 1
                    )
                )
            } ?: emptyList(),
            topContributorsB = (roomSupporters.getOrNull(1) ?: roomSupporters.firstOrNull())?.let { sup ->
                listOf(
                    LiveBattleGiftContributor(
                        user = sup.user,
                        giftCoinsContributed = initialGiftB,
                        lastGiftName = "Magic Mic",
                        giftCount = 2,
                        contenderSide = 2
                    )
                )
            } ?: emptyList(),
            judgePointsPerScoreUnit = 100,
            judges = judgeList
        )

        _livePKBattleByRoom.value = _livePKBattleByRoom.value.toMutableMap().apply {
            put(roomId, pkState)
        }

        val judgesNames = if (judgeList.isEmpty()) "Piblik VIP" else judgeList.joinToString(", ") { "@${it.user.username}" }
        appendLiveChatMessage(
            roomId = roomId,
            message = LiveChatMessage(
                id = uniqueId("lmsg_cohost_pk"),
                roomId = roomId,
                sender = organizer,
                text = "⚡ BATTLE CO-HOST: @${contenderA.username} VS @${contenderB.username} | Òganizatè: @${organizer.username} | Jij (${judgeList.size}/3): $judgesNames 🔥",
                type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                vipLevel = 10,
                isModerator = true
            )
        )
        return pkState
    }

    /**
     * Updates a Judge's score (0..10) for Contender A and Contender B and recalculates total battle points.
     */
    fun submitJudgeScoreForBattle(
        roomId: String,
        judgeUserId: String,
        scoreForA: Int,
        scoreForB: Int
    ) {
        val current = _livePKBattleByRoom.value[roomId] ?: return
        if (!current.isActive) return
        val clampedA = scoreForA.coerceIn(0, 10)
        val clampedB = scoreForB.coerceIn(0, 10)

        val updatedJudges = current.judges.map { judge ->
            if (judge.user.id == judgeUserId) {
                judge.copy(scoreForA = clampedA, scoreForB = clampedB, hasScored = true)
            } else {
                judge
            }
        }
        val bonusA = updatedJudges.sumOf { it.scoreForA } * current.judgePointsPerScoreUnit
        val bonusB = updatedJudges.sumOf { it.scoreForB } * current.judgePointsPerScoreUnit
        val updatedState = current.copy(
            judges = updatedJudges,
            hostScore = current.effectiveGiftScoreA + bonusA,
            opponentScore = current.effectiveGiftScoreB + bonusB
        )
        _livePKBattleByRoom.value = _livePKBattleByRoom.value.toMutableMap().apply {
            put(roomId, updatedState)
        }

        val judgeUser = updatedJudges.find { it.user.id == judgeUserId }?.user
        if (judgeUser != null) {
            appendLiveChatMessage(
                roomId = roomId,
                message = LiveChatMessage(
                    id = uniqueId("lmsg_judge_vote"),
                    roomId = roomId,
                    sender = judgeUser,
                    text = "⚖️ Jij @${judgeUser.username} bay nòt: @${current.contenderA?.username ?: "A"} ($clampedA/10) vs @${current.contenderB?.username ?: "B"} ($clampedB/10)!",
                    type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                    vipLevel = 9
                )
            )
        }
    }

    fun tickPKBattle(roomId: String, hostBoost: Int = 0, opponentBoost: Int = 0) {
        val current = _livePKBattleByRoom.value[roomId] ?: return
        if (!current.isActive) return
        val nextSec = (current.remainingSeconds - 1).coerceAtLeast(0)
        val updated = if (current.isCoHostBattle) {
            val nextGiftA = current.giftScoreA + hostBoost
            val nextGiftB = current.giftScoreB + opponentBoost
            current.copy(
                remainingSeconds = if (nextSec == 0) 180 else nextSec,
                giftScoreA = nextGiftA,
                giftScoreB = nextGiftB,
                hostScore = nextGiftA + current.judgeBonusPointsA,
                opponentScore = nextGiftB + current.judgeBonusPointsB
            )
        } else {
            current.copy(
                remainingSeconds = if (nextSec == 0) 180 else nextSec,
                hostScore = current.hostScore + hostBoost,
                opponentScore = current.opponentScore + opponentBoost
            )
        }
        _livePKBattleByRoom.value = _livePKBattleByRoom.value.toMutableMap().apply {
            put(roomId, updated)
        }
    }

    fun updateLiveRoomSettings(
        roomId: String,
        effect: LiveStreamEffect? = null,
        slowMode: Boolean? = null,
        giftSound: Boolean? = null,
        allowGuests: Boolean? = null
    ) {
        _liveSessionsFlow.value = _liveSessionsFlow.value.map { session ->
            if (session.id == roomId) {
                session.copy(
                    activeEffect = effect ?: session.activeEffect,
                    isSlowModeEnabled = slowMode ?: session.isSlowModeEnabled,
                    isGiftSoundEnabled = giftSound ?: session.isGiftSoundEnabled,
                    allowGuestRequests = allowGuests ?: session.allowGuestRequests
                )
            } else {
                session
            }
        }
    }

    fun muteUserInLiveRoom(roomId: String, userId: String, mute: Boolean) {
        val currentSet = (_mutedUsersByRoom.value[roomId] ?: emptySet()).toMutableSet()
        if (mute) currentSet.add(userId) else currentSet.remove(userId)
        _mutedUsersByRoom.value = _mutedUsersByRoom.value.toMutableMap().apply {
            put(roomId, currentSet)
        }
    }

    fun blockUserFromLive(userId: String) {
        _blockedUserIds.value = _blockedUserIds.value + userId
        // Filter out blocked user messages across rooms
        _liveChatByRoom.value = _liveChatByRoom.value.mapValues { (_, list) ->
            list.filterNot { it.sender.id == userId }
        }
    }

    suspend fun reportLiveRoomOrUser(roomId: String, targetUserId: String?, reason: String) {
        dao.insertNotification(
            NotificationEntity(
                id = uniqueId("notif_rep"),
                title = "Rapò Moderasyon Anrejistre",
                message = "Ekip sekirite Gwow Live resevwa rapò ou a ($reason).",
                type = NotificationType.MESSAGE.name,
                targetId = targetUserId ?: roomId,
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
        )
    }

    fun getChatBackground(conversationId: String): String {
        return com.plaspam.data.local.ChatDraftLocalStore.getChatBackground(context, conversationId)
    }

    fun saveChatBackground(
        conversationId: String,
        bgSpec: String,
        applyToAllChats: Boolean = false
    ) {
        com.plaspam.data.local.ChatDraftLocalStore.saveChatBackground(
            context = context,
            conversationId = conversationId,
            bgSpec = bgSpec,
            applyToAllChats = applyToAllChats
        )
    }

    fun resetChatBackground(conversationId: String) {
        com.plaspam.data.local.ChatDraftLocalStore.resetChatBackground(context, conversationId)
    }

    fun getChatBackgroundDoodlesEnabled(conversationId: String): Boolean {
        return com.plaspam.data.local.ChatDraftLocalStore.getChatBackgroundDoodlesEnabled(context, conversationId)
    }

    fun setChatBackgroundDoodlesEnabled(conversationId: String, enabled: Boolean) {
        com.plaspam.data.local.ChatDraftLocalStore.setChatBackgroundDoodlesEnabled(context, conversationId, enabled)
    }

    companion object {
        @Volatile
        private var INSTANCE: GwowRepository? = null

        fun getInstance(context: Context): GwowRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: GwowRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}

