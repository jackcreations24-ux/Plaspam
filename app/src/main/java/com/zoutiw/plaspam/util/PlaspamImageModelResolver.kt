package com.zoutiw.plaspam.util

import android.util.Base64
import android.util.LruCache

/**
 * Resolves Plaspam image URIs (including cross-device `data:image/jpeg;base64,...` data URIs)
 * into Coil-loadable models with bounded in-memory caching, and safely validates/caps
 * cloud image strings without corrupting Base64 payloads mid-stream.
 */
object PlaspamImageModelResolver {
    const val DEFAULT_MAX_CLOUD_IMAGE_CHARS = 190_000

    private val decodedCache = object : LruCache<String, ByteArray>(64) {}

    fun isDataImageUri(raw: String?): Boolean {
        if (raw.isNullOrBlank()) return false
        return raw.trimStart().startsWith("data:image", ignoreCase = true)
    }

    fun decodeDataUriToBytes(dataUri: String?): ByteArray? {
        if (!isDataImageUri(dataUri)) return null
        val trimmed = dataUri!!.trim()
        decodedCache.get(trimmed)?.let { return it }

        val commaIdx = trimmed.indexOf(',')
        if (commaIdx <= 0 || commaIdx >= trimmed.length - 1) return null
        val header = trimmed.substring(0, commaIdx).lowercase()
        if (!header.contains(";base64")) return null

        val base64Body = trimmed.substring(commaIdx + 1)
        return runCatching {
            val bytes = Base64.decode(base64Body, Base64.DEFAULT)
            if (bytes.isNotEmpty()) {
                decodedCache.put(trimmed, bytes)
                bytes
            } else {
                null
            }
        }.getOrNull()
    }

    fun resolve(raw: String?): Any? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isBlank()) return null
        if (isDataImageUri(trimmed)) {
            return decodeDataUriToBytes(trimmed)
        }
        return trimmed
    }

    /**
     * Keeps valid cloud URLs and compressed Data URIs intact up to [maxChars],
     * returning empty string instead of truncating a Base64 URI mid-payload.
     */
    fun sanitizeCloudImageField(
        raw: String?,
        maxChars: Int = DEFAULT_MAX_CLOUD_IMAGE_CHARS
    ): String {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isBlank()) return ""
        return if (trimmed.length <= maxChars) trimmed else ""
    }
}
