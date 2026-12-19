package com.zoutiw.plaspam

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import coil.ImageLoaderFactory
import com.zoutiw.plaspam.auth.AuthStep
import com.zoutiw.plaspam.auth.AuthUiState
import com.zoutiw.plaspam.auth.SessionPersistenceManager
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.data.repository.VirtualGiftRepository
import com.zoutiw.plaspam.ui.components.getDocumentMetadata
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlatformStabilityTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun plaspamApplicationProvidesBoundedImageLoader() {
        assertTrue(
            "Expected Application to be PlaspamApplication",
            context is PlaspamApplication
        )
        val factory = context as ImageLoaderFactory
        val loader = factory.newImageLoader()
        assertNotNull("Bounded Coil ImageLoader must be initialized", loader)
        assertNotNull("MemoryCache must be configured", loader.memoryCache)
        assertNotNull("DiskCache must be configured", loader.diskCache)
    }

    @Test
    fun sessionPersistenceReconcileIsIdempotentWithoutRedundantFileWrites() {
        val manager = SessionPersistenceManager(context)
        manager.saveFromUiState(
            AuthUiState(
                step = AuthStep.AUTHENTICATED,
                currentUserId = "stability_uid_1",
                usernameInput = "stability_user",
                displayName = "Stability User",
                onboardingCompleted = true,
                phoneNumberE164 = "+50931112222",
                phoneVerified = true
            )
        )

        val firstSnapshot = manager.reconcileAndLoadSnapshot()
        assertNotNull(firstSnapshot)
        val snapshotFile = File(context.filesDir, "plaspam_session_snapshot_v1.json")
        assertTrue(snapshotFile.exists())
        val firstModified = snapshotFile.lastModified()
        val firstTimestamp = firstSnapshot!!.lastUpdatedEpochMs

        // Reconcile again — must not rewrite or mutate timestamp when stores are already in sync
        val secondSnapshot = manager.reconcileAndLoadSnapshot()
        assertNotNull(secondSnapshot)
        assertEquals(firstTimestamp, secondSnapshot!!.lastUpdatedEpochMs)
        assertEquals(firstModified, snapshotFile.lastModified())

        manager.clearActiveSessionOnExplicitLogout()
    }

    @Test
    fun repositoryBurstWritesProduceStrictlyUniqueIds() = runBlocking {
        val repo = PlaspamRepository(context)
        try {
            val convId = "conv_burst_uniqueness"
            repeat(10) { idx ->
                repo.sendMessage(
                    conversationId = convId,
                    text = "Burst message #$idx",
                    isOutgoing = true
                )
            }
            val messages = repo.getMessages(convId).first()
            assertEquals(10, messages.size)
            assertEquals(
                "All burst message IDs must be strictly distinct to avoid Room/Compose key crashes",
                10,
                messages.map { it.id }.distinct().size
            )

            val postIds = (1..5).map { idx ->
                repo.createGeneralPost(
                    title = "Burst Post $idx",
                    content = "Content $idx",
                    mediaUrl = "",
                    type = PostType.TEXT,
                    tags = listOf("Plaspam")
                )
            }
            assertEquals(5, postIds.distinct().size)

            repeat(6) { idx ->
                repo.addComment(postIds.first(), "Rapid comment #$idx")
            }
            val comments = repo.commentsFlow
                .first { (it[postIds.first()]?.size ?: 0) == 6 }[postIds.first()]
                .orEmpty()
            assertEquals(6, comments.size)
            assertEquals(6, comments.map { it.id }.distinct().size)
        } finally {
            repo.close()
        }
    }

    @Test
    fun getDocumentMetadataHandlesUriWithoutLastPathSegmentSafely() {
        val bareUri = Uri.parse("https://plaspam.app")
        val info = getDocumentMetadata(context, bareUri)
        assertEquals("Dokiman", info.name)
    }

    @Test
    fun emojiAndGiftRepositoriesProvideImmediateFallbackCatalogsWithContext() {
        val emojiRepo = EmojiRepository(context)
        val giftRepo = VirtualGiftRepository(context)
        assertTrue(emojiRepo.getAllEmojis().isNotEmpty())
        assertTrue(giftRepo.getAllGifts().isNotEmpty())
    }

    @Test
    fun manifestOmitsFineLocationAndBroadStoragePermissions() {
        val packageInfo = context.packageManager.getPackageInfo(
            context.packageName,
            android.content.pm.PackageManager.GET_PERMISSIONS
        )
        val requested = packageInfo.requestedPermissions?.toSet().orEmpty()
        assertTrue(requested.contains(android.Manifest.permission.ACCESS_COARSE_LOCATION))
        assertTrue(!requested.contains(android.Manifest.permission.ACCESS_FINE_LOCATION))
        assertTrue(!requested.contains(android.Manifest.permission.READ_EXTERNAL_STORAGE))
        assertTrue(!requested.contains("android.permission.READ_MEDIA_IMAGES"))
        assertTrue(!requested.contains("android.permission.READ_MEDIA_VIDEO"))
    }

    @Test
    fun resolveContactDetailsReturnsNullWithoutContactsPermission() {
        val result = com.zoutiw.plaspam.ui.components.resolveContactDetails(
            context,
            android.provider.ContactsContract.Contacts.CONTENT_URI
        )
        assertEquals(null, result)
    }

    @Test
    fun cameraVideoFinalizerCreatesNoSyntheticTestFrameImages() {
        val staleTestFile = File(context.cacheDir, "untitled_device_photo_1.jpg").apply {
            writeText("stale")
        }
        assertTrue(staleTestFile.exists())
        val uri = com.zoutiw.plaspam.ui.components.finalizeRecordedChatVideoUriSync(
            context = context,
            cameraXFile = null,
            durationMs = 2000L,
            lensFacing = androidx.camera.core.CameraSelector.LENS_FACING_BACK,
            viewfinderBitmap = null,
            recordedFrames = emptyList()
        )
        assertNotNull(uri)
        val generatedFrames = context.cacheDir.listFiles { f ->
            f.name.endsWith("_frame.jpg") || f.name.endsWith("_frame_0.jpg")
        }.orEmpty()
        assertEquals(0, generatedFrames.size)
        staleTestFile.delete()
    }

    @Test
    fun applicationIdNamespaceManifestAndFileProviderAreAligned() {
        assertEquals("com.zoutiw.plaspam", context.packageName)
        assertEquals("com.zoutiw.plaspam.PlaspamApplication", PlaspamApplication::class.java.name)
        assertEquals("com.zoutiw.plaspam.MainActivity", MainActivity::class.java.name)
        val fileProviderInfo = context.packageManager.resolveContentProvider(
            "com.zoutiw.plaspam.fileprovider",
            0
        )
        assertNotNull("FileProvider authority must match com.zoutiw.plaspam.fileprovider", fileProviderInfo)
        val googleAppIdRes = context.resources.getIdentifier(
            "google_app_id",
            "string",
            "com.zoutiw.plaspam"
        )
        assertTrue("Firebase google_app_id resource must be generated for com.zoutiw.plaspam", googleAppIdRes != 0)
    }

    @Test
    fun runtimePermissionUtilsAndVoiceRecorderFailSafelyWithoutRecordAudioPermission() {
        val hasAudio = com.zoutiw.plaspam.util.RuntimePermissionUtils.hasPermission(
            context,
            android.Manifest.permission.RECORD_AUDIO
        )
        assertTrue("RECORD_AUDIO should be denied by default under Robolectric", !hasAudio)

        val voiceSession = com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession(context)
        try {
            voiceSession.startHardwareMicCaptureIfPermitted()
            assertTrue(
                "Hardware microphone capture must never activate without RECORD_AUDIO permission",
                !voiceSession.hasCapturedRealMicSamples
            )
        } finally {
            voiceSession.releaseAll()
        }
    }

    @Test
    fun credentialDelegateHelpersHandleMissingCredentialManagerAndNonActivityContextSafely() {
        var unauthCalled = false
        com.zoutiw.plaspam.auth.attemptAutoSignIn(
            context = context,
            credentialManager = null,
            onAuthSuccess = {},
            onUnauthenticated = { unauthCalled = true },
            scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)
        )
        assertTrue("attemptAutoSignIn with null CredentialManager should report unauthenticated", unauthCalled)

        var errMsg: String? = null
        com.zoutiw.plaspam.auth.onGoogleSignInClicked(
            context = context,
            credentialManager = null,
            onAuthSuccess = {},
            onAuthError = { errMsg = it },
            scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)
        )
        assertNotNull("onGoogleSignInClicked with null CredentialManager should report error", errMsg)

        var nonActivityErr: String? = null
        val credMgr = androidx.credentials.CredentialManager.create(context)
        com.zoutiw.plaspam.auth.onGoogleSignInClicked(
            context = context,
            credentialManager = credMgr,
            onAuthSuccess = {},
            onAuthError = { nonActivityErr = it },
            scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)
        )
        assertNotNull("onGoogleSignInClicked with Application context must fail safely without crashing", nonActivityErr)
    }
}
