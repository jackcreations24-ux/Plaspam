package com.zoutiw.plaspam

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.zoutiw.plaspam.auth.AuthStep
import com.zoutiw.plaspam.auth.AuthUiState
import com.zoutiw.plaspam.data.model.SUPPORTED_COUNTRIES
import com.zoutiw.plaspam.ui.screens.AuthScreen
import com.zoutiw.plaspam.ui.theme.PlaspamTheme
import com.zoutiw.plaspam.util.DeviceCountryDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GoogleOnlyAuthScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun googleOnlySignInStep_hidesLegacyAuthSteps_andPromptsWhenContinuingWithoutCountry() {
        composeTestRule.setContent {
            PlaspamTheme(darkTheme = false) {
                AuthScreen(
                    state = AuthUiState(step = AuthStep.SIGN_IN),
                    onAuthSuccess = {},
                    onAuthError = {},
                    onUnlockBiometric = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Legacy Welcome, Phone input, OTP, Contact Discovery, and SMS controls must NOT appear
        assertEquals(0, composeTestRule.onAllNodesWithTag("welcome_step_view").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("otp_verification_step_view").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("contact_discovery_step_view").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("phone_number_input").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("send_otp_btn").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("Kontinye", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("SMS", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("opsyonèl", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("obligatwa", substring = true, ignoreCase = true).fetchSemanticsNodes().size)

        // Trying to continue with Google before selecting a country prompts the user to select one
        composeTestRule.onNodeWithTag("google_continue_btn")
            .performScrollTo()
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("country_required_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("country_required_pick_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        // Clicking "Chwazi peyi" from the prompt opens the country picker sheet directly
        composeTestRule.onNodeWithTag("country_picker_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("Kanada").performClick()
        composeTestRule.waitForIdle()

        // After selecting a country, error clears and selected country is displayed
        composeTestRule.onNodeWithText("Kanada").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("country_required_error_text").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("country_required_dialog").fetchSemanticsNodes().size)
    }

    @Test
    fun countryPicker_allowsManualSelectionInOledDarkTheme() {
        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                AuthScreen(
                    state = AuthUiState(step = AuthStep.SIGN_IN),
                    onAuthSuccess = {},
                    onAuthError = {},
                    onUnlockBiometric = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("country_selector_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("country_picker_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ayiti").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Ayiti").assertIsDisplayed()
        composeTestRule.onNodeWithTag("detect_country_location_btn").performScrollTo().assertIsDisplayed().assertIsEnabled()
    }

    @Test
    fun autoDetectedCountry_showsAutomaticDetectionBadgeAndMessage() {
        val haiti = SUPPORTED_COUNTRIES.first { it.isoCode == "HT" }
        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                AuthScreen(
                    state = AuthUiState(
                        step = AuthStep.SIGN_IN,
                        selectedCountry = haiti,
                        optionalSelectedCountry = haiti,
                        isCountryAutoDetected = true,
                        countryLocationMessage = "Peyi ou detekte otomatikman: 🇭🇹 Ayiti"
                    ),
                    onAuthSuccess = {},
                    onAuthError = {},
                    onUnlockBiometric = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Detekte otomatikman").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ayiti").assertIsDisplayed()
        composeTestRule.onNodeWithTag("country_location_status_text").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun deviceCountryDetector_resolvesSupportedIsoCodesAccurately() {
        assertEquals("HT", DeviceCountryDetector.resolveCountryByIso("ht")?.isoCode)
        assertEquals("US", DeviceCountryDetector.resolveCountryByIso("US")?.isoCode)
        assertEquals("CA", DeviceCountryDetector.resolveCountryByIso(" ca ")?.isoCode)
        assertNull(DeviceCountryDetector.resolveCountryByIso(""))
        assertNull(DeviceCountryDetector.resolveCountryByIso("INVALID"))
    }
}
