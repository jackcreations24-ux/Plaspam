package com.zoutiw.plaspam.data.mock

import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User

/**
 * Isolated development-only preview and fallback data provider for the User Profile screen.
 *
 * Activation & Behavior:
 * - Used only as non-destructive visual enrichment (cover image, location, profession,
 *   and preview media tiles) when the active user profile or local database does not yet
 *   provide user-authored media posts.
 * - Never overwrites real User records or Room database tables in GwowRepository.
 * - Can be disabled at any time by setting [ENABLE_PROFILE_PREVIEW_FALLBACK] to false.
 */
object MockProfileData {

    const val ENABLE_PROFILE_PREVIEW_FALLBACK: Boolean = true

    data class ProfileMetadata(
        val coverUrl: String,
        val location: String,
        val profession: String,
        val friendsCount: Int,
        val groupsCount: Int,
        val totalPostsCount: Int,
        val savedCount: Int,
        val isOnline: Boolean
    )

    val defaultCoverUrl =
        "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1200&q=80"

    val alternateCoverUrls = listOf(
        "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1200&q=80",
        "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1200&q=80",
        "https://images.unsplash.com/photo-1519681393784-d120267933ba?auto=format&fit=crop&w=1200&q=80"
    )

    private val metadataByUserId = mapOf(
        "usr_current_8921" to ProfileMetadata(
            coverUrl = defaultCoverUrl,
            location = "Punta Cana, RD",
            profession = "Devlopè Full Stack",
            friendsCount = 325,
            groupsCount = 48,
            totalPostsCount = 1200,
            savedCount = 256,
            isOnline = true
        ),
        "usr_sarah_102" to ProfileMetadata(
            coverUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=1200&q=80",
            location = "Pòtoprens, HT",
            profession = "Senior Android Engineer",
            friendsCount = 840,
            groupsCount = 32,
            totalPostsCount = 145,
            savedCount = 92,
            isOnline = true
        ),
        "usr_marcus_205" to ProfileMetadata(
            coverUrl = "https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=1200&q=80",
            location = "Miyami, FL",
            profession = "Fondatè SaaS & AI",
            friendsCount = 1290,
            groupsCount = 64,
            totalPostsCount = 310,
            savedCount = 180,
            isOnline = true
        )
    )

    fun getMetadataForUser(user: User): ProfileMetadata {
        return metadataByUserId[user.id] ?: ProfileMetadata(
            coverUrl = defaultCoverUrl,
            location = "Punta Cana, RD",
            profession = "Devlopè Full Stack",
            friendsCount = if (user.followersCount > 0) user.followersCount else 325,
            groupsCount = if (user.followingCount > 0) minOf(user.followingCount, 48) else 48,
            totalPostsCount = 1200,
            savedCount = 256,
            isOnline = true
        )
    }

    /**
     * Generates development preview posts for the 3-column profile media grid when the user
     * has no authored posts in the local database yet.
     */
    fun getPreviewPostsForUser(user: User): List<Post> {
        if (!ENABLE_PROFILE_PREVIEW_FALLBACK) return emptyList()
        val now = System.currentTimeMillis()
        return listOf(
            Post(
                id = "prof_prev_1_${user.id}",
                author = user,
                type = PostType.IMAGE,
                title = "Kòt Tropikal Punta Cana",
                content = "Bèl vi sou lanmè Karayib la pandan sesyon travay nou an sou #Plaspam ak #JetpackCompose.",
                mediaUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800&q=80",
                thumbnailUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800&q=80",
                viewsCount = 1280,
                likesCount = 156,
                commentsCount = 18,
                isLiked = true,
                isSaved = true,
                timestamp = now - 1000L * 60 * 60 * 2, // 2h
                tags = listOf("Vwayaj", "Plaspam", "Karayib")
            ),
            Post(
                id = "prof_prev_2_${user.id}",
                author = user,
                type = PostType.VIDEO,
                title = "Setup Studio & Achitekti Android Modèn",
                content = "Nouvo achitekti aplikasyon mobil ak #Kotlin, #JetpackCompose ak pèfòmans 120Hz san latans.",
                mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                thumbnailUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=800&q=80",
                durationMs = 215000L,
                viewsCount = 2400,
                likesCount = 320,
                commentsCount = 45,
                isLiked = false,
                isSaved = false,
                timestamp = now - 1000L * 60 * 60 * 6, // 6h
                tags = listOf("Android", "Compose", "Dev")
            ),
            Post(
                id = "prof_prev_3_${user.id}",
                author = user,
                type = PostType.IMAGE,
                title = "Eksplorasyon Mòn & Lanati",
                content = "Pran souf nan mòn yo anvan nou lanse nouvo vèsyon #Plaspam lan pou kominote a.",
                mediaUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=800&q=80",
                thumbnailUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=800&q=80",
                viewsCount = 980,
                likesCount = 124,
                commentsCount = 19,
                isLiked = false,
                isSaved = true,
                timestamp = now - 1000L * 60 * 60 * 24, // 1j
                tags = listOf("Lanati", "Fotografi", "Enspirasyon")
            ),
            Post(
                id = "prof_prev_4_${user.id}",
                author = user,
                type = PostType.VIDEO,
                title = "Design System & Pèfòmans UI/UX",
                content = "Tès vitès, micro-interactions ak animasyon natif natal sou #Plaspam.",
                mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                thumbnailUrl = "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=800&q=80",
                durationMs = 312000L,
                viewsCount = 1100,
                likesCount = 98,
                commentsCount = 14,
                isLiked = false,
                isSaved = false,
                timestamp = now - 1000L * 60 * 60 * 48, // 2j
                tags = listOf("UI/UX", "Design", "Mobile")
            ),
            Post(
                id = "prof_prev_5_${user.id}",
                author = user,
                type = PostType.IMAGE,
                title = "Resort & Detant Kreyatif",
                content = "Enspirasyon achitekti ak trankilite pou bati pwodwi dijital nivo mondyal #SaaS #AI.",
                mediaUrl = "https://images.unsplash.com/photo-1540541338287-41700207dee6?auto=format&fit=crop&w=800&q=80",
                thumbnailUrl = "https://images.unsplash.com/photo-1540541338287-41700207dee6?auto=format&fit=crop&w=800&q=80",
                viewsCount = 642,
                likesCount = 75,
                commentsCount = 9,
                isLiked = false,
                isSaved = true,
                timestamp = now - 1000L * 60 * 60 * 72, // 3j
                tags = listOf("Achitekti", "Kreyativite", "AI")
            ),
            Post(
                id = "prof_prev_6_${user.id}",
                author = user,
                type = PostType.IMAGE,
                title = "Kouche Solèy sou Lanmè",
                content = "Bati solisyon dijital pou yon pi bon demen ak #Teknoloji ak #Konesans.",
                mediaUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800&q=80",
                thumbnailUrl = "https://images.unsplash.com/photo-1500382017468-9049fed747ef?auto=format&fit=crop&w=800&q=80",
                viewsCount = 892,
                likesCount = 141,
                commentsCount = 27,
                isLiked = true,
                isSaved = false,
                timestamp = now - 1000L * 60 * 60 * 96, // 4j
                tags = listOf("Teknoloji", "Konesans", "Vizyon")
            )
        )
    }

    fun formatCompactCount(count: Int): String {
        return when {
            count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0).replace(".0M", "M")
            count >= 1_000 -> String.format("%.1fK", count / 1_000.0).replace(".0K", "K")
            else -> count.toString()
        }
    }
}
