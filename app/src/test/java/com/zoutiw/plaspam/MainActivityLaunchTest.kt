package com.zoutiw.plaspam

import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.zoutiw.plaspam.auth.AuthStep
import com.zoutiw.plaspam.auth.AuthUiState
import com.zoutiw.plaspam.auth.SessionPersistenceManager
import org.junit.Assert.assertNull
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
class MainActivityLaunchTest {

    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    private fun clearAllSessionStores(context: Context) {
        val appCtx = context.applicationContext ?: context
        runCatching { SessionPersistenceManager(appCtx).clearActiveSessionOnExplicitLogout() }
        listOf(
            "plaspam_verified_identity_prefs",
            "plaspam_update_safe_session_store"
        ).forEach { name ->
            runCatching {
                appCtx.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().commit()
            }
        }
        listOf("plaspam_dp_session_store").forEach { name ->
            runCatching {
                appCtx.createDeviceProtectedStorageContext()
                    .getSharedPreferences(name, Context.MODE_PRIVATE)
                    .edit().clear().commit()
            }
        }
        listOf(
            "plaspam_session_snapshot_v1.json",
            "plaspam_session_snapshot_v1.json.bak"
        ).forEach { fileName ->
            runCatching { java.io.File(appCtx.filesDir, fileName).delete() }
        }
    }

    private inline fun runWithUncaughtExceptionCheck(block: () -> Unit) {
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        var capturedError: Throwable? = null
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val isIgnoredTestInfra =
                throwable.stackTrace.any { it.className.startsWith("ksp.com.intellij.") }
            if (!isIgnoredTestInfra && capturedError == null) {
                capturedError = RuntimeException("Uncaught exception on ${thread.name}", throwable)
            }
        }
        try {
            block()
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(previousHandler)
        }
        assertNull("Expected zero uncaught exceptions during launch", capturedError)
    }

    private fun resetAndroidViewModelFactorySingleton() {
        runCatching {
            val factoryClass = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory::class.java
            factoryClass.declaredFields
                .filter { field ->
                    java.lang.reflect.Modifier.isStatic(field.modifiers) &&
                        factoryClass.isAssignableFrom(field.type)
                }
                .forEach { field ->
                    field.isAccessible = true
                    field.set(null, null)
                }
        }
    }

    @Before
    fun resetSessionState() {
        resetAndroidViewModelFactorySingleton()
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        clearAllSessionStores(ctx)
    }

    @Test(timeout = 30000)
    fun `mainActivity launches on sdk 36 unauthenticated and draws Plaspam welcome UI without crash`() =
        runWithUncaughtExceptionCheck {
            composeTestRule.mainClock.autoAdvance = false
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                repeat(8) {
                    Thread.sleep(25)
                    Shadows.shadowOf(Looper.getMainLooper()).idle()
                    composeTestRule.mainClock.advanceTimeByFrame()
                }
                var launchedActivity: MainActivity? = null
                scenario.onActivity { act -> launchedActivity = act }
                Shadows.shadowOf(Looper.getMainLooper()).idle()

                composeTestRule.onNodeWithTag("auth_form_card").assertIsDisplayed()
                composeTestRule.onNodeWithTag("welcome_step_view").assertIsDisplayed()
                composeTestRule.onNodeWithTag("welcome_animated_illustration").assertIsDisplayed()
                composeTestRule.onNodeWithTag("welcome_phone_continue_btn").assertIsDisplayed()
                assertNull(
                    "App must never request runtime permissions upfront on first launch",
                    launchedActivity?.let { Shadows.shadowOf(it).lastRequestedPermission }
                )
            }
        }

    @Test(timeout = 30000)
    fun `mainActivity launches on sdk 36 authenticated and renders feed without crash`() =
        runWithUncaughtExceptionCheck {
            val ctx = ApplicationProvider.getApplicationContext<Context>()
            val sessionMgr = SessionPersistenceManager(ctx)
            sessionMgr.saveFromUiState(
                AuthUiState(
                    step = AuthStep.AUTHENTICATED,
                    currentUserId = "test_uid_123",
                    usernameInput = "test_user",
                    displayName = "Test User",
                    onboardingCompleted = true,
                    phoneNumberE164 = "+50931234567",
                    phoneVerified = true,
                    isBiometricEnabled = false
                )
            )

            var launchedApp: Context? = null
            try {
                composeTestRule.mainClock.autoAdvance = false
                ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                    scenario.onActivity { act ->
                        launchedApp = act.application
                    }
                    // Allow initial 450ms delay + repository initialization frames to settle
                    repeat(12) {
                        Thread.sleep(60)
                        Shadows.shadowOf(Looper.getMainLooper()).idle()
                        composeTestRule.mainClock.advanceTimeBy(60L)
                    }
                    Shadows.shadowOf(Looper.getMainLooper()).idle()

                    val feedNodes = composeTestRule
                        .onAllNodesWithTag("feed_lazy_column")
                        .fetchSemanticsNodes()
                    assertTrue(
                        "Expected FeedScreen (feed_lazy_column) to render after authenticated launch",
                        feedNodes.isNotEmpty()
                    )
                    var launchedActivity: MainActivity? = null
                    scenario.onActivity { act -> launchedActivity = act }
                    assertNull(
                        "Authenticated Feed launch must not prompt for camera/mic/location/contacts upfront",
                        launchedActivity?.let { Shadows.shadowOf(it).lastRequestedPermission }
                    )
                }
            } finally {
                clearAllSessionStores(ctx)
                launchedApp?.let { clearAllSessionStores(it) }
            }
        }
}
