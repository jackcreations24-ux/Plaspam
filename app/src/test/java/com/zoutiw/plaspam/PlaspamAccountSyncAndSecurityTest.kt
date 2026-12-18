package com.zoutiw.plaspam

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.zoutiw.plaspam.util.DetectedDeviceContact
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.zoutiw.plaspam.auth.AccountRecoveryLookupResult
import com.zoutiw.plaspam.auth.AuthStep
import com.zoutiw.plaspam.auth.AuthUiState
import com.zoutiw.plaspam.auth.PasswordActionResult
import com.zoutiw.plaspam.auth.evaluatePasswordStrength
import com.zoutiw.plaspam.auth.isValidEmailFormat
import com.zoutiw.plaspam.data.model.AppSettings
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.remote.CloudRecoveryHandle
import com.zoutiw.plaspam.data.remote.maskEmailForRecovery
import com.zoutiw.plaspam.data.remote.normalizeRecoveryUsername
import com.zoutiw.plaspam.ui.screens.AccountPasswordScreen
import com.zoutiw.plaspam.ui.screens.AccountRecoveryScreen
import com.zoutiw.plaspam.ui.screens.AddContactScreen
import com.zoutiw.plaspam.ui.screens.AuthScreen
import com.zoutiw.plaspam.ui.screens.ContactsListScreen
import com.zoutiw.plaspam.ui.screens.ProfileScreen
import com.zoutiw.plaspam.ui.screens.SettingsScreen
import com.zoutiw.plaspam.ui.theme.PlaspamTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class PlaspamAccountSyncAndSecurityTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun recoveryHelpers_maskEmailNormalizeUsernameAndEvaluatePasswordStrength() {
        assertEquals("je***ul@g***.com", maskEmailForRecovery("jean.paul@gmail.com"))
        assertTrue(maskEmailForRecovery("a@plaspam.app").contains("*"))
        assertTrue(maskEmailForRecovery("user@example.org").contains("*"))

        assertEquals("jhon_peterson", normalizeRecoveryUsername("  @Jhon_Peterson  "))
        assertEquals("plaspam.dev", normalizeRecoveryUsername("PLASPAM.DEV"))

        assertTrue(isValidEmailFormat("creator@plaspam.app"))
        assertFalse(isValidEmailFormat("not_an_email"))

        val weak = evaluatePasswordStrength("abc")
        assertFalse(weak.isAcceptable)
        assertFalse(weak.hasMinLength)

        val strong = evaluatePasswordStrength("Plaspam2026!")
        assertTrue(strong.isAcceptable)
        assertTrue(strong.hasMinLength)
        assertTrue(strong.hasUppercase)
        assertTrue(strong.hasLowercase)
        assertTrue(strong.hasDigit)
        assertEquals(5, strong.satisfiedRulesCount)
    }

    @Test
    fun profileScreen_withoutCover_rendersDefaultChatStyleCoverInDarkTheme_andRemovesPhoneChip() {
        val userNoCover = User(
            id = "usr_nocover_1",
            username = "kreyate_ayiti",
            name = "Kreyatè Ayiti",
            avatarUrl = "",
            bio = "Kominote Plaspam"
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                ProfileScreen(
                    user = userNoCover,
                    allPosts = emptyList(),
                    isBiometricEnabled = false,
                    onToggleBiometric = {},
                    onLockSession = {},
                    onLogout = {},
                    userEmail = "kreyate@plaspam.app",
                    userPhone = "+50937112233",
                    onUpdateProfile = { _, _, _, _ -> },
                    onLike = {},
                    onComment = {},
                    onSave = {},
                    onShare = {},
                    onFollowAuthor = { _, _ -> },
                    onOpenWatchMode = {},
                    onOpenKnowledge = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("profile_default_chat_cover_bg").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag("profile_visible_phone_chip").assertCountEquals(0)
    }

    @Test
    fun contactsListScreen_rendersThreeDotMenuAndOfflineSyncBanner() {
        var blockedOpened = false
        var refreshClicked = false

        val contact = User(
            id = "usr_contact_1",
            username = "sarah.dev",
            name = "Sarah Jean",
            avatarUrl = "",
            bio = "Kreyatè"
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                ContactsListScreen(
                    contacts = listOf(contact),
                    onBack = {},
                    onSelectContact = {},
                    blockedUsersCount = 2,
                    onOpenBlockedUsers = { blockedOpened = true },
                    onRefreshContacts = { refreshClicked = true },
                    hasPendingCloudSync = true,
                    isShowingOfflineCache = true,
                    pendingSyncContactIds = setOf(contact.id),
                    cloudSyncedContactIds = setOf(contact.id)
                )
            }
        }

        // Offline-first sync banner is displayed when writes are queued or running on cache
        composeTestRule.onNodeWithTag("contacts_offline_sync_banner").assertIsDisplayed()

        // 3-dot overflow menu exposes Blocked Users, Share Invite, and Refresh List
        composeTestRule.onNodeWithTag("contacts_more_menu_btn").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("contacts_menu_blocked_users").assertIsDisplayed()
        composeTestRule.onNodeWithTag("contacts_menu_share_invite").assertIsDisplayed()
        composeTestRule.onNodeWithTag("contacts_menu_refresh_list").assertIsDisplayed()

        composeTestRule.onNodeWithTag("contacts_menu_blocked_users").performClick()
        assertTrue(blockedOpened)

        composeTestRule.onNodeWithTag("contacts_more_menu_btn").performClick()
        composeTestRule.onNodeWithTag("contacts_menu_refresh_list").performClick()
        assertTrue(refreshClicked)
    }

    @Test
    fun addContactScreen_simplifiesFormToThreeFields_removesSyncDescriptions_andAutoFillsDetectedContacts() {
        var savedFirstName = ""
        var savedLastName = ""
        var savedUsername = ""
        var savedPhone = "UNSET"

        val detectedSample = listOf(
            DetectedDeviceContact(
                id = "det_1",
                firstName = "Nadège",
                lastName = "Pierre",
                displayName = "Nadège Pierre",
                phoneNumber = "+50937001122",
                normalizedE164 = "+50937001122",
                suggestedUsername = "nadege.pierre",
                matchedPlaspamUid = "uid_nadege",
                matchedPlaspamUsername = "nadege.haiti",
                matchedPlaspamDisplayName = "Nadège Pierre",
                isVerified = true
            )
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = false) {
                AddContactScreen(
                    onBack = {},
                    initialDetectedContacts = detectedSample,
                    autoRequestContactsPermission = false,
                    onSaveCloudContact = { payload, done ->
                        savedFirstName = payload.firstName
                        savedLastName = payload.lastName
                        savedUsername = payload.username
                        savedPhone = payload.phoneNumber
                        done(true, "Kontak sove")
                    }
                )
            }
        }

        // Verify removed descriptions, native picker button, and extra fields are gone
        composeTestRule.onAllNodesWithTag("add_contact_pick_native_btn").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("add_contact_save_native_switch").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("add_contact_phone_input").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("add_contact_bio_input").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Anrejistre ak @username", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Senkronizasyon otomatik", substring = true).assertCountEquals(0)

        // Tap auto-detected contact to auto-fill Prenon, Non, and Username
        composeTestRule.onNodeWithTag("add_contact_detected_item_det_1").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("add_contact_save_btn").performClick()

        assertEquals("Nadège", savedFirstName)
        assertEquals("Pierre", savedLastName)
        assertEquals("nadege.haiti", savedUsername)
        assertEquals("+50937001122", savedPhone)
    }

    @Test
    fun addContactScreen_allowsManualThreeFieldEntry_firstNameLastNameAndUsername() {
        var savedFirstName = ""
        var savedLastName = ""
        var savedUsername = ""
        var savedPhone = "UNSET"

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = false) {
                AddContactScreen(
                    onBack = {},
                    autoRequestContactsPermission = false,
                    onSaveCloudContact = { payload, done ->
                        savedFirstName = payload.firstName
                        savedLastName = payload.lastName
                        savedUsername = payload.username
                        savedPhone = payload.phoneNumber
                        done(true, "Kontak sove")
                    }
                )
            }
        }

        composeTestRule.onNodeWithTag("add_contact_first_name_input").performScrollTo().performTextInput("Marc")
        composeTestRule.onNodeWithTag("add_contact_last_name_input").performScrollTo().performTextInput("Jean")
        composeTestRule.onNodeWithTag("add_contact_username_input").performScrollTo().performTextInput("@Marc.Plaspam")
        composeTestRule.onNodeWithTag("add_contact_save_btn").performClick()

        assertEquals("Marc", savedFirstName)
        assertEquals("Jean", savedLastName)
        assertEquals("marc.plaspam", savedUsername)
        assertEquals("", savedPhone)
    }

    @Test
    fun settingsScreen_replacesPhoneItemsWithIntegratedPasswordAndRecoveryRows() {
        var passwordOpened = false
        var recoveryOpened = false

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                SettingsScreen(
                    settings = AppSettings(),
                    onBack = {},
                    onThemeChange = {},
                    onLanguageChange = {},
                    onTextScaleChange = {},
                    onPrivateProfileToggle = {},
                    onDataSaverToggle = {},
                    onVideoQualityChange = {},
                    onAutoplayWifiToggle = {},
                    onMuteByDefaultToggle = {},
                    onBackgroundAudioToggle = {},
                    onSoundEffectsToggle = {},
                    onAudioNormalizationToggle = {},
                    isBiometricEnabled = false,
                    onToggleBiometric = {},
                    onLockSession = {},
                    onLogout = {},
                    hasPasswordAuth = false,
                    onOpenAccountPassword = { passwordOpened = true },
                    onOpenAccountRecovery = { recoveryOpened = true }
                )
            }
        }

        // Legacy phone rows are gone
        composeTestRule.onAllNodesWithTag("setting_discoverable_by_phone_switch").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("setting_show_phone_switch").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("setting_change_phone_item").assertCountEquals(0)

        // New integrated Password and Recovery rows work
        composeTestRule.onNodeWithTag("setting_account_password_item").assertIsDisplayed().performClick()
        assertTrue(passwordOpened)

        composeTestRule.onNodeWithTag("setting_account_recovery_item").assertIsDisplayed().performClick()
        assertTrue(recoveryOpened)
    }

    @Test
    fun accountPasswordScreen_isIntegratedFullPageAndValidatesStrength() {
        var submittedPassword = ""

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                AccountPasswordScreen(
                    accountEmail = "user@plaspam.app",
                    username = "plaspam_user",
                    hasPasswordAuth = false,
                    onCreatePassword = { newPwd, _, onResult ->
                        submittedPassword = newPwd
                        onResult(PasswordActionResult.Success("Modpas kreye!"))
                    },
                    onChangePassword = { _, _, _, _ -> },
                    onReauthenticateWithGoogleIdToken = { _, _ -> },
                    onOpenAccountRecovery = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("account_password_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("account_new_password_input").performScrollTo().performTextInput("Plaspam2026")
        composeTestRule.onNodeWithTag("account_confirm_password_input").performScrollTo().performTextInput("Plaspam2026")
        composeTestRule.onNodeWithTag("account_password_submit_btn").performScrollTo().performClick()

        assertEquals("Plaspam2026", submittedPassword)
    }

    @Test
    fun accountRecoveryScreen_andAuthEntryPoint_workForUsernameAndEmail() {
        var lookedUpIdentifier = ""

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = false) {
                AccountRecoveryScreen(
                    isAuthenticatedContext = false,
                    onInitiateRecovery = { identifier, onResult ->
                        lookedUpIdentifier = identifier
                        onResult(
                            AccountRecoveryLookupResult.UsernameHandleFound(
                                CloudRecoveryHandle(
                                    normalizedUsername = "jhon_peterson",
                                    maskedEmailHint = "j***n@gmail.com",
                                    hasGoogleAuth = true,
                                    hasPasswordAuth = true
                                )
                            )
                        )
                    },
                    onSendRecoveryEmail = { _, _ -> },
                    onSignInWithEmailPassword = { _, _, _ -> },
                    onContinueWithGoogle = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("account_recovery_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("recovery_identifier_input").performScrollTo().performTextInput("@jhon_peterson")
        composeTestRule.onNodeWithTag("recovery_submit_btn").performScrollTo().performClick()

        assertEquals("@jhon_peterson", lookedUpIdentifier)
        composeTestRule.onNodeWithTag("recovery_username_found_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("recovery_confirm_email_input").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun authScreen_signInStep_showsAccountRecoveryActionButton() {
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

        composeTestRule.onNodeWithTag("open_account_recovery_btn").assertIsDisplayed()
    }
}
