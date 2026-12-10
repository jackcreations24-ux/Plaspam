package com.zoutiw.plaspam

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.zoutiw.plaspam.data.model.PhoneNumberValidator
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.ui.screens.PrivacySettingsScreen
import com.zoutiw.plaspam.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class PrivacySettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun privacySettingsScreen_removesSubtitle_confirmsPrivateAccount_andChangesPhoneWithOldAndNew() {
        var isPrivateState = false
        var currentPhone = "+50937123456"

        composeTestRule.setContent {
            var privacy by remember { mutableStateOf(UserPrivacySettings()) }
            var isPrivate by remember { mutableStateOf(false) }
            var phone by remember { mutableStateOf("+50937123456") }

            MyApplicationTheme {
                PrivacySettingsScreen(
                    privacySettings = privacy,
                    isPrivateProfile = isPrivate,
                    userEmail = "test@plaspam.com",
                    userPhoneNumber = phone,
                    username = "tester",
                    onUpdatePrivacySettings = { privacy = it },
                    onTogglePrivateProfile = {
                        isPrivate = it
                        isPrivateState = it
                    },
                    onSubmitPhoneNumberChange = { oldRaw, newRaw, onResult ->
                        val res = PhoneNumberValidator.validateAndNormalizePhoneChange(
                            currentPhoneE164 = phone,
                            oldPhoneRaw = oldRaw,
                            newPhoneRaw = newRaw
                        )
                        res.onSuccess { updated ->
                            phone = updated
                            currentPhone = updated
                        }
                        onResult(res)
                    },
                    onBack = {}
                )
            }
        }

        // 1. Header shows main title ONLY (removed "Kontwole enfòmasyon...")
        composeTestRule.onNodeWithText("Konfidansyalite & Vizibilite").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Kontwole enfòmasyon", substring = true).assertCountEquals(0)

        // 2. Scroll to Private Profile switch and verify confirmation popup before activating Private Mode
        composeTestRule.onNodeWithTag("privacy_settings_list")
            .performScrollToNode(hasTestTag("privacy_private_profile_switch"))
        composeTestRule.onNodeWithTag("privacy_private_profile_switch").performClick()
        composeTestRule.onNodeWithTag("privacy_private_confirm_dialog").assertIsDisplayed()

        // Cancel keeps account Public
        composeTestRule.onNodeWithTag("privacy_private_cancel_btn").performClick()
        composeTestRule.onAllNodesWithTag("privacy_private_confirm_dialog").assertCountEquals(0)
        assertFalse(isPrivateState)

        // Confirm switches account to Private
        composeTestRule.onNodeWithTag("privacy_private_profile_switch").performClick()
        composeTestRule.onNodeWithTag("privacy_private_confirm_btn").performClick()
        composeTestRule.onAllNodesWithTag("privacy_private_confirm_dialog").assertCountEquals(0)
        assertTrue(isPrivateState)

        // 3. Scroll to Change Phone button and verify Old + New Phone dialog flow
        composeTestRule.onNodeWithTag("privacy_settings_list")
            .performScrollToNode(hasTestTag("privacy_change_phone_btn"))
        composeTestRule.onNodeWithTag("privacy_change_phone_btn").performClick()

        composeTestRule.onNodeWithTag("change_phone_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("change_phone_prompt_text").assertIsDisplayed()
        composeTestRule.onNodeWithTag("change_phone_old_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("change_phone_new_input").assertIsDisplayed()

        // Wrong old number surfaces inline error without modifying stored phone
        composeTestRule.onNodeWithTag("change_phone_old_input").performTextInput("37000000")
        composeTestRule.onNodeWithTag("change_phone_new_input").performTextInput("38990011")
        composeTestRule.onNodeWithTag("change_phone_confirm_btn").performClick()
        composeTestRule.onNodeWithTag("change_phone_error_text").assertIsDisplayed()
        assertEquals("+50937123456", currentPhone)

        // Matching old number (local format) + valid new number updates automatically and closes dialog
        composeTestRule.onNodeWithTag("change_phone_old_input")
            .performClick()
        // Re-render fresh by canceling & reopening cleanly for exact text entry
        composeTestRule.onNodeWithTag("change_phone_cancel_btn").performClick()
        composeTestRule.onNodeWithTag("privacy_change_phone_btn").performClick()

        composeTestRule.onNodeWithTag("change_phone_old_input").performTextInput("37123456")
        composeTestRule.onNodeWithTag("change_phone_new_input").performTextInput("+509 3899 0011")
        composeTestRule.onNodeWithTag("change_phone_confirm_btn").performClick()

        composeTestRule.onAllNodesWithTag("change_phone_dialog").assertCountEquals(0)
        assertEquals("+50938990011", currentPhone)
        composeTestRule.onNodeWithText(
            "Mete ajou nimewo telefòn ki asosye ak kont ou (+50938990011)"
        ).assertIsDisplayed()
    }

    @Test
    fun phoneNumberChangeValidator_normalizesLocalAndInternationalInputs() {
        val successLocal = PhoneNumberValidator.validateAndNormalizePhoneChange(
            currentPhoneE164 = "+50937123456",
            oldPhoneRaw = "3712-3456",
            newPhoneRaw = "3812 3456"
        )
        assertEquals("+50938123456", successLocal.getOrNull())

        val sameNumberError = PhoneNumberValidator.validateAndNormalizePhoneChange(
            currentPhoneE164 = "+50937123456",
            oldPhoneRaw = "+50937123456",
            newPhoneRaw = "37123456"
        )
        assertTrue(sameNumberError.isFailure)

        val wrongOldError = PhoneNumberValidator.validateAndNormalizePhoneChange(
            currentPhoneE164 = "+50937123456",
            oldPhoneRaw = "31112222",
            newPhoneRaw = "38123456"
        )
        assertTrue(wrongOldError.isFailure)
        assertEquals("+509 •••• 3456", PhoneNumberValidator.maskPhoneHint("+50937123456"))
    }
}
