package com.zoutiw.plaspam.auth


import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.zoutiw.plaspam.data.local.PlaspamLegacyPrefsMigrator
import com.zoutiw.plaspam.data.model.AccountStatus
import com.zoutiw.plaspam.data.model.ActivityStatusAudience
import com.zoutiw.plaspam.data.model.CountryDialCode
import com.zoutiw.plaspam.data.model.ProfileVisibilityAudience
import com.zoutiw.plaspam.data.model.SUPPORTED_COUNTRIES
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UserRole
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class PersistedSessionSnapshot(
    val uid: String = "",
    val email: String = "",
    val phoneNumberE164: String = "",
    val phoneVerified: Boolean = false,
    val username: String = "",
    val displayName: String = "",
    val bio: String = "",
    val photoUrl: String = "",
    val accountStatus: AccountStatus = AccountStatus.ACTIVE,
    val userRole: UserRole = UserRole.USER,
    val isVerifiedBadge: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val discoverableByPhone: Boolean = true,
    val showPhoneNumber: Boolean = false,
    val showEmail: Boolean = false,
    val emailVisibility: String = ProfileVisibilityAudience.ONLY_ME.wireValue,
    val phoneVisibility: String = ProfileVisibilityAudience.ONLY_ME.wireValue,
    val showActivityStatus: Boolean = true,
    val activityStatusVisibility: String = ActivityStatusAudience.EVERYONE.wireValue,
    val showLastSeen: Boolean = true,
    val showBioAndDetails: Boolean = true,
    val isBiometricEnabled: Boolean = true,
    val lastAuthStep: AuthStep = AuthStep.WELCOME,
    val selectedCountryIso: String = SUPPORTED_COUNTRIES.first().isoCode,
    val localPhoneInput: String = "",
    val verificationId: String? = null,
    val welcomeLanguageCode: String = "ht",
    val explicitlyLoggedOut: Boolean = false,
    val lastUpdatedEpochMs: Long = 0L,
    val lastAppVersionCode: Long = 0L,
    val lastPackageUpdateTime: Long = 0L
) {
    fun toUserPrivacySettings(): UserPrivacySettings {
        return UserPrivacySettings(
            discoverableByPhone = discoverableByPhone,
            showPhoneNumber = showPhoneNumber,
            showEmail = showEmail,
            emailVisibility = ProfileVisibilityAudience.fromWire(emailVisibility),
            phoneVisibility = ProfileVisibilityAudience.fromWire(phoneVisibility),
            showActivityStatus = showActivityStatus,
            activityStatusVisibility = ActivityStatusAudience.fromWire(activityStatusVisibility),
            showLastSeen = showLastSeen,
            showBioAndDetails = showBioAndDetails
        )
    }
    val isAuthenticatedSession: Boolean
        get() = !explicitlyLoggedOut &&
                uid.isNotBlank() &&
                accountStatus == AccountStatus.ACTIVE &&
                (lastAuthStep == AuthStep.AUTHENTICATED || (username.length >= 3 && onboardingCompleted))

    val hasResumableOnboardingOrAuthProgress: Boolean
        get() = !explicitlyLoggedOut && (
                uid.isNotBlank() ||
                        localPhoneInput.isNotBlank() ||
                        phoneNumberE164.isNotBlank() ||
                        lastAuthStep in setOf(
                    AuthStep.PHONE_INPUT,
                    AuthStep.OTP_VERIFY,
                    AuthStep.USERNAME_SETUP,
                    AuthStep.PROFILE_SETUP,
                    AuthStep.CONTACT_DISCOVERY,
                    AuthStep.AUTHENTICATED
                )
                )

    fun resolveSelectedCountry(): CountryDialCode {
        return SUPPORTED_COUNTRIES.firstOrNull {
            it.isoCode.equals(selectedCountryIso, ignoreCase = true)
        } ?: SUPPORTED_COUNTRIES.first()
    }

    fun resolveEffectiveAuthStep(): AuthStep {
        if (explicitlyLoggedOut) return AuthStep.WELCOME
        if (accountStatus != AccountStatus.ACTIVE && uid.isNotBlank()) {
            return AuthStep.ACCOUNT_RESTRICTED
        }
        if (isAuthenticatedSession) {
            return AuthStep.AUTHENTICATED
        }
        if (uid.isNotBlank() && phoneVerified) {
            return when {
                username.length < 3 -> AuthStep.USERNAME_SETUP
                !onboardingCompleted -> AuthStep.PROFILE_SETUP
                lastAuthStep == AuthStep.CONTACT_DISCOVERY -> AuthStep.CONTACT_DISCOVERY
                else -> AuthStep.AUTHENTICATED
            }
        }
        return when (lastAuthStep) {
            AuthStep.PHONE_INPUT -> AuthStep.PHONE_INPUT
            AuthStep.OTP_VERIFY -> if (!verificationId.isNullOrBlank() && phoneNumberE164.isNotBlank()) {
                AuthStep.OTP_VERIFY
            } else {
                AuthStep.PHONE_INPUT
            }
            AuthStep.USERNAME_SETUP -> if (uid.isNotBlank()) AuthStep.USERNAME_SETUP else AuthStep.PHONE_INPUT
            AuthStep.PROFILE_SETUP -> if (uid.isNotBlank()) AuthStep.PROFILE_SETUP else AuthStep.PHONE_INPUT
            AuthStep.CONTACT_DISCOVERY -> if (uid.isNotBlank()) AuthStep.CONTACT_DISCOVERY else AuthStep.PHONE_INPUT
            else -> AuthStep.WELCOME
        }
    }
}

/**
 * Multi-layered, update-safe session persistence manager.
 * Guarantees that user sessions, verified identities, and in-progress authentication states
 * survive APK updates, version upgrades, process restarts, and database migrations.
 */
class SessionPersistenceManager(context: Context) {

    private val appContext = context.applicationContext

    private val legacyIdentityPrefs: SharedPreferences = appContext.getSharedPreferences(
        LEGACY_IDENTITY_PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val primarySessionPrefs: SharedPreferences = appContext.getSharedPreferences(
        PRIMARY_SESSION_PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val deviceProtectedPrefs: SharedPreferences? = runCatching {
        appContext.createDeviceProtectedStorageContext()
            .getSharedPreferences(DP_SESSION_PREFS_NAME, Context.MODE_PRIVATE)
    }.getOrNull()

    private val snapshotFile: File
        get() = File(appContext.filesDir, SNAPSHOT_FILE_NAME)

    private val snapshotBackupFile: File
        get() = File(appContext.filesDir, "$SNAPSHOT_FILE_NAME.bak")

    init {
        migrateLegacyStoresIfNeeded()
    }

    @Synchronized
    private fun migrateLegacyStoresIfNeeded() {
        val settingsPrefs = appContext.getSharedPreferences(SETTINGS_PREFS_NAME, Context.MODE_PRIVATE)
        PlaspamLegacyPrefsMigrator.migrateIfNeeded(appContext, LEGACY_SETTINGS_PREFS_NAME, settingsPrefs)

        if (primarySessionPrefs.getBoolean(FLAG_SESSION_MIGRATED, false)) return

        runCatching {
            val oldIdentityPrefs = appContext.getSharedPreferences(OLD_LEGACY_IDENTITY_PREFS_NAME, Context.MODE_PRIVATE)
            val oldPrimaryPrefs = appContext.getSharedPreferences(OLD_PRIMARY_SESSION_PREFS_NAME, Context.MODE_PRIVATE)
            val oldDpPrefs = runCatching {
                appContext.createDeviceProtectedStorageContext()
                    .getSharedPreferences(OLD_DP_SESSION_PREFS_NAME, Context.MODE_PRIVATE)
            }.getOrNull()
            val oldSnapshotFile = File(appContext.filesDir, OLD_SNAPSHOT_FILE_NAME)
            val oldSnapshotBackup = File(appContext.filesDir, "$OLD_SNAPSHOT_FILE_NAME.bak")
            val oldSnapshotTemp = File(appContext.filesDir, "$OLD_SNAPSHOT_FILE_NAME.tmp")

            val legacyCandidates = listOfNotNull(
                readFromSharedPrefs(oldPrimaryPrefs),
                oldDpPrefs?.let { readFromSharedPrefs(it) },
                readFromFile(oldSnapshotFile),
                readFromFile(oldSnapshotBackup),
                readFromIdentityPrefs(oldIdentityPrefs)
            ).filter { snap ->
                val uid = snap.uid.trim()
                val isDemoUid = uid == "usr_guest" ||
                    uid == "gwow_user" ||
                    uid == "usr_marcus_205" ||
                    uid == "usr_sarah_102" ||
                    uid.startsWith("mock_")
                val hasDemoMedia = snap.photoUrl.contains("unsplash.com", ignoreCase = true) ||
                    snap.photoUrl.contains("commondatastorage.googleapis.com", ignoreCase = true)
                !isDemoUid && !hasDemoMedia && (uid.isNotBlank() || snap.explicitlyLoggedOut || snap.welcomeLanguageCode.isNotBlank())
            }

            if (legacyCandidates.isNotEmpty() && readFromSharedPrefs(primarySessionPrefs) == null) {
                val bestLegacy = legacyCandidates
                    .filter { !it.explicitlyLoggedOut }
                    .maxWithOrNull(
                        compareBy<PersistedSessionSnapshot> { it.isAuthenticatedSession }
                            .thenBy { it.uid.isNotBlank() && it.phoneVerified }
                            .thenBy { it.lastUpdatedEpochMs }
                    ) ?: legacyCandidates.maxByOrNull { it.lastUpdatedEpochMs }

                if (bestLegacy != null) {
                    persistToAllStores(bestLegacy)
                }
            }

            PlaspamLegacyPrefsMigrator.migrateIfNeeded(
                context = appContext,
                legacyPrefsName = OLD_LEGACY_IDENTITY_PREFS_NAME,
                targetPrefs = legacyIdentityPrefs,
                skipDemoEntries = true
            )

            oldIdentityPrefs.edit().clear().apply()
            oldPrimaryPrefs.edit().clear().apply()
            oldDpPrefs?.edit()?.clear()?.apply()
            oldSnapshotFile.delete()
            oldSnapshotBackup.delete()
            oldSnapshotTemp.delete()
        }

        primarySessionPrefs.edit().putBoolean(FLAG_SESSION_MIGRATED, true).apply()
    }

    fun getCurrentVersionInfo(): Pair<Long, Long> {
        return try {
            val pkgInfo = appContext.packageManager.getPackageInfo(appContext.packageName, 0)
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode.toLong()
            }
            versionCode to pkgInfo.lastUpdateTime
        } catch (_: Exception) {
            1L to 0L
        }
    }

    /**
     * Reconciles all storage layers (Primary SharedPreferences, Device-Protected Storage,
     * Internal JSON Snapshot, and Legacy Identity SharedPreferences).
     * If an app update occurred (`versionCode` or `lastUpdateTime` changed), it automatically
     * heals and synchronizes the active session across all layers so the session is never lost.
     */
    @Synchronized
    fun reconcileAndLoadSnapshot(): PersistedSessionSnapshot? {
        val (currentVersionCode, currentUpdateTime) = getCurrentVersionInfo()

        val primarySnapshot = readFromSharedPrefs(primarySessionPrefs)
        val dpSnapshot = deviceProtectedPrefs?.let { readFromSharedPrefs(it) }
        val fileSnapshot = readFromFile(snapshotFile)
        val backupSnapshot = readFromFile(snapshotBackupFile)
        val legacySnapshot = readFromLegacyIdentityPrefs()

        val candidates = listOfNotNull(
            primarySnapshot,
            dpSnapshot,
            fileSnapshot,
            backupSnapshot,
            legacySnapshot
        )

        if (candidates.isEmpty()) return null

        // If the most recently updated snapshot is an explicit logout, respect it and do not resurrect old sessions
        val mostRecent = candidates.maxByOrNull { it.lastUpdatedEpochMs }
        if (mostRecent != null && mostRecent.explicitlyLoggedOut) {
            val needsSync = primarySnapshot?.explicitlyLoggedOut != true ||
                (deviceProtectedPrefs != null && dpSnapshot?.explicitlyLoggedOut != true) ||
                fileSnapshot?.explicitlyLoggedOut != true
            if (needsSync) {
                persistToAllStores(mostRecent)
            }
            return mostRecent
        }

        // Prioritize non-logged-out authenticated sessions first, then the most recently updated snapshot
        val bestSnapshot = candidates
            .filter { !it.explicitlyLoggedOut }
            .maxWithOrNull(
                compareBy<PersistedSessionSnapshot> { it.isAuthenticatedSession }
                    .thenBy { it.uid.isNotBlank() && it.phoneVerified }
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
            (deviceProtectedPrefs != null && dpSnapshot != reconciled) ||
            fileSnapshot != reconciled
        if (needsCrossStoreHealing) {
            persistToAllStores(reconciled)
        }
        return reconciled
    }

    @Synchronized
    fun saveFromUiState(
        state: AuthUiState,
        welcomeLanguageCode: String? = null,
        explicitlyLoggedOut: Boolean = false
    ) {
        val existing = reconcileAndLoadSnapshot()
        val (currentVersionCode, currentUpdateTime) = getCurrentVersionInfo()
        val now = System.currentTimeMillis()

        val resolvedUid = state.currentUserId?.takeIf { it.isNotBlank() }
            ?: if (!explicitlyLoggedOut) existing?.uid.orEmpty() else ""

        val resolvedUsername = state.usernameInput.ifBlank {
            if (!explicitlyLoggedOut && resolvedUid == existing?.uid) existing.username else ""
        }
        val resolvedDisplayName = state.displayName.ifBlank {
            if (!explicitlyLoggedOut && resolvedUid == existing?.uid) existing.displayName else ""
        }
        val resolvedPhone = state.phoneNumberE164.ifBlank {
            if (!explicitlyLoggedOut && resolvedUid == existing?.uid) existing.phoneNumberE164 else ""
        }
        val resolvedBio = state.bioInput.ifBlank {
            if (!explicitlyLoggedOut && resolvedUid == existing?.uid) existing.bio else ""
        }
        val resolvedPhoto = state.photoUrl.ifBlank {
            if (!explicitlyLoggedOut && resolvedUid == existing?.uid) existing.photoUrl else ""
        }
        val resolvedOnboarding = state.onboardingCompleted ||
                (!explicitlyLoggedOut && resolvedUid.isNotBlank() && resolvedUid == existing?.uid && existing.onboardingCompleted) ||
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
            localPhoneInput = if (explicitlyLoggedOut) "" else state.localPhoneInput,
            verificationId = if (explicitlyLoggedOut) null else state.verificationId,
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
        val existing = reconcileAndLoadSnapshot() ?: PersistedSessionSnapshot()
        val (currentVersionCode, currentUpdateTime) = getCurrentVersionInfo()
        val updated = existing.copy(
            welcomeLanguageCode = languageCode,
            lastUpdatedEpochMs = System.currentTimeMillis(),
            lastAppVersionCode = currentVersionCode,
            lastPackageUpdateTime = currentUpdateTime
        )
        persistToAllStores(updated)

        // Seamless bidirectional synchronization to SettingsManager preferences
        try {
            val settingsPrefs = appContext.getSharedPreferences(SETTINGS_PREFS_NAME, Context.MODE_PRIVATE)
            val matched = com.zoutiw.plaspam.data.model.AppLanguage.entries.find { it.code.equals(languageCode, ignoreCase = true) }
                ?: com.zoutiw.plaspam.data.model.AppLanguage.KREYOL
            settingsPrefs.edit()
                .putString("pref_language_code", languageCode)
                .putInt("pref_language", matched.ordinal)
                .apply()
        } catch (_: Throwable) {}
    }

    fun getWelcomeLanguageCode(): String {
        try {
            val settingsPrefs = appContext.getSharedPreferences(SETTINGS_PREFS_NAME, Context.MODE_PRIVATE)
            val savedCode = settingsPrefs.getString("pref_language_code", null)
            if (!savedCode.isNullOrBlank()) {
                return savedCode
            }
            val langOrdinal = settingsPrefs.getInt("pref_language", -1)
            if (langOrdinal in com.zoutiw.plaspam.data.model.AppLanguage.entries.indices) {
                return com.zoutiw.plaspam.data.model.AppLanguage.entries[langOrdinal].code
            }
        } catch (_: Throwable) {}
        return reconcileAndLoadSnapshot()?.welcomeLanguageCode?.ifBlank { "ht" } ?: "ht"
    }

    @Synchronized
    fun clearActiveSessionOnExplicitLogout(keepUserProfileRecordForUid: String? = null) {
        val existing = reconcileAndLoadSnapshot()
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
        legacyIdentityPrefs.edit().remove("active_phone_uid").apply()
        persistToAllStores(loggedOutSnapshot)
    }

    @Synchronized
    private fun persistToAllStores(snapshot: PersistedSessionSnapshot) {
        writeToSharedPrefs(primarySessionPrefs, snapshot)
        deviceProtectedPrefs?.let { writeToSharedPrefs(it, snapshot) }
        writeToLegacyIdentityPrefs(snapshot)
        writeToFile(snapshot)
    }

    private fun writeToSharedPrefs(prefs: SharedPreferences, snapshot: PersistedSessionSnapshot) {
        prefs.edit()
            .putString(KEY_UID, snapshot.uid)
            .putString(KEY_EMAIL, snapshot.email)
            .putString(KEY_PHONE_E164, snapshot.phoneNumberE164)
            .putBoolean(KEY_PHONE_VERIFIED, snapshot.phoneVerified)
            .putString(KEY_USERNAME, snapshot.username)
            .putString(KEY_DISPLAY_NAME, snapshot.displayName)
            .putString(KEY_BIO, snapshot.bio)
            .putString(KEY_PHOTO_URL, snapshot.photoUrl)
            .putString(KEY_ACCOUNT_STATUS, snapshot.accountStatus.wireValue)
            .putString(KEY_USER_ROLE, snapshot.userRole.wireValue)
            .putBoolean(KEY_VERIFIED_BADGE, snapshot.isVerifiedBadge)
            .putBoolean(KEY_ONBOARDING_COMPLETED, snapshot.onboardingCompleted)
            .putBoolean(KEY_DISCOVERABLE_BY_PHONE, snapshot.discoverableByPhone)
            .putBoolean(KEY_SHOW_PHONE, snapshot.showPhoneNumber)
            .putBoolean(KEY_SHOW_EMAIL, snapshot.showEmail)
            .putString(KEY_EMAIL_VISIBILITY, snapshot.emailVisibility)
            .putString(KEY_PHONE_VISIBILITY, snapshot.phoneVisibility)
            .putBoolean(KEY_SHOW_ACTIVITY_STATUS, snapshot.showActivityStatus)
            .putString(KEY_ACTIVITY_STATUS_VISIBILITY, snapshot.activityStatusVisibility)
            .putBoolean(KEY_SHOW_LAST_SEEN, snapshot.showLastSeen)
            .putBoolean(KEY_SHOW_BIO_AND_DETAILS, snapshot.showBioAndDetails)
            .putBoolean(KEY_BIOMETRIC_ENABLED, snapshot.isBiometricEnabled)
            .putString(KEY_LAST_AUTH_STEP, snapshot.lastAuthStep.name)
            .putString(KEY_SELECTED_COUNTRY_ISO, snapshot.selectedCountryIso)
            .putString(KEY_LOCAL_PHONE_INPUT, snapshot.localPhoneInput)
            .putString(KEY_VERIFICATION_ID, snapshot.verificationId.orEmpty())
            .putString(KEY_WELCOME_LANG_CODE, snapshot.welcomeLanguageCode)
            .putBoolean(KEY_EXPLICITLY_LOGGED_OUT, snapshot.explicitlyLoggedOut)
            .putLong(KEY_LAST_UPDATED_MS, snapshot.lastUpdatedEpochMs)
            .putLong(KEY_LAST_VERSION_CODE, snapshot.lastAppVersionCode)
            .putLong(KEY_LAST_PKG_UPDATE_TIME, snapshot.lastPackageUpdateTime)
            .apply()
    }

    private fun readFromSharedPrefs(prefs: SharedPreferences): PersistedSessionSnapshot? = runCatching {
        if (!prefs.contains(KEY_LAST_UPDATED_MS) && !prefs.contains(KEY_UID)) return@runCatching null
        val stepName = prefs.getString(KEY_LAST_AUTH_STEP, AuthStep.WELCOME.name).orEmpty()
        val parsedStep = runCatching { AuthStep.valueOf(stepName) }.getOrDefault(AuthStep.WELCOME)
        val showPhone = prefs.getBoolean(KEY_SHOW_PHONE, false)
        val showEmailVal = prefs.getBoolean(KEY_SHOW_EMAIL, false)
        val showActivity = prefs.getBoolean(KEY_SHOW_ACTIVITY_STATUS, true)
        PersistedSessionSnapshot(
            uid = prefs.getString(KEY_UID, "").orEmpty(),
            email = prefs.getString(KEY_EMAIL, "").orEmpty(),
            phoneNumberE164 = prefs.getString(KEY_PHONE_E164, "").orEmpty(),
            phoneVerified = prefs.getBoolean(KEY_PHONE_VERIFIED, false),
            username = prefs.getString(KEY_USERNAME, "").orEmpty(),
            displayName = prefs.getString(KEY_DISPLAY_NAME, "").orEmpty(),
            bio = prefs.getString(KEY_BIO, "").orEmpty(),
            photoUrl = prefs.getString(KEY_PHOTO_URL, "").orEmpty(),
            accountStatus = AccountStatus.fromWire(prefs.getString(KEY_ACCOUNT_STATUS, AccountStatus.ACTIVE.wireValue)),
            userRole = UserRole.fromWire(prefs.getString(KEY_USER_ROLE, UserRole.USER.wireValue)),
            isVerifiedBadge = prefs.getBoolean(KEY_VERIFIED_BADGE, false),
            onboardingCompleted = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false),
            discoverableByPhone = prefs.getBoolean(KEY_DISCOVERABLE_BY_PHONE, true),
            showPhoneNumber = showPhone,
            showEmail = showEmailVal,
            emailVisibility = prefs.getString(
                KEY_EMAIL_VISIBILITY,
                if (showEmailVal) ProfileVisibilityAudience.EVERYONE.wireValue else ProfileVisibilityAudience.ONLY_ME.wireValue
            ).orEmpty(),
            phoneVisibility = prefs.getString(
                KEY_PHONE_VISIBILITY,
                if (showPhone) ProfileVisibilityAudience.EVERYONE.wireValue else ProfileVisibilityAudience.ONLY_ME.wireValue
            ).orEmpty(),
            showActivityStatus = showActivity,
            activityStatusVisibility = prefs.getString(
                KEY_ACTIVITY_STATUS_VISIBILITY,
                if (showActivity) ActivityStatusAudience.EVERYONE.wireValue else ActivityStatusAudience.NOBODY.wireValue
            ).orEmpty(),
            showLastSeen = prefs.getBoolean(KEY_SHOW_LAST_SEEN, true),
            showBioAndDetails = prefs.getBoolean(KEY_SHOW_BIO_AND_DETAILS, true),
            isBiometricEnabled = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, true),
            lastAuthStep = parsedStep,
            selectedCountryIso = prefs.getString(KEY_SELECTED_COUNTRY_ISO, SUPPORTED_COUNTRIES.first().isoCode).orEmpty(),
            localPhoneInput = prefs.getString(KEY_LOCAL_PHONE_INPUT, "").orEmpty(),
            verificationId = prefs.getString(KEY_VERIFICATION_ID, null)?.ifBlank { null },
            welcomeLanguageCode = prefs.getString(KEY_WELCOME_LANG_CODE, "ht").orEmpty().ifBlank { "ht" },
            explicitlyLoggedOut = prefs.getBoolean(KEY_EXPLICITLY_LOGGED_OUT, false),
            lastUpdatedEpochMs = prefs.getLong(KEY_LAST_UPDATED_MS, 0L),
            lastAppVersionCode = prefs.getLong(KEY_LAST_VERSION_CODE, 0L),
            lastPackageUpdateTime = prefs.getLong(KEY_LAST_PKG_UPDATE_TIME, 0L)
        )
    }.getOrNull()

    private fun writeToLegacyIdentityPrefs(snapshot: PersistedSessionSnapshot) {
        val uid = snapshot.uid
        if (uid.isBlank() || snapshot.explicitlyLoggedOut) return
        val normalizedUsername = snapshot.username.trim().lowercase()
        val oldUsername = runCatching {
            legacyIdentityPrefs.getString("user_${uid}_username", null)?.trim()?.lowercase().orEmpty()
        }.getOrDefault("")
        val editor = legacyIdentityPrefs.edit()
            .putString("active_phone_uid", uid)
            .putString("user_${uid}_phone", snapshot.phoneNumberE164)
            .putString("user_${uid}_username", snapshot.username.trim())
            .putString("user_${uid}_displayName", snapshot.displayName.trim())
            .putString("user_${uid}_bio", snapshot.bio.trim())
            .putString("user_${uid}_photo", snapshot.photoUrl.trim())
            .putBoolean("user_${uid}_onboarding", snapshot.onboardingCompleted)
            .putBoolean("user_${uid}_discoverable", snapshot.discoverableByPhone)
            .putBoolean("user_${uid}_showPhone", snapshot.showPhoneNumber)
            .putBoolean("user_${uid}_showEmail", snapshot.showEmail)
            .putString("user_${uid}_emailVis", snapshot.emailVisibility)
            .putString("user_${uid}_phoneVis", snapshot.phoneVisibility)
            .putBoolean("user_${uid}_showActivity", snapshot.showActivityStatus)
            .putString("user_${uid}_activityVis", snapshot.activityStatusVisibility)
            .putBoolean("user_${uid}_showLastSeen", snapshot.showLastSeen)
            .putBoolean("user_${uid}_showBioDetails", snapshot.showBioAndDetails)

        if (oldUsername.isNotBlank() && oldUsername != normalizedUsername) {
            editor.remove("uname_owner_$oldUsername")
        }
        if (normalizedUsername.length >= 3) {
            editor.putString("uname_owner_$normalizedUsername", uid)
        }
        editor.apply()
    }

    private fun readFromLegacyIdentityPrefs(): PersistedSessionSnapshot? =
        readFromIdentityPrefs(legacyIdentityPrefs)

    private fun readFromIdentityPrefs(prefs: SharedPreferences): PersistedSessionSnapshot? = runCatching {
        val activeUid = prefs.getString("active_phone_uid", null).orEmpty()
        if (activeUid.isBlank()) return@runCatching null
        val phone = prefs.getString("user_${activeUid}_phone", null).orEmpty()
        val username = prefs.getString("user_${activeUid}_username", null).orEmpty()
        val displayName = prefs.getString("user_${activeUid}_displayName", null).orEmpty()
        val bio = prefs.getString("user_${activeUid}_bio", null).orEmpty()
        val photo = prefs.getString("user_${activeUid}_photo", null).orEmpty()
        val onboardingDone = prefs.getBoolean("user_${activeUid}_onboarding", false)
        val discoverable = prefs.getBoolean("user_${activeUid}_discoverable", true)
        val showPhone = prefs.getBoolean("user_${activeUid}_showPhone", false)
        val showEmailVal = prefs.getBoolean("user_${activeUid}_showEmail", false)
        val emailVis = prefs.getString(
            "user_${activeUid}_emailVis",
            if (showEmailVal) ProfileVisibilityAudience.EVERYONE.wireValue else ProfileVisibilityAudience.ONLY_ME.wireValue
        ).orEmpty()
        val phoneVis = prefs.getString(
            "user_${activeUid}_phoneVis",
            if (showPhone) ProfileVisibilityAudience.EVERYONE.wireValue else ProfileVisibilityAudience.ONLY_ME.wireValue
        ).orEmpty()
        val showActivity = prefs.getBoolean("user_${activeUid}_showActivity", true)
        val activityVis = prefs.getString(
            "user_${activeUid}_activityVis",
            if (showActivity) ActivityStatusAudience.EVERYONE.wireValue else ActivityStatusAudience.NOBODY.wireValue
        ).orEmpty()
        val showLastSeenVal = prefs.getBoolean("user_${activeUid}_showLastSeen", true)
        val showBioDetailsVal = prefs.getBoolean("user_${activeUid}_showBioDetails", true)

        val step = when {
            username.length < 3 -> AuthStep.USERNAME_SETUP
            !onboardingDone -> AuthStep.PROFILE_SETUP
            else -> AuthStep.AUTHENTICATED
        }
        PersistedSessionSnapshot(
            uid = activeUid,
            phoneNumberE164 = phone,
            phoneVerified = phone.isNotBlank(),
            username = username,
            displayName = displayName,
            bio = bio,
            photoUrl = photo,
            onboardingCompleted = onboardingDone,
            discoverableByPhone = discoverable,
            showPhoneNumber = showPhone,
            showEmail = showEmailVal,
            emailVisibility = emailVis,
            phoneVisibility = phoneVis,
            showActivityStatus = showActivity,
            activityStatusVisibility = activityVis,
            showLastSeen = showLastSeenVal,
            showBioAndDetails = showBioDetailsVal,
            lastAuthStep = step,
            explicitlyLoggedOut = false,
            lastUpdatedEpochMs = 1L
        )
    }.getOrNull()

    private object KeystoreCryptoHelper {
        private const val KEY_ALIAS = "PlaspamSessionMasterKeyV1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"

        private fun getOrCreateSecretKey(): SecretKey? {
            return runCatching {
                val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
                if (keyStore.containsAlias(KEY_ALIAS)) {
                    (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey
                } else {
                    val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
                    keyGenerator.init(
                        KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                            .setKeySize(256)
                            .build()
                    )
                    keyGenerator.generateKey()
                }
            }.getOrNull()
        }

        fun encrypt(plainText: String): String {
            return runCatching {
                val secretKey = getOrCreateSecretKey() ?: return plainText
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, secretKey)
                val iv = cipher.iv
                val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
                val combined = ByteArray(iv.size + encrypted.size)
                System.arraycopy(iv, 0, combined, 0, iv.size)
                System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size)
                android.util.Base64.encodeToString(combined, android.util.Base64.NO_WRAP)
            }.getOrDefault(plainText)
        }

        fun decrypt(encryptedBase64: String): String {
            return runCatching {
                val secretKey = getOrCreateSecretKey() ?: return encryptedBase64
                val combined = android.util.Base64.decode(encryptedBase64, android.util.Base64.NO_WRAP)
                if (combined.size < 12) return encryptedBase64
                val iv = combined.copyOfRange(0, 12)
                val cipherBytes = combined.copyOfRange(12, combined.size)
                val cipher = Cipher.getInstance(TRANSFORMATION)
                val spec = GCMParameterSpec(128, iv)
                cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
                String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
            }.getOrDefault(encryptedBase64)
        }
    }

    private fun writeToFile(snapshot: PersistedSessionSnapshot) {
        runCatching {
            val json = JSONObject().apply {
                put(KEY_UID, snapshot.uid)
                put(KEY_EMAIL, snapshot.email)
                put(KEY_PHONE_E164, snapshot.phoneNumberE164)
                put(KEY_PHONE_VERIFIED, snapshot.phoneVerified)
                put(KEY_USERNAME, snapshot.username)
                put(KEY_DISPLAY_NAME, snapshot.displayName)
                put(KEY_BIO, snapshot.bio)
                put(KEY_PHOTO_URL, snapshot.photoUrl)
                put(KEY_ACCOUNT_STATUS, snapshot.accountStatus.wireValue)
                put(KEY_USER_ROLE, snapshot.userRole.wireValue)
                put(KEY_VERIFIED_BADGE, snapshot.isVerifiedBadge)
                put(KEY_ONBOARDING_COMPLETED, snapshot.onboardingCompleted)
                put(KEY_DISCOVERABLE_BY_PHONE, snapshot.discoverableByPhone)
                put(KEY_SHOW_PHONE, snapshot.showPhoneNumber)
                put(KEY_SHOW_EMAIL, snapshot.showEmail)
                put(KEY_EMAIL_VISIBILITY, snapshot.emailVisibility)
                put(KEY_PHONE_VISIBILITY, snapshot.phoneVisibility)
                put(KEY_SHOW_ACTIVITY_STATUS, snapshot.showActivityStatus)
                put(KEY_ACTIVITY_STATUS_VISIBILITY, snapshot.activityStatusVisibility)
                put(KEY_SHOW_LAST_SEEN, snapshot.showLastSeen)
                put(KEY_SHOW_BIO_AND_DETAILS, snapshot.showBioAndDetails)
                put(KEY_BIOMETRIC_ENABLED, snapshot.isBiometricEnabled)
                put(KEY_LAST_AUTH_STEP, snapshot.lastAuthStep.name)
                put(KEY_SELECTED_COUNTRY_ISO, snapshot.selectedCountryIso)
                put(KEY_LOCAL_PHONE_INPUT, snapshot.localPhoneInput)
                put(KEY_VERIFICATION_ID, snapshot.verificationId.orEmpty())
                put(KEY_WELCOME_LANG_CODE, snapshot.welcomeLanguageCode)
                put(KEY_EXPLICITLY_LOGGED_OUT, snapshot.explicitlyLoggedOut)
                put(KEY_LAST_UPDATED_MS, snapshot.lastUpdatedEpochMs)
                put(KEY_LAST_VERSION_CODE, snapshot.lastAppVersionCode)
                put(KEY_LAST_PKG_UPDATE_TIME, snapshot.lastPackageUpdateTime)
            }.toString()

            val encryptedPayload = KeystoreCryptoHelper.encrypt(json)
            val tempFile = File(appContext.filesDir, "$SNAPSHOT_FILE_NAME.tmp")
            tempFile.writeText(encryptedPayload, Charsets.UTF_8)
            if (snapshotFile.exists()) {
                snapshotFile.copyTo(snapshotBackupFile, overwrite = true)
            }
            if (!tempFile.renameTo(snapshotFile)) {
                tempFile.copyTo(snapshotFile, overwrite = true)
                tempFile.delete()
            }
        }
    }

    private fun readFromFile(file: File): PersistedSessionSnapshot? {
        if (!file.exists() || file.length() == 0L) return null
        return runCatching {
            val rawText = file.readText(Charsets.UTF_8)
            val decryptedText = KeystoreCryptoHelper.decrypt(rawText)
            val json = JSONObject(decryptedText)
            val stepName = json.optString(KEY_LAST_AUTH_STEP, AuthStep.WELCOME.name)
            val parsedStep = runCatching { AuthStep.valueOf(stepName) }.getOrDefault(AuthStep.WELCOME)
            val showPhone = json.optBoolean(KEY_SHOW_PHONE, false)
            val showEmailVal = json.optBoolean(KEY_SHOW_EMAIL, false)
            val showActivity = json.optBoolean(KEY_SHOW_ACTIVITY_STATUS, true)
            PersistedSessionSnapshot(
                uid = json.optString(KEY_UID, ""),
                email = json.optString(KEY_EMAIL, ""),
                phoneNumberE164 = json.optString(KEY_PHONE_E164, ""),
                phoneVerified = json.optBoolean(KEY_PHONE_VERIFIED, false),
                username = json.optString(KEY_USERNAME, ""),
                displayName = json.optString(KEY_DISPLAY_NAME, ""),
                bio = json.optString(KEY_BIO, ""),
                photoUrl = json.optString(KEY_PHOTO_URL, ""),
                accountStatus = AccountStatus.fromWire(json.optString(KEY_ACCOUNT_STATUS, AccountStatus.ACTIVE.wireValue)),
                userRole = UserRole.fromWire(json.optString(KEY_USER_ROLE, UserRole.USER.wireValue)),
                isVerifiedBadge = json.optBoolean(KEY_VERIFIED_BADGE, false),
                onboardingCompleted = json.optBoolean(KEY_ONBOARDING_COMPLETED, false),
                discoverableByPhone = json.optBoolean(KEY_DISCOVERABLE_BY_PHONE, true),
                showPhoneNumber = showPhone,
                showEmail = showEmailVal,
                emailVisibility = json.optString(
                    KEY_EMAIL_VISIBILITY,
                    if (showEmailVal) ProfileVisibilityAudience.EVERYONE.wireValue else ProfileVisibilityAudience.ONLY_ME.wireValue
                ),
                phoneVisibility = json.optString(
                    KEY_PHONE_VISIBILITY,
                    if (showPhone) ProfileVisibilityAudience.EVERYONE.wireValue else ProfileVisibilityAudience.ONLY_ME.wireValue
                ),
                showActivityStatus = showActivity,
                activityStatusVisibility = json.optString(
                    KEY_ACTIVITY_STATUS_VISIBILITY,
                    if (showActivity) ActivityStatusAudience.EVERYONE.wireValue else ActivityStatusAudience.NOBODY.wireValue
                ),
                showLastSeen = json.optBoolean(KEY_SHOW_LAST_SEEN, true),
                showBioAndDetails = json.optBoolean(KEY_SHOW_BIO_AND_DETAILS, true),
                isBiometricEnabled = json.optBoolean(KEY_BIOMETRIC_ENABLED, true),
                lastAuthStep = parsedStep,
                selectedCountryIso = json.optString(KEY_SELECTED_COUNTRY_ISO, SUPPORTED_COUNTRIES.first().isoCode),
                localPhoneInput = json.optString(KEY_LOCAL_PHONE_INPUT, ""),
                verificationId = json.optString(KEY_VERIFICATION_ID, "").ifBlank { null },
                welcomeLanguageCode = json.optString(KEY_WELCOME_LANG_CODE, "ht").ifBlank { "ht" },
                explicitlyLoggedOut = json.optBoolean(KEY_EXPLICITLY_LOGGED_OUT, false),
                lastUpdatedEpochMs = json.optLong(KEY_LAST_UPDATED_MS, 0L),
                lastAppVersionCode = json.optLong(KEY_LAST_VERSION_CODE, 0L),
                lastPackageUpdateTime = json.optLong(KEY_LAST_PKG_UPDATE_TIME, 0L)
            )
        }.getOrNull()
    }

    companion object {
        private const val FLAG_SESSION_MIGRATED = "migrated_from_gwow_v1"
        private const val SETTINGS_PREFS_NAME = "plaspam_app_settings"
        private const val LEGACY_SETTINGS_PREFS_NAME = "gwow_app_settings"

        private const val OLD_LEGACY_IDENTITY_PREFS_NAME = "gwow_verified_identity_prefs"
        private const val OLD_PRIMARY_SESSION_PREFS_NAME = "gwow_update_safe_session_store"
        private const val OLD_DP_SESSION_PREFS_NAME = "gwow_dp_session_store"
        private const val OLD_SNAPSHOT_FILE_NAME = "gwow_session_snapshot_v1.json"

        private const val LEGACY_IDENTITY_PREFS_NAME = "plaspam_verified_identity_prefs"
        private const val PRIMARY_SESSION_PREFS_NAME = "plaspam_update_safe_session_store"
        private const val DP_SESSION_PREFS_NAME = "plaspam_dp_session_store"
        private const val SNAPSHOT_FILE_NAME = "plaspam_session_snapshot_v1.json"

        private const val KEY_UID = "uid"
        private const val KEY_EMAIL = "email"
        private const val KEY_PHONE_E164 = "phone_e164"
        private const val KEY_PHONE_VERIFIED = "phone_verified"
        private const val KEY_USERNAME = "username"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_BIO = "bio"
        private const val KEY_PHOTO_URL = "photo_url"
        private const val KEY_ACCOUNT_STATUS = "account_status"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_VERIFIED_BADGE = "verified_badge"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_DISCOVERABLE_BY_PHONE = "discoverable_by_phone"
        private const val KEY_SHOW_PHONE = "show_phone"
        private const val KEY_SHOW_EMAIL = "show_email"
        private const val KEY_EMAIL_VISIBILITY = "email_visibility"
        private const val KEY_PHONE_VISIBILITY = "phone_visibility"
        private const val KEY_SHOW_ACTIVITY_STATUS = "show_activity_status"
        private const val KEY_ACTIVITY_STATUS_VISIBILITY = "activity_status_visibility"
        private const val KEY_SHOW_LAST_SEEN = "show_last_seen"
        private const val KEY_SHOW_BIO_AND_DETAILS = "show_bio_and_details"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val KEY_LAST_AUTH_STEP = "last_auth_step"
        private const val KEY_SELECTED_COUNTRY_ISO = "selected_country_iso"
        private const val KEY_LOCAL_PHONE_INPUT = "local_phone_input"
        private const val KEY_VERIFICATION_ID = "verification_id"
        private const val KEY_WELCOME_LANG_CODE = "welcome_lang_code"
        private const val KEY_EXPLICITLY_LOGGED_OUT = "explicitly_logged_out"
        private const val KEY_LAST_UPDATED_MS = "last_updated_ms"
        private const val KEY_LAST_VERSION_CODE = "last_version_code"
        private const val KEY_LAST_PKG_UPDATE_TIME = "last_pkg_update_time"
    }
}
