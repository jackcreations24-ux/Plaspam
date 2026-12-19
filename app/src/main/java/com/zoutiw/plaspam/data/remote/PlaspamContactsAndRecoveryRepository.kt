package com.zoutiw.plaspam.data.remote

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import com.zoutiw.plaspam.R
import com.zoutiw.plaspam.data.model.PhoneNumberValidator
import com.zoutiw.plaspam.util.DetectedDeviceContact
import com.zoutiw.plaspam.util.PlaspamImageModelResolver
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class PlaspamContactsAndRecoveryRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        try {
            FirebaseFirestore.getInstance(
                FirebaseApp.getApps(context.applicationContext).firstOrNull()
                    ?: FirebaseApp.initializeApp(context.applicationContext)
                    ?: FirebaseApp.getInstance(),
                try {
                    context.applicationContext.getString(R.string.firestore_database_id)
                } catch (_: Throwable) {
                    "(default)"
                }
            )
        } catch (_: Throwable) {
            FirebaseFirestore.getInstance()
        }
    )

    private val auth: FirebaseAuth? get() = runCatching { Firebase.auth }.getOrNull()

    private fun requireUserId(): String {
        return auth?.currentUser?.uid
            ?: throw IllegalStateException("Itilizatè a dwe konekte anvan li senkronize done kont li.")
    }

    fun observeSavedContacts(userId: String? = auth?.currentUser?.uid): Flow<SavedContactsSnapshotState> = flow {
        val targetUid = userId ?: auth?.currentUser?.uid
        if (targetUid.isNullOrBlank()) {
            emit(SavedContactsSnapshotState())
            return@flow
        }
        val query = db.collection("users")
            .document(targetUid)
            .collection("saved_contacts")
            .orderBy("updatedAt", Query.Direction.DESCENDING)

        emitAll(
            query.snapshots(MetadataChanges.INCLUDE).map { snapshot ->
                val items = snapshot.documents.mapNotNull { doc ->
                    val parsed = runCatching {
                        doc.toObject(
                            CloudSavedContact::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }.getOrNull() ?: return@mapNotNull null

                    val normalized = if (parsed.contactId.isBlank()) {
                        parsed.copy(contactId = doc.id)
                    } else {
                        parsed
                    }
                    SyncedContactItem(
                        contact = normalized,
                        hasPendingWrites = doc.metadata.hasPendingWrites(),
                        isFromCache = doc.metadata.isFromCache()
                    )
                }
                SavedContactsSnapshotState(
                    contacts = items,
                    isFromCache = snapshot.metadata.isFromCache(),
                    hasPendingWrites = snapshot.metadata.hasPendingWrites() ||
                        items.any { it.hasPendingWrites }
                )
            }
        )
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (error is CancellationException && firestoreError == null) {
            throw error
        }
        Log.w("PlaspamContactsRepo", "observeSavedContacts stream error", error)
        emit(SavedContactsSnapshotState())
    }

    suspend fun saveContactOfflineFirst(
        firstName: String,
        lastName: String,
        phoneNumber: String = "",
        countryDialCode: String = "",
        username: String,
        bio: String = "Kontak Plaspam",
        avatarUrl: String = "",
        syncedToDevice: Boolean = false,
        existingContactId: String? = null
    ): Result<SaveContactOutcome> {
        return try {
            val uid = requireUserId()
            val cleanFirst = firstName.trim().take(80)
            val cleanLast = lastName.trim().take(80)
            val cleanUsername = username
                .trim()
                .removePrefix("@")
                .lowercase()
                .replace(Regex("[^a-z0-9._]"), "")
                .take(80)
            val cleanPhone = phoneNumber.trim().take(40)
            require(cleanUsername.length >= 2) {
                "Non itilizatè (@username) kontak la obligatwa (omwen 2 karaktè)."
            }
            require(cleanFirst.isNotBlank()) { "Prenon kontak la obligatwa." }

            val cleanDisplay = "$cleanFirst $cleanLast".trim().take(120)
            val cleanDial = if (cleanPhone.isNotBlank()) countryDialCode.trim().take(16) else ""
            val cleanBio = bio.trim().take(300)
            val cleanAvatar = PlaspamImageModelResolver.sanitizeCloudImageField(avatarUrl)

            val docId = existingContactId?.trim()?.takeIf { it.isNotBlank() && it.length <= 128 }
                ?: "contact_${UUID.randomUUID().toString().replace("-", "").take(20)}"

            val docRef = db.collection("users")
                .document(uid)
                .collection("saved_contacts")
                .document(docId)

            val nowEstimate = Timestamp.now()
            val payload = hashMapOf<String, Any>(
                "contactId" to docId,
                "ownerUid" to uid,
                "firstName" to cleanFirst,
                "lastName" to cleanLast,
                "displayName" to cleanDisplay,
                "phoneNumber" to cleanPhone,
                "countryDialCode" to cleanDial,
                "username" to cleanUsername,
                "bio" to cleanBio,
                "avatarUrl" to cleanAvatar,
                "syncedToDevice" to syncedToDevice,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val writeTask = docRef.set(payload)
            writeTask.addOnFailureListener { err ->
                Log.w("PlaspamContactsRepo", "Background sync retry/error for $docId: ${err.message}")
            }

            val cloudContact = CloudSavedContact(
                id = docId,
                contactId = docId,
                ownerUid = uid,
                firstName = cleanFirst,
                lastName = cleanLast,
                displayName = cleanDisplay,
                phoneNumber = cleanPhone,
                countryDialCode = cleanDial,
                username = cleanUsername,
                bio = cleanBio,
                avatarUrl = cleanAvatar,
                syncedToDevice = syncedToDevice,
                createdAt = nowEstimate,
                updatedAt = nowEstimate
            )

            val ackResult = withTimeoutOrNull(2200L) {
                try {
                    writeTask.await()
                    true
                } catch (e: FirebaseFirestoreException) {
                    if (e.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
                        e.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED
                    ) {
                        false
                    } else {
                        throw e
                    }
                }
            }

            val syncedNow = ackResult == true
            Result.success(
                SaveContactOutcome(
                    contact = cloudContact,
                    syncedImmediately = syncedNow,
                    queuedOffline = !syncedNow
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/saved_contacts")
            Result.failure(e)
        }
    }

    suspend fun markContactSyncedToDevice(contactId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val cleanId = contactId.trim()
            if (cleanId.isBlank()) return Result.success(Unit)
            val docRef = db.collection("users")
                .document(uid)
                .collection("saved_contacts")
                .document(cleanId)
            val task = docRef.update(
                mapOf(
                    "syncedToDevice" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            withTimeoutOrNull(1800L) { runCatching { task.await() } }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/saved_contacts/$contactId")
            Result.failure(e)
        }
    }

    suspend fun deleteSavedContact(contactId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val cleanId = contactId.trim()
            require(cleanId.isNotBlank()) { "ID kontak la vid." }
            val docRef = db.collection("users")
                .document(uid)
                .collection("saved_contacts")
                .document(cleanId)
            val task = docRef.delete()
            withTimeoutOrNull(1800L) { runCatching { task.await() } }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/saved_contacts/$contactId")
            Result.failure(e)
        }
    }

    suspend fun refreshSavedContactsFromCloud(): Result<RefreshContactsOutcome> {
        return try {
            val uid = requireUserId()
            val query = db.collection("users")
                .document(uid)
                .collection("saved_contacts")
                .orderBy("updatedAt", Query.Direction.DESCENDING)

            val serverSnap = withTimeoutOrNull(4000L) {
                runCatching { query.get(Source.SERVER).await() }.getOrNull()
            }
            if (serverSnap != null) {
                val contacts = serverSnap.toObjects(
                    CloudSavedContact::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                Result.success(RefreshContactsOutcome(contacts = contacts, fromCache = false))
            } else {
                val cacheSnap = query.get(Source.CACHE).await()
                val contacts = cacheSnap.toObjects(
                    CloudSavedContact::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                Result.success(RefreshContactsOutcome(contacts = contacts, fromCache = true))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "users/saved_contacts")
            Result.failure(e)
        }
    }

    suspend fun upsertRecoveryHandle(
        username: String,
        email: String,
        hasPasswordAuth: Boolean,
        hasGoogleAuth: Boolean
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val normalized = normalizeRecoveryUsername(username)
                ?: return Result.failure(IllegalArgumentException("Non itilizatè a pa nan yon fòma ki valab."))
            if (email.isBlank() || !email.contains("@")) {
                return Result.failure(IllegalArgumentException("Imèl kont lan pa valab pou rekiperasyon."))
            }

            val masked = maskEmailForRecovery(email)
            val docRef = db.collection("recovery_handles").document(normalized)
            val payload = hashMapOf<String, Any>(
                "uid" to uid,
                "normalizedUsername" to normalized,
                "maskedEmailHint" to masked,
                "hasPasswordAuth" to hasPasswordAuth,
                "hasGoogleAuth" to hasGoogleAuth,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val task = docRef.set(payload)
            withTimeoutOrNull(2500L) { runCatching { task.await() } }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "recovery_handles/$username")
            Result.failure(e)
        }
    }

    suspend fun lookupRecoveryHandleByUsername(rawUsername: String): Result<CloudRecoveryHandle?> {
        return try {
            val normalized = normalizeRecoveryUsername(rawUsername)
                ?: return Result.failure(
                    IllegalArgumentException("Antre yon @username valab (3 a 24 karaktè, lèt, chif, '.' oswa '_').")
                )
            val docRef = db.collection("recovery_handles").document(normalized)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                Result.success(null)
            } else {
                val handle = snap.toObject(
                    CloudRecoveryHandle::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                Result.success(handle)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "recovery_handles/$rawUsername")
            Result.failure(e)
        }
    }

    suspend fun matchDeviceContactsWithPlaspam(
        contacts: List<DetectedDeviceContact>
    ): List<DetectedDeviceContact> {
        val currentUid = auth?.currentUser?.uid.orEmpty()
        if (currentUid.isBlank() || contacts.isEmpty()) return contacts

        val hashByContactId = contacts.mapNotNull { c ->
            val e164 = c.normalizedE164.takeIf { PhoneNumberValidator.isValidE164(it) } ?: return@mapNotNull null
            c.id to PhoneNumberValidator.sha256Hex(e164)
        }.toMap()

        if (hashByContactId.isEmpty()) return contacts

        val matchesByHash = mutableMapOf<String, CloudPhoneHashMatch>()
        val uniqueHashes = hashByContactId.values.distinct()
        for (chunk in uniqueHashes.chunked(10)) {
            try {
                val snap = withTimeoutOrNull(3500L) {
                    db.collection("phone_hashes")
                        .whereIn("phoneHash", chunk)
                        .get()
                        .await()
                }
                snap?.documents?.forEach { doc ->
                    val parsed = runCatching {
                        doc.toObject(
                            CloudPhoneHashMatch::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }.getOrNull() ?: return@forEach
                    val hash = parsed.phoneHash.ifBlank { doc.id }
                    if (parsed.uid.isNotBlank() && parsed.uid != currentUid) {
                        matchesByHash[hash] = parsed
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("PlaspamContactsRepo", "matchDeviceContactsWithPlaspam chunk skipped: ${e.message}")
            }
        }

        return contacts.map { contact ->
            val hash = hashByContactId[contact.id]
            val match = if (hash != null) matchesByHash[hash] else null
            if (match != null) {
                val parts = match.displayName.trim().split(Regex("\\s+"), limit = 2)
                contact.copy(
                    firstName = parts.firstOrNull()?.ifBlank { null } ?: contact.firstName,
                    lastName = parts.getOrNull(1)?.ifBlank { null } ?: contact.lastName,
                    displayName = match.displayName.ifBlank { contact.displayName },
                    matchedPlaspamUid = match.uid,
                    matchedPlaspamUsername = match.username.removePrefix("@"),
                    matchedPlaspamDisplayName = match.displayName,
                    matchedPlaspamAvatarUrl = match.profilePhoto,
                    isVerified = match.isVerified
                )
            } else {
                contact
            }
        }.sortedWith(
            compareByDescending<DetectedDeviceContact> { !it.matchedPlaspamUid.isNullOrBlank() }
                .thenBy { it.displayName.lowercase() }
        )
    }
}
