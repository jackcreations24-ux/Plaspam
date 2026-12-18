package com.zoutiw.plaspam.data.settings

import android.content.Context
import android.content.SharedPreferences
import com.zoutiw.plaspam.data.model.AppLanguage
import com.zoutiw.plaspam.data.model.AppSettings
import com.zoutiw.plaspam.data.model.BlockedUserRecord
import com.zoutiw.plaspam.data.model.TextScale
import com.zoutiw.plaspam.data.model.ThemeMode
import com.zoutiw.plaspam.data.model.UserModerationReport
import com.zoutiw.plaspam.data.model.UserReportReason
import com.zoutiw.plaspam.data.model.VideoQuality
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class SettingsManager(context: Context) {

    private val context = context.applicationContext ?: context
    private val store: SettingsBackingStore = getOrCreateStore(this.context)
    private val prefs: SharedPreferences get() = store.prefs

    val settings: StateFlow<AppSettings> get() = store.settings.asStateFlow()
    val blockedUsers: StateFlow<List<BlockedUserRecord>> get() = store.blockedUsers.asStateFlow()
    val submittedReports: StateFlow<List<UserModerationReport>> get() = store.submittedReports.asStateFlow()
    val personalAutoReply: StateFlow<com.zoutiw.plaspam.data.model.PersonalAutoReplyConfig> get() = store.personalAutoReply.asStateFlow()

    private val _settings get() = store.settings
    private val _blockedUsers get() = store.blockedUsers
    private val _submittedReports get() = store.submittedReports
    private val _personalAutoReply get() = store.personalAutoReply

    fun setPersonalAutoReply(enabled: Boolean, message: String, updatedAtMs: Long = System.currentTimeMillis()) {
        val cleanMsg = message.trim().take(300)
        prefs.edit()
            .putBoolean(KEY_AUTO_REPLY_ENABLED, enabled)
            .putString(KEY_AUTO_REPLY_MESSAGE, cleanMsg)
            .putLong(KEY_AUTO_REPLY_UPDATED_AT, updatedAtMs)
            .apply()
        _personalAutoReply.value = com.zoutiw.plaspam.data.model.PersonalAutoReplyConfig(
            enabled = enabled,
            message = cleanMsg,
            updatedAtMs = updatedAtMs
        )
    }

    private fun persistBlockedUsers(list: List<BlockedUserRecord>) {
        val array = JSONArray()
        list.forEach { rec ->
            val obj = JSONObject().apply {
                put("blockedUid", rec.blockedUid)
                put("blockedUsername", rec.blockedUsername)
                put("blockedDisplayName", rec.blockedDisplayName)
                put("blockedAvatarUrl", rec.blockedAvatarUrl)
                put("reason", rec.reason)
                put("blockedAtMs", rec.blockedAtMs)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_BLOCKED_USERS_JSON, array.toString()).apply()
        _blockedUsers.value = list
    }

    private fun persistSubmittedReports(list: List<UserModerationReport>) {
        val array = JSONArray()
        list.take(50).forEach { rep ->
            val obj = JSONObject().apply {
                put("reportId", rep.reportId)
                put("reporterUid", rep.reporterUid)
                put("reportedUid", rep.reportedUid)
                put("reportedUsername", rep.reportedUsername)
                put("reportedDisplayName", rep.reportedDisplayName)
                put("reason", rep.reason.wireValue)
                put("details", rep.details)
                put("alsoBlocked", rep.alsoBlocked)
                put("status", rep.status)
                put("createdAtMs", rep.createdAtMs)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_SUBMITTED_REPORTS_JSON, array.toString()).apply()
        _submittedReports.value = list
    }

    fun isUserBlocked(targetUid: String): Boolean {
        if (targetUid.isBlank()) return false
        return _blockedUsers.value.any { it.blockedUid == targetUid }
    }

    fun blockUser(record: BlockedUserRecord) {
        if (record.blockedUid.isBlank()) return
        val updated = listOf(record) + _blockedUsers.value.filterNot { it.blockedUid == record.blockedUid }
        persistBlockedUsers(updated)
    }

    fun unblockUser(blockedUid: String) {
        if (blockedUid.isBlank()) return
        val updated = _blockedUsers.value.filterNot { it.blockedUid == blockedUid }
        persistBlockedUsers(updated)
    }

    fun syncBlockedUsersFromCloud(cloudRecords: List<BlockedUserRecord>) {
        val mergedByUid = linkedMapOf<String, BlockedUserRecord>()
        cloudRecords.forEach { rec ->
            if (rec.blockedUid.isNotBlank()) {
                mergedByUid[rec.blockedUid] = rec
            }
        }
        _blockedUsers.value.forEach { localRec ->
            if (localRec.blockedUid.isNotBlank() && !mergedByUid.containsKey(localRec.blockedUid)) {
                mergedByUid[localRec.blockedUid] = localRec
            }
        }
        persistBlockedUsers(mergedByUid.values.toList())
    }

    fun recordUserReport(report: UserModerationReport) {
        val updated = listOf(report) + _submittedReports.value.filterNot { it.reportId == report.reportId }
        persistSubmittedReports(updated)
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putInt(KEY_THEME, mode.ordinal).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit()
            .putInt(KEY_LANGUAGE, language.ordinal)
            .putString(KEY_LANGUAGE_CODE, language.code)
            .apply()
        _settings.value = _settings.value.copy(language = language)
        try {
            com.zoutiw.plaspam.auth.SessionPersistenceManager(context).saveWelcomeLanguageCode(language.code)
        } catch (_: Throwable) {}
    }

    fun setLanguageCode(code: String) {
        val matched = AppLanguage.entries.find { it.code.equals(code, ignoreCase = true) } ?: AppLanguage.KREYOL
        prefs.edit()
            .putInt(KEY_LANGUAGE, matched.ordinal)
            .putString(KEY_LANGUAGE_CODE, code)
            .apply()
        _settings.value = _settings.value.copy(language = matched)
        try {
            com.zoutiw.plaspam.auth.SessionPersistenceManager(context).saveWelcomeLanguageCode(code)
        } catch (_: Throwable) {}
    }

    fun getLanguageCode(): String {
        return prefs.getString(KEY_LANGUAGE_CODE, null) ?: _settings.value.language.code
    }

    fun setTextScale(scale: TextScale) {
        prefs.edit().putInt(KEY_TEXT_SCALE, scale.ordinal).apply()
        _settings.value = _settings.value.copy(textScale = scale)
    }

    fun setPrivateProfile(isPrivate: Boolean) {
        prefs.edit().putBoolean(KEY_PRIVATE_PROFILE, isPrivate).apply()
        _settings.value = _settings.value.copy(isPrivateProfile = isPrivate)
    }

    fun setDataSaver(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DATA_SAVER, enabled).apply()
        _settings.value = _settings.value.copy(isDataSaverEnabled = enabled)
    }

    fun setVideoQuality(quality: VideoQuality) {
        prefs.edit().putInt(KEY_VIDEO_QUALITY, quality.ordinal).apply()
        _settings.value = _settings.value.copy(videoQuality = quality)
    }

    fun setAutoplayWifiOnly(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTOPLAY_WIFI, enabled).apply()
        _settings.value = _settings.value.copy(autoplayWifiOnly = enabled)
    }

    fun setMuteByDefault(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MUTE_BY_DEFAULT, enabled).apply()
        _settings.value = _settings.value.copy(muteByDefault = enabled)
    }

    fun setBackgroundAudio(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BG_AUDIO, enabled).apply()
        _settings.value = _settings.value.copy(backgroundAudioEnabled = enabled)
    }

    fun setSoundEffects(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SFX, enabled).apply()
        _settings.value = _settings.value.copy(soundEffectsEnabled = enabled)
    }

    fun setAudioNormalization(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUDIO_NORM, enabled).apply()
        _settings.value = _settings.value.copy(audioNormalization = enabled)
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC, enabled).apply()
        _settings.value = _settings.value.copy(isBiometricEnabled = enabled)
    }

    fun getCustomCoverUrl(userId: String): String? {
        if (userId.isBlank()) return null
        return prefs.getString("pref_custom_cover_$userId", null)
    }

    fun setCustomCoverUrl(userId: String, coverUrl: String) {
        if (userId.isBlank()) return
        prefs.edit().putString("pref_custom_cover_$userId", coverUrl).apply()
    }

    fun getCustomLocation(userId: String): String? {
        if (userId.isBlank()) return null
        return prefs.getString("pref_custom_location_$userId", null)
    }

    fun setCustomLocation(userId: String, location: String) {
        if (userId.isBlank()) return
        prefs.edit().putString("pref_custom_location_$userId", location).apply()
    }

    fun getCustomProfession(userId: String): String? {
        if (userId.isBlank()) return null
        return prefs.getString("pref_custom_profession_$userId", null)
    }

    fun setCustomProfession(userId: String, profession: String) {
        if (userId.isBlank()) return
        prefs.edit().putString("pref_custom_profession_$userId", profession).apply()
    }

    fun getPayoutMethod(userId: String): String {
        if (userId.isBlank()) return ""
        return prefs.getString("pref_payout_method_$userId", "") ?: ""
    }

    fun setPayoutMethod(userId: String, method: String) {
        if (userId.isBlank()) return
        prefs.edit().putString("pref_payout_method_$userId", method).apply()
    }

    private class SettingsBackingStore(appContext: Context) {
        val prefs: SharedPreferences = appContext.getSharedPreferences("plaspam_app_settings", Context.MODE_PRIVATE)
        val settings = MutableStateFlow(loadSettings())
        val blockedUsers = MutableStateFlow(loadBlockedUsers())
        val submittedReports = MutableStateFlow(loadSubmittedReports())
        val personalAutoReply = MutableStateFlow(loadPersonalAutoReply())

        private fun loadPersonalAutoReply(): com.zoutiw.plaspam.data.model.PersonalAutoReplyConfig = runCatching {
            com.zoutiw.plaspam.data.model.PersonalAutoReplyConfig(
                enabled = prefs.getBoolean(KEY_AUTO_REPLY_ENABLED, false),
                message = prefs.getString(KEY_AUTO_REPLY_MESSAGE, "") ?: "",
                updatedAtMs = prefs.getLong(KEY_AUTO_REPLY_UPDATED_AT, 0L)
            )
        }.getOrDefault(com.zoutiw.plaspam.data.model.PersonalAutoReplyConfig())

        private fun loadSettings(): AppSettings = runCatching {
            val themeOrdinal = runCatching { prefs.getInt(KEY_THEME, ThemeMode.LIGHT.ordinal) }.getOrDefault(ThemeMode.LIGHT.ordinal)
            val langOrdinal = runCatching { prefs.getInt(KEY_LANGUAGE, AppLanguage.KREYOL.ordinal) }.getOrDefault(AppLanguage.KREYOL.ordinal)
            val savedLangCode = runCatching { prefs.getString(KEY_LANGUAGE_CODE, null) }.getOrNull()
            val resolvedLang = if (!savedLangCode.isNullOrBlank()) {
                AppLanguage.entries.find { it.code.equals(savedLangCode, ignoreCase = true) }
                    ?: AppLanguage.entries.getOrElse(langOrdinal) { AppLanguage.KREYOL }
            } else {
                AppLanguage.entries.getOrElse(langOrdinal) { AppLanguage.KREYOL }
            }
            val textScaleOrdinal = runCatching { prefs.getInt(KEY_TEXT_SCALE, TextScale.LARGE.ordinal) }.getOrDefault(TextScale.LARGE.ordinal)
            val videoQualityOrdinal = runCatching { prefs.getInt(KEY_VIDEO_QUALITY, VideoQuality.AUTO.ordinal) }.getOrDefault(VideoQuality.AUTO.ordinal)

            AppSettings(
                themeMode = ThemeMode.entries.getOrElse(themeOrdinal) { ThemeMode.LIGHT },
                language = resolvedLang,
                textScale = TextScale.entries.getOrElse(textScaleOrdinal) { TextScale.LARGE },
                isPrivateProfile = runCatching { prefs.getBoolean(KEY_PRIVATE_PROFILE, false) }.getOrDefault(false),
                isDataSaverEnabled = runCatching { prefs.getBoolean(KEY_DATA_SAVER, false) }.getOrDefault(false),
                videoQuality = VideoQuality.entries.getOrElse(videoQualityOrdinal) { VideoQuality.AUTO },
                autoplayWifiOnly = runCatching { prefs.getBoolean(KEY_AUTOPLAY_WIFI, true) }.getOrDefault(true),
                muteByDefault = runCatching { prefs.getBoolean(KEY_MUTE_BY_DEFAULT, false) }.getOrDefault(false),
                backgroundAudioEnabled = runCatching { prefs.getBoolean(KEY_BG_AUDIO, true) }.getOrDefault(true),
                soundEffectsEnabled = runCatching { prefs.getBoolean(KEY_SFX, true) }.getOrDefault(true),
                audioNormalization = runCatching { prefs.getBoolean(KEY_AUDIO_NORM, true) }.getOrDefault(true),
                isBiometricEnabled = runCatching { prefs.getBoolean(KEY_BIOMETRIC, false) }.getOrDefault(false)
            )
        }.getOrDefault(AppSettings())

        private fun loadBlockedUsers(): List<BlockedUserRecord> {
            val rawJson = prefs.getString(KEY_BLOCKED_USERS_JSON, null) ?: return emptyList()
            return runCatching {
                val array = JSONArray(rawJson)
                buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        val uid = obj.optString("blockedUid").trim()
                        if (uid.isNotBlank()) {
                            add(
                                BlockedUserRecord(
                                    blockedUid = uid,
                                    blockedUsername = obj.optString("blockedUsername", "itilizate"),
                                    blockedDisplayName = obj.optString("blockedDisplayName", "Itilizatè"),
                                    blockedAvatarUrl = obj.optString("blockedAvatarUrl", ""),
                                    reason = obj.optString("reason", "Bloke pa itilizatè"),
                                    blockedAtMs = obj.optLong("blockedAtMs", System.currentTimeMillis())
                                )
                            )
                        }
                    }
                }
            }.getOrDefault(emptyList())
        }

        private fun loadSubmittedReports(): List<UserModerationReport> {
            val rawJson = prefs.getString(KEY_SUBMITTED_REPORTS_JSON, null) ?: return emptyList()
            return runCatching {
                val array = JSONArray(rawJson)
                buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        val reportId = obj.optString("reportId").trim()
                        if (reportId.isNotBlank()) {
                            add(
                                UserModerationReport(
                                    reportId = reportId,
                                    reporterUid = obj.optString("reporterUid", ""),
                                    reportedUid = obj.optString("reportedUid", ""),
                                    reportedUsername = obj.optString("reportedUsername", ""),
                                    reportedDisplayName = obj.optString("reportedDisplayName", ""),
                                    reason = UserReportReason.fromWire(obj.optString("reason", "spam")),
                                    details = obj.optString("details", ""),
                                    alsoBlocked = obj.optBoolean("alsoBlocked", false),
                                    status = obj.optString("status", "pending"),
                                    createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis())
                                )
                            )
                        }
                    }
                }
            }.getOrDefault(emptyList())
        }
    }

    companion object {
        @Volatile
        private var cachedContextRef: Context? = null
        @Volatile
        private var cachedStore: SettingsBackingStore? = null

        private fun getOrCreateStore(appContext: Context): SettingsBackingStore {
            val existing = cachedStore
            if (existing != null && cachedContextRef === appContext) return existing
            return synchronized(this) {
                val rechecked = cachedStore
                if (rechecked != null && cachedContextRef === appContext) {
                    rechecked
                } else {
                    SettingsBackingStore(appContext).also {
                        cachedContextRef = appContext
                        cachedStore = it
                    }
                }
            }
        }

        fun getInstance(context: Context): SettingsManager = SettingsManager(context)

        private const val KEY_THEME = "pref_theme"
        private const val KEY_LANGUAGE = "pref_language"
        private const val KEY_LANGUAGE_CODE = "pref_language_code"
        private const val KEY_TEXT_SCALE = "pref_text_scale_default_110"
        private const val KEY_PRIVATE_PROFILE = "pref_private_profile"
        private const val KEY_DATA_SAVER = "pref_data_saver"
        private const val KEY_VIDEO_QUALITY = "pref_video_quality"
        private const val KEY_AUTOPLAY_WIFI = "pref_autoplay_wifi"
        private const val KEY_MUTE_BY_DEFAULT = "pref_mute_by_default"
        private const val KEY_BG_AUDIO = "pref_bg_audio"
        private const val KEY_SFX = "pref_sfx"
        private const val KEY_AUDIO_NORM = "pref_audio_norm"
        private const val KEY_BIOMETRIC = "pref_biometric"
        private const val KEY_BLOCKED_USERS_JSON = "pref_blocked_users_json_v1"
        private const val KEY_SUBMITTED_REPORTS_JSON = "pref_submitted_reports_json_v1"
        private const val KEY_AUTO_REPLY_ENABLED = "pref_personal_auto_reply_enabled_v1"
        private const val KEY_AUTO_REPLY_MESSAGE = "pref_personal_auto_reply_message_v1"
        private const val KEY_AUTO_REPLY_UPDATED_AT = "pref_personal_auto_reply_updated_at_v1"
    }
}

