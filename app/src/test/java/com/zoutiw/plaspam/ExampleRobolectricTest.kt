package com.zoutiw.plaspam

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.zoutiw.plaspam.R
import com.zoutiw.plaspam.ui.components.LiveAccessType
import com.zoutiw.plaspam.ui.components.LiveLightingPreset
import com.zoutiw.plaspam.ui.components.LiveRoomScreen
import com.zoutiw.plaspam.ui.components.LiveStageMode
import com.zoutiw.plaspam.ui.components.LiveStudioConfiguration
import com.zoutiw.plaspam.ui.components.SmartStatusTagCatalog
import com.zoutiw.plaspam.ui.components.StatusBackgroundType
import com.zoutiw.plaspam.ui.components.StatusGiftCatalog
import com.zoutiw.plaspam.ui.components.StatusGradientPresets
import com.zoutiw.plaspam.ui.components.applySmartStatusTagToken
import com.zoutiw.plaspam.ui.components.buildStatusSmartStyledText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.PlaspamSearchContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    assertEquals("Plaspam", appName)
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
    val styled = buildStatusSmartStyledText("Bèl jounen #Plaspam avèk @JeanTech")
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
    composeTestRule.onNodeWithTag("live_room_likes_pill").assertTextContains("❤️ 0")
    composeTestRule.onNodeWithTag("live_room_stage").performClick()
    composeTestRule.onNodeWithTag("live_room_likes_pill").assertTextContains("❤️ 1")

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
    composeTestRule.onNodeWithTag("live_room_chat_input").performTextInput("Super Live Plaspam!")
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

    // Open VIP Gift Drawer and send a gift to trigger the 3D Gift celebration overlay
    composeTestRule.onNodeWithTag("live_room_gift_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("live_room_gift_item_gift_crown").performClick()
    composeTestRule.waitForIdle()

    // 3D Gift animation overlay is rendered with celestial aura and sender ribbon
    composeTestRule.onNodeWithTag("gift_animation_overlay").assertIsDisplayed()
  }

  @Test
  fun `supported countries catalog contains more than 180 countries with valid dial codes`() {
    val countries = com.zoutiw.plaspam.data.model.SUPPORTED_COUNTRIES
    assertTrue("Expected > 180 countries, got ${countries.size}", countries.size > 180)
    assertEquals("HT", countries.first().isoCode)
    assertEquals("+509", countries.first().dialCode)
    val dominicanRepublic = countries.first { it.isoCode == "DO" }
    assertEquals("+1", dominicanRepublic.dialCode)
    assertTrue(countries.all { it.name.isNotBlank() && it.dialCode.startsWith("+") && it.isoCode.length == 2 })
  }

  @Test
  fun `search screen and hashtags use Plaspam branding with zero Gwow references`() {
    // 1. SmartStatusTagCatalog hashtags, mentions, and keywords must contain zero Gwow references
    assertTrue(SmartStatusTagCatalog.any { it.token == "#Plaspam" })
    assertTrue(SmartStatusTagCatalog.any { it.token == "@PlaspamOfficial" })
    assertTrue(SmartStatusTagCatalog.any { it.token == "@KominotePlaspam" })
    assertTrue(
      SmartStatusTagCatalog.none { item ->
        item.token.contains("gwow", ignoreCase = true) ||
          item.keywords.any { it.contains("gwow", ignoreCase = true) }
      }
    )

    // 2. LiveStudioConfiguration default hashtags use PlaspamLive
    val defaultLiveConfig = LiveStudioConfiguration()
    assertTrue(defaultLiveConfig.hashtags.contains("#PlaspamLive"))
    assertFalse(defaultLiveConfig.title.contains("gwow", ignoreCase = true))
    assertTrue(defaultLiveConfig.hashtags.none { it.contains("gwow", ignoreCase = true) })

    // 3. Search screen renders Plaspam trends & recent searches and supports #hashtag search
    var queryState = ""
    val samplePost = Post(
      id = "p_search_plaspam",
      author = User(
        id = "u1",
        username = "alex.plaspam",
        name = "Alexandre",
        avatarUrl = "",
        bio = "Kreyatè Plaspam"
      ),
      type = PostType.TEXT,
      title = "Lansman Nouvo Kominote",
      content = "Dekouvri nouvo eksperyans sou #Plaspam jodi a!",
      tags = listOf("Plaspam", "Kominote")
    )

    composeTestRule.setContent {
      PlaspamSearchContent(
        posts = listOf(samplePost),
        searchQuery = queryState,
        onSearchQueryChange = { queryState = it },
        onSelectPost = {},
        onSelectKnowledge = {},
        onSelectAuthor = {},
        onOpenVoiceSearch = {}
      )
    }

    composeTestRule.onNodeWithText("Masterclass Plaspam").assertIsDisplayed()
    composeTestRule.onNodeWithText("Tandans kounye a sou Plaspam").assertIsDisplayed()
    composeTestRule.onNodeWithText("#Plaspam").assertIsDisplayed()
    assertEquals(0, composeTestRule.onAllNodesWithText("Gwow", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
  }
}

