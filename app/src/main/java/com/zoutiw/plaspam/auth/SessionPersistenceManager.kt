package com.zoutiw.plaspam.auth

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import com.zoutiw.plaspam.data.model.AppLanguage
import com.zoutiw.plaspam.data.model.SUPPORTED_COUNTRIES
import java.io.File

/**
 * Multi-layered, update-safe session persistence manager for Plaspam.
 * Uses fail-closed AES-GCM encryption for disk snapshots and sensitive identity fields,
 * plus an in-memory cache so activity exit/reopen never blocks the main thread.
 */
class SessionPersistenceManager(context: Context) {

    private val appContext = context.applicationContext

    private val identityPrefs: SharedPreferences = appContext.getSharedPreferences(
        IDENTITY_PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val primarySessionPrefs: SharedPreferences = appContext.getSharedPreferences(
        PRIMARY_SESSION_PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val snapshotFile: File
        get() = File(appContext.filesDir, SNAPSHOT_FILE_NAME)

    private val snapshotBackupFile: File
        get() = File(appContext.filesDir, "$SNAPSHOT_FILE_NAME.bak")

    private fun scrubLegacyDeviceProtectedStoreIfPresent() {
        runCatching {
            val dpPrefs = appContext.createDeviceProtectedStorageContext()
                .getSharedPreferences(DP_SESSION_PREFS_NAME, Context.MODE_PRIVATE)
            if (dpPrefs.all.isNotEmpty()) {
                dpPrefs.edit().clear().apply()
            }
        }
    }

    /**
     * Fast non-blocking peek used during Activity/ViewModel init to avoid disk/Keystore work
     * on the UI thread when a snapshot has already been loaded or saved in this process.
     */
    fun peekCachedSnapshot(): PersistedSessionSnapshot? {
        val cached = inMemorySnapshot ?: return null
        val storeClearedExternally = !snapshotFile.exists() && !primarySessionPrefs.contains(KEY_LAST_UPDATED_MS)
        if (storeClearedExternally) {
            inMemorySnapshot = null
            return null
        }
        return cached
    }

    fun getCurrentVersionInfo(): Pair<Long, Long> {
        cachedVersionInfo?.let { return it }
        return try {
            val pkgInfo = appContext.packageManager.getPackageInfo(appContext.packageName, 0)
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode.toLong()
            }
            (versionCode to pkgInfo.lastUpdateTime).also { cachedVersionInfo = it }
        } catch (_: Exception) {
            1L to 0L
        }
    }

    @Synchronized
    fun reconcileAndLoadSnapshot(): PersistedSessionSnapshot? {
        scrubLegacyDeviceProtectedStoreIfPresent()
        val (currentVersionCode, currentUpdateTime) = getCurrentVersionInfo()

        val primarySnapshot = SessionStorageCodec.readFromSharedPrefs(primarySessionPrefs)
        val fileSnapshot = SessionStorageCodec.readFromFile(snapshotFile)
        val backupSnapshot = SessionStorageCodec.readFromFile(snapshotBackupFile)
        val identitySnapshot = SessionStorageCodec.readFromIdentityPrefs(identityPrefs)

        val candidates = listOfNotNull(
            primarySnapshot,
            fileSnapshot,
            backupSnapshot,
            identitySnapshot
        )

        if (candidates.isEmpty()) {
            inMemorySnapshot = null
            return null
        }

        val mostRecent = candidates.maxByOrNull { it.lastUpdatedEpochMs }
        if (mostRecent != null && mostRecent.explicitlyLoggedOut) {
            val needsSync = primarySnapshot?.explicitlyLoggedOut != true ||
                fileSnapshot?.explicitlyLoggedOut != true
            if (needsSync) {
                persistToAllStores(mostRecent)
            } else {
                inMemorySnapshot = mostRecent
            }
            return mostRecent
        }

        val bestSnapshot = candidates
            .filter { !it.explicitlyLoggedOut }
            .maxWithOrNull(
                compareBy<PersistedSessionSnapshot> { it.isAuthenticatedSession }
                    .thenBy { it.uid.isNotBlank() }
                    .thenBy { it.lastUpdatedEpochMs }
            ) ?: mostRecent ?: return null

        val wasAppUpdated = bestSnapshot.lastAppVersionCode != currentVersionCode ||
            bestSnapshot.lastPackageUpdateTime != currentUpdateTime

        val reconciled = if (wasAppUpdated) {
            bestSnapshot.copy(
                lastAppVersionCode = currentVersionCode,
                lastPackageUpdateTime = currentUpdateTime,
                lastUpdatedEpochMs = maxOf(bestSnapshot.lastUpdatedEpochMs, System.currentTimeMillis())
            )
        } else {
            bestSnapshot
        }

        val needsCrossStoreHealing = wasAppUpdated ||
            primarySnapshot != reconciled ||
            fileSnapshot != reconciled
        if (needsCrossStoreHealing) {
            persistToAllStores(reconciled)
        } else {
            inMemorySnapshot = reconciled
        }
        return reconciled
    }

    @Synchronized
    fun saveFromUiState(
        state: AuthUiState,
        welcomeLanguageCode: String? = null,
        explicitlyLoggedOut: Boolean = false
    ) {
        val existing = inMemorySnapshot ?: reconcileAndLoadSnapshot()
        val (currentVersionCode, currentUpdateTime) = getCurrentVersionInfo()
        val now = System.currentTimeMillis()

        val resolvedUid = state.currentUserId?.takeIf { it.isNotBlank() }
            ?: if (!explicitlyLoggedOut) existing?.uid.orEmpty() else ""

        val sameUser = !explicitlyLoggedOut && resolvedUid == existing?.uid
        val resolvedUsername = state.usernameInput.ifBlank { if (sameUser) existing?.username.orEmpty() else "" }
        val resolvedDisplayName = state.displayName.ifBlank { if (sameUser) existing?.displayName.orEmpty() else "" }
        val resolvedPhone = state.phoneNumberE164.ifBlank { if (sameUser) existing?.phoneNumberE164.orEmpty() else "" }
        val resolvedBio = state.bioInput.ifBlank { if (sameUser) existing?.bio.orEmpty() else "" }
        val resolvedPhoto = state.photoUrl.ifBlank { if (sameUser) existing?.photoUrl.orEmpty() else "" }
        val resolvedCover = state.coverUrl.ifBlank { if (sameUser) existing?.coverUrl.orEmpty() else "" }
        val resolvedOnboarding = state.onboardingCompleted ||
            (sameUser && resolvedUid.isNotBlank() && existing?.onboardingCompleted == true) ||
            state.step == AuthStep.AUTHENTICATED

        val resolvedStep = when {
            explicitlyLoggedOut -> AuthStep.WELCOME
            state.step == AuthStep.LOADING && existing != null -> existing.lastAuthStep
            else -> state.step
        }

        val snapshot = PersistedSessionSnapshot(
            uid = if (explicitlyLoggedOut) "" else resolvedUid,
            email = if (explicitlyLoggedOut) "" else state.email.ifBlank { existing?.email.orEmpty() },
            phoneNumberE164 = if (explicitlyLoggedOut) "" else resolvedPhone,
            phoneVerified = if (explicitlyLoggedOut) false else (state.phoneVerified || resolvedPhone.isNotBlank()),
            username = if (explicitlyLoggedOut) "" else resolvedUsername.trim(),
            displayName = if (explicitlyLoggedOut) "" else resolvedDisplayName.trim(),
            bio = if (explicitlyLoggedOut) "" else resolvedBio.trim(),
            photoUrl = if (explicitlyLoggedOut) "" else resolvedPhoto.trim(),
            coverUrl = if (explicitlyLoggedOut) "" else resolvedCover.trim(),
            accountStatus = state.accountStatus,
            userRole = state.userRole,
            isVerifiedBadge = state.isVerifiedBadge || (existing?.isVerifiedBadge == true && !explicitlyLoggedOut),
            onboardingCompleted = if (explicitlyLoggedOut) false else resolvedOnboarding,
            discoverableByPhone = state.privacySettings.discoverableByPhone,
            showPhoneNumber = state.privacySettings.showPhoneNumber,
            showEmail = state.privacySettings.showEmail,
            emailVisibility = state.privacySettings.emailVisibility.wireValue,
            phoneVisibility = state.privacySettings.phoneVisibility.wireValue,
            showActivityStatus = state.privacySettings.showActivityStatus,
            activityStatusVisibility = state.privacySettings.activityStatusVisibility.wireValue,
            showLastSeen = state.privacySettings.showLastSeen,
            showBioAndDetails = state.privacySettings.showBioAndDetails,
            isBiometricEnabled = state.isBiometricEnabled,
            lastAuthStep = resolvedStep,
            selectedCountryIso = state.selectedCountry.isoCode,
            welcomeLanguageCode = welcomeLanguageCode ?: existing?.welcomeLanguageCode ?: "ht",
            explicitlyLoggedOut = explicitlyLoggedOut,
            lastUpdatedEpochMs = now,
            lastAppVersionCode = currentVersionCode,
            lastPackageUpdateTime = currentUpdateTime
        )

        persistToAllStores(snapshot)
    }

    @Synchronized
    fun saveWelcomeLanguageCode(languageCode: String) {
        val existing = inMemorySnapshot ?: reconcileAndLoadSnapshot() ?: PersistedSessionSnapshot()
        val (currentVersionCode, currentUpdateTime) = getCurrentVersionInfo()
        val updated = existing.copy(
            welcomeLanguageCode = languageCode,
            lastUpdatedEpochMs = System.currentTimeMillis(),
            lastAppVersionCode = currentVersionCode,
            lastPackageUpdateTime = currentUpdateTime
        )
        persistToAllStores(updated)

        runCatching {
            val settingsPrefs = appContext.getSharedPreferences(SETTINGS_PREFS_NAME, Context.MODE_PRIVATE)
            val matched = AppLanguage.entries.find { it.code.equals(languageCode, ignoreCase = true) }
                ?: AppLanguage.KREYOL
            settingsPrefs.edit()
                .putString("pref_language_code", languageCode)
                .putInt("pref_language", matched.ordinal)
                .apply()
        }
    }

    fun getWelcomeLanguageCode(): String {
        runCatching {
            val settingsPrefs = appContext.getSharedPreferences(SETTINGS_PREFS_NAME, Context.MODE_PRIVATE)
            val savedCode = settingsPrefs.getString("pref_language_code", null)
            if (!savedCode.isNullOrBlank()) return savedCode
            val langOrdinal = settingsPrefs.getInt("pref_language", -1)
            if (langOrdinal in AppLanguage.entries.indices) {
                return AppLanguage.entries[langOrdinal].code
            }
        }
        return (inMemorySnapshot ?: reconcileAndLoadSnapshot())?.welcomeLanguageCode?.ifBlank { "ht" } ?: "ht"
    }

    @Synchronized
    fun clearActiveSessionOnExplicitLogout(keepUserProfileRecordForUid: String? = null) {
        val existing = inMemorySnapshot ?: reconcileAndLoadSnapshot()
        val (currentVersionCode, currentUpdateTime) = getCurrentVersionInfo()
        val loggedOutSnapshot = PersistedSessionSnapshot(
            uid = "",
            selectedCountryIso = existing?.selectedCountryIso ?: SUPPORTED_COUNTRIES.first().isoCode,
            welcomeLanguageCode = existing?.welcomeLanguageCode ?: "ht",
            isBiometricEnabled = existing?.isBiometricEnabled ?: true,
            lastAuthStep = AuthStep.WELCOME,
            explicitlyLoggedOut = true,
            lastUpdatedEpochMs = System.currentTimeMillis(),
            lastAppVersionCode = currentVersionCode,
            lastPackageUpdateTime = currentUpdateTime
        )
        SessionStorageCodec.clearActiveUid(identityPrefs)
        persistToAllStores(loggedOutSnapshot)
    }

    @Synchronized
    private fun persistToAllStores(snapshot: PersistedSessionSnapshot) {
        scrubLegacyDeviceProtectedStoreIfPresent()
        inMemorySnapshot = snapshot
        SessionStorageCodec.writeToSharedPrefs(primarySessionPrefs, snapshot)
        SessionStorageCodec.writeToIdentityPrefs(identityPrefs, snapshot)
        SessionStorageCodec.writeToFile(appContext, snapshotFile, snapshotBackupFile, snapshot)
    }

    companion object {
        private const val SETTINGS_PREFS_NAME = "plaspam_app_settings"
        private const val IDENTITY_PREFS_NAME = "plaspam_verified_identity_prefs"
        private const val PRIMARY_SESSION_PREFS_NAME = "plaspam_update_safe_session_store"
        private const val DP_SESSION_PREFS_NAME = "plaspam_dp_session_store"
        private const val SNAPSHOT_FILE_NAME = "plaspam_session_snapshot_v1.json"
        private const val KEY_LAST_UPDATED_MS = "last_updated_ms"

        @Volatile
        private var inMemorySnapshot: PersistedSessionSnapshot? = null

        @Volatile
        private var cachedVersionInfo: Pair<Long, Long>? = null
    }
}
