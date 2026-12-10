package com.zoutiw.plaspam.data.repository

import android.content.Context
import com.zoutiw.plaspam.data.local.GwowDao
import com.zoutiw.plaspam.data.local.PostEntity
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.KnowledgeContent
import com.zoutiw.plaspam.data.model.KnowledgeModule
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User

internal fun buildInitialPlaspamStatuses(): List<StatusItem> = listOf(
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

internal fun registerPlaspamKnowledgeBlueprints(knowledgeDetailsMap: MutableMap<String, KnowledgeContent>) {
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

internal suspend fun seedPlaspamPostsAndCommentsIfNeeded(
    context: Context,
    dao: GwowDao
): Map<String, List<Comment>> {
    val migrationPrefs = context.getSharedPreferences("gwow_migrations", Context.MODE_PRIVATE)
    val existingPosts = dao.getPostById("p_video_1")
    if (existingPosts != null && !migrationPrefs.getBoolean("migration_clear_prerecorded_reactions_v1", false)) {
        dao.clearAllPreRecordedReactions()
        migrationPrefs.edit().putBoolean("migration_clear_prerecorded_reactions_v1", true).apply()
    } else if (existingPosts == null) {
        migrationPrefs.edit().putBoolean("migration_clear_prerecorded_reactions_v1", true).apply()
    }

    if (existingPosts == null) {
        dao.insertPosts(
            listOf(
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
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 3,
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
        )
    }

    if (dao.getPostById("p_know_3") == null) {
        dao.insertPosts(
            listOf(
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
        )
    }

    if (dao.getPostById("p_image_1") == null) {
        dao.insertPosts(
            listOf(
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
        )
    }

    val fanJean = User("u_fan_1", "jean.pierre", "Jean Pierre", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80", "Full Stack Developer")
    val fanNadia = User("u_fan_2", "nadia.d", "Nadia Denis", "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=200&q=80", "Mobile Product Designer", isVerified = true)
    val fanKyle = User("u_sup_3", "kyle.chen", "Kyle Chen", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=200&q=80", "AI Startup Founder")
    val fanChloe = User("u_sup_4", "chloe.v", "Chloé Valmont", "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=200&q=80", "UX Researcher")
    val fanOlivier = User("u_sup_1", "olivier.vip", "Olivier Laurent", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=200&q=80", "Tech Investor", isVerified = true)

    return mapOf(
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
}
