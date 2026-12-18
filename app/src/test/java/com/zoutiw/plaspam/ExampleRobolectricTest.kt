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
import com.zoutiw.plaspam.ui.components.SmartStatusTagCatalog
import com.zoutiw.plaspam.ui.components.StatusBackgroundType
import com.zoutiw.plaspam.ui.components.StatusGiftCatalog
import com.zoutiw.plaspam.ui.components.StatusGradientPresets
import com.zoutiw.plaspam.ui.components.applySmartStatusTagToken
import com.zoutiw.plaspam.ui.components.buildStatusSmartStyledText
import androidx.compose.ui.test.onNodeWithText
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.PlaspamSearchContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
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

    val completedHashtag = applySmartStatusTagToken("Nouvo pwojè #te", "#TechAyiti")
    assertEquals("Nouvo pwojè #TechAyiti ", completedHashtag)

    val completedMention = applySmartStatusTagToken("Salitasyon pou @ma", "@MarieDesign")
    assertEquals("Salitasyon pou @MarieDesign ", completedMention)

    val toggledOff = applySmartStatusTagToken("Nouvo pwojè #TechAyiti jodia", "#TechAyiti")
    assertEquals("Nouvo pwojè jodia", toggledOff)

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
  fun `search screen and hashtags use Plaspam branding consistently`() {
    assertTrue(SmartStatusTagCatalog.any { it.token == "#Plaspam" })
    assertTrue(SmartStatusTagCatalog.any { it.token == "@PlaspamOfficial" })
    assertTrue(SmartStatusTagCatalog.any { it.token == "@KominotePlaspam" })
    assertTrue(SmartStatusTagCatalog.all { it.token.isNotBlank() && it.keywords.isNotEmpty() })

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
  }
}

