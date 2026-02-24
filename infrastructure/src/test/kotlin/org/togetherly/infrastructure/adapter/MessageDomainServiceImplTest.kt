package org.togetherly.infrastructure.adapter

import org.togetherly.domain.model.message.MediaType
import org.togetherly.domain.model.message.MessageContent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MessageDomainServiceImplTest {

    private val service = MessageDomainServiceImpl()

    // --- validateContent: Text ---

    @Test
    fun `validateContent returns true for valid text`() {
        val content = MessageContent.Text("Hello, world!")
        assertTrue(service.validateContent(content))
    }

    @Test
    fun `validateContent returns true for text at max length`() {
        val content = MessageContent.Text("a".repeat(10_000))
        assertTrue(service.validateContent(content))
    }

    @Test
    fun `validateContent returns false for text exceeding max length`() {
        val content = MessageContent.Text("a".repeat(10_001))
        assertFalse(service.validateContent(content))
    }

    @Test
    fun `validateContent returns false for blank text`() {
        val content = MessageContent.Text("")
        assertFalse(service.validateContent(content))
    }

    @Test
    fun `validateContent returns false for whitespace-only text`() {
        val content = MessageContent.Text("   ")
        assertFalse(service.validateContent(content))
    }

    // --- validateContent: Media ---

    @Test
    fun `validateContent returns true for valid media`() {
        val content = MessageContent.Media(
            mediaType = MediaType.IMAGE,
            url = "https://example.com/image.png",
            fileName = "image.png",
            fileSizeBytes = 1024L,
            caption = null
        )
        assertTrue(service.validateContent(content))
    }

    @Test
    fun `validateContent returns true for media at max file size`() {
        val content = MessageContent.Media(
            mediaType = MediaType.VIDEO,
            url = "https://example.com/video.mp4",
            fileName = "video.mp4",
            fileSizeBytes = 100L * 1024 * 1024, // exactly 100 MB
            caption = "A video"
        )
        assertTrue(service.validateContent(content))
    }

    @Test
    fun `validateContent returns false for media exceeding max file size`() {
        val content = MessageContent.Media(
            mediaType = MediaType.VIDEO,
            url = "https://example.com/video.mp4",
            fileName = "video.mp4",
            fileSizeBytes = 100L * 1024 * 1024 + 1, // 100 MB + 1 byte
            caption = null
        )
        assertFalse(service.validateContent(content))
    }

    @Test
    fun `validateContent returns false for media with blank url`() {
        val content = MessageContent.Media(
            mediaType = MediaType.DOCUMENT,
            url = "",
            fileName = "doc.pdf",
            fileSizeBytes = 500L,
            caption = null
        )
        assertFalse(service.validateContent(content))
    }

    @Test
    fun `validateContent returns false for media with whitespace-only url`() {
        val content = MessageContent.Media(
            mediaType = MediaType.AUDIO,
            url = "   ",
            fileName = "audio.mp3",
            fileSizeBytes = 500L,
            caption = null
        )
        assertFalse(service.validateContent(content))
    }

    // --- maxTextLength ---

    @Test
    fun `maxTextLength returns 10000`() {
        assertEquals(10_000, service.maxTextLength())
    }

    // --- maxFileSizeBytes ---

    @Test
    fun `maxFileSizeBytes returns 100 MB in bytes`() {
        assertEquals(104_857_600L, service.maxFileSizeBytes())
    }
}
