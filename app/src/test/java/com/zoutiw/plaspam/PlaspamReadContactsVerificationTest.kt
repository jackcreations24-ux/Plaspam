package com.zoutiw.plaspam

import android.Manifest
import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.zoutiw.plaspam.ui.components.WhatsAppContactBubbleCard
import com.zoutiw.plaspam.ui.components.WhatsAppContactShareDialog
import com.zoutiw.plaspam.ui.screens.AddContactScreen
import com.zoutiw.plaspam.ui.theme.PlaspamTheme
import com.zoutiw.plaspam.util.ContactsPermissionStatus
import com.zoutiw.plaspam.util.NativeAndroidContactsHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class PlaspamReadContactsVerificationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        NativeAndroidContactsHelper.resetPermissionVerificationForTesting()
    }

    @Test
    fun addContactScreen_whenReadContactsUngranted_requestsPermissionAndTracksAttempt() {
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.READ_CONTACTS)

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = false) {
                AddContactScreen(
                    onBack = {},
                    autoRequestContactsPermission = true
                )
            }
        }
        composeTestRule.waitForIdle()

        val state = NativeAndroidContactsHelper.permissionVerificationState.value
        assertTrue(state.requestAttemptCount >= 1)
        assertTrue(state.lastRequestedAtMs > 0L)

        val shadowActivity = Shadows.shadowOf(composeTestRule.activity)
        val requestedViaActivity = shadowActivity.lastRequestedPermission?.requestedPermissions?.toList().orEmpty()
        val requestedViaLauncherIntent = shadowActivity.peekNextStartedActivityForResult()
            ?.intent
            ?.getStringArrayExtra("androidx.activity.result.contract.extra.PERMISSIONS")
            ?.toList()
            .orEmpty()
        assertTrue(
            "Expected READ_CONTACTS to be requested via Activity or ActivityResultLauncher",
            Manifest.permission.READ_CONTACTS in requestedViaActivity ||
                Manifest.permission.READ_CONTACTS in requestedViaLauncherIntent
        )
    }

    @Test
    fun addContactScreen_whenReadContactsDenied_showsModalDialogAndAllowsManualContinue() {
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.READ_CONTACTS)

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = false) {
                AddContactScreen(
                    onBack = {},
                    autoRequestContactsPermission = false
                )
            }
        }
        composeTestRule.waitForIdle()

        // Simulate retryable denial from permission launcher callback
        NativeAndroidContactsHelper.markReadContactsPermissionRequested()
        val retryableStatus = NativeAndroidContactsHelper.recordReadContactsPermissionOutcome(
            context = composeTestRule.activity,
            granted = false,
            hasPromptedBefore = false
        )
        assertEquals(ContactsPermissionStatus.DENIED_RETRYABLE, retryableStatus)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("read_contacts_denied_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("Aksè ak Kontak yo nesesè").assertIsDisplayed()
        composeTestRule.onNodeWithTag("read_contacts_denied_primary_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("read_contacts_denied_dismiss_btn")
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        assertFalse(NativeAndroidContactsHelper.permissionVerificationState.value.showDeniedModalDialog)
        composeTestRule.onAllNodesWithTag("read_contacts_denied_dialog").assertCountEquals(0)
        composeTestRule.onNodeWithTag("add_contact_retry_permission_chip")
            .performScrollTo()
            .assertIsDisplayed()

        // Also verify permanent denial state presents Settings CTA
        val permanentStatus = NativeAndroidContactsHelper.recordReadContactsPermissionOutcome(
            context = composeTestRule.activity,
            granted = false,
            hasPromptedBefore = true
        )
        assertEquals(ContactsPermissionStatus.DENIED_PERMANENTLY, permanentStatus)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("read_contacts_denied_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ouvri Paramèt").assertIsDisplayed()
    }

    @Test
    fun addContactScreen_whenReadContactsGranted_updatesRealtimeStateAndHidesDenialUi() {
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.READ_CONTACTS)

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                AddContactScreen(
                    onBack = {},
                    autoRequestContactsPermission = false
                )
            }
        }
        composeTestRule.waitForIdle()

        NativeAndroidContactsHelper.recordReadContactsPermissionOutcome(
            context = composeTestRule.activity,
            granted = false,
            hasPromptedBefore = false
        )
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("read_contacts_denied_dialog").assertIsDisplayed()

        // Grant READ_CONTACTS and sync real-time state
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.READ_CONTACTS)
        val grantedStatus = NativeAndroidContactsHelper.syncCurrentReadContactsPermissionState(composeTestRule.activity)
        assertEquals(ContactsPermissionStatus.GRANTED, grantedStatus)
        composeTestRule.waitForIdle()

        assertFalse(NativeAndroidContactsHelper.permissionVerificationState.value.showDeniedModalDialog)
        composeTestRule.onAllNodesWithTag("read_contacts_denied_dialog").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("add_contact_retry_permission_chip").assertCountEquals(0)
    }

    @Test
    fun contactComponents_doNotRenderHardcodedFakeContactsOrPhoneNumbers() {
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.READ_CONTACTS)

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = false) {
                Column {
                    WhatsAppContactBubbleCard(
                        contactText = "Jean Baptiste|",
                        isOut = false,
                        isDark = false,
                        onDialPhone = {},
                        onMessageContact = { _, _, _ -> }
                    )
                    WhatsAppContactShareDialog(
                        onDismiss = {},
                        onLaunchNativeContactPicker = {},
                        onShareContact = { _, _ -> }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodesWithText("+509 37 00 0000", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("+509 37 12 3456", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("+509 3700-0000", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Kontak Plaspam", substring = true).assertCountEquals(0)
    }
}
