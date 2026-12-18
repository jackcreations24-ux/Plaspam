package com.zoutiw.plaspam

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.data.model.AppSettings
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.KnowledgeContent
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.MessageStatus
import com.zoutiw.plaspam.data.model.NotificationItem
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.ThemeMode
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.ui.components.ChatBackgroundPresets
import com.zoutiw.plaspam.ui.components.ChatContactInfoModalSheet
import com.zoutiw.plaspam.ui.components.OledMidnightGlassChatPreset
import com.zoutiw.plaspam.ui.components.PlaspamBottomNav
import com.zoutiw.plaspam.ui.components.PlaspamDestination
import com.zoutiw.plaspam.ui.components.PlaspamTopBar
import com.zoutiw.plaspam.ui.components.PostCommentsBottomSheet
import com.zoutiw.plaspam.ui.components.PostReactionStore
import com.zoutiw.plaspam.ui.components.SharePostBottomSheet
import com.zoutiw.plaspam.ui.components.resolveChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.toHarmonyPalette
import com.zoutiw.plaspam.ui.screens.ConversationListView
import com.zoutiw.plaspam.ui.screens.FeedScreen
import com.zoutiw.plaspam.ui.screens.KnowledgeScreen
import com.zoutiw.plaspam.ui.screens.LiveRoomsScreen
import com.zoutiw.plaspam.ui.screens.NotificationsScreen
import com.zoutiw.plaspam.ui.screens.PrivacySettingsScreen
import com.zoutiw.plaspam.ui.screens.ProfileScreen
import com.zoutiw.plaspam.ui.screens.SettingsScreen
import com.zoutiw.plaspam.ui.screens.StudioEditPostScreen
import com.zoutiw.plaspam.ui.screens.ChatDetailView
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.PlaspamTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Comprehensive OLED Dark Theme UI & Contrast Verification Suite.
 *
 * Verifies across all core Plaspam screens, cards, text elements, top bars, and bottom navigation:
 * 1. WCAG 2.1 contrast ratios for all Material 3 and PlaspamGlassTokens dark-mode tokens.
 * 2. Pixel-level verification using Robolectric Native Graphics (`captureToImage`) proving that:
 *    - OLED dark surfaces dominate (no leaked white cards, white top bars, or white bottom docks).
 *    - High-contrast foreground pixels (text/icons/badges) render visibly (no black-on-black text).
 * 3. Compose semantics visibility for key labels, headings, cards, tabs, and navigation items.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class OledDarkThemeUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun setUp() {
        PostReactionStore.clearAllForTesting()
    }

    private val sampleUser = User(
        id = "usr_oled_owner",
        username = "jhon_plaspam",
        name = "Jhon Peterson",
        avatarUrl = "",
        bio = "Enjenyè platfòm & kreyatè kontni sou Plaspam",
        followersCount = 1280,
        followingCount = 94,
        isVerified = true,
        interests = listOf("Teknoloji", "Design", "Konesans")
    )

    private val otherUser = User(
        id = "usr_oled_creator",
        username = "nadia_tech",
        name = "Nadia Jean",
        avatarUrl = "",
        bio = "Achitèk mobil & AI",
        followersCount = 640,
        followingCount = 110,
        isFollowing = false,
        isVerified = true
    )

    private val knowledgePost = Post(
        id = "post_oled_knowledge_1",
        author = otherUser,
        type = PostType.KNOWLEDGE,
        title = "Masterclass OLED & Compose",
        content = "Aprann bati yon entèfas tèm nwa pwofesyonèl ak bon kontras.",
        priceUsd = 19.99,
        isPurchased = false,
        viewsCount = 420,
        likesCount = 35,
        commentsCount = 8,
        sharesCount = 4,
        tags = listOf("Compose", "OLED", "Plaspam"),
        knowledgeDetails = KnowledgeContent(
            id = "post_oled_knowledge_1",
            title = "Masterclass OLED & Compose",
            summary = "Gid pwofesyonèl sou kontras ak design nwa OLED.",
            fullGuide = "Kontni konplè kou a...",
            resourceType = "Masterclass & Kòd"
        )
    )

    private val regularTextPost = Post(
        id = "post_oled_text_1",
        author = sampleUser,
        type = PostType.TEXT,
        title = "Optimizasyon Tèm Nwa OLED",
        content = "Tout kat ak tèks yo dwe rete klè e lizib sou ekran nwa pi.",
        viewsCount = 185,
        likesCount = 14,
        commentsCount = 3,
        sharesCount = 2,
        tags = listOf("Plaspam", "Design", "Android")
    )

    private val unlockedKnowledgePost = knowledgePost.copy(
        id = "post_oled_knowledge_unlocked",
        title = "Achitekti Android Modèn",
        isPurchased = true,
        priceUsd = 0.0
    )

    // ==================== WCAG 2.1 CONTRAST UTILITIES ====================

    private fun linearizeChannel(channel: Float): Double {
        val c = channel.toDouble().coerceIn(0.0, 1.0)
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private fun relativeLuminance(color: Color): Double {
        return 0.2126 * linearizeChannel(color.red) +
            0.7152 * linearizeChannel(color.green) +
            0.0722 * linearizeChannel(color.blue)
    }

    private fun wcagContrastRatio(foreground: Color, background: Color): Double {
        val l1 = relativeLuminance(foreground)
        val l2 = relativeLuminance(background)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun assertContrastAtLeast(
        label: String,
        foreground: Color,
        background: Color,
        minRatio: Double
    ) {
        val ratio = wcagContrastRatio(foreground, background)
        assertTrue(
            "$label contrast ratio was ${"%.2f".format(ratio)}:1, expected >= $minRatio:1 " +
                "(fg=$foreground, bg=$background)",
            ratio >= minRatio
        )
    }

    private fun resolveTargetRootView(useTopWindow: Boolean): android.view.View {
        if (!useTopWindow) return composeTestRule.activity.window.decorView
        return try {
            val wmgClass = Class.forName("android.view.WindowManagerGlobal")
            val instance = wmgClass.getMethod("getInstance").invoke(null)
            val viewsField = wmgClass.getDeclaredField("mViews").apply { isAccessible = true }
            @Suppress("UNCHECKED_CAST")
            val views = viewsField.get(instance) as? List<android.view.View> ?: emptyList()
            views.lastOrNull { it.isShown && it.width > 0 && it.height > 0 }
                ?: composeTestRule.activity.window.decorView
        } catch (_: Exception) {
            composeTestRule.activity.window.decorView
        }
    }

    /**
     * Captures rendered pixels of a Compose node and validates that:
     * 1. Dark OLED pixels form the majority of the container (no white-card or white-bar leaks).
     * 2. Bright white area stays minimal (only crisp text/icons/badges, never large white backgrounds).
     * 3. Visible high-contrast foreground pixels exist (proving text/icons are not invisible dark-on-dark).
     */
    private fun assertOledDarkRenderedPixels(
        node: SemanticsNodeInteraction,
        surfaceName: String,
        minDarkRatio: Double = 0.55,
        maxPureWhiteRatio: Double = 0.08,
        minVisibleForegroundRatio: Double = 0.002,
        skipWaitForIdle: Boolean = false,
        useTopWindow: Boolean = false
    ) {
        if (!skipWaitForIdle) {
            composeTestRule.waitForIdle()
        }
        val bounds = node.fetchSemanticsNode().boundsInWindow
        val targetView = resolveTargetRootView(useTopWindow)
        var fullBitmap: Bitmap? = null
        composeTestRule.runOnUiThread {
            val w = targetView.width.coerceAtLeast(1)
            val h = targetView.height.coerceAtLeast(1)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            targetView.draw(Canvas(bmp))
            fullBitmap = bmp
        }
        val bmp = requireNotNull(fullBitmap)
        val left = bounds.left.toInt().coerceIn(0, (bmp.width - 1).coerceAtLeast(0))
        val top = bounds.top.toInt().coerceIn(0, (bmp.height - 1).coerceAtLeast(0))
        val cropW = bounds.width.toInt().coerceAtMost(bmp.width - left).coerceAtLeast(1)
        val cropH = bounds.height.toInt().coerceAtMost(bmp.height - top).coerceAtLeast(1)
        val imageBitmap = Bitmap.createBitmap(bmp, left, top, cropW, cropH).asImageBitmap()
        val pixelMap = imageBitmap.toPixelMap()
        val width = pixelMap.width
        val height = pixelMap.height
        assertTrue("$surfaceName should have non-zero rendered bounds (${width}x$height)", width > 0 && height > 0)

        // Sample every 2px for fast, accurate full-frame analysis
        val step = if (width * height > 200_000) 3 else 2
        var totalSampled = 0
        var darkPixels = 0
        var pureWhitePixels = 0
        var visibleForegroundPixels = 0

        var y = 0
        while (y < height) {
            var x = 0
            while (x < width) {
                val c = pixelMap[x, y]
                if (c.alpha > 0.1f) {
                    totalSampled++
                    val lum = relativeLuminance(c)
                    if (lum < 0.12) {
                        darkPixels++
                    }
                    if (c.red > 0.94f && c.green > 0.94f && c.blue > 0.94f) {
                        pureWhitePixels++
                    }
                    if (lum > 0.25) {
                        visibleForegroundPixels++
                    }
                }
                x += step
            }
            y += step
        }

        assertTrue("$surfaceName had no opaque rendered pixels", totalSampled > 0)
        val darkRatio = darkPixels.toDouble() / totalSampled
        val whiteRatio = pureWhitePixels.toDouble() / totalSampled
        val fgRatio = visibleForegroundPixels.toDouble() / totalSampled

        assertTrue(
            "$surfaceName should be predominantly OLED dark: darkRatio=${"%.3f".format(darkRatio)} " +
                "(expected >= $minDarkRatio), whiteRatio=${"%.3f".format(whiteRatio)}, " +
                "bounds=$bounds, bmp=${bmp.width}x${bmp.height}, view=${targetView.javaClass.simpleName}",
            darkRatio >= minDarkRatio
        )
        assertTrue(
            "$surfaceName leaked large pure-white surface area in OLED dark mode: " +
                "whiteRatio=${"%.3f".format(whiteRatio)} (expected <= $maxPureWhiteRatio), " +
                "bounds=$bounds, bmp=${bmp.width}x${bmp.height}, view=${targetView.javaClass.simpleName}",
            whiteRatio <= maxPureWhiteRatio
        )
        assertTrue(
            "$surfaceName appears to have invisible/dark-on-dark content: " +
                "visibleForegroundRatio=${"%.4f".format(fgRatio)} (expected >= $minVisibleForegroundRatio), " +
                "darkRatio=${"%.3f".format(darkRatio)}, whiteRatio=${"%.3f".format(whiteRatio)}, " +
                "bounds=$bounds, bmp=${bmp.width}x${bmp.height}, view=${targetView.javaClass.simpleName}",
            fgRatio >= minVisibleForegroundRatio
        )
    }

    // ==================== 1. TOKEN & WCAG CONTRAST TESTS ====================

    @Test
    fun oledDarkTheme_colorSchemeAndGlassTokens_meetWcagContrastAndOledBlack() {
        var darkScheme: ColorScheme? = null
        var darkPrimaryBg: Color? = null
        var darkPrimaryCard: Color? = null
        var darkSecondarySurface: Color? = null
        var darkSubtleSurface: Color? = null
        var darkTextPrimary: Color? = null
        var darkTextSecondary: Color? = null
        var darkPrimaryIndigo: Color? = null
        var darkCoolBorder: Color? = null
        var capturedIsDark = false

        var lightPrimaryBg: Color? = null
        var lightTextPrimary: Color? = null
        var capturedIsLight = true

        var isDarkState by mutableStateOf(true)

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = isDarkState) {
                if (isDarkState) {
                    capturedIsDark = LocalIsDarkTheme.current
                    darkScheme = MaterialTheme.colorScheme
                    darkPrimaryBg = PlaspamGlassTokens.PrimaryBackground
                    darkPrimaryCard = PlaspamGlassTokens.PrimaryWhite
                    darkSecondarySurface = PlaspamGlassTokens.SecondaryPearl
                    darkSubtleSurface = PlaspamGlassTokens.SubtleIceSurface
                    darkTextPrimary = PlaspamGlassTokens.TextPrimary
                    darkTextSecondary = PlaspamGlassTokens.TextSecondary
                    darkPrimaryIndigo = PlaspamGlassTokens.PrimaryIndigo
                    darkCoolBorder = PlaspamGlassTokens.CoolBorder
                } else {
                    capturedIsLight = LocalIsDarkTheme.current
                    lightPrimaryBg = PlaspamGlassTokens.PrimaryBackground
                    lightTextPrimary = PlaspamGlassTokens.TextPrimary
                }
            }
        }
        composeTestRule.waitForIdle()

        assertTrue("LocalIsDarkTheme must be true in dark mode", capturedIsDark)
        val scheme = requireNotNull(darkScheme)

        // Pure OLED black background & deep OLED card surfaces
        assertEquals("OLED background must be pure black #000000", Color(0xFF000000), scheme.background)
        assertEquals("OLED card surface must be #0B1120", Color(0xFF0B1120), scheme.surface)
        assertEquals("Glass PrimaryBackground must be pure OLED black", Color(0xFF000000), darkPrimaryBg)
        assertEquals("Glass PrimaryWhite must adapt to OLED dark surface", Color(0xFF0B1120), darkPrimaryCard)
        assertTrue("Glass CoolBorder must be dark in OLED mode", relativeLuminance(darkCoolBorder!!) < 0.05)

        // Material3 ColorScheme WCAG AA/AAA checks
        assertContrastAtLeast("M3 onBackground/background", scheme.onBackground, scheme.background, 15.0)
        assertContrastAtLeast("M3 onSurface/surface", scheme.onSurface, scheme.surface, 14.0)
        assertContrastAtLeast("M3 onSurfaceVariant/surface", scheme.onSurfaceVariant, scheme.surface, 4.5)
        assertContrastAtLeast("M3 onSurfaceVariant/surfaceVariant", scheme.onSurfaceVariant, scheme.surfaceVariant, 4.5)
        assertContrastAtLeast("M3 onPrimaryContainer/primaryContainer", scheme.onPrimaryContainer, scheme.primaryContainer, 7.0)
        assertContrastAtLeast("M3 onSecondaryContainer/secondaryContainer", scheme.onSecondaryContainer, scheme.secondaryContainer, 7.0)

        // PlaspamGlassTokens WCAG AA/AAA checks across all dark surfaces
        val darkSurfaces = listOf(
            "PrimaryBackground" to darkPrimaryBg!!,
            "PrimaryWhite(Card)" to darkPrimaryCard!!,
            "SecondaryPearl" to darkSecondarySurface!!,
            "SubtleIceSurface" to darkSubtleSurface!!
        )
        for ((surfaceLabel, bg) in darkSurfaces) {
            assertContrastAtLeast("Glass TextPrimary on $surfaceLabel", darkTextPrimary!!, bg, 12.0)
            assertContrastAtLeast("Glass TextSecondary on $surfaceLabel", darkTextSecondary!!, bg, 4.5)
            assertContrastAtLeast("Glass PrimaryIndigo on $surfaceLabel", darkPrimaryIndigo!!, bg, 4.5)
        }

        // Verify toggling back to light theme restores light tokens with high contrast
        isDarkState = false
        composeTestRule.waitForIdle()
        assertFalse("LocalIsDarkTheme must be false in light mode", capturedIsLight)
        assertEquals(Color(0xFFFFFFFF), lightPrimaryBg)
        assertContrastAtLeast("Light TextPrimary on PrimaryBackground", lightTextPrimary!!, lightPrimaryBg!!, 15.0)
    }

    // ==================== 2. TOP BAR & BOTTOM NAVIGATION BAR ====================

    @Test
    fun topBarAndBottomNav_adaptToOledDarkTheme_withVisibleLabelsAndNoWhiteLeaks() {
        var searchActive by mutableStateOf(false)
        var selectedDestination by mutableStateOf(PlaspamDestination.FEED)

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .testTag("oled_nav_harness")
                ) {
                    PlaspamTopBar(
                        unreadNotificationsCount = 4,
                        isSearchActive = searchActive,
                        searchQuery = "",
                        onSearchActiveChange = { searchActive = it },
                        isDarkTheme = true
                    )
                    Box(modifier = Modifier.weight(1f).fillMaxWidth())
                    PlaspamBottomNav(
                        currentDestination = selectedDestination,
                        onNavigate = { selectedDestination = it },
                        onOpenCreateKnowledge = {},
                        unreadMessagesCount = 2
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Verify TopBar semantics & rendered OLED dark pixels
        composeTestRule.onNodeWithText("Plaspam").assertIsDisplayed()
        composeTestRule.onNodeWithText("Live").assertIsDisplayed()
        composeTestRule.onNodeWithTag("header_notification_bell_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("header_search_icon_btn").assertIsDisplayed()
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("plaspam_top_bar"),
            surfaceName = "PlaspamTopBar (normal)"
        )

        // Verify BottomNav semantics & rendered OLED dark pixels
        composeTestRule.onNodeWithTag("nav_item_feed").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_item_messages").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_item_publish_knowledge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_item_profile").assertIsDisplayed()
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("plaspam_bottom_nav"),
            surfaceName = "PlaspamBottomNav (FEED selected)"
        )

        // Switch active bottom nav item & open search bar mode
        selectedDestination = PlaspamDestination.PROFILE
        searchActive = true
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("header_search_text_input").assertIsDisplayed()
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("plaspam_top_bar"),
            surfaceName = "PlaspamTopBar (search active)"
        )
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("plaspam_bottom_nav"),
            surfaceName = "PlaspamBottomNav (PROFILE selected)"
        )
    }

    // ==================== 3. FEED SCREEN, POST CARDS & KNOWLEDGE CAROUSEL ====================

    @Test
    fun feedScreenAndPostCards_adaptToOledDarkTheme_withoutWhiteCardsOrInvisibleText() {
        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                FeedScreen(
                    posts = listOf(knowledgePost, regularTextPost),
                    commentsMap = emptyMap(),
                    onLike = {},
                    onSave = {},
                    onShare = {},
                    onFollowAuthor = { _, _ -> },
                    onOpenWatchMode = {},
                    onOpenKnowledge = {},
                    onOpenAuthorProfile = {},
                    onPurchaseKnowledge = {},
                    onAddComment = { _, _, _ -> },
                    onLikeComment = { _, _ -> },
                    onReactComment = { _, _, _ -> },
                    modifier = Modifier.testTag("oled_feed_screen")
                )
            }
        }
        composeTestRule.waitForIdle()

        // Featured Knowledge Carousel & PostCard text elements
        composeTestRule.onNodeWithText("Konesans & Masterclass").assertIsDisplayed()
        composeTestRule.onNodeWithText("Masterclass OLED & Compose").assertIsDisplayed()
        composeTestRule.onNodeWithText("Optimizasyon Tèm Nwa OLED").assertIsDisplayed()
        composeTestRule.onNodeWithText("#Plaspam").assertIsDisplayed()

        // Pixel audit on full Feed, Featured Knowledge Card, and PostCard
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("oled_feed_screen"),
            surfaceName = "FeedScreen"
        )
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("featured_knowledge_${knowledgePost.id}"),
            surfaceName = "FeaturedKnowledgeCard"
        )
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("post_card_${regularTextPost.id}"),
            surfaceName = "PostCard"
        )
    }

    // ==================== 4. PROFILE SCREEN ====================

    @Test
    fun profileScreen_adaptsToOledDarkTheme_headerStatsTabsAndPosts() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val settingsManager = SettingsManager(context).apply {
            setCustomLocation(sampleUser.id, "Pòtoprens, Ayiti")
            setCustomProfession(sampleUser.id, "Enjenyè Platfòm")
        }

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                ProfileScreen(
                    user = sampleUser,
                    allPosts = listOf(regularTextPost),
                    settingsManager = settingsManager,
                    isBiometricEnabled = false,
                    onToggleBiometric = {},
                    onLockSession = {},
                    onLogout = {},
                    onOpenSettings = {},
                    onOpenPrivacySettings = {},
                    onUpdateProfile = { _, _, _, _ -> },
                    onLike = {},
                    onComment = {},
                    onSave = {},
                    onShare = {},
                    onFollowAuthor = { _, _ -> },
                    onOpenWatchMode = {},
                    onOpenKnowledge = {},
                    modifier = Modifier.testTag("oled_profile_screen")
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodesWithText(sampleUser.name).onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithText("@${sampleUser.username}").assertIsDisplayed()
        composeTestRule.onNodeWithText("Konfidansyalite").assertIsDisplayed()

        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("oled_profile_screen"),
            surfaceName = "ProfileScreen"
        )
    }

    // ==================== 5. NOTIFICATIONS SCREEN ====================

    @Test
    fun notificationsScreen_adaptsToOledDarkTheme_itemsFiltersAndBadges() {
        val notifications = listOf(
            NotificationItem(
                id = "notif_1",
                recipientId = sampleUser.id,
                senderId = otherUser.id,
                senderName = otherUser.name,
                title = "Nouvo Abòne",
                message = "Nadia Jean kòmanse swiv ou sou Plaspam.",
                type = NotificationType.FOLLOW,
                targetId = otherUser.id,
                isRead = false
            ),
            NotificationItem(
                id = "notif_2",
                recipientId = sampleUser.id,
                senderId = otherUser.id,
                senderName = otherUser.name,
                title = "Nouvo Reyaksyon",
                message = "Nadia Jean renmen piblikasyon w lan.",
                type = NotificationType.LIKE,
                targetId = regularTextPost.id,
                isRead = true
            )
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                NotificationsScreen(
                    notifications = notifications,
                    onSelectNotification = {},
                    onMarkAllRead = {},
                    modifier = Modifier.testTag("oled_notifications_screen")
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Notifikasyon").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nouvo Abòne").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nouvo Reyaksyon").assertIsDisplayed()

        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("oled_notifications_screen"),
            surfaceName = "NotificationsScreen"
        )
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("notif_item_notif_1"),
            surfaceName = "NotificationItem (unread)"
        )
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("notif_item_notif_2"),
            surfaceName = "NotificationItem (read)"
        )
    }

    // ==================== 6. KNOWLEDGE SCREEN ====================

    @Test
    fun knowledgeScreen_adaptsToOledDarkTheme_tabsAndKnowledgeCards() {
        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                KnowledgeScreen(
                    posts = listOf(knowledgePost, unlockedKnowledgePost),
                    onPurchaseKnowledge = {},
                    onCreateKnowledge = { _, _, _, _, _ -> },
                    modifier = Modifier.testTag("oled_knowledge_screen")
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Masterclass OLED & Compose").assertIsDisplayed()
        composeTestRule.onNodeWithText("Achitekti Android Modèn").assertIsDisplayed()
        composeTestRule.onNodeWithText("Debloke").assertIsDisplayed()

        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("oled_knowledge_screen"),
            surfaceName = "KnowledgeScreen"
        )
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("knowledge_card_${knowledgePost.id}"),
            surfaceName = "KnowledgeCard"
        )
    }

    // ==================== 7. LIVE ROOMS SCREEN ====================

    @Test
    fun liveRoomsScreen_adaptsToOledDarkTheme_categoryPillsAndRoomList() {
        val sampleLive = LiveRoomSession(
            id = "live_oled_1",
            postId = "post_live_oled_1",
            host = otherUser,
            title = "Atelye Design OLED Live",
            topicTag = "Design Studio",
            viewerCount = 87,
            isLive = true
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                LiveRoomsScreen(
                    currentUser = sampleUser,
                    liveSessions = listOf(sampleLive),
                    onBack = {},
                    onOpenLiveRoom = {},
                    onGoLiveStudio = {},
                    modifier = Modifier.testTag("oled_live_rooms_screen")
                )
            }
        }
        // LiveRoomsScreen has a blinking live dot animation, so advance frames explicitly instead of waiting for infinite idle
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.mainClock.advanceTimeBy(300L)

        composeTestRule.onNodeWithText("An Dirèk").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tout").assertIsDisplayed()
        composeTestRule.onNodeWithText("Atelye Design OLED Live").assertIsDisplayed()

        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("oled_live_rooms_screen"),
            surfaceName = "LiveRoomsScreen",
            minDarkRatio = 0.50,
            skipWaitForIdle = true
        )
    }

    // ==================== 8. CHATS / MESSAGING CONVERSATION LIST ====================

    @Test
    fun chatsConversationList_adaptsToOledDarkTheme_rowsStatusesAndSearch() {
        val conversations = listOf(
            Conversation(
                id = "conv_oled_1",
                participant = otherUser,
                lastMessage = "Tèm nwa OLED la byen klè e rapid!",
                unreadCount = 3,
                isOnline = true
            )
        )
        val statuses = listOf(
            StatusItem(
                id = "stat_oled_1",
                author = otherUser,
                title = "Nouvo Update",
                content = "Gade nouvo tèm nwa Plaspam nan!"
            )
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                ConversationListView(
                    conversations = conversations,
                    statuses = statuses,
                    currentUser = sampleUser,
                    onSelectConversation = {},
                    onPostStatus = { _, _ -> },
                    modifier = Modifier.testTag("oled_chats_screen")
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodesWithText(otherUser.name).onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithText("Tèm nwa OLED la byen klè e rapid!").assertIsDisplayed()

        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("oled_chats_screen"),
            surfaceName = "ConversationListView (Chats)"
        )
    }

    // ==================== 9. SETTINGS & PRIVACY SETTINGS SCREENS ====================

    @Test
    fun settingsScreen_adaptsToOledDarkTheme_allCardsAndLabelsVisible() {
        val darkSettings = AppSettings(themeMode = ThemeMode.DARK)

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                SettingsScreen(
                    settings = darkSettings,
                    onBack = {},
                    onThemeChange = {},
                    onLanguageChange = {},
                    onTextScaleChange = {},
                    onPrivateProfileToggle = {},
                    onDataSaverToggle = {},
                    onVideoQualityChange = {},
                    onAutoplayWifiToggle = {},
                    onMuteByDefaultToggle = {},
                    onBackgroundAudioToggle = {},
                    onSoundEffectsToggle = {},
                    onAudioNormalizationToggle = {},
                    isBiometricEnabled = false,
                    onToggleBiometric = {},
                    onLockSession = {},
                    onLogout = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_screen").assertIsDisplayed()
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("settings_screen"),
            surfaceName = "SettingsScreen"
        )
    }

    @Test
    fun privacySettingsScreen_adaptsToOledDarkTheme_cardsSwitchesAndDividers() {
        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                PrivacySettingsScreen(
                    privacySettings = UserPrivacySettings(),
                    isPrivateProfile = false,
                    userEmail = "jhon@plaspam.app",
                    userPhoneNumber = "+509 3700 1234",
                    username = sampleUser.username,
                    isBiometricEnabled = false,
                    onUpdatePrivacySettings = {},
                    onTogglePrivateProfile = {},
                    onBack = {},
                    modifier = Modifier.testTag("oled_privacy_screen")
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("oled_privacy_screen").assertIsDisplayed()
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("oled_privacy_screen"),
            surfaceName = "PrivacySettingsScreen"
        )
    }

    // ==================== 10. STUDIO EDIT POST SCREEN ====================

    @Test
    fun studioEditPostScreen_adaptsToOledDarkTheme_previewCardAndSections() {
        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                StudioEditPostScreen(
                    post = regularTextPost,
                    currentUser = sampleUser,
                    onBack = {},
                    onSave = { _, _, _, _, _, _, _, _ -> },
                    modifier = Modifier.testTag("oled_studio_edit_screen")
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("oled_studio_edit_screen").assertIsDisplayed()
        composeTestRule.onAllNodesWithText(regularTextPost.title).onFirst().assertIsDisplayed()
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("oled_studio_edit_screen"),
            surfaceName = "StudioEditPostScreen"
        )
    }

    // ==================== 11. COMMENTS BOTTOM SHEET ====================

    @Test
    fun commentsBottomSheet_adaptsToOledDarkTheme_bubblesRepliesAndComposer() {
        val sampleReply = Comment(
            id = "cmt_reply_1",
            postId = regularTextPost.id,
            author = sampleUser,
            text = "Mèsi anpil Nadia, nou valide kontras nwa OLED la!",
            likesCount = 3,
            parentCommentId = "cmt_root_1"
        )
        val sampleRootComment = Comment(
            id = "cmt_root_1",
            postId = regularTextPost.id,
            author = otherUser,
            text = "Ekselan travay sou tèm nwa Plaspam la, li trè lizib!",
            likesCount = 12,
            reactions = mapOf("❤️" to 7, "🔥" to 5),
            latestReaction = "🔥",
            replies = listOf(sampleReply)
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                PostCommentsBottomSheet(
                    post = regularTextPost,
                    comments = listOf(sampleRootComment),
                    onDismissRequest = {},
                    onAddComment = { _, _, _ -> },
                    currentUser = sampleUser
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("post_comments_sheet_content").assertIsDisplayed()
        composeTestRule.onNodeWithTag("comments_header_control_block").assertIsDisplayed()
        composeTestRule.onNodeWithTag("comment_bubble_cmt_root_1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ekselan travay sou tèm nwa Plaspam la, li trè lizib!").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sheet_send_comment_btn").assertIsDisplayed()

        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("post_comments_sheet_content"),
            surfaceName = "PostCommentsBottomSheet",
            useTopWindow = true
        )
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("comment_bubble_cmt_root_1"),
            surfaceName = "PostCommentsBottomSheetRootBubble",
            useTopWindow = true
        )
    }

    // ==================== 12. PRIVATE CHAT CONVERSATION ====================

    @Test
    fun privateChatConversation_adaptsToOledDarkTheme_oledWallpaperHeaderBubblesAndDock() {
        // 1. Verify automatic OLED dark wallpaper override & WCAG contrast ratios on OledMidnightGlassChatPreset
        val resolvedLightDefault = resolveChatBackgroundPreset("default", isDarkTheme = true)
        assertEquals(OledMidnightGlassChatPreset.id, resolvedLightDefault.id)
        assertTrue("OLED chat preset must be marked isDark=true", resolvedLightDefault.isDark)
        assertEquals("OLED chat canvas top must be pure black", Color(0xFF000000), resolvedLightDefault.gradientColors.first())

        assertContrastAtLeast(
            label = "Incoming bubble text on OLED midnight slate glass",
            foreground = resolvedLightDefault.incomingTextColor,
            background = resolvedLightDefault.incomingBubbleColors.first(),
            minRatio = 12.0
        )
        assertContrastAtLeast(
            label = "Incoming secondary text on OLED midnight slate glass",
            foreground = resolvedLightDefault.incomingSecondaryTextColor,
            background = resolvedLightDefault.incomingBubbleColors.first(),
            minRatio = 4.5
        )
        assertContrastAtLeast(
            label = "Incoming accent on OLED midnight slate glass",
            foreground = resolvedLightDefault.accentColor,
            background = resolvedLightDefault.incomingBubbleColors.first(),
            minRatio = 4.5
        )

        // Preserve explicit dark wallpapers like royal_gold
        val preservedDarkPreset = resolveChatBackgroundPreset("royal_gold", isDarkTheme = true)
        assertEquals("royal_gold", preservedDarkPreset.id)

        // 2. Render live Private Chat Conversation in OLED dark theme
        val conversation = Conversation(
            id = "conv_oled_private_1",
            participant = otherUser,
            lastMessage = "Bonjou! Tèm nwa chat la klè nèt!",
            isOnline = true,
            isVerified = true
        )
        val chatMessages = listOf(
            Message(
                id = "msg_in_1",
                conversationId = conversation.id,
                senderId = otherUser.id,
                text = "Bonjou Jhon! Kijan tèm nwa konvèsasyon prive a ye?",
                isOutgoing = false,
                status = MessageStatus.READ
            ),
            Message(
                id = "msg_out_1",
                conversationId = conversation.id,
                senderId = sampleUser.id,
                text = "Li klè nèt sou OLED nwa ak bul midnight slate!",
                isOutgoing = true,
                status = MessageStatus.READ
            )
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                ChatDetailView(
                    conversation = conversation,
                    messages = chatMessages,
                    onBack = {},
                    onSendMessage = { _, _, _, _ -> },
                    onRetryMessage = {},
                    modifier = Modifier.testTag("oled_private_chat_screen")
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodesWithText(otherUser.name).onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithText("Bonjou Jhon! Kijan tèm nwa konvèsasyon prive a ye?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Li klè nèt sou OLED nwa ak bul midnight slate!").assertIsDisplayed()

        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("oled_private_chat_screen"),
            surfaceName = "ChatDetailView (Private Chat OLED Dark)"
        )
    }

    // ==================== 13. CONTACT INFORMATION MODAL SHEET ====================

    @Test
    fun contactInfoModalSheet_adaptsToOledDarkTheme_profileActionsAndControls() {
        val conversation = Conversation(
            id = "conv_oled_contact_info",
            participant = otherUser,
            lastMessage = "N ap pale pita!",
            isOnline = true,
            isVerified = true
        )
        val sampleMsg = Message(
            id = "msg_ci_1",
            conversationId = conversation.id,
            senderId = otherUser.id,
            text = "Men lyen pwojè a: https://plaspam.app",
            isOutgoing = false
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                ChatContactInfoModalSheet(
                    conversation = conversation,
                    contactCustomInfo = ContactCustomInfo(
                        customNickname = "Nadia Achitèk",
                        personalNote = "Ekip enjenyè mobil Plaspam",
                        isBlocked = false
                    ),
                    muteConfig = ConversationMuteConfig(),
                    phoneSyncState = PhoneNotificationSyncState(),
                    visibleMessages = listOf(sampleMsg),
                    favoriteMessageIds = emptySet(),
                    lockedMessageIds = emptySet(),
                    bgPreset = OledMidnightGlassChatPreset,
                    onDismiss = {},
                    onStartAudioCall = {},
                    onStartVideoCall = {},
                    onOpenSearchInChat = {},
                    onOpenMuteModal = {},
                    onOpenQrCodeScreen = {},
                    onOpenChangeBackground = {},
                    onSaveNicknameAndNote = { _, _ -> },
                    onToggleBlockContact = {},
                    onShareContactToChatOrExternal = { _, _, _ -> },
                    onOpenMediaViewer = { _, _ -> },
                    onJumpToMessage = {},
                    onRequestClearMessages = {},
                    onRequestDeleteConversation = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("chat_contact_info_sheet_content").assertIsDisplayed()
        composeTestRule.onNodeWithText("Enfòmasyon kontak").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nadia Achitèk").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ti non & Nòt pèsonèl").assertIsDisplayed()

        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("chat_contact_info_sheet_content"),
            surfaceName = "ChatContactInfoModalSheet",
            useTopWindow = true
        )
    }

    // ==================== 14. PROFILE DETAILS / EDIT PROFILE SHEET ====================

    @Test
    fun profileEditDetailsSheet_adaptsToOledDarkTheme_inputsAndControls() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val settingsManager = SettingsManager(context).apply {
            setCustomLocation(sampleUser.id, "Pòtoprens, Ayiti")
            setCustomProfession(sampleUser.id, "Enjenyè Platfòm")
        }

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                ProfileScreen(
                    user = sampleUser,
                    allPosts = listOf(regularTextPost),
                    settingsManager = settingsManager,
                    isBiometricEnabled = false,
                    onToggleBiometric = {},
                    onLockSession = {},
                    onLogout = {},
                    onOpenSettings = {},
                    onOpenPrivacySettings = {},
                    onUpdateProfile = { _, _, _, _ -> },
                    onLike = {},
                    onComment = {},
                    onSave = {},
                    onShare = {},
                    onFollowAuthor = { _, _ -> },
                    onOpenWatchMode = {},
                    onOpenKnowledge = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Open Edit Profile / Profile Details sheet
        composeTestRule.onNodeWithTag("edit_profile_btn").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("profile_edit_details_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Edit Pwofil").assertIsDisplayed()
        composeTestRule.onNodeWithText("Mete enfòmasyon pwofil ou ajou").assertIsDisplayed()

        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("profile_edit_details_sheet"),
            surfaceName = "ProfileEditDetailsSheet"
        )
    }

    // ==================== 15. GENERAL APP BOTTOM SHEETS ====================

    @Test
    fun sharePostBottomSheet_adaptsToOledDarkTheme_contactsActionsAndReport() {
        val conversations = listOf(
            Conversation(
                id = "conv_share_1",
                participant = otherUser,
                lastMessage = "Bonjou!"
            )
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                SharePostBottomSheet(
                    post = regularTextPost,
                    conversations = conversations,
                    onSendToChat = { _, _ -> },
                    onNavigateToChat = {},
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("share_post_bottom_sheet_content").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pataje").assertIsDisplayed()
        composeTestRule.onNodeWithText("Voye nan Mesaj").assertIsDisplayed()
        composeTestRule.onNodeWithText("Aksyon & Pataje Deyò").assertIsDisplayed()

        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("share_post_bottom_sheet_content"),
            surfaceName = "SharePostBottomSheet",
            useTopWindow = true
        )
    }

    @Test
    fun settingsBottomSheets_adaptToOledDarkTheme_faqAndLanguageSheets() {
        val darkSettings = AppSettings(themeMode = ThemeMode.DARK)

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                SettingsScreen(
                    settings = darkSettings,
                    onBack = {},
                    onThemeChange = {},
                    onLanguageChange = {},
                    onTextScaleChange = {},
                    onPrivateProfileToggle = {},
                    onDataSaverToggle = {},
                    onVideoQualityChange = {},
                    onAutoplayWifiToggle = {},
                    onMuteByDefaultToggle = {},
                    onBackgroundAudioToggle = {},
                    onSoundEffectsToggle = {},
                    onAudioNormalizationToggle = {},
                    isBiometricEnabled = false,
                    onToggleBiometric = {},
                    onLockSession = {},
                    onLogout = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Open Language Picker Bottom Sheet and audit rendered pixels
        composeTestRule.onNodeWithTag("setting_language_item").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("language_picker_sheet").assertIsDisplayed()
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("language_picker_sheet"),
            surfaceName = "LanguagePickerBottomSheet",
            useTopWindow = true
        )
    }

    // ==================== 16. OLED SHEET ELEVATION, CHAT HARMONY & PANELS ====================

    @Test
    fun oledSheetTokens_haveElevatedSurfaceSeparationAndHighContrast() {
        var sheetSurface = Color.Unspecified
        var primaryBg = Color.Unspecified
        var textPrimary = Color.Unspecified
        var textSecondary = Color.Unspecified
        var dragHandle = Color.Unspecified

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                sheetSurface = PlaspamGlassTokens.SheetSurface
                primaryBg = PlaspamGlassTokens.PrimaryBackground
                textPrimary = PlaspamGlassTokens.TextPrimary
                textSecondary = PlaspamGlassTokens.TextSecondary
                dragHandle = PlaspamGlassTokens.SheetDragHandle
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(Color(0xFF000000), primaryBg)
        assertTrue("OLED SheetSurface must be elevated above pure #000000 canvas", sheetSurface != primaryBg)
        assertTrue(
            "OLED SheetSurface must remain deep obsidian (luminance < 0.03), was ${relativeLuminance(sheetSurface)}",
            relativeLuminance(sheetSurface) < 0.03
        )
        assertTrue(
            "SheetDragHandle must be clearly visible above SheetSurface",
            relativeLuminance(dragHandle) > relativeLuminance(sheetSurface)
        )
        assertTrue(
            "Primary text on SheetSurface must achieve >= 14:1 contrast, was ${wcagContrastRatio(textPrimary, sheetSurface)}",
            wcagContrastRatio(textPrimary, sheetSurface) >= 14.0
        )
        assertTrue(
            "Secondary text on SheetSurface must achieve >= 7:1 contrast, was ${wcagContrastRatio(textSecondary, sheetSurface)}",
            wcagContrastRatio(textSecondary, sheetSurface) >= 7.0
        )
    }

    @Test
    fun chatWallpaperHarmonyPalette_adaptsComposerAndHeaderToActiveBackgroundWithHighContrast() {
        val oledHarmony = OledMidnightGlassChatPreset.toHarmonyPalette(
            isDarkTheme = true
        )
        val goldPreset = ChatBackgroundPresets.first { it.id == "royal_gold" }
        val goldHarmony = goldPreset.toHarmonyPalette(
            isDarkTheme = true
        )
        val lightPreset = ChatBackgroundPresets.first { it.id == "default" }
        val lightHarmony = lightPreset.toHarmonyPalette(
            isDarkTheme = false
        )

        assertTrue(oledHarmony.isDarkChrome)
        assertTrue(goldHarmony.isDarkChrome)
        assertFalse(lightHarmony.isDarkChrome)

        // Composer & header harmonize distinctly with gold vs OLED wallpaper
        assertTrue(
            "Royal Gold composer dock must harmonize distinctly from OLED dock",
            goldHarmony.composerDockBgColors.first() != oledHarmony.composerDockBgColors.first()
        )
        assertEquals(goldPreset.accentColor.copy(alpha = 1f), goldHarmony.accentColor)
        assertEquals(OledMidnightGlassChatPreset.accentColor.copy(alpha = 1f), oledHarmony.accentColor)

        // Contrast checks on composer input capsule (opaque base)
        val oledInputBg = oledHarmony.composerInputBgColors.first().copy(alpha = 1f)
        assertTrue(
            "OLED composer text contrast >= 12:1, was ${wcagContrastRatio(oledHarmony.composerTextColor, oledInputBg)}",
            wcagContrastRatio(oledHarmony.composerTextColor, oledInputBg) >= 12.0
        )
        assertTrue(
            "OLED composer placeholder contrast >= 5.5:1, was ${wcagContrastRatio(oledHarmony.composerPlaceholderColor, oledInputBg)}",
            wcagContrastRatio(oledHarmony.composerPlaceholderColor, oledInputBg) >= 5.5
        )

        val goldInputBg = goldHarmony.composerInputBgColors.first().copy(alpha = 1f)
        assertTrue(
            "Gold wallpaper composer text contrast >= 10:1, was ${wcagContrastRatio(goldHarmony.composerTextColor, goldInputBg)}",
            wcagContrastRatio(goldHarmony.composerTextColor, goldInputBg) >= 10.0
        )
        assertTrue(
            "Gold wallpaper composer placeholder contrast >= 5.0:1, was ${wcagContrastRatio(goldHarmony.composerPlaceholderColor, goldInputBg)}",
            wcagContrastRatio(goldHarmony.composerPlaceholderColor, goldInputBg) >= 5.0
        )
    }

    @Test
    fun chatAttachmentPanelAndEmojiPicker_renderDarkOledWithoutWhiteLeaks() {
        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                Column(modifier = Modifier.fillMaxSize().background(PlaspamGlassTokens.PrimaryBackground)) {
                    com.zoutiw.plaspam.ui.components.WhatsAppAttachmentPanel(
                        onPickDocument = {},
                        onLaunchCamera = {},
                        onPickGallery = {},
                        onPickAudio = {},
                        onShareLocation = {},
                        onShareContact = {},
                        onPickVideo = {},
                        bgPreset = OledMidnightGlassChatPreset
                    )
                    com.zoutiw.plaspam.ui.components.Plaspam3DEmojiPicker(
                        onEmojiSelected = {},
                        onBackspaceClick = {},
                        bgPreset = OledMidnightGlassChatPreset
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("chat_attachment_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("plaspam_3d_emoji_picker").assertIsDisplayed()

        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("chat_attachment_panel"),
            surfaceName = "WhatsAppAttachmentPanel"
        )
        assertOledDarkRenderedPixels(
            node = composeTestRule.onNodeWithTag("plaspam_3d_emoji_picker"),
            surfaceName = "Plaspam3DEmojiPicker"
        )
    }
}
