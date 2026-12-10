package com.zoutiw.plaspam

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.screens.StudioEditPostScreen
import com.zoutiw.plaspam.ui.theme.GwowTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33], qualifiers = "w411dp-h1400dp")
class StudioEditPostScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testUser = User(
        id = "usr_kreyate_101",
        username = "alexandre.dev",
        name = "Alexandre Dupont",
        avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=300",
        bio = "Devlopè Full Stack & Kreyatè Kontni"
    )

    private val initialPost = Post(
        id = "post_studio_edit_01",
        author = testUser,
        type = PostType.IMAGE,
        title = "Kijan pou kòmanse ak Jetpack Compose",
        content = "Gid konplè sou bèl UI 3D ak Compose nan Android.",
        thumbnailUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800",
        tags = listOf("Compose", "Android", "UI")
    )

    @Test
    fun studioEditPostScreen_displaysLiveFeedPreviewAndSections() {
        composeTestRule.setContent {
            GwowTheme {
                StudioEditPostScreen(
                    post = initialPost,
                    currentUser = testUser,
                    onBack = {},
                    onSave = { _, _, _, _, _, _, _, _ -> }
                )
            }
        }

        // Verify top bar and screen structure
        composeTestRule.onNodeWithTag("studio_edit_post_screen").assertExists()
        composeTestRule.onNodeWithText("Edite Piblikasyon").assertExists()
        composeTestRule.onNodeWithTag("save_post_changes_button").assertExists()

        // Verify Live Feed Post Card & Top-Left Import Thumbnail Edit Button
        composeTestRule.onNodeWithTag("edit_post_live_feed_card").assertExists()
        composeTestRule.onNodeWithTag("edit_post_import_thumbnail_btn").assertExists()
        composeTestRule.onAllNodesWithText(initialPost.title)[0].assertExists()
        composeTestRule.onAllNodesWithText(initialPost.content)[0].assertExists()

        // Verify editing inputs exist
        composeTestRule.onNodeWithTag("edit_post_title_input").assertExists()
        composeTestRule.onNodeWithTag("edit_post_content_input").assertExists()
    }

    @Test
    fun studioEditPostScreen_updatesContentAndTriggersSave() {
        var savedTitle = ""
        var savedContent = ""
        var savedPrice = 0.0
        var savedTags = listOf<String>()
        var saveInvoked = false

        composeTestRule.setContent {
            GwowTheme {
                StudioEditPostScreen(
                    post = initialPost,
                    currentUser = testUser,
                    onBack = {},
                    onSave = { _, title, content, _, price, tags, _, _ ->
                        savedTitle = title
                        savedContent = content
                        savedPrice = price
                        savedTags = tags
                        saveInvoked = true
                    }
                )
            }
        }

        // 1. Edit title
        composeTestRule.onNodeWithTag("edit_post_title_input")
            .performTextReplacement("Nouvo Tit Studio Avansé")

        // 2. Edit content
        composeTestRule.onNodeWithTag("edit_post_content_input")
            .performTextReplacement("Nouvo deskripsyon piblikasyon ak plis detay!")

        // 3. Click Save button in top app bar
        composeTestRule.onNodeWithTag("save_post_changes_button")
            .performClick()

        assertTrue("Save callback should have been invoked", saveInvoked)
        assertEquals("Nouvo Tit Studio Avansé", savedTitle)
        assertEquals("Nouvo deskripsyon piblikasyon ak plis detay!", savedContent)
        assertTrue(savedTags.contains("Compose"))
    }
}
