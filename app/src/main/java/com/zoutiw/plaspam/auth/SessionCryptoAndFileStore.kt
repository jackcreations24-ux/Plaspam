package com.zoutiw.plaspam.auth

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.zoutiw.plaspam.data.model.AccountStatus
import com.zoutiw.plaspam.data.model.ActivityStatusAudience
import com.zoutiw.plaspam.data.model.ProfileVisibilityAudience
import com.zoutiw.plaspam.data.model.SUPPORTED_COUNTRIES
import com.zoutiw.plaspam.data.model.UserRole
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

internal object SessionCryptoHelper {
    private const val KEY_ALIAS = "PlaspamSessionMasterKeyV2"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val PREFIX_ENC_V2 = "ENC_V2:"
    private const val GCM_IV_BYTES = 12
    private const val GCM_TAG_BITS = 128

    @Volatile
    private var jvmFallbackKey: SecretKey? = null

    @Volatile
    private var cachedKeyStoreKey: SecretKey? = null

    private fun isRobolectricEnvironment(): Boolean =
        Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

    private fun isPermanentKeyError(error: Throwable?): Boolean {
        if (error == null) return false
        return (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            error is android.security.keystore.KeyPermanentlyInvalidatedException) ||
            error is java.security.UnrecoverableKeyException ||
            error is java.security.InvalidKeyException
    }

    private fun getOrCreateSecretKey(forceRegenerate: Boolean = false): SecretKey? {
        if (isRobolectricEnvironment()) {
            return jvmFallbackKey ?: synchronized(this) {
                jvmFallbackKey ?: ByteArray(32).also { SecureRandom().nextBytes(it) }
                    .let { SecretKeySpec(it, "AES") }
                    .also { jvmFallbackKey = it }
            }
        }
        if (!forceRegenerate) {
            cachedKeyStoreKey?.let { return it }
        }
        return synchronized(this) {
            if (!forceRegenerate) {
                cachedKeyStoreKey?.let { return@synchronized it }
            }
            runCatching {
                val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
                if (forceRegenerate && keyStore.containsAlias(KEY_ALIAS)) {
                    keyStore.deleteEntry(KEY_ALIAS)
                    cachedKeyStoreKey = null
                }
                val resolved = if (!forceRegenerate && keyStore.containsAlias(KEY_ALIAS)) {
                    (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey
                } else {
                    val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
                    keyGenerator.init(
                        KeyGenParameterSpec.Builder(
                            KEY_ALIAS,
                            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                        )
                            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                            .setKeySize(256)
                            .build()
                    )
                    keyGenerator.generateKey()
                }
                cachedKeyStoreKey = resolved
                resolved
            }.getOrNull()
        }
    }

    /**
     * Encrypts [plainText] using AES-256-GCM.
     * Fails closed (returns null) if encryption cannot be guaranteed rather than writing plaintext.
     * Never deletes an existing Keystore key unless permanently invalidated.
     */
    fun encryptStrict(plainText: String): String? {
        repeat(2) { attempt ->
            val key = getOrCreateSecretKey(forceRegenerate = attempt > 0) ?: return null
            val result = runCatching {
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, key)
                val iv = cipher.iv
                val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
                val combined = ByteArray(iv.size + encrypted.size)
                System.arraycopy(iv, 0, combined, 0, iv.size)
                System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size)
                PREFIX_ENC_V2 + Base64.encodeToString(combined, Base64.NO_WRAP)
            }
            result.getOrNull()?.let { return it }
            if (!isPermanentKeyError(result.exceptionOrNull())) {
                return null
            }
            cachedKeyStoreKey = null
        }
        return null
    }

    fun encryptField(value: String): String {
        if (value.isBlank()) return ""
        return encryptStrict(value).orEmpty()
    }

    fun decryptField(storedValue: String): String {
        if (storedValue.isBlank()) return ""
        if (!storedValue.startsWith(PREFIX_ENC_V2)) {
            // Backward compatibility: allow reading legacy unencrypted field values once;
            // next persist overwrites with ENC_V2 ciphertext.
            return if (storedValue.trimStart().startsWith("{")) "" else storedValue
        }
        return decryptStrict(storedValue).orEmpty()
    }

    fun decryptStrict(storedPayload: String): String? {
        if (storedPayload.isBlank()) return null
        if (!storedPayload.startsWith(PREFIX_ENC_V2)) {
            // Support migrating a legacy raw JSON snapshot during read without preserving unencrypted writes
            val trimmed = storedPayload.trimStart()
            return if (trimmed.startsWith("{")) trimmed else null
        }
        val payloadB64 = storedPayload.removePrefix(PREFIX_ENC_V2)
        val key = getOrCreateSecretKey(forceRegenerate = false) ?: return null
        return runCatching {
            val combined = Base64.decode(payloadB64, Base64.NO_WRAP)
            if (combined.size <= GCM_IV_BYTES) return null
            val iv = combined.copyOfRange(0, GCM_IV_BYTES)
            val cipherBytes = combined.copyOfRange(GCM_IV_BYTES, combined.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        }.getOrNull()
    }
}

internal object SessionStorageCodec {
    private const val KEY_ACTIVE_UID = "active_plaspam_uid"
    private const val KEY_UID = "uid"
    private const val KEY_EMAIL = "email"
    private const val KEY_PHONE_E164 = "phone_e164"
    private const val KEY_PHONE_VERIFIED = "phone_verified"
    private const val KEY_USERNAME = "username"
    private const val KEY_DISPLAY_NAME = "display_name"
    private const val KEY_BIO = "bio"
    private const val KEY_PHOTO_URL = "photo_url"
    private const val KEY_COVER_URL = "cover_url"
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
    private const val KEY_WELCOME_LANG_CODE = "welcome_lang_code"
    private const val KEY_EXPLICITLY_LOGGED_OUT = "explicitly_logged_out"
    private const val KEY_LAST_UPDATED_MS = "last_updated_ms"
    private const val KEY_LAST_VERSION_CODE = "last_version_code"
    private const val KEY_LAST_PKG_UPDATE_TIME = "last_pkg_update_time"

    private fun parseAuthStepOrDefault(stepName: String): AuthStep =
        runCatching { AuthStep.valueOf(stepName) }.getOrDefault(AuthStep.WELCOME)

    fun writeToSharedPrefs(prefs: SharedPreferences, snapshot: PersistedSessionSnapshot) {
        prefs.edit()
            .putString(KEY_UID, SessionCryptoHelper.encryptField(snapshot.uid))
            .putString(KEY_EMAIL, SessionCryptoHelper.encryptField(snapshot.email))
            .putString(KEY_PHONE_E164, SessionCryptoHelper.encryptField(snapshot.phoneNumberE164))
            .putBoolean(KEY_PHONE_VERIFIED, snapshot.phoneVerified)
            .putString(KEY_USERNAME, SessionCryptoHelper.encryptField(snapshot.username))
            .putString(KEY_DISPLAY_NAME, SessionCryptoHelper.encryptField(snapshot.displayName))
            .putString(KEY_BIO, SessionCryptoHelper.encryptField(snapshot.bio))
            .putString(KEY_PHOTO_URL, SessionCryptoHelper.encryptField(snapshot.photoUrl))
            .putString(KEY_COVER_URL, SessionCryptoHelper.encryptField(snapshot.coverUrl))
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
            .putString(KEY_WELCOME_LANG_CODE, snapshot.welcomeLanguageCode)
            .putBoolean(KEY_EXPLICITLY_LOGGED_OUT, snapshot.explicitlyLoggedOut)
            .putLong(KEY_LAST_UPDATED_MS, snapshot.lastUpdatedEpochMs)
            .putLong(KEY_LAST_VERSION_CODE, snapshot.lastAppVersionCode)
            .putLong(KEY_LAST_PKG_UPDATE_TIME, snapshot.lastPackageUpdateTime)
            .apply()
    }

    fun readFromSharedPrefs(prefs: SharedPreferences): PersistedSessionSnapshot? = runCatching {
        if (!prefs.contains(KEY_LAST_UPDATED_MS) && !prefs.contains(KEY_UID)) return@runCatching null
        val stepName = prefs.getString(KEY_LAST_AUTH_STEP, AuthStep.WELCOME.name).orEmpty()
        val parsedStep = parseAuthStepOrDefault(stepName)
        val showPhone = prefs.getBoolean(KEY_SHOW_PHONE, false)
        val showEmailVal = prefs.getBoolean(KEY_SHOW_EMAIL, false)
        val showActivity = prefs.getBoolean(KEY_SHOW_ACTIVITY_STATUS, true)
        PersistedSessionSnapshot(
            uid = SessionCryptoHelper.decryptField(prefs.getString(KEY_UID, "").orEmpty()),
            email = SessionCryptoHelper.decryptField(prefs.getString(KEY_EMAIL, "").orEmpty()),
            phoneNumberE164 = SessionCryptoHelper.decryptField(prefs.getString(KEY_PHONE_E164, "").orEmpty()),
            phoneVerified = prefs.getBoolean(KEY_PHONE_VERIFIED, false),
            username = SessionCryptoHelper.decryptField(prefs.getString(KEY_USERNAME, "").orEmpty()),
            displayName = SessionCryptoHelper.decryptField(prefs.getString(KEY_DISPLAY_NAME, "").orEmpty()),
            bio = SessionCryptoHelper.decryptField(prefs.getString(KEY_BIO, "").orEmpty()),
            photoUrl = SessionCryptoHelper.decryptField(prefs.getString(KEY_PHOTO_URL, "").orEmpty()),
            coverUrl = SessionCryptoHelper.decryptField(prefs.getString(KEY_COVER_URL, "").orEmpty()),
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
            welcomeLanguageCode = prefs.getString(KEY_WELCOME_LANG_CODE, "ht").orEmpty().ifBlank { "ht" },
            explicitlyLoggedOut = prefs.getBoolean(KEY_EXPLICITLY_LOGGED_OUT, false),
            lastUpdatedEpochMs = prefs.getLong(KEY_LAST_UPDATED_MS, 0L),
            lastAppVersionCode = prefs.getLong(KEY_LAST_VERSION_CODE, 0L),
            lastPackageUpdateTime = prefs.getLong(KEY_LAST_PKG_UPDATE_TIME, 0L)
        )
    }.getOrNull()

    fun writeToIdentityPrefs(prefs: SharedPreferences, snapshot: PersistedSessionSnapshot) {
        val uid = snapshot.uid
        if (uid.isBlank() || snapshot.explicitlyLoggedOut) return
        val normalizedUsername = snapshot.username.trim().lowercase()
        val oldUsername = runCatching {
            prefs.getString("user_${uid}_username", null)?.trim()?.lowercase().orEmpty()
        }.getOrDefault("")
        val editor = prefs.edit()
            .putString(KEY_ACTIVE_UID, uid)
            .putString("user_${uid}_phone", SessionCryptoHelper.encryptField(snapshot.phoneNumberE164))
            .putString("user_${uid}_username", snapshot.username.trim())
            .putString("user_${uid}_displayName", snapshot.displayName.trim())
            .putString("user_${uid}_bio", snapshot.bio.trim())
            .putString("user_${uid}_photo", snapshot.photoUrl.trim())
            .putString("user_${uid}_cover", snapshot.coverUrl.trim())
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

    fun clearActiveUid(prefs: SharedPreferences) {
        prefs.edit().remove(KEY_ACTIVE_UID).apply()
    }

    fun readFromIdentityPrefs(prefs: SharedPreferences): PersistedSessionSnapshot? = runCatching {
        val activeUid = prefs.getString(KEY_ACTIVE_UID, null).orEmpty()
        if (activeUid.isBlank()) return@runCatching null
        val phone = SessionCryptoHelper.decryptField(prefs.getString("user_${activeUid}_phone", null).orEmpty())
        val username = prefs.getString("user_${activeUid}_username", null).orEmpty()
        val displayName = prefs.getString("user_${activeUid}_displayName", null).orEmpty()
        val bio = prefs.getString("user_${activeUid}_bio", null).orEmpty()
        val photo = prefs.getString("user_${activeUid}_photo", null).orEmpty()
        val cover = prefs.getString("user_${activeUid}_cover", null).orEmpty()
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
            coverUrl = cover,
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

    fun writeToFile(
        appContext: Context,
        snapshotFile: File,
        snapshotBackupFile: File,
        snapshot: PersistedSessionSnapshot
    ) {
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
                put(KEY_COVER_URL, snapshot.coverUrl)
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
                put(KEY_WELCOME_LANG_CODE, snapshot.welcomeLanguageCode)
                put(KEY_EXPLICITLY_LOGGED_OUT, snapshot.explicitlyLoggedOut)
                put(KEY_LAST_UPDATED_MS, snapshot.lastUpdatedEpochMs)
                put(KEY_LAST_VERSION_CODE, snapshot.lastAppVersionCode)
                put(KEY_LAST_PKG_UPDATE_TIME, snapshot.lastPackageUpdateTime)
            }.toString()

            // Strict fail-closed encryption: never write raw plaintext JSON snapshot to disk
            val encryptedPayload = SessionCryptoHelper.encryptStrict(json) ?: return
            val tempFile = File(appContext.filesDir, "${snapshotFile.name}.tmp")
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

    fun readFromFile(file: File): PersistedSessionSnapshot? {
        if (!file.exists() || file.length() == 0L) return null
        return runCatching {
            val rawText = file.readText(Charsets.UTF_8)
            val decryptedText = SessionCryptoHelper.decryptStrict(rawText) ?: return null
            val json = JSONObject(decryptedText)
            val stepName = json.optString(KEY_LAST_AUTH_STEP, AuthStep.WELCOME.name)
            val parsedStep = parseAuthStepOrDefault(stepName)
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
                coverUrl = json.optString(KEY_COVER_URL, ""),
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
                welcomeLanguageCode = json.optString(KEY_WELCOME_LANG_CODE, "ht").ifBlank { "ht" },
                explicitlyLoggedOut = json.optBoolean(KEY_EXPLICITLY_LOGGED_OUT, false),
                lastUpdatedEpochMs = json.optLong(KEY_LAST_UPDATED_MS, 0L),
                lastAppVersionCode = json.optLong(KEY_LAST_VERSION_CODE, 0L),
                lastPackageUpdateTime = json.optLong(KEY_LAST_PKG_UPDATE_TIME, 0L)
            )
        }.getOrNull()
    }
}
