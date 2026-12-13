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
  fun authContinueButton_whenLoading_disablesClickAndEnablesVisualFeedback() {
    val stateLoading = com.zoutiw.plaspam.auth.AuthUiState(
      localPhoneInput = "37123456",
      isLoading = true
    )
    // When loading, button must be disabled to prevent double-click / multiple submissions
    val isButtonEnabled = !stateLoading.isLoading && stateLoading.localPhoneInput.isNotBlank()
    assertFalse("Continue button must be disabled while Firebase auth is loading", isButtonEnabled)
    assertTrue("Loading state must indicate spinner is active", stateLoading.isLoading)

    val stateIdle = stateLoading.copy(isLoading = false)
    val isButtonEnabledIdle = !stateIdle.isLoading && stateIdle.localPhoneInput.isNotBlank()
    assertTrue("Continue button must be enabled when not loading and phone is entered", isButtonEnabledIdle)
  }

  @Test
  fun testWelcomeScreen_threeLineDescriptionFormatting() {
    val htLang = com.zoutiw.plaspam.ui.screens.WELCOME_LANGUAGES.first { it.code == "ht" }

    val line1 = htLang.readPrefix + htLang.privacyPolicyLabel + htLang.resolvedLine1Suffix
    val line2 = htLang.resolvedLine2Text
    val line3 = htLang.resolvedLine3Prefix + htLang.termsOfServiceLabel + htLang.resolvedLine3Suffix

    assertEquals("Li politik ak konfidansyalite nou an.", line1)
    assertEquals("Klike pou \"Asepte epi kontinye\"", line2)
    assertEquals("pou aksepte règ ak kondisyon sèvis yo.", line3)
    assertTrue("Line 1 contains privacy policy button text", line1.contains(htLang.privacyPolicyLabel))
    assertTrue("Line 2 contains accept button instruction", line2.contains("Asepte epi kontinye"))
    assertTrue("Line 3 contains terms of service button text", line3.contains(htLang.termsOfServiceLabel))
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
  fun testAppStrings_supportsAllFourLanguagesWithoutLegacyBrandingOrTechnicalJargon() {
    val requiredKeys = listOf(
      "settings_title", "section_appearance", "theme_title", "language_title",
      "about_plaspam_title", "about_plaspam_subtitle", "logout_btn",
      "privacy_screen_title", "status_duration_12h", "status_duration_permanent"
    )
    for (lang in com.zoutiw.plaspam.data.model.AppLanguage.entries) {
      for (key in requiredKeys) {
        val value = com.zoutiw.plaspam.data.localization.AppStrings.get(key, lang)
        assertTrue("Key '$key' should be translated for $lang", value.isNotBlank() && value != key)
        assertFalse("Key '$key' must not mention Gwow in $lang", value.contains("gwow", ignoreCase = true))
        assertFalse("Key '$key' must not expose encryption jargon in $lang", value.contains("aes", ignoreCase = true) || value.contains("gcm", ignoreCase = true))
      }
    }
    assertEquals("Settings & Preferences", com.zoutiw.plaspam.data.localization.AppStrings.get("settings_title", com.zoutiw.plaspam.data.model.AppLanguage.ENGLISH))
    assertEquals("Paramètres & Préférences", com.zoutiw.plaspam.data.localization.AppStrings.get("settings_title", com.zoutiw.plaspam.data.model.AppLanguage.FRANCAIS))
    assertEquals("Ajustes y Preferencias", com.zoutiw.plaspam.data.localization.AppStrings.get("settings_title", com.zoutiw.plaspam.data.model.AppLanguage.ESPANOL))
  }
}

