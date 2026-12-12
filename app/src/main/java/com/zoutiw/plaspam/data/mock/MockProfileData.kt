package com.zoutiw.plaspam.data.mock

import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.User

/**
 * Clean profile data provider ensuring zero fake preview posts on profiles.
 */
object MockProfileData {

    const val ENABLE_PROFILE_PREVIEW_FALLBACK: Boolean = false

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

    val defaultCoverUrl = ""

    val alternateCoverUrls = emptyList<String>()

    fun getMetadataForUser(user: User): ProfileMetadata {
        return ProfileMetadata(
            coverUrl = defaultCoverUrl,
            location = "",
            profession = "",
            friendsCount = user.followersCount,
            groupsCount = 0,
            totalPostsCount = 0,
            savedCount = 0,
            isOnline = true
        )
    }

    fun getPreviewPostsForUser(user: User): List<Post> {
        return emptyList()
    }

    fun formatCompactCount(count: Int): String {
        return when {
            count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0).replace(".0M", "M")
            count >= 1_000 -> String.format("%.1fK", count / 1_000.0).replace(".0K", "K")
            else -> count.toString()
        }
    }
}
