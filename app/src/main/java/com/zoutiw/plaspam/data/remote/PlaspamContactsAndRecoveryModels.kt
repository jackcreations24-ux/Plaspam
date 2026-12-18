package com.zoutiw.plaspam.data.remote

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudSavedContact(
    @DocumentId val id: String = "",
    val contactId: String = "",
    val ownerUid: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val displayName: String = "",
    val phoneNumber: String = "",
    val countryDialCode: String = "",
    val username: String = "",
    val bio: String = "",
    val avatarUrl: String = "",
    val syncedToDevice: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class SyncedContactItem(
    val contact: CloudSavedContact,
    val hasPendingWrites: Boolean = false,
    val isFromCache: Boolean = false
)

data class SavedContactsSnapshotState(
    val contacts: List<SyncedContactItem> = emptyList(),
    val isFromCache: Boolean = false,
    val hasPendingWrites: Boolean = false
)

data class SaveContactOutcome(
    val contact: CloudSavedContact,
    val syncedImmediately: Boolean,
    val queuedOffline: Boolean
)

data class RefreshContactsOutcome(
    val contacts: List<CloudSavedContact>,
    val fromCache: Boolean
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudRecoveryHandle(
    @DocumentId val id: String = "",
    val uid: String = "",
    val normalizedUsername: String = "",
    val maskedEmailHint: String = "",
    val hasPasswordAuth: Boolean = false,
    val hasGoogleAuth: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudPhoneHashMatch(
    @DocumentId val id: String = "",
    val uid: String = "",
    val phoneHash: String = "",
    val username: String = "",
    val displayName: String = "",
    val profilePhoto: String = "",
    val isVerified: Boolean = false
)

fun maskEmailForRecovery(rawEmail: String): String {
    val clean = rawEmail.trim().lowercase()
    val atIndex = clean.indexOf('@')
    if (atIndex <= 0 || atIndex >= clean.lastIndex) {
        return "***@***.***"
    }
    val localPart = clean.substring(0, atIndex)
    val domainPart = clean.substring(atIndex + 1)

    val maskedLocal = when {
        localPart.length <= 2 -> "${localPart.first()}***"
        localPart.length <= 4 -> "${localPart.take(1)}***${localPart.takeLast(1)}"
        else -> "${localPart.take(2)}***${localPart.takeLast(2)}"
    }

    val lastDot = domainPart.lastIndexOf('.')
    val maskedDomain = if (lastDot > 0 && lastDot < domainPart.lastIndex) {
        val host = domainPart.substring(0, lastDot)
        val tld = domainPart.substring(lastDot)
        "${host.take(1)}***$tld"
    } else {
        "${domainPart.take(1)}***"
    }

    return "$maskedLocal@$maskedDomain".take(120)
}

internal fun normalizeRecoveryUsername(raw: String): String? {
    val clean = raw.trim().removePrefix("@").lowercase()
    val validRegex = Regex("^[a-z0-9._]{3,24}$")
    return if (validRegex.matches(clean) && !clean.contains("..")) clean else null
}
