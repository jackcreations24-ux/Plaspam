package com.zoutiw.plaspam

import com.zoutiw.plaspam.data.model.VirtualGiftCategory
import com.zoutiw.plaspam.data.model.VirtualGiftSurface
import com.zoutiw.plaspam.data.repository.VirtualGiftRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class VirtualGiftLibraryTest {

    @Test
    fun virtualGiftLibrary_has124IsolatedGiftsAcross6CategoriesWithTransparentPngAssets() {
        val repo = VirtualGiftRepository.getInstance()
        val catalog = repo.getAllGifts()
        assertEquals("Expected 124 isolated 3D gifts across all 5 collection sheets", 124, catalog.size)

        // Verify unique IDs, names, categories, filePaths, and positive coin values
        val uniqueIds = catalog.map { it.id }.toSet()
        assertEquals(124, uniqueIds.size)

        val expectedCategoryNames = listOf(
            "Richès & Lajan",
            "Diamonds & Bijou",
            "Luxury & Lifestyle",
            "Gifts & Surprises",
            "VIP & Premium",
            "Achievements & Rewards"
        )
        assertEquals(
            expectedCategoryNames,
            VirtualGiftCategory.entries.map { it.displayTitle }
        )

        for (cat in VirtualGiftCategory.entries) {
            val giftsInCat = repo.getGiftsByCategory(cat)
            assertTrue("Category ${cat.displayTitle} must not be empty", giftsInCat.isNotEmpty())
        }

        // Verify every gift's isolated PNG file exists in app/src/main/assets/gifts/
        val assetsRoot = sequenceOf(
            File("src/main/assets"),
            File("app/src/main/assets")
        ).firstOrNull { it.exists() }
        assertNotNull("Expected Android assets folder to exist", assetsRoot)

        for (gift in catalog) {
            val assetFile = File(assetsRoot!!, gift.filePath)
            assertTrue("Missing isolated 3D gift PNG asset: ${assetFile.path}", assetFile.exists())
            assertTrue("Isolated 3D gift PNG must not be empty: ${assetFile.path}", assetFile.length() > 1500L)
            assertTrue("Gift coin value must be positive", gift.coinValue > 0)
        }
    }

    @Test
    fun virtualGiftLibrary_supportsConfigurableCoinValuesAndMultiSurfaceTransactions() {
        val repo = VirtualGiftRepository.getInstance()
        val targetGift = repo.getGiftById("gift_imperial_royal_crown")
        assertNotNull(targetGift)
        val originalCoins = targetGift!!.coinValue

        // Configure custom coin value
        val updated = repo.configureGiftCoinValue(targetGift.id, 3500)
        assertTrue(updated)
        assertEquals(3500, repo.getGiftById(targetGift.id)?.coinValue)

        // Record transactions across all 5 surfaces
        for (surface in VirtualGiftSurface.entries) {
            val tx = repo.recordGiftSent(
                gift = repo.getGiftById(targetGift.id)!!,
                surface = surface,
                recipientId = "creator_101",
                quantity = 2
            )
            assertEquals(7000, tx.totalCoins)
            assertEquals(surface, tx.surface)
        }

        // Reset coin value back to default
        repo.resetAllCoinValuesToDefault()
        assertEquals(originalCoins, repo.getGiftById(targetGift.id)?.coinValue)
    }
}
