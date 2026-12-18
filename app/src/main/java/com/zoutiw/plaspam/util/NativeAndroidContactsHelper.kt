package com.zoutiw.plaspam.util

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.zoutiw.plaspam.data.model.PhoneNumberValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ContactsPermissionStatus {
    NOT_REQUESTED,
    REQUESTING,
    GRANTED,
    DENIED_RETRYABLE,
    DENIED_PERMANENTLY
}

data class ContactsPermissionVerificationState(
    val status: ContactsPermissionStatus = ContactsPermissionStatus.NOT_REQUESTED,
    val requestAttemptCount: Int = 0,
    val lastRequestedAtMs: Long = 0L,
    val lastEvaluatedAtMs: Long = 0L,
    val showDeniedModalDialog: Boolean = false
)

data class PickedNativeContact(
    val displayName: String,
    val phoneNumber: String
)

data class DetectedDeviceContact(
    val id: String,
    val firstName: String,
    val lastName: String,
    val displayName: String,
    val phoneNumber: String = "",
    val normalizedE164: String = "",
    val suggestedUsername: String = "",
    val matchedPlaspamUid: String? = null,
    val matchedPlaspamUsername: String? = null,
    val matchedPlaspamDisplayName: String? = null,
    val matchedPlaspamAvatarUrl: String? = null,
    val isVerified: Boolean = false
)

/**
 * Native Android Contacts helpers designed for maximum UX and Google Play least-privilege compliance:
 * - Saving to Android Contacts uses [ContactsContract.Intents.Insert.ACTION] (ZERO WRITE_CONTACTS permission).
 * - Automatic detection reads device contacts via [ContactsContract] only when [Manifest.permission.READ_CONTACTS] is granted.
 * - Real-time [permissionVerificationState] tracks whether READ_CONTACTS was requested, granted, or denied.
 */
object NativeAndroidContactsHelper {

    private val _permissionVerificationState = MutableStateFlow(ContactsPermissionVerificationState())
    val permissionVerificationState: StateFlow<ContactsPermissionVerificationState> =
        _permissionVerificationState.asStateFlow()

    fun hasReadContactsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun resetPermissionVerificationForTesting() {
        _permissionVerificationState.value = ContactsPermissionVerificationState()
    }

    fun syncCurrentReadContactsPermissionState(context: Context): ContactsPermissionStatus {
        val current = _permissionVerificationState.value
        return if (hasReadContactsPermission(context)) {
            _permissionVerificationState.value = current.copy(
                status = ContactsPermissionStatus.GRANTED,
                lastEvaluatedAtMs = System.currentTimeMillis(),
                showDeniedModalDialog = false
            )
            ContactsPermissionStatus.GRANTED
        } else {
            current.status
        }
    }

    fun markReadContactsPermissionRequested() {
        val current = _permissionVerificationState.value
        _permissionVerificationState.value = current.copy(
            status = ContactsPermissionStatus.REQUESTING,
            requestAttemptCount = current.requestAttemptCount + 1,
            lastRequestedAtMs = System.currentTimeMillis(),
            showDeniedModalDialog = false
        )
    }

    fun recordReadContactsPermissionOutcome(
        context: Context,
        granted: Boolean,
        hasPromptedBefore: Boolean = true
    ): ContactsPermissionStatus {
        val now = System.currentTimeMillis()
        val effectiveGranted = granted || hasReadContactsPermission(context)
        val nextStatus = if (effectiveGranted) {
            ContactsPermissionStatus.GRANTED
        } else if (RuntimePermissionUtils.isPermissionPermanentlyDenied(
                context = context,
                permission = Manifest.permission.READ_CONTACTS,
                hasPromptedBefore = hasPromptedBefore
            )
        ) {
            ContactsPermissionStatus.DENIED_PERMANENTLY
        } else {
            ContactsPermissionStatus.DENIED_RETRYABLE
        }
        val current = _permissionVerificationState.value
        _permissionVerificationState.value = current.copy(
            status = nextStatus,
            lastEvaluatedAtMs = now,
            showDeniedModalDialog = !effectiveGranted
        )
        return nextStatus
    }

    fun dismissDeniedPermissionDialog() {
        _permissionVerificationState.value = _permissionVerificationState.value.copy(
            showDeniedModalDialog = false
        )
    }

    fun scanDeviceContacts(
        context: Context,
        maxContacts: Int = 120
    ): List<DetectedDeviceContact> {
        if (!hasReadContactsPermission(context)) return emptyList()

        val results = mutableListOf<DetectedDeviceContact>()
        val seenKeys = mutableSetOf<String>()
        val seenIds = mutableSetOf<String>()

        fun allocateUniqueId(rawId: String, fallbackPrefix: String): String {
            val baseId = rawId.ifBlank { "${fallbackPrefix}_${results.size}" }
            var candidate = baseId
            var suffix = 1
            while (!seenIds.add(candidate)) {
                candidate = "${baseId}_$suffix"
                suffix++
            }
            return candidate
        }

        runCatching {
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
                val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                while (cursor.moveToNext() && results.size < maxContacts) {
                    val contactId = if (idIdx >= 0) cursor.getString(idIdx).orEmpty() else ""
                    val rawName = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty().trim() else ""
                    val rawNumber = if (numIdx >= 0) cursor.getString(numIdx).orEmpty().trim() else ""
                    if (rawName.isBlank() && rawNumber.isBlank()) continue

                    val effectiveName = rawName.ifBlank { rawNumber }
                    val normalizedE164 = PhoneNumberValidator.normalizeContactPhoneToE164(rawNumber).orEmpty()
                    val dedupKey = normalizedE164.ifBlank {
                        rawNumber.filter { it.isDigit() }.ifBlank { effectiveName.lowercase() }
                    }
                    if (!seenKeys.add(dedupKey)) continue

                    val parts = effectiveName.split(Regex("\\s+"), limit = 2)
                    val first = parts.firstOrNull().orEmpty().take(80)
                    val last = parts.getOrNull(1).orEmpty().take(80)
                    val cleanSuggested = effectiveName
                        .lowercase()
                        .replace(" ", ".")
                        .replace(Regex("[^a-z0-9._]"), "")
                        .replace(Regex("\\.{2,}"), ".")
                        .trim('.')
                        .take(24)

                    results += DetectedDeviceContact(
                        id = allocateUniqueId(contactId, "dev"),
                        firstName = first,
                        lastName = last,
                        displayName = effectiveName,
                        phoneNumber = rawNumber,
                        normalizedE164 = normalizedE164,
                        suggestedUsername = cleanSuggested
                    )
                }
            }
        }

        // Also include contacts without phone numbers if few results were found
        if (results.size < maxContacts) {
            runCatching {
                context.contentResolver.query(
                    ContactsContract.Contacts.CONTENT_URI,
                    arrayOf(
                        ContactsContract.Contacts._ID,
                        ContactsContract.Contacts.DISPLAY_NAME_PRIMARY
                    ),
                    null,
                    null,
                    "${ContactsContract.Contacts.DISPLAY_NAME_PRIMARY} ASC"
                )?.use { cursor ->
                    val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
                    val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
                    while (cursor.moveToNext() && results.size < maxContacts) {
                        val contactId = if (idIdx >= 0) cursor.getString(idIdx).orEmpty() else ""
                        val rawName = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty().trim() else ""
                        if (rawName.isBlank()) continue
                        if (results.any { it.id == contactId || it.displayName.equals(rawName, ignoreCase = true) }) {
                            continue
                        }
                        val parts = rawName.split(Regex("\\s+"), limit = 2)
                        val first = parts.firstOrNull().orEmpty().take(80)
                        val last = parts.getOrNull(1).orEmpty().take(80)
                        val cleanSuggested = rawName
                            .lowercase()
                            .replace(" ", ".")
                            .replace(Regex("[^a-z0-9._]"), "")
                            .replace(Regex("\\.{2,}"), ".")
                            .trim('.')
                            .take(24)
                        results += DetectedDeviceContact(
                            id = allocateUniqueId(contactId, "dev_np"),
                            firstName = first,
                            lastName = last,
                            displayName = rawName,
                            phoneNumber = "",
                            normalizedE164 = "",
                            suggestedUsername = cleanSuggested
                        )
                    }
                }
            }
        }

        return results
    }

    fun launchInsertNativeContact(
        context: Context,
        displayName: String,
        phoneNumber: String,
        username: String = ""
    ): Boolean {
        return runCatching {
            val intent = Intent(ContactsContract.Intents.Insert.ACTION).apply {
                type = ContactsContract.Contacts.CONTENT_TYPE
                putExtra(ContactsContract.Intents.Insert.NAME, displayName.trim())
                if (phoneNumber.isNotBlank()) {
                    putExtra(ContactsContract.Intents.Insert.PHONE, phoneNumber.trim())
                }
                val cleanHandle = username.trim().removePrefix("@")
                if (cleanHandle.isNotBlank()) {
                    putExtra(ContactsContract.Intents.Insert.NOTES, "Plaspam • @$cleanHandle")
                } else {
                    putExtra(ContactsContract.Intents.Insert.NOTES, "Kontak Plaspam")
                }
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun readPickedContactDetails(context: Context, contactUri: Uri): PickedNativeContact? {
        return runCatching {
            var displayName = ""
            var contactId: String? = null
            var phone = ""

            context.contentResolver.query(
                contactUri,
                arrayOf(
                    ContactsContract.Contacts._ID,
                    ContactsContract.Contacts.DISPLAY_NAME_PRIMARY
                ),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
                    val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
                    if (idIdx >= 0) contactId = cursor.getString(idIdx)
                    if (nameIdx >= 0) displayName = cursor.getString(nameIdx).orEmpty()
                }
            }

            if (!contactId.isNullOrBlank()) {
                runCatching {
                    context.contentResolver.query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                        "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                        arrayOf(contactId),
                        null
                    )?.use { phoneCursor ->
                        if (phoneCursor.moveToFirst()) {
                            val numIdx = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                            if (numIdx >= 0) {
                                phone = phoneCursor.getString(numIdx).orEmpty().trim()
                            }
                        }
                    }
                }
            }

            if (displayName.isBlank() && phone.isBlank()) null
            else PickedNativeContact(displayName = displayName.trim(), phoneNumber = phone)
        }.getOrNull()
    }

    fun sharePlaspamInviteLink(context: Context) {
        val inviteText = "Vin jwenn mwen sou Plaspam! Konekte avè m an prive sou Plaspam: https://plaspam.com"
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Plaspam Invite", inviteText))

        val launchedChooser = runCatching {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Envitasyon Plaspam")
                putExtra(Intent.EXTRA_TEXT, inviteText)
            }
            val chooser = Intent.createChooser(sendIntent, "Pataje envitasyon Plaspam").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)

        if (!launchedChooser) {
            Toast.makeText(
                context,
                "Lyen envitasyon Plaspam kopye nan papye-kolé!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
