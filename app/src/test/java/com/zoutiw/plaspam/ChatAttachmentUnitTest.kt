package com.zoutiw.plaspam

import com.zoutiw.plaspam.data.model.AttachmentType
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.MessageAttachment
import com.zoutiw.plaspam.data.model.MessagePreviewType
import com.zoutiw.plaspam.ui.components.formatFileSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatAttachmentUnitTest {

    @Test
    fun testFormatFileSize_variousInputs() {
        assertEquals("0 KB", formatFileSize(0L))
        assertEquals("0 KB", formatFileSize(-10L))
        assertEquals("500.0 KB", formatFileSize(512000L))
        assertEquals("2.5 MB", formatFileSize(2621440L))
        assertEquals("1.0 GB", formatFileSize(1073741824L))
    }

    @Test
    fun testDocumentPayloadParsing() {
        val payload = "Proje_Plaspam_2026.pdf|2.4 MB|application/pdf"
        val parts = payload.split("|")
        assertEquals(3, parts.size)
        assertEquals("Proje_Plaspam_2026.pdf", parts[0])
        assertEquals("2.4 MB", parts[1])
        assertEquals("application/pdf", parts[2])

        val docName = parts[0]
        val extension = when {
            docName.endsWith(".pdf", ignoreCase = true) -> "PDF"
            docName.endsWith(".docx", ignoreCase = true) -> "DOC"
            else -> "OTHER"
        }
        assertEquals("PDF", extension)
    }

    @Test
    fun testLocationPayloadParsing() {
        val payload = "Champs de Mars|Port-au-Prince, Haiti|18.5392|-72.3364"
        val parts = payload.split("|")
        assertEquals(4, parts.size)
        assertEquals("Champs de Mars", parts[0])
        assertEquals("Port-au-Prince, Haiti", parts[1])
        assertEquals(18.5392, parts[2].toDouble(), 0.0001)
        assertEquals(-72.3364, parts[3].toDouble(), 0.0001)
    }

    @Test
    fun testContactPayloadParsing() {
        val payload = "Jean-Marc Desrosiers|+509 37 12 3456"
        val parts = payload.split("|")
        assertEquals(2, parts.size)
        assertEquals("Jean-Marc Desrosiers", parts[0])
        assertEquals("+509 37 12 3456", parts[1])
    }

    @Test
    fun testBackendReadyMessageAttachmentModel() {
        val attachment = MessageAttachment(
            type = AttachmentType.LOCATION,
            latitude = 18.5392,
            longitude = -72.3364,
            locationName = "Champs de Mars",
            locationAddress = "Port-au-Prince, Haiti",
            extraData = mapOf("accuracyMeters" to "8.5")
        )

        val message = Message(
            id = "msg_test_loc",
            conversationId = "conv_1",
            senderId = "user_me",
            text = "Champs de Mars|Port-au-Prince, Haiti|18.5392|-72.3364",
            mediaUrl = "https://maps.google.com/?q=18.5392,-72.3364",
            mediaType = "LOCATION",
            attachment = attachment
        )

        assertNotNull(message.attachment)
        assertEquals(AttachmentType.LOCATION, message.attachment?.type)
        assertEquals(18.5392, message.attachment?.latitude ?: 0.0, 0.0001)
        assertEquals("8.5", message.attachment?.extraData?.get("accuracyMeters"))
    }

    @Test
    fun testShareContactFromGwowContacts_formatsPayloadAndTelUrl() {
        val userName = "Widelene Saint-Louis"
        val userId = "user_4"
        val contactPhone = "+509 " + (30000000 + (Math.abs(userId.hashCode()) % 10000000))
        val payload = "$userName|$contactPhone"
        val telUrl = "tel:$contactPhone"

        val parts = payload.split("|")
        assertEquals(2, parts.size)
        assertEquals("Widelene Saint-Louis", parts[0])
        assertTrue(parts[1].startsWith("+509 "))
        assertEquals("tel:$contactPhone", telUrl)
    }

    @Test
    fun testShareContactFromPhoneContacts_formatsPayloadAndTelUrl() {
        val phoneContactName = "Jean-Marc Desrosiers"
        val phoneNumber = "+509 37 12 3456"
        val payload = "$phoneContactName|$phoneNumber"
        val telUrl = "tel:$phoneNumber"

        val parts = payload.split("|")
        assertEquals(2, parts.size)
        assertEquals("Jean-Marc Desrosiers", parts[0])
        assertEquals("+509 37 12 3456", parts[1])
        assertEquals("tel:+509 37 12 3456", telUrl)
    }

    @Test
    fun testResolveContactForDirectChat_existingAndNewUsers() {
        // Mock list of contacts similar to gwowContacts
        val mockContacts = listOf(
            com.zoutiw.plaspam.data.model.User(
                id = "user_marie",
                name = "Marie Love",
                username = "marielove",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200",
                bio = "Mizik ak kilti",
                isVerified = true
            ),
            com.zoutiw.plaspam.data.model.User(
                id = "user_jean",
                name = "Jean Baptiste",
                username = "jeanb",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200",
                bio = "Fotograf"
            )
        )

        val cleanName = "👤 Marie Love".replace("👤", "").replace("📞", "").trim()
        assertEquals("Marie Love", cleanName)

        // Matching existing contact
        val foundUser = mockContacts.find {
            it.name.equals(cleanName, ignoreCase = true) ||
            it.username.equals(cleanName.replace(" ", "").lowercase(), ignoreCase = true)
        }
        assertNotNull(foundUser)
        assertEquals("user_marie", foundUser?.id)
        assertEquals("Marie Love", foundUser?.name)

        // Resolving unfamiliar contact creates valid new user session
        val unknownContactName = "Pierre Richard"
        val unknownPhone = "+509 38 11 2233"
        val phoneDigits = unknownPhone.filter { it.isDigit() }
        val newUserId = "contact_${phoneDigits.ifBlank { Math.abs(unknownContactName.hashCode()).toString() }}"

        val newUser = com.zoutiw.plaspam.data.model.User(
            id = newUserId,
            name = unknownContactName,
            username = unknownContactName.lowercase().replace(" ", "."),
            avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200",
            bio = "Kontak pataje: $unknownPhone"
        )

        assertEquals("contact_50938112233", newUser.id)
        assertEquals("Pierre Richard", newUser.name)
        assertEquals("pierre.richard", newUser.username)
        assertTrue(newUser.bio.contains("+509 38 11 2233"))
    }

    @Test
    fun testReplyMediaPrefixEncodingAndExtraction_forImageAndVideo() {
        val imageUrl = "https://images.unsplash.com/photo-1518791841217-8f162f1e1131?w=800"
        val encodedImageReply = com.zoutiw.plaspam.ui.screens.encodeReplyMediaPrefix(
            mediaType = "IMAGE",
            mediaUrl = imageUrl,
            text = "Bèl foto sa a anpil!"
        )
        val (extractedImagePreview, cleanImageText) = com.zoutiw.plaspam.ui.screens.extractReplyMediaPrefix(encodedImageReply)
        assertNotNull(extractedImagePreview)
        assertEquals("IMAGE", extractedImagePreview?.mediaType)
        assertEquals(imageUrl, extractedImagePreview?.mediaUrl)
        assertEquals("Bèl foto sa a anpil!", cleanImageText)

        val videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
        val encodedVideoReply = com.zoutiw.plaspam.ui.screens.encodeReplyMediaPrefix(
            mediaType = "VIDEO",
            mediaUrl = videoUrl,
            text = "Mwen renmen pati sa a nan videyo a"
        )
        val (extractedVideoPreview, cleanVideoText) = com.zoutiw.plaspam.ui.screens.extractReplyMediaPrefix(encodedVideoReply)
        assertNotNull(extractedVideoPreview)
        assertEquals("VIDEO", extractedVideoPreview?.mediaType)
        assertEquals(videoUrl, extractedVideoPreview?.mediaUrl)
        assertEquals("Mwen renmen pati sa a nan videyo a", cleanVideoText)

        // Plain message without reply media prefix
        val (noPreview, plainText) = com.zoutiw.plaspam.ui.screens.extractReplyMediaPrefix("Bonjou zanmi!")
        assertEquals(null, noPreview)
        assertEquals("Bonjou zanmi!", plainText)
    }

    @Test
    fun testContactPayloadEncodeAndParse_withAndWithoutAvatarUrl() {
        val withAvatar = com.zoutiw.plaspam.ui.screens.encodeContactAttachmentPayload(
            name = "Marie Love",
            phone = "+509 34 56 7890",
            avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200"
        )
        val parsedWithAvatar = com.zoutiw.plaspam.ui.screens.parseContactAttachmentPayload(withAvatar, "tel:+509 34 56 7890")
        assertEquals("Marie Love", parsedWithAvatar.name)
        assertEquals("+509 34 56 7890", parsedWithAvatar.phone)
        assertEquals("https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200", parsedWithAvatar.avatarUrl)

        val withoutAvatar = com.zoutiw.plaspam.ui.screens.encodeContactAttachmentPayload(
            name = "Jean-Marc Desrosiers",
            phone = "+509 37 12 3456",
            avatarUrl = null
        )
        assertEquals("Jean-Marc Desrosiers|+509 37 12 3456", withoutAvatar)
        val parsedWithoutAvatar = com.zoutiw.plaspam.ui.screens.parseContactAttachmentPayload(withoutAvatar, "tel:+509 37 12 3456")
        assertEquals("Jean-Marc Desrosiers", parsedWithoutAvatar.name)
        assertEquals("+509 37 12 3456", parsedWithoutAvatar.phone)
        assertEquals(null, parsedWithoutAvatar.avatarUrl)
    }

    @Test
    fun testResolveSharedContactAvatarAndUser_prefersConfiguredProfileAvatar() {
        val marieProfile = com.zoutiw.plaspam.data.model.User(
            id = "mock_marie_love",
            username = "marielove",
            name = "Marie Love",
            avatarUrl = "https://cdn.plaspam.app/avatars/marie_profile.jpg",
            bio = "Designer"
        )
        // Even if payload lacked avatar, profile avatar should be resolved
        val resolvedFromProfile = com.zoutiw.plaspam.ui.screens.resolveSharedContactAvatarUrl(
            name = "Marie Love",
            phone = "+509 34 11 2233",
            payloadAvatarUrl = null,
            knownUsers = listOf(marieProfile)
        )
        assertEquals("https://cdn.plaspam.app/avatars/marie_profile.jpg", resolvedFromProfile)

        // Unknown contact with explicit payload avatar keeps payload avatar and creates deterministic user
        val (newUser, isNew) = com.zoutiw.plaspam.ui.screens.resolveOrCreateSharedContactUser(
            name = "Claudy Jean",
            phone = "+509 44 10 2030",
            payloadAvatarUrl = "https://cdn.plaspam.app/avatars/claudy.jpg",
            knownUsers = listOf(marieProfile)
        )
        assertTrue(isNew)
        assertEquals("contact_50944102030", newUser.id)
        assertEquals("https://cdn.plaspam.app/avatars/claudy.jpg", newUser.avatarUrl)

        // Unknown contact without any avatar leaves avatarUrl blank for clean fallback
        val (noAvatarUser, isNoAvatarNew) = com.zoutiw.plaspam.ui.screens.resolveOrCreateSharedContactUser(
            name = "Nadège Etienne",
            phone = "+509 38 44 2233",
            payloadAvatarUrl = null,
            knownUsers = listOf(marieProfile)
        )
        assertTrue(isNoAvatarNew)
        assertEquals("", noAvatarUser.avatarUrl)
    }
}



