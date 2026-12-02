package ru.student.wall

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AttachmentTest {
    @BeforeTest
    fun clearBeforeTest() {
        WallService.clear()
    }

    private fun allAttachments(): Array<Attachment> = arrayOf(
        PhotoAttachment(Photo(1, 10, "https://example.com/small.jpg", "https://example.com/photo.jpg")),
        VideoAttachment(Video(2, 10, "Видео", 30)),
        AudioAttachment(Audio(3, 10, "Исполнитель", "Песня", 180, "https://example.com/audio.mp3")),
        DocumentAttachment(Document(4, 10, "Документ", 1024, "pdf", "https://example.com/document.pdf")),
        LinkAttachment(Link("https://example.com", "Сайт"))
    )

    @Test
    fun attachmentsHaveCorrectTypes() {
        assertEquals(listOf("photo", "video", "audio", "doc", "link"), allAttachments().map { it.type })
    }

    @Test
    fun attachmentsStoreSpecificData() {
        val attachments = allAttachments()

        assertEquals(1, (attachments[0] as PhotoAttachment).photo.id)
        assertEquals(30, (attachments[1] as VideoAttachment).video.duration)
        assertEquals("Исполнитель", (attachments[2] as AudioAttachment).audio.artist)
        assertEquals("pdf", (attachments[3] as DocumentAttachment).document.ext)
        assertEquals("https://example.com", (attachments[4] as LinkAttachment).link.url)
    }

    @Test
    fun newPostHasEmptyAttachments() {
        assertTrue(Post().attachments.isEmpty())
    }

    @Test
    fun addPreservesMixedAttachmentsAndNullableFields() {
        val attachments = allAttachments()
        val added = WallService.add(Post(attachments = attachments, copyright = null))
        val stored = assertNotNull(WallService.getById(added.id))

        assertContentEquals(attachments, added.attachments)
        assertContentEquals(attachments, stored.attachments)
        assertEquals(null, stored.copyright)
    }

    @Test
    fun updateReplacesAttachments() {
        val added = WallService.add(Post(attachments = allAttachments()))
        val replacement = arrayOf<Attachment>(LinkAttachment(Link("https://kotlinlang.org", "Kotlin")))

        assertTrue(WallService.update(added.copy(attachments = replacement)))
        val stored = assertNotNull(WallService.getById(added.id))
        assertContentEquals(replacement, stored.attachments)
    }

    @Test
    fun updateCanRemoveAllAttachments() {
        val added = WallService.add(Post(attachments = allAttachments()))

        assertTrue(WallService.update(added.copy(attachments = emptyArray())))
        assertTrue(assertNotNull(WallService.getById(added.id)).attachments.isEmpty())
    }

    @Test
    fun textOnlyUpdatePreservesAttachments() {
        val added = WallService.add(Post(attachments = allAttachments()))

        assertTrue(WallService.update(added.copy(text = "Новый текст")))
        val stored = assertNotNull(WallService.getById(added.id))
        assertEquals("Новый текст", stored.text)
        assertContentEquals(added.attachments, stored.attachments)
    }
}
