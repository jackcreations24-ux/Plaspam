package com.zoutiw.plaspam

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.zoutiw.plaspam.data.local.PlaspamChatStateStore
import com.zoutiw.plaspam.data.local.PlaspamDatabase
import com.zoutiw.plaspam.data.local.StatusCommentEntity
import com.zoutiw.plaspam.data.local.StatusEntity
import com.zoutiw.plaspam.data.local.StatusReactionEntity
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.PlaspamDestination
import com.zoutiw.plaspam.ui.navigation.PlaspamNavController
import com.zoutiw.plaspam.ui.navigation.rememberPlaspamNavController
import com.zoutiw.plaspam.ui.screens.ContactsListScreen
import com.zoutiw.plaspam.ui.screens.MessagingScreen
import com.zoutiw.plaspam.ui.screens.PlaspamStatusFeedScreen
import com.zoutiw.plaspam.ui.screens.StatusEditPayload
import com.zoutiw.plaspam.ui.theme.PlaspamTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class PlaspamContactsNavigationStatusUpdateTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun contactsListScreen_handlesDuplicateUserIdsDuplicatePhoneIdsAndBlankNamesWithoutCrash() {
        val dupUserA = User(
            id = "dup_user",
            username = "jean",
            name = "Jean Pierre",
            avatarUrl = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+a8yQAAAAASUVORK5CYII=",
            bio = ""
        )
        val dupUserB = User(
            id = "dup_user",
            username = "",
            name = "",
            avatarUrl = "",
            bio = ""
        )
        val dupPhoneContacts = listOf(
            PlaspamChatStateStore.PhoneContact(
                id = "dev_10",
                name = "Marie Clerveau",
                phoneNumber = "+50934112233"
            ),
            PlaspamChatStateStore.PhoneContact(
                id = "dev_10",
                name = "Marie Clerveau (Work)",
                phoneNumber = "+50934112244"
            )
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = false) {
                ContactsListScreen(
                    contacts = listOf(dupUserA, dupUserB),
                    detectedPhoneContacts = dupPhoneContacts,
                    onBack = {},
                    onSelectContact = {},
                    onOpenAddContact = {},
                    onOpenGroupSelect = {},
                    onAvatarClick = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Jean Pierre").assertIsDisplayed()
        composeTestRule.onNodeWithText("Marie Clerveau (Work)").assertIsDisplayed()
    }

    @Test
    fun plaspamNavController_unwindsMultiDepthProfilesAndTabHistoryCleanly() {
        try {
            val nav = PlaspamNavController(PlaspamDestination.FEED)

            nav.navigateToTab(PlaspamDestination.KNOWLEDGE)
            nav.navigateToTab(PlaspamDestination.MESSAGES)
            nav.openAuthorProfile("author_a")
            nav.openAuthorProfile("author_b")

            assertEquals(PlaspamDestination.PROFILE, nav.currentDestination)
            assertEquals("author_b", nav.currentAuthorId)

            assertTrue(nav.popBack())
            assertEquals(PlaspamDestination.PROFILE, nav.currentDestination)
            assertEquals("author_a", nav.currentAuthorId)

            assertTrue(nav.popBack())
            assertEquals(PlaspamDestination.MESSAGES, nav.currentDestination)
            assertNull(nav.currentAuthorId)

            assertTrue(nav.popBack())
            assertEquals(PlaspamDestination.KNOWLEDGE, nav.currentDestination)

            assertTrue(nav.popBack())
            assertEquals(PlaspamDestination.FEED, nav.currentDestination)
            assertFalse(nav.canPopBack())
        } finally {
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
        }
    }

    @Test
    fun messagingSubScreen_isPreservedAcrossTabSwitchesWithNavControllerAndSaveableHolder() {
        val me = User(id = "usr_me", username = "me", name = "Mwen Menm", avatarUrl = "", bio = "")

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = false) {
                val navController = rememberPlaspamNavController()
                val holder = rememberSaveableStateHolder()

                Box(modifier = Modifier.fillMaxSize()) {
                    holder.SaveableStateProvider(key = navController.currentDestination.name) {
                        when (navController.currentDestination) {
                            PlaspamDestination.FEED -> {
                                Button(
                                    onClick = { navController.navigateToTab(PlaspamDestination.MESSAGES) },
                                    modifier = Modifier.testTag("go_messages_btn")
                                ) {
                                    Text("Mesaj")
                                }
                            }
                            PlaspamDestination.KNOWLEDGE -> {
                                Button(
                                    onClick = { navController.navigateToTab(PlaspamDestination.MESSAGES) },
                                    modifier = Modifier.testTag("return_messages_btn")
                                ) {
                                    Text("Retounen Mesaj")
                                }
                            }
                            PlaspamDestination.MESSAGES -> {
                                MessagingScreen(
                                    conversations = emptyList(),
                                    statuses = emptyList(),
                                    activeConversationId = null,
                                    messages = emptyList(),
                                    currentUser = me,
                                    onSelectConversation = {},
                                    onBackToList = {},
                                    onSendMessage = { _, _, _, _, _ -> },
                                    onRetryMessage = {},
                                    onPostStatus = { _, _ -> },
                                    subScreenOverride = navController.messagingSubScreen,
                                    onSubScreenChange = { navController.messagingSubScreen = it },
                                    groupSelectedIdsOverride = navController.messagingGroupSelectedIds,
                                    onGroupSelectedIdsChange = { navController.messagingGroupSelectedIds = it }
                                )
                                Button(
                                    onClick = { navController.navigateToTab(PlaspamDestination.KNOWLEDGE) },
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .testTag("switch_knowledge_btn")
                                ) {
                                    Text("Konesans")
                                }
                            }
                            else -> Unit
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()

        // Navigate Feed -> Messages -> open Contacts sub-screen
        composeTestRule.onNodeWithTag("go_messages_btn").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("header_new_chat_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("contacts_back_btn").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nouvo mesaj").assertIsDisplayed()

        // Switch away to Knowledge, then switch back to Messages: Contacts sub-screen must remain active
        composeTestRule.onNodeWithTag("switch_knowledge_btn").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("return_messages_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("contacts_back_btn").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nouvo mesaj").assertIsDisplayed()
    }

    @Test
    fun statusFeedScreen_hidesOwnerMenuOnOthersStatus_andEditsOwnStatus() {
        val me = User(id = "usr_me", username = "me", name = "Mwen Menm", avatarUrl = "", bio = "")
        val other = User(id = "usr_other", username = "other", name = "Lòt Moun", avatarUrl = "", bio = "")
        val ownStatus = StatusItem(
            id = "stat_own_1",
            author = me,
            title = "Tit Inisyal",
            content = "Tèks inisyal mwen",
            backgroundGradientIndex = 0,
            categoryBadge = "Ide Itil",
            privacyAudience = "Tout kontak",
            fontStyleIndex = 0,
            textAlignIndex = 0
        )
        val otherStatus = StatusItem(
            id = "stat_other_1",
            author = other,
            title = "Lòt",
            content = "Estati yon lòt moun"
        )
        var capturedEdit: StatusEditPayload? = null
        var statusList by mutableStateOf(listOf(otherStatus, ownStatus))

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = false) {
                PlaspamStatusFeedScreen(
                    statuses = statusList,
                    initialStatusId = otherStatus.id,
                    onDismiss = {},
                    onLikeStatus = {},
                    onShareStatus = {},
                    currentUser = me,
                    onEditStatus = { payload ->
                        capturedEdit = payload
                        statusList = statusList.map {
                            if (it.id == payload.statusId) {
                                it.copy(
                                    title = payload.title,
                                    content = payload.content,
                                    backgroundGradientIndex = payload.backgroundGradientIndex,
                                    categoryBadge = payload.categoryBadge,
                                    privacyAudience = payload.privacyAudience,
                                    fontStyleIndex = payload.fontStyleIndex,
                                    textAlignIndex = payload.textAlignIndex
                                )
                            } else it
                        }
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Other user's status: 3-dot owner menu must NOT appear
        composeTestRule.onAllNodesWithTag("status_owner_more_btn").assertCountEquals(0)

        // Show own status only so it becomes current page
        statusList = listOf(ownStatus)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("status_owner_more_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("status_menu_edit").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("status_edit_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_edit_title_input").performTextReplacement("Nouvo Tit")
        composeTestRule.onNodeWithTag("status_edit_content_input").performTextReplacement("Nouvo tèks modifye")
        composeTestRule.onNodeWithTag("status_edit_gradient_2").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("status_edit_font_1").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("status_edit_align_1").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("status_edit_audience_0").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("status_edit_save_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        val saved = capturedEdit
        assertNotNull(saved)
        assertEquals("stat_own_1", saved!!.statusId)
        assertEquals("Nouvo Tit", saved.title)
        assertEquals("Nouvo tèks modifye", saved.content)
        assertEquals(2, saved.backgroundGradientIndex)
        assertEquals(1, saved.fontStyleIndex)
        assertEquals(1, saved.textAlignIndex)
        assertEquals("Piblik", saved.privacyAudience)
    }

    @Test
    fun statusFeedScreen_deletesOwnStatusAndDismissesSafelyWhenLastStatusRemoved() {
        val me = User(id = "usr_me", username = "me", name = "Mwen Menm", avatarUrl = "", bio = "")
        val ownStatus = StatusItem(
            id = "stat_del_1",
            author = me,
            title = "Estati pou efase",
            content = "Kontni pou efase"
        )
        var statusList by mutableStateOf(listOf(ownStatus))
        var deletedId: String? = null
        var dismissed = false

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = false) {
                PlaspamStatusFeedScreen(
                    statuses = statusList,
                    initialStatusId = ownStatus.id,
                    onDismiss = { dismissed = true },
                    onLikeStatus = {},
                    onShareStatus = {},
                    currentUser = me,
                    onDeleteStatus = { id ->
                        deletedId = id
                        statusList = statusList.filterNot { it.id == id }
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("status_owner_more_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("status_menu_delete").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("status_delete_confirm_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_delete_confirm_btn").performClick()
        composeTestRule.waitForIdle()

        assertEquals("stat_del_1", deletedId)
        assertTrue(dismissed)
    }

    @Test
    fun roomDao_updatesStatusAndCascadeDeletesReactionsAndComments() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val db = Room.inMemoryDatabaseBuilder(context, PlaspamDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.plaspamDao()
            val entity = StatusEntity(
                id = "stat_room_1",
                authorId = "usr_me",
                authorName = "Mwen",
                authorUsername = "me",
                authorAvatarUrl = "",
                title = "Tit",
                content = "Kontni",
                backgroundGradientIndex = 0,
                categoryBadge = "Ide Itil",
                privacyAudience = "Tout kontak",
                fontStyleIndex = 0,
                textAlignIndex = 0
            )
            dao.insertStatus(entity)
            dao.insertStatusReaction(
                StatusReactionEntity(
                    reactionKey = "stat_room_1--usr_other",
                    statusId = "stat_room_1",
                    reactorUid = "usr_other",
                    reactorName = "Other",
                    reactionId = "heart",
                    isLiked = true
                )
            )
            dao.insertStatusComment(
                StatusCommentEntity(
                    id = "sc_1",
                    statusId = "stat_room_1",
                    authorId = "usr_other",
                    authorName = "Other",
                    text = "Bèl estati!"
                )
            )

            dao.updateStatusContentAndStyle(
                statusId = "stat_room_1",
                title = "Nouvo Tit",
                content = "Nouvo Kontni",
                mediaUrl = null,
                backgroundGradientIndex = 4,
                categoryBadge = "Konsèy",
                privacyAudience = "Piblik",
                fontStyleIndex = 2,
                textAlignIndex = 1
            )
            val updated = dao.getStatusById("stat_room_1")
            assertNotNull(updated)
            assertEquals("Nouvo Tit", updated!!.title)
            assertEquals("Nouvo Kontni", updated.content)
            assertEquals(4, updated.backgroundGradientIndex)
            assertEquals("Konsèy", updated.categoryBadge)
            assertEquals("Piblik", updated.privacyAudience)
            assertEquals(2, updated.fontStyleIndex)
            assertEquals(1, updated.textAlignIndex)

            dao.deleteStatusCascade("stat_room_1")
            assertNull(dao.getStatusById("stat_room_1"))
            assertTrue(dao.getReactionsForStatusOnce("stat_room_1").isEmpty())
            assertTrue(dao.getCommentsForStatusOnce("stat_room_1").isEmpty())
        } finally {
            db.close()
        }
    }
}
