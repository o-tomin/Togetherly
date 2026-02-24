package org.togetherly.domain.model.message

import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.user.UserId
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MessageTest {

    private val chatId = ChatId.generate()
    private val senderId = UserId.generate()
    private val textContent = MessageContent.Text("Hello, world!")

    @Test
    fun `create sets SENT status, sentAt, null deliveredAt, and empty readReceipts`() {
        val message = Message.create(chatId, senderId, textContent)

        assertNotNull(message.id)
        assertEquals(chatId, message.chatId)
        assertEquals(senderId, message.senderId)
        assertEquals(textContent, message.content)
        assertEquals(MessageStatus.SENT, message.status)
        assertNotNull(message.sentAt)
        assertNull(message.deliveredAt)
        assertTrue(message.readReceipts.isEmpty())
    }

    @Test
    fun `markDelivered sets status to DELIVERED and records deliveredAt`() {
        val message = Message.create(chatId, senderId, textContent)
        val deliveryTime = Instant.now()

        val delivered = message.markDelivered(deliveryTime)

        assertEquals(MessageStatus.DELIVERED, delivered.status)
        assertEquals(deliveryTime, delivered.deliveredAt)
    }

    @Test
    fun `markDelivered preserves other fields`() {
        val message = Message.create(chatId, senderId, textContent)
        val deliveryTime = Instant.now()

        val delivered = message.markDelivered(deliveryTime)

        assertEquals(message.id, delivered.id)
        assertEquals(message.chatId, delivered.chatId)
        assertEquals(message.senderId, delivered.senderId)
        assertEquals(message.content, delivered.content)
        assertEquals(message.sentAt, delivered.sentAt)
        assertEquals(message.readReceipts, delivered.readReceipts)
    }

    @Test
    fun `addReadReceipt appends receipt and sets status to READ`() {
        val message = Message.create(chatId, senderId, textContent)
        val readerId = UserId.generate()
        val readTime = Instant.now()

        val readMessage = message.addReadReceipt(readerId, readTime)

        assertEquals(MessageStatus.READ, readMessage.status)
        assertEquals(1, readMessage.readReceipts.size)

        val receipt = readMessage.readReceipts.first()
        assertEquals(message.id, receipt.messageId)
        assertEquals(readerId, receipt.userId)
        assertEquals(readTime, receipt.readAt)
    }

    @Test
    fun `addReadReceipt accumulates multiple receipts`() {
        val message = Message.create(chatId, senderId, textContent)
        val reader1 = UserId.generate()
        val reader2 = UserId.generate()
        val readTime1 = Instant.now()
        val readTime2 = readTime1.plusSeconds(5)

        val readMessage = message
            .addReadReceipt(reader1, readTime1)
            .addReadReceipt(reader2, readTime2)

        assertEquals(2, readMessage.readReceipts.size)
        assertEquals(reader1, readMessage.readReceipts[0].userId)
        assertEquals(reader2, readMessage.readReceipts[1].userId)
    }

    @Test
    fun `create with Media content preserves content type`() {
        val mediaContent = MessageContent.Media(
            mediaType = MediaType.IMAGE,
            url = "https://example.com/image.png",
            fileName = "image.png",
            fileSizeBytes = 1024L,
            caption = "A test image"
        )

        val message = Message.create(chatId, senderId, mediaContent)

        assertEquals(mediaContent, message.content)
        assertTrue(message.content is MessageContent.Media)
        val media = message.content as MessageContent.Media
        assertEquals(MediaType.IMAGE, media.mediaType)
        assertEquals("https://example.com/image.png", media.url)
        assertEquals("image.png", media.fileName)
        assertEquals(1024L, media.fileSizeBytes)
        assertEquals("A test image", media.caption)
    }
}
