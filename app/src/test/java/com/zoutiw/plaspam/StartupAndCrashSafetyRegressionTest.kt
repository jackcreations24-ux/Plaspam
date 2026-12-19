package com.zoutiw.plaspam

import android.app.Application
import android.content.Context
import android.os.Bundle
import android.os.Looper
import android.os.Parcel
import androidx.compose.runtime.saveable.SaverScope
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.zoutiw.plaspam.auth.AuthStep
import com.zoutiw.plaspam.auth.AuthViewModel
import com.zoutiw.plaspam.auth.SessionPersistenceManager
import com.zoutiw.plaspam.data.remote.PlaspamRealMessagingRepository
import com.zoutiw.plaspam.data.repository.PlaspamDatabaseHelper
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.ui.components.PlaspamDestination
import com.zoutiw.plaspam.ui.navigation.PlaspamNavController
import com.zoutiw.plaspam.ui.screens.MessagingSubScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class StartupAndCrashSafetyRegressionTest {

    @Test
    fun navControllerSaver_parcelsIntoAndroidBundleWithSingleElementStacks() {
        try {
            val controller = PlaspamNavController(PlaspamDestination.FEED).apply {
                navigateToTab(PlaspamDestination.MESSAGES)
                openAuthorProfile("single_author_1")
                messagingSubScreen = MessagingSubScreen.GroupFinalize(setOf("member_1"))
                messagingGroupSelectedIds = setOf("member_1")
            }

            val savedState = with(PlaspamNavController.Saver) {
                SaverScope { true }.save(controller)
            }
            assertNotNull(savedState)

            val bundle = Bundle().apply {
                putSerializable("nav_state", savedState as ArrayList<*>)
            }
            val parcel = Parcel.obtain()
            try {
                bundle.writeToParcel(parcel, 0)
                parcel.setDataPosition(0)
                val restoredBundle = Bundle.CREATOR.createFromParcel(parcel)
                restoredBundle.classLoader = Bundle::class.java.classLoader
                @Suppress("UNCHECKED_CAST", "DEPRECATION")
                val restoredRaw = restoredBundle.getSerializable("nav_state") as List<Any>
                val restored = PlaspamNavController.Saver.restore(restoredRaw)
                assertNotNull(restored)
                assertEquals(PlaspamDestination.PROFILE, restored!!.currentDestination)
                assertEquals("single_author_1", restored.currentAuthorId)
                assertEquals(setOf("member_1"), restored.messagingGroupSelectedIds)
            } finally {
                parcel.recycle()
            }
        } finally {
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            Shadows.shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun databaseHelper_recoversCorruptedFileWithoutClosingLiveRoomInstance() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = context.getDatabasePath("plaspam_database.db")
        dbFile.parentFile?.mkdirs()
        dbFile.writeText("CORRUPT_HEADER_BYTES")

        val db = PlaspamDatabaseHelper.buildDatabase(context)
        try {
            PlaspamDatabaseHelper.validateIntegrityOnBackground(context, db)
            val dao = db.plaspamDao()
            val statuses = dao.getAllStatusesOnce()
            assertNotNull("Live DAO must remain usable after corrupted DB recovery", statuses)
        } finally {
            db.close()
        }
    }

    @Test
    fun realMessagingRepository_resolvesSafeWithoutFirebaseAuthCrash() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = PlaspamRealMessagingRepository(context)
        // Must not throw even when unauthenticated or freshly initialized
        val uid = repo.authenticatedUid()
        assertNull(uid)
    }

    @Test
    fun authViewModel_coldStartWithoutCachedSnapshotSettlesToWelcomeCleanly() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        SessionPersistenceManager(app).clearActiveSessionOnExplicitLogout()

        val store = androidx.lifecycle.ViewModelStore()
        try {
            val factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(app)
            val vm = androidx.lifecycle.ViewModelProvider(store, factory)[AuthViewModel::class.java]
            repeat(10) {
                Thread.sleep(20)
                Shadows.shadowOf(Looper.getMainLooper()).idle()
            }
            val state = vm.uiState.value
            assertTrue(
                "Expected cold start AuthViewModel to settle out of LOADING cleanly, got ${state.step}",
                state.step == AuthStep.WELCOME || state.step == AuthStep.AUTHENTICATED
            )
        } finally {
            store.clear()
            Shadows.shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun plaspamRepository_postUsefulIdeaAfterCorruptDbRecoveryDoesNotThrow() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = context.getDatabasePath("plaspam_database.db")
        dbFile.parentFile?.mkdirs()
        dbFile.writeText("BROKEN_SQLITE_BYTES")

        val repo = PlaspamRepository(context)
        try {
            // Give background validation a moment to finish recovery
            kotlinx.coroutines.delay(150)
            repo.postUsefulIdea(title = "Tès", content = "Estati apre rekiperasyon")
            assertTrue(repo.statusesFlow.value.isNotEmpty() || repo.currentUser.value.id.isNotBlank())
        } finally {
            repo.close()
            Shadows.shadowOf(Looper.getMainLooper()).idle()
        }
    }
}
