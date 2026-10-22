package com.gwowapp.data.settings

import android.content.Context
import android.content.SharedPreferences
import com.gwowapp.data.model.AppLanguage
import com.gwowapp.data.model.AppSettings
import com.gwowapp.data.model.TextScale
import com.gwowapp.data.model.ThemeMode
import com.gwowapp.data.model.VideoQuality
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("gwow_app_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun loadSettings(): AppSettings {
        val themeOrdinal = prefs.getInt(KEY_THEME, ThemeMode.SYSTEM.ordinal)
        val langOrdinal = prefs.getInt(KEY_LANGUAGE, AppLanguage.KREYOL.ordinal)
        val textScaleOrdinal = prefs.getInt(KEY_TEXT_SCALE, TextScale.NORMAL.ordinal)
        val videoQualityOrdinal = prefs.getInt(KEY_VIDEO_QUALITY, VideoQuality.AUTO.ordinal)

        return AppSettings(
            themeMode = ThemeMode.entries.getOrElse(themeOrdinal) { ThemeMode.SYSTEM },
            language = AppLanguage.entries.getOrElse(langOrdinal) { AppLanguage.KREYOL },
            textScale = TextScale.entries.getOrElse(textScaleOrdinal) { TextScale.NORMAL },
            isPrivateProfile = prefs.getBoolean(KEY_PRIVATE_PROFILE, false),
            isDataSaverEnabled = prefs.getBoolean(KEY_DATA_SAVER, false),
            videoQuality = VideoQuality.entries.getOrElse(videoQualityOrdinal) { VideoQuality.AUTO },
            autoplayWifiOnly = prefs.getBoolean(KEY_AUTOPLAY_WIFI, true),
            muteByDefault = prefs.getBoolean(KEY_MUTE_BY_DEFAULT, false),
            backgroundAudioEnabled = prefs.getBoolean(KEY_BG_AUDIO, true),
            soundEffectsEnabled = prefs.getBoolean(KEY_SFX, true),
            audioNormalization = prefs.getBoolean(KEY_AUDIO_NORM, true),
            isBiometricEnabled = prefs.getBoolean(KEY_BIOMETRIC, false)
        )
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putInt(KEY_THEME, mode.ordinal).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putInt(KEY_LANGUAGE, language.ordinal).apply()
        _settings.value = _settings.value.copy(language = language)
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

    companion object {
        private const val KEY_THEME = "pref_theme"
        private const val KEY_LANGUAGE = "pref_language"
        private const val KEY_TEXT_SCALE = "pref_text_scale_default_115"
        private const val KEY_PRIVATE_PROFILE = "pref_private_profile"
        private const val KEY_DATA_SAVER = "pref_data_saver"
        private const val KEY_VIDEO_QUALITY = "pref_video_quality"
        private const val KEY_AUTOPLAY_WIFI = "pref_autoplay_wifi"
        private const val KEY_MUTE_BY_DEFAULT = "pref_mute_by_default"
        private const val KEY_BG_AUDIO = "pref_bg_audio"
        private const val KEY_SFX = "pref_sfx"
        private const val KEY_AUDIO_NORM = "pref_audio_norm"
        private const val KEY_BIOMETRIC = "pref_biometric"
    }
}
