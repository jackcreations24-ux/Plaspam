package com.gwowapp

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.gwowapp.ui.components.LiveAccessType
import com.gwowapp.ui.components.LiveLightingPreset
import com.gwowapp.ui.components.LiveRoomScreen
import com.gwowapp.ui.components.LiveStageMode
import com.gwowapp.ui.components.LiveStudioConfiguration
import com.gwowapp.ui.components.SmartStatusTagCatalog
import com.gwowapp.ui.components.StatusBackgroundType
import com.gwowapp.ui.components.StatusGiftCatalog
import com.gwowapp.ui.components.StatusGradientPresets
import com.gwowapp.ui.components.applySmartStatusTagToken
import com.gwowapp.ui.components.buildStatusSmartStyledText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("GwowApp", appName)
  }

  @Test
  fun `status preview background presets have unique ids and cycle across pattern families`() {
    assertEquals(55, StatusGradientPresets.size)
    val uniqueIds = StatusGradientPresets.map { it.id }.toSet()
    assertEquals(StatusGradientPresets.size, uniqueIds.size)

    assertEquals(StatusBackgroundType.DOODLE_WALLPAPER, StatusGradientPresets[0].bgType)
    assertEquals(StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, StatusGradientPresets[1].bgType)
    assertEquals(StatusBackgroundType.SIMPLE_SOLID, StatusGradientPresets[2].bgType)
    assertTrue(StatusGradientPresets.all { it.colors.isNotEmpty() })
  }

  @Test
  fun `smart hashtag and mention engine completes partial prefixes and toggles tags`() {
    assertTrue(SmartStatusTagCatalog.any { !it.isMention && it.token.startsWith("#") })
    assertTrue(SmartStatusTagCatalog.any { it.isMention && it.token.startsWith("@") })

    // Partial #hashtag completion
    val completedHashtag = applySmartStatusTagToken("Nouvo pwojè #te", "#TechAyiti")
    assertEquals("Nouvo pwojè #TechAyiti ", completedHashtag)

    // Partial @mention completion
    val completedMention = applySmartStatusTagToken("Salitasyon pou @ma", "@MarieDesign")
    assertEquals("Salitasyon pou @MarieDesign ", completedMention)

    // Toggle off when already present
    val toggledOff = applySmartStatusTagToken("Nouvo pwojè #TechAyiti jodia", "#TechAyiti")
    assertEquals("Nouvo pwojè jodia", toggledOff)

    // Styled text spans for #hashtag and @mention
    val styled = buildStatusSmartStyledText("Bèl jounen #GwowApp avèk @JeanTech")
    assertEquals(2, styled.spanStyles.size)
  }

  @Test
  fun `scrollable status gift catalog contains 14 unique resplendent VIP gifts`() {
    assertEquals(14, StatusGiftCatalog.size)
    assertEquals(14, StatusGiftCatalog.map { it.id }.toSet().size)
    assertTrue(StatusGiftCatalog.all { it.label.isNotBlank() && it.tierBadge.isNotBlank() })
  }

  @Test
  fun `live studio configuration supports all stage modes lighting presets and access types`() {
    assertEquals(4, LiveStageMode.entries.size)
    assertEquals(4, LiveLightingPreset.entries.size)
    assertEquals(3, LiveAccessType.entries.size)

    val config = LiveStudioConfiguration(
      title = "Masterclass Live AI",
      category = "Teknoloji & AI",
      stageMode = LiveStageMode.MULTI_GUEST,
      lightingPreset = LiveLightingPreset.WARM_GOLD,
      accessType = LiveAccessType.PAY_PER_VIEW,
      ticketPriceUsd = 19.99
    )

    assertEquals("Masterclass Live AI", config.title)
    assertEquals(LiveStageMode.MULTI_GUEST, config.stageMode)
    assertEquals(LiveLightingPreset.WARM_GOLD, config.lightingPreset)
    assertEquals(LiveAccessType.PAY_PER_VIEW, config.accessType)
    assertEquals(19.99, config.ticketPriceUsd, 0.001)
  }

  @Test
  fun `live room dynamic attachment send button opens attachment panel and stage tap increments likes`() {
    composeTestRule.setContent {
      LiveRoomScreen(
        currentUser = null,
        config = LiveStudioConfiguration(
          enableVipGifts = false,
          enableLivePolls = false,
          enableQaBox = false
        ),
        onBackToStudio = {},
        onEndAndPublishReplay = { _, _, _, _ -> },
        onCloseLiveRoom = {}
      )
    }

    // Traditional like button is removed; Kado button stays outside to the right of comment input
    composeTestRule.onNodeWithTag("live_room_reaction_btn").assertDoesNotExist()
    composeTestRule.onNodeWithTag("live_room_gift_btn").assertIsDisplayed()

    // Tapping unoccupied screen (live_room_stage) increments Likes counter
    composeTestRule.onNodeWithTag("live_room_likes_pill").assertTextContains("❤️ 18420")
    composeTestRule.onNodeWithTag("live_room_stage").performClick()
    composeTestRule.onNodeWithTag("live_room_likes_pill").assertTextContains("❤️ 18421")

    // When comment input is empty, clicking live_room_chat_send_btn opens the Attachment Panel
    composeTestRule.onNodeWithTag("live_room_attachment_panel").assertDoesNotExist()
    composeTestRule.onNodeWithTag("live_room_chat_send_btn").performClick()
    composeTestRule.onNodeWithTag("live_room_attachment_panel").assertIsDisplayed()

    // Attachment Panel contains Mikwo, Scène, Envite, Zouti
    composeTestRule.onNodeWithTag("live_room_mic_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("live_room_stage_mode_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("live_room_cohost_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("live_room_tools_btn").assertIsDisplayed()

    // When text is entered, clicking live_room_chat_send_btn sends the comment
    composeTestRule.onNodeWithTag("live_room_chat_input").performTextInput("Super Live Gwow!")
    composeTestRule.onNodeWithTag("live_room_chat_send_btn").performClick()
  }

  @Test
  fun `live room refined header power off confirmation dialog and pip floating mode`() {
    composeTestRule.setContent {
      LiveRoomScreen(
        currentUser = null,
        config = LiveStudioConfiguration(
          title = "Masterclass Live VIP",
          enableVipGifts = true,
          enableLivePolls = false,
          enableQaBox = false
        ),
        onBackToStudio = {},
        onEndAndPublishReplay = { _, _, _, _ -> },
        onCloseLiveRoom = {}
      )
    }

    // Refined header elements
    composeTestRule.onNodeWithTag("live_room_status_badge").assertIsDisplayed()
    composeTestRule.onNodeWithTag("live_room_viewers_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("live_room_pip_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("live_room_power_btn").assertIsDisplayed()

    // Clicking Power button opens confirmation dialog to prevent accidental stopping
    composeTestRule.onNodeWithTag("live_room_confirm_dialog").assertDoesNotExist()
    composeTestRule.onNodeWithTag("live_room_power_btn").performClick()
    composeTestRule.onNodeWithTag("live_room_confirm_dialog").assertIsDisplayed()
    composeTestRule.onNodeWithTag("live_room_confirm_pip_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("live_room_confirm_end_btn").assertIsDisplayed()

    // Selecting PiP option enters floating Picture-in-Picture mode
    composeTestRule.onNodeWithTag("live_room_confirm_pip_btn").performClick()
    composeTestRule.onNodeWithTag("live_room_confirm_dialog").assertDoesNotExist()
    composeTestRule.onNodeWithTag("live_room_floating_pip_card").assertIsDisplayed()

    // Expanding from PiP returns back to full screen Live Room
    composeTestRule.onNodeWithTag("live_room_pip_expand_btn").performClick()
    composeTestRule.onNodeWithTag("live_room_floating_pip_card").assertDoesNotExist()
    composeTestRule.onNodeWithTag("live_room_power_btn").assertIsDisplayed()
  }

  @Test
  fun `live room ultra premium 3d gift celebration overlay and components`() {
    composeTestRule.setContent {
      LiveRoomScreen(
        currentUser = null,
        config = LiveStudioConfiguration(
          title = "VIP Studio Broadcast",
          enableVipGifts = true,
          enableLivePolls = false,
          enableQaBox = false
        ),
        onBackToStudio = {},
        onEndAndPublishReplay = { _, _, _, _ -> },
        onCloseLiveRoom = {}
      )
    }

    // 3D Gift animation overlay is rendered with celestial aura and sender ribbon
    composeTestRule.onNodeWithTag("gift_animation_overlay").assertIsDisplayed()
  }
}




