package com.zoutiw.plaspam

import com.zoutiw.plaspam.data.model.EmojiCategory
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.data.repository.EmojiRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EmojiLibraryUnitTest {

    private lateinit var repository: EmojiRepository

    @Before
    fun setup() {
        // Initializes with fallback seed emojis in non-android unit test context
        repository = EmojiRepository(context = null)
    }

    @Test
    fun testFallbackSeedEmojisContainCoreCategories() {
        val emojis = repository.getAllEmojis()
        assertTrue("Seed emojis should not be empty", emojis.isNotEmpty())
        
        val emotions = repository.getByCategory(EmojiCategory.EMOTIONS)
        val love = repository.getByCategory(EmojiCategory.LOVE)
        val luxury = repository.getByCategory(EmojiCategory.LUXURY)
        
        assertTrue("Emotions category has items", emotions.isNotEmpty())
        assertTrue("Love category has items", love.isNotEmpty())
        assertTrue("Luxury category has items", luxury.isNotEmpty())
    }

    @Test
    fun testEmojiSearchByNameAndKeywords() {
        val heartResults = repository.searchEmojis("heart")
        assertTrue("Searching for 'heart' returns matches", heartResults.isNotEmpty())
        assertTrue(heartResults.all { it.name.contains("heart", ignoreCase = true) || it.keywords.any { kw -> kw.contains("heart", ignoreCase = true) } })

        val diamondResults = repository.searchEmojis("diamond")
        assertTrue("Searching for 'diamond' returns matches", diamondResults.isNotEmpty())
    }

    @Test
    fun testRecentEmojiTracking() {
        repository.recordRecentEmoji("luxury_pink_crystal_heart_002")
        repository.recordRecentEmoji("luxury_blue_diamond_cut_001")

        val recents = repository.getRecentEmojis()
        assertTrue("Recents list has entries", recents.isNotEmpty())
        assertEquals("Most recent is top", "luxury_blue_diamond_cut_001", recents.first().id)
    }

    @Test
    fun testInline3DEmojiInsertionBackspaceAndSingleVsMultiParsing() {
        val loveEmoji = repository.getByCategory(EmojiCategory.LOVE).first()
        val emotionEmoji = repository.getByCategory(EmojiCategory.EMOTIONS).first()

        // 1. Single emoji inserted inline -> normalized for storage -> parsed as 1 single sticker (cleanText blank, 1 emoji)
        val singleDraft = com.zoutiw.plaspam.ui.components.insertInline3DEmojiInText("", loveEmoji, repository)
        val singleStored = com.zoutiw.plaspam.ui.components.normalizeInline3DEmojisForStorage(singleDraft, repository)
        val (singleText, singleEmojis) = com.zoutiw.plaspam.ui.components.parseTextAnd3DEmojis(singleStored, repository)
        assertTrue("Single emoji has blank text", singleText.isBlank())
        assertEquals("Single emoji has exactly 1 3D emoji", 1, singleEmojis.size)
        assertEquals(loveEmoji.id, singleEmojis.first().id)

        // 2. Backspace deletes the inline 3D emoji atomically in 1 step
        val afterBackspace = com.zoutiw.plaspam.ui.components.deleteLastGraphemeOr3DEmoji(singleDraft, repository)
        assertTrue("Atomic backspace removes inline 3D emoji completely", afterBackspace.isEmpty())

        // 3. Two emojis or text + emoji -> parsed as inline message
        val multiDraft = com.zoutiw.plaspam.ui.components.insertInline3DEmojiInText(singleDraft, emotionEmoji, repository)
        val multiStored = com.zoutiw.plaspam.ui.components.normalizeInline3DEmojisForStorage(multiDraft, repository)
        val (multiText, multiEmojis) = com.zoutiw.plaspam.ui.components.parseTextAnd3DEmojis(multiStored, repository)
        assertTrue("Two emojis has blank text", multiText.isBlank())
        assertEquals("Two emojis has 2 3D emojis", 2, multiEmojis.size)
    }

    @Test
    fun testCategoriesMatchTargetDistribution() {
        assertEquals("Emotions category targets 150", 150, EmojiCategory.EMOTIONS.targetCount)
        assertEquals("Love category targets 120", 120, EmojiCategory.LOVE.targetCount)
        assertEquals("Gestures category targets 100", 100, EmojiCategory.GESTURES.targetCount)
        assertEquals("Luxury category targets 100", 100, EmojiCategory.LUXURY.targetCount)
        assertEquals("Gifts category targets 100", 100, EmojiCategory.GIFTS.targetCount)
        assertEquals("Animals category targets 100", 100, EmojiCategory.ANIMALS.targetCount)
        assertEquals("Food category targets 80", 80, EmojiCategory.FOOD.targetCount)
        assertEquals("Fashion category targets 80", 80, EmojiCategory.FASHION.targetCount)
        assertEquals("Entertainment category targets 70", 70, EmojiCategory.ENTERTAINMENT.targetCount)
        assertEquals("Miscellaneous category targets 100", 100, EmojiCategory.MISCELLANEOUS.targetCount)

        val total = listOf(
            EmojiCategory.EMOTIONS,
            EmojiCategory.LOVE,
            EmojiCategory.GESTURES,
            EmojiCategory.LUXURY,
            EmojiCategory.GIFTS,
            EmojiCategory.ANIMALS,
            EmojiCategory.FOOD,
            EmojiCategory.FASHION,
            EmojiCategory.ENTERTAINMENT,
            EmojiCategory.MISCELLANEOUS
        ).sumOf { it.targetCount }

        assertEquals("Total category distribution exactly equals 1,000", 1000, total)
    }
}
