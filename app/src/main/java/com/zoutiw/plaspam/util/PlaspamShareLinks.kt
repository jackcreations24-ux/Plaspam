package com.zoutiw.plaspam.util

import android.net.Uri
import com.zoutiw.plaspam.data.model.Post

sealed interface PlaspamDeepLinkTarget {
    data class PostTarget(val postId: String) : PlaspamDeepLinkTarget
    data class ProfileTarget(val handleOrId: String) : PlaspamDeepLinkTarget
}

/**
 * Autonomous proprietary link system for Plaspam (`plas.me/...` and `plaspam.com/...`).
 * Strictly uses Plaspam platform branding without external platform labels.
 */
object PlaspamShareLinks {
    const val OFFICIAL_DOMAIN = "plaspam.com"
    const val SHORT_DOMAIN = "plas.me"

    fun officialPostUrl(postId: String): String {
        val cleanId = Uri.encode(postId.trim().ifBlank { "post" })
        return "https://$OFFICIAL_DOMAIN/p/$cleanId"
    }

    fun shortPostUrl(postId: String): String {
        val cleanId = Uri.encode(postId.trim().ifBlank { "post" })
        return "https://$SHORT_DOMAIN/p/$cleanId"
    }

    fun shortProfileUrl(usernameOrId: String): String {
        val cleanHandle = Uri.encode(usernameOrId.trim().removePrefix("@").ifBlank { "itilizate" })
        return "https://$SHORT_DOMAIN/@$cleanHandle"
    }

    fun officialProfileUrl(usernameOrId: String): String {
        val cleanHandle = Uri.encode(usernameOrId.trim().removePrefix("@").ifBlank { "itilizate" })
        return "https://$OFFICIAL_DOMAIN/u/$cleanHandle"
    }

    fun buildPostShareText(post: Post): String {
        val snippet = post.title.ifBlank { post.content }.trim().take(120)
        val shortUrl = shortPostUrl(post.id)
        val officialUrl = officialPostUrl(post.id)
        return buildString {
            if (snippet.isNotBlank()) {
                append("Gade sa sou Plaspam: \"$snippet\"\n")
            } else {
                append("Dekouvri piblikasyon sa a sou Plaspam:\n")
            }
            append("$shortUrl\n")
            append(officialUrl)
        }
    }

    fun parseDeepLink(uri: Uri?): PlaspamDeepLinkTarget? {
        if (uri == null) return null
        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme != "https" && scheme != "plaspam") return null
        val host = uri.host?.lowercase() ?: ""
        val isPlaspamDomain = host in setOf("plaspam.com", "www.plaspam.com", "plas.me", "www.plas.me")
        if (scheme != "plaspam" && !isPlaspamDomain) return null

        val segments = uri.pathSegments.filter { it.isNotBlank() }
        if (segments.isEmpty()) return null

        val first = Uri.decode(segments[0]).trim()
        return when {
            first.equals("p", ignoreCase = true) && segments.size >= 2 -> {
                val postId = Uri.decode(segments[1]).trim()
                if (postId.isNotBlank()) PlaspamDeepLinkTarget.PostTarget(postId) else null
            }
            first.startsWith("@") && first.length > 1 -> {
                PlaspamDeepLinkTarget.ProfileTarget(first.removePrefix("@"))
            }
            first.equals("u", ignoreCase = true) && segments.size >= 2 -> {
                val handle = Uri.decode(segments[1]).trim().removePrefix("@")
                if (handle.isNotBlank()) PlaspamDeepLinkTarget.ProfileTarget(handle) else null
            }
            (host == SHORT_DOMAIN || host == "www.$SHORT_DOMAIN") && first.isNotBlank() -> {
                PlaspamDeepLinkTarget.PostTarget(first)
            }
            else -> null
        }
    }
}
