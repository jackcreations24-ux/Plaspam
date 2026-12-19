package com.zoutiw.plaspam

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserReportReason
import com.zoutiw.plaspam.data.remote.CloudUserProfile
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.profile.ProfileViewModel
import android.os.Looper
import java.io.File
import java.util.UUID
import androidx.compose.runtime.snapshots.Snapshot
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ProfileViewModelTest {

    private lateinit var app: Application
    private lateinit var settingsManager: SettingsManager
    private lateinit var viewModel: ProfileViewModel

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext<Context>() as Application
        settingsManager = SettingsManager(app)
        viewModel = ProfileViewModel(app).apply {
            bindDependencies(settingsManager = settingsManager, firestoreRepository = null)
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    @After
    fun tearDown() {
        Snapshot.sendApplyNotifications()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    private fun uniqueUid(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().take(8)}"

    @Test
    fun coverLocationAndProfessionPreferences_roundTripAccurately() {
        val uid = uniqueUid("usr_pref")
        val missingFileUri = "file:///nonexistent/${uid}.jpg"
        val realCoverFile = File(app.cacheDir, "${uid}_cover.jpg").apply {
            writeBytes(byteArrayOf(1, 2, 3))
        }
        val validCoverUri = "file://${realCoverFile.absolutePath}"

        viewModel.saveCustomLocation(uid, "Okap, Ayiti")
        viewModel.saveCustomProfession(uid, "Enjenyè Lojisyèl")
        assertEquals("Okap, Ayiti", viewModel.loadCustomLocation(uid))
        assertEquals("Enjenyè Lojisyèl", viewModel.loadCustomProfession(uid))

        // Unreachable file:// URI is ignored; fallback custom cover is used for own profile
        viewModel.saveCustomCover(uid, validCoverUri)
        val ownUserWithStaleCover = User(id = uid, username = "test_u", name = "Test User", avatarUrl = "", bio = "", coverUrl = missingFileUri)
        assertEquals(validCoverUri, viewModel.loadInitialCover(ownUserWithStaleCover, isOwnProfile = true))

        // Non-own profile ignores stale file:// and does not read current user's custom local fallback
        assertNull(viewModel.loadInitialCover(ownUserWithStaleCover, isOwnProfile = false))

        realCoverFile.delete()
    }

    @Test
    fun usernameRateLimit_recordsAndClampsMonthlyCount() {
        val uid = uniqueUid("usr_rate")

        val (initialMs, initialCount) = viewModel.readUsernameRateLimit(uid)
        assertEquals(0L, initialMs)
        assertEquals(0, initialCount)

        val (firstMs, firstCount) = viewModel.recordUsernameChange(uid, 1)
        assertTrue(firstMs > 0L)
        assertEquals(1, firstCount)

        val (_, clampedCount) = viewModel.recordUsernameChange(uid, 999)
        assertEquals(CloudUserProfile.MAX_USERNAME_CHANGES_PER_MONTH, clampedCount)
        assertEquals(CloudUserProfile.MAX_USERNAME_CHANGES_PER_MONTH, viewModel.readUsernameRateLimit(uid).second)
    }

    @Test
    fun reportUser_rejectsSelfReport_andSubmitsValidReportWithBlockAndUnblock() {
        val currentUid = uniqueUid("usr_me")
        val selfUser = User(id = currentUid, username = "me_ht", name = "Me", avatarUrl = "", bio = "")

        var unfollowed = false
        var didBlock = false
        var toastMsg: String? = null

        viewModel.reportUser(
            target = selfUser,
            currentUserId = currentUid,
            reason = UserReportReason.SPAM,
            details = "Test",
            alsoBlock = false,
            onUnfollowIfNeeded = { unfollowed = true },
            onDidBlock = { didBlock = true },
            onToast = { toastMsg = it }
        )
        assertNotNull(viewModel.reportErrorMessage.value)
        assertNull(viewModel.latestSubmittedReport.value)
        assertEquals(null, toastMsg)

        val otherUid = uniqueUid("usr_other")
        val otherUser = User(
            id = otherUid,
            username = "bad_actor",
            name = "Bad Actor",
            avatarUrl = "",
            bio = "",
            isFollowing = true
        )

        viewModel.reportUser(
            target = otherUser,
            currentUserId = currentUid,
            reason = UserReportReason.HARASSMENT,
            details = "Piblikasyon apwopriye",
            alsoBlock = true,
            onUnfollowIfNeeded = { unfollowed = true },
            onDidBlock = { didBlock = true },
            onToast = { toastMsg = it }
        )
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        assertNull(viewModel.reportErrorMessage.value)
        assertNotNull(viewModel.latestSubmittedReport.value)
        assertEquals(otherUid, viewModel.latestSubmittedReport.value?.reportedUid)
        assertTrue(unfollowed)
        assertTrue(didBlock)
        assertTrue(toastMsg.orEmpty().contains("@bad_actor"))

        var unblockToast: String? = null
        viewModel.unblockUser(otherUid) { unblockToast = it }
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertTrue(unblockToast.orEmpty().contains("debloke"))

        viewModel.clearReportFeedback()
        assertNull(viewModel.latestSubmittedReport.value)
        assertNull(viewModel.reportErrorMessage.value)
    }
}
