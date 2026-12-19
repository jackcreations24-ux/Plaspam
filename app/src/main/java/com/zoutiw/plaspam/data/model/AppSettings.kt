package com.zoutiw.plaspam.data.model

import com.zoutiw.plaspam.BuildConfig

/**
 * Modèl pou tout paramèt ak preferans aplikasyon Plaspam la.
 */
enum class ThemeMode(val title: String, val description: String) {
    SYSTEM("Sistèm", "Swiv tèm aparèy ou an otomatikman"),
    LIGHT("Limyè", "Mòd klè pou lajounen"),
    DARK("Nwa", "Mòd nwa pou repoze je ou ak ekonomi batri")
}

enum class AppLanguage(val code: String, val displayName: String, val localName: String) {
    KREYOL("ht", "Kreyòl Ayisyen", "Kreyòl"),
    FRANCAIS("fr", "Français", "Français"),
    ENGLISH("en", "English", "English"),
    ESPANOL("es", "Español", "Español")
}

enum class TextScale(val scale: Float, val label: String, val description: String) {
    SMALL(0.85f, "Piti", "Pou moun ki vle plis kontni sou ekran"),
    NORMAL(1.0f, "Nòmal", "Tay estanda (100%)"),
    LARGE(1.1f, "110%", "Tay rekòmande pa defo (110%)"),
    EXTRA_LARGE(1.30f, "Pi Gwo", "Maksimòm vizibilite pou lekti konfòtab")
}

enum class VideoQuality(val label: String, val detail: String) {
    AUTO("Otomatik", "Ajiste selon vitès koneksyon an"),
    P1080("1080p Full HD", "Pi bon rezolisyon posib"),
    P720("720p HD", "Ekilibre bon jan kalite ak konsomasyon"),
    P480("480p SD", "Ekonomi maksimòm done")
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val language: AppLanguage = AppLanguage.KREYOL,
    val textScale: TextScale = TextScale.LARGE,
    val isPrivateProfile: Boolean = false,
    val isDataSaverEnabled: Boolean = false,
    val videoQuality: VideoQuality = VideoQuality.AUTO,
    val autoplayWifiOnly: Boolean = true,
    val muteByDefault: Boolean = false,
    val backgroundAudioEnabled: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val audioNormalization: Boolean = true,
    val isBiometricEnabled: Boolean = false,
    val appVersion: String = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
)
