package com.zoutiw.plaspam

import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.User
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun commentText_under100Characters_doesNotNeedTruncation() {
    val shortText = "Kòmantè sa a trè kout e konpak."
    val isLong = shortText.length > 100
    assertFalse(isLong)
  }

  @Test
  fun commentText_over100Characters_truncatesAt100() {
    val longText = "Sa se yon kòmantè ki trè long kote otè a ap eksplike anpil detay sou kijan pou itilize aplikasyon an yon fason efikas."
    assertTrue(longText.length > 100)
    val truncated = longText.take(100).trimEnd() + "..."
    assertTrue(truncated.endsWith("..."))
    assertTrue(truncated.length <= 103)
  }

  @Test
  fun comment_reactionsCount_and_latestReaction() {
    val author = User(id = "u1", username = "tester", name = "Tester", avatarUrl = "", bio = "")
    val comment = Comment(
      id = "c1",
      postId = "p1",
      author = author,
      text = "Bèl atik!",
      likesCount = 3,
      reactions = mapOf("❤️" to 3, "🔥" to 2, "👏" to 1),
      latestReaction = "🔥"
    )

    assertEquals("🔥", comment.latestReaction)
    assertEquals(6, comment.totalReactionsCount)
  }

  @Test
  fun authGoogleSignInButton_whenLoading_disablesClickAndEnablesVisualFeedback() {
    val stateLoading = com.zoutiw.plaspam.auth.AuthUiState(
      step = com.zoutiw.plaspam.auth.AuthStep.SIGN_IN,
      isGoogleLoading = true
    )
    val isButtonEnabled = !stateLoading.isGoogleLoading && !stateLoading.isLoading
    assertFalse("Google sign-in button must be disabled while auth is loading", isButtonEnabled)
    assertTrue("Loading state must indicate spinner is active", stateLoading.isGoogleLoading)

    val stateIdle = stateLoading.copy(isGoogleLoading = false)
    val isButtonEnabledIdle = !stateIdle.isGoogleLoading && !stateIdle.isLoading
    assertTrue("Google sign-in button must be enabled when idle", isButtonEnabledIdle)
  }

  @Test
  fun testAppLanguageCatalog_containsCorePlaspamLanguages() {
    val languages = com.zoutiw.plaspam.ui.screens.APP_LANGUAGES
    val codes = languages.map { it.code }.toSet()
    assertTrue("Catalog must contain Haitian Creole", "ht" in codes)
    assertTrue("Catalog must contain French", "fr" in codes)
    assertTrue("Catalog must contain English", "en" in codes)
    assertTrue("Catalog must contain Spanish", "es" in codes)
    assertTrue("Every language option must have non-blank label and subtitle", languages.all { it.label.isNotBlank() && it.subtitle.isNotBlank() })

    val htLang = languages.first { it.code == "ht" }
    assertEquals("Byenvini sou Plaspam", htLang.welcomeTitle)
    assertEquals("Li politik ak konfidansyalite nou an.", htLang.readPrefix + htLang.privacyPolicyLabel + htLang.resolvedLine1Suffix)
    assertEquals("Klike pou \"Asepte epi kontinye\"", htLang.resolvedLine2Text)
    assertEquals("pou aksepte règ ak kondisyon sèvis yo.", htLang.resolvedLine3Prefix + htLang.termsOfServiceLabel + htLang.resolvedLine3Suffix)
  }

  @Test
  fun testLanguageSynchronization_appLanguageCodesMatch() {
    val kreyol = com.zoutiw.plaspam.data.model.AppLanguage.KREYOL
    val francais = com.zoutiw.plaspam.data.model.AppLanguage.FRANCAIS
    val english = com.zoutiw.plaspam.data.model.AppLanguage.ENGLISH
    val espanol = com.zoutiw.plaspam.data.model.AppLanguage.ESPANOL

    assertEquals("ht", kreyol.code)
    assertEquals("fr", francais.code)
    assertEquals("en", english.code)
    assertEquals("es", espanol.code)

    // Verify reverse resolution from code
    val resolved = com.zoutiw.plaspam.data.model.AppLanguage.entries.find { it.code.equals("ht", ignoreCase = true) }
    assertEquals(com.zoutiw.plaspam.data.model.AppLanguage.KREYOL, resolved)
  }

  @Test
  fun testDarkThemeTokens_areTrulyDarkWithHighContrastText() {
    assertEquals(
      com.zoutiw.plaspam.ui.theme.PlaspamWhiteBackground,
      com.zoutiw.plaspam.ui.theme.PlaspamDarkBackground
    )
    val darkScheme = com.zoutiw.plaspam.ui.theme.DarkGlassColorScheme
    assertTrue("Dark background should be low-luminance", darkScheme.background.red < 0.15f && darkScheme.background.green < 0.15f)
    assertTrue("Dark onBackground should be light text", darkScheme.onBackground.red > 0.85f && darkScheme.onBackground.green > 0.85f)
  }

  @Test
  fun testAppStrings_supportsAllFourLanguagesWithCleanPlaspamBranding() {
    val requiredKeys = listOf(
      "settings_title", "section_appearance", "theme_title", "language_title",
      "about_plaspam_title", "about_plaspam_subtitle", "logout_btn",
      "privacy_screen_title", "status_duration_12h", "status_duration_permanent"
    )
    for (lang in com.zoutiw.plaspam.data.model.AppLanguage.entries) {
      for (key in requiredKeys) {
        val value = com.zoutiw.plaspam.data.localization.AppStrings.get(key, lang)
        assertTrue("Key '$key' should be translated for $lang", value.isNotBlank() && value != key)
        assertFalse("Key '$key' must not expose encryption jargon in $lang", value.contains("aes", ignoreCase = true) || value.contains("gcm", ignoreCase = true))
      }
      val aboutTitle = com.zoutiw.plaspam.data.localization.AppStrings.get("about_plaspam_title", lang)
      assertTrue("About title should reference Plaspam in $lang", aboutTitle.contains("Plaspam", ignoreCase = true))
    }
    assertEquals("Settings & Preferences", com.zoutiw.plaspam.data.localization.AppStrings.get("settings_title", com.zoutiw.plaspam.data.model.AppLanguage.ENGLISH))
    assertEquals("Paramètres & Préférences", com.zoutiw.plaspam.data.localization.AppStrings.get("settings_title", com.zoutiw.plaspam.data.model.AppLanguage.FRANCAIS))
    assertEquals("Ajustes y Preferencias", com.zoutiw.plaspam.data.localization.AppStrings.get("settings_title", com.zoutiw.plaspam.data.model.AppLanguage.ESPANOL))
  }
}

