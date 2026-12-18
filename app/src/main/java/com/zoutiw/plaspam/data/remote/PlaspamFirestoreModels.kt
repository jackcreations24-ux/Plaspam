package com.zoutiw.plaspam.data.remote

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.zoutiw.plaspam.data.model.AccountStatus
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UserReportReason
import com.zoutiw.plaspam.data.model.UserRole

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val userId: String = "",
    val phoneNumber: String = "",
    val phoneVerified: Boolean = false,
    val username: String = "",
    val normalizedUsername: String = "",
    val displayName: String = "",
    val name: String = "",
    val profilePhoto: String = "",
    val avatarUrl: String = "",
    val coverUrl: String = "",
    val bio: String = "",
    val accountStatus: String = "active",
    val role: String = "user",
    val isVerified: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val privacySettings: Map<String, Any> = mapOf(
        "discoverableByPhone" to true,
        "showPhoneNumber" to false,
        "showEmail" to false,
        "emailVisibility" to "ONLY_ME",
        "phoneVisibility" to "ONLY_ME",
        "showActivityStatus" to true,
        "activityStatusVisibility" to "EVERYONE",
        "showLastSeen" to true,
        "showBioAndDetails" to true
    ),
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    @ServerTimestamp val lastUsernameChange: Timestamp? = null,
    val usernameChangeCountMonth: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    @ServerTimestamp val lastLoginAt: Timestamp? = null
) {
    val parsedStatus: AccountStatus get() = AccountStatus.fromWire(accountStatus)
    val parsedRole: UserRole get() = UserRole.fromWire(role)
    val parsedPrivacy: UserPrivacySettings get() = UserPrivacySettings.fromMap(privacySettings)

    fun effectiveUsernameChangesInCurrentWindow(nowMs: Long = System.currentTimeMillis()): Int {
        val lastChangeDate = lastUsernameChange?.toDate() ?: return 0
        val elapsedMs = nowMs - lastChangeDate.time
        return if (elapsedMs >= USERNAME_CHANGE_WINDOW_MS) {
            0
        } else {
            usernameChangeCountMonth.toInt().coerceAtLeast(0)
        }
    }

    fun remainingUsernameChangesThisMonth(nowMs: Long = System.currentTimeMillis()): Int {
        if (parsedRole == UserRole.SUPER_ADMIN) return MAX_USERNAME_CHANGES_PER_MONTH
        return (MAX_USERNAME_CHANGES_PER_MONTH - effectiveUsernameChangesInCurrentWindow(nowMs)).coerceAtLeast(0)
    }

    fun canChangeUsername(nowMs: Long = System.currentTimeMillis()): Boolean {
        if (parsedRole == UserRole.SUPER_ADMIN) return true
        return remainingUsernameChangesThisMonth(nowMs) > 0
    }

    fun daysUntilNextUsernameChangeWindow(nowMs: Long = System.currentTimeMillis()): Int {
        val lastChangeDate = lastUsernameChange?.toDate() ?: return 0
        val remainingMs = (USERNAME_CHANGE_WINDOW_MS - (nowMs - lastChangeDate.time)).coerceAtLeast(0L)
        val dayMs = 24L * 60L * 60L * 1000L
        return ((remainingMs + dayMs - 1L) / dayMs).toInt().coerceAtLeast(1)
    }

    companion object {
        const val MAX_USERNAME_CHANGES_PER_MONTH = 2
        const val USERNAME_CHANGE_WINDOW_MS = 30L * 24L * 60L * 60L * 1000L
    }
}

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudUsernameReservation(
    @DocumentId val id: String = "",
    val uid: String = "",
    val username: String = "",
    val normalizedUsername: String = "",
    val displayName: String = "",
    val profilePhoto: String = "",
    val isVerified: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudPhoneHashEntry(
    @DocumentId val id: String = "",
    val uid: String = "",
    val phoneHash: String = "",
    val username: String = "",
    val displayName: String = "",
    val profilePhoto: String = "",
    val isVerified: Boolean = false,
    val discoverableByPhone: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudPostItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val mediaUrl: String = "",
    val postType: String = "TEXT",
    val priceUsd: Double = 0.0,
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudStatusItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val mediaType: String = "TEXT",
    val categoryBadge: String = "Ide Itil",
    val viewsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudBlockedUser(
    @DocumentId val id: String = "",
    val blockerUid: String = "",
    val blockedUid: String = "",
    val blockedUsername: String = "",
    val blockedDisplayName: String = "",
    val blockedAvatarUrl: String = "",
    val reason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudUserReport(
    @DocumentId val id: String = "",
    val reportId: String = "",
    val reporterUid: String = "",
    val reportedUid: String = "",
    val reportedUsername: String = "",
    val reportedDisplayName: String = "",
    val reason: String = "spam",
    val details: String = "",
    val alsoBlocked: Boolean = false,
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedReason: UserReportReason get() = UserReportReason.fromWire(reason)
}

private fun Any?.toSafeTimestamp(): Timestamp? = when (this) {
    is Timestamp -> this
    is Number -> {
        val raw = this.toLong()
        val millis = if (raw in 1L..9_999_999_999L) raw * 1000L else raw
        if (millis > 0L) Timestamp(java.util.Date(millis)) else null
    }
    is Map<*, *> -> {
        val seconds = (this["seconds"] ?: this["_seconds"]) as? Number
        val nanos = (this["nanoseconds"] ?: this["_nanoseconds"]) as? Number
        if (seconds != null) {
            Timestamp(seconds.toLong(), (nanos?.toInt() ?: 0).coerceIn(0, 999_999_999))
        } else {
            null
        }
    }
    else -> null
}

private fun Any?.toSafeBoolean(default: Boolean): Boolean = when (this) {
    is Boolean -> this
    is Number -> this.toInt() != 0
    is String -> when (this.trim().lowercase()) {
        "true", "1", "yes", "on", "active", "enabled" -> true
        "false", "0", "no", "off", "inactive", "disabled" -> false
        else -> default
    }
    else -> default
}

private fun Any?.toSafeLong(default: Long): Long = when (this) {
    is Number -> this.toLong()
    is String -> this.trim().toLongOrNull() ?: this.trim().toDoubleOrNull()?.toLong() ?: default
    else -> default
}

fun parseCloudUserProfileFromMap(
    docId: String,
    data: Map<String, Any?>
): CloudUserProfile {
    val cleanId = docId.trim()
    val uid = (data["uid"] as? String)?.trim().orEmpty().ifBlank { cleanId }
    val userId = (data["userId"] as? String)?.trim().orEmpty().ifBlank { uid }
    val username = (data["username"] as? String)?.trim().orEmpty()
    val normalizedUsername = (data["normalizedUsername"] as? String)?.trim().orEmpty()
        .ifBlank { username.lowercase() }
    val displayName = (data["displayName"] as? String)?.trim().orEmpty()
        .ifBlank { (data["name"] as? String)?.trim().orEmpty() }
    val profilePhoto = (data["profilePhoto"] as? String)?.trim().orEmpty()
        .ifBlank { (data["avatarUrl"] as? String)?.trim().orEmpty() }
    val rawPrivacy = data["privacySettings"] as? Map<*, *>
    val safePrivacyMap = buildMap<String, Any> {
        put("discoverableByPhone", true)
        put("showPhoneNumber", false)
        put("showEmail", false)
        put("emailVisibility", "ONLY_ME")
        put("phoneVisibility", "ONLY_ME")
        put("showActivityStatus", true)
        put("activityStatusVisibility", "EVERYONE")
        put("showLastSeen", true)
        put("showBioAndDetails", true)
        rawPrivacy?.forEach { (k, v) ->
            if (k is String && v != null) {
                put(k, v)
            }
        }
    }

    return CloudUserProfile(
        id = cleanId.ifBlank { uid },
        uid = uid,
        userId = userId,
        phoneNumber = (data["phoneNumber"] as? String)?.trim().orEmpty(),
        phoneVerified = data["phoneVerified"].toSafeBoolean(false),
        username = username,
        normalizedUsername = normalizedUsername,
        displayName = displayName,
        name = (data["name"] as? String)?.trim().orEmpty().ifBlank { displayName },
        profilePhoto = profilePhoto,
        avatarUrl = (data["avatarUrl"] as? String)?.trim().orEmpty().ifBlank { profilePhoto },
        coverUrl = (data["coverUrl"] as? String)?.trim().orEmpty(),
        bio = (data["bio"] as? String).orEmpty(),
        accountStatus = (data["accountStatus"] as? String)?.trim().orEmpty().ifBlank { "active" },
        role = (data["role"] as? String)?.trim().orEmpty().ifBlank { "user" },
        isVerified = data["isVerified"].toSafeBoolean(false),
        onboardingCompleted = data["onboardingCompleted"].toSafeBoolean(false),
        privacySettings = safePrivacyMap,
        followersCount = data["followersCount"].toSafeLong(0L),
        followingCount = data["followingCount"].toSafeLong(0L),
        lastUsernameChange = data["lastUsernameChange"].toSafeTimestamp(),
        usernameChangeCountMonth = data["usernameChangeCountMonth"].toSafeLong(0L),
        createdAt = data["createdAt"].toSafeTimestamp(),
        updatedAt = data["updatedAt"].toSafeTimestamp(),
        lastLoginAt = data["lastLoginAt"].toSafeTimestamp()
    )
}

fun DocumentSnapshot.toSafeCloudUserProfile(): CloudUserProfile? {
    if (!exists()) return null
    val rawMap = runCatching { data }.getOrNull()
    if (rawMap != null) {
        return runCatching { parseCloudUserProfileFromMap(id, rawMap) }.getOrNull()
    }
    return runCatching {
        toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    }.getOrNull()
}
