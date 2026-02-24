package org.togetherly.application.service.message

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.togetherly.application.dto.message.MarkReadCommand
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.DomainEvent
import org.togetherly.domain.event.MessageReadEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.message.Message
import org.togetherly.domain.model.message.MessageContent
import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.message.MessageStatus
import org.togetherly.domain.model.message.ReadReceipt
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.MessageRepository
import org.togetherly.domain.port.outbound.ReadReceiptRepository
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class MarkMessageReadServiceTest {

    private val messageRepository: MessageRepository = mockk()
    private val readReceiptRepository: ReadReceiptRepository = mockk()
    private val eventPublisher: EventPublisherPort = mockk(relaxed = true)
    private val service = MarkMessageReadService(messageRepository, readReceiptRepository, eventPublisher)

    private fun createMessage(messageId: MessageId, chatId: ChatId, senderId: UserId): Message = Message(
        id = messageId,
        chatId = chatId,
        senderId = senderId,
        content = MessageContent.Text("Hello"),
        status = MessageStatus.DELIVERED,
        sentAt = Instant.now(),
        deliveredAt = Instant.now(),
        readReceipts = emptyList()
    )

    @Test
    fun `should save read receipt and publish MessageReadEvent`() = runTest {
        // given
        val messageId = MessageId.generate()
        val chatId = ChatId.generate()
        val senderId = UserId.generate()
        val readerId = UserId.generate()
        val message = createMessage(messageId, chatId, senderId)

        val command = MarkReadCommand(
            messageId = messageId.value.toString(),
            userId = readerId.value.toString()
        )

        coEvery { messageRepository.findById(messageId) } returns message
        coEvery { readReceiptRepository.findByMessageIdAndUserId(messageId, readerId) } returns null

        val savedMessageSlot = slot<Message>()
        coEvery { messageRepository.save(capture(savedMessageSlot)) } answers { savedMessageSlot.captured }

        val savedReceiptSlot = slot<ReadReceipt>()
        coEvery { readReceiptRepository.save(capture(savedReceiptSlot)) } answers { savedReceiptSlot.captured }

        val eventSlot = slot<DomainEvent>()
        coEvery { eventPublisher.publish(capture(eventSlot)) } returns Unit

        // when
        service.execute(command)

        // then
        val savedMessage = savedMessageSlot.captured
        assertEquals(MessageStatus.READ, savedMessage.status)
        assertEquals(1, savedMessage.readReceipts.size)
        assertEquals(readerId, savedMessage.readReceipts[0].userId)

        val savedReceipt = savedReceiptSlot.captured
        assertEquals(messageId, savedReceipt.messageId)
        assertEquals(readerId, savedReceipt.userId)

        val event = eventSlot.captured
        assertIs<MessageReadEvent>(event)
        assertEquals(messageId, event.messageId)
        assertEquals(readerId, event.readerId)
    }

    @Test
    fun `should skip if user has already read the message`() = runTest {
        // given
        val messageId = MessageId.generate()
        val chatId = ChatId.generate()
        val senderId = UserId.generate()
        val readerId = UserId.generate()
        val message = createMessage(messageId, chatId, senderId)

        val existingReceipt = ReadReceipt(messageId, readerId, Instant.now())

        val command = MarkReadCommand(
            messageId = messageId.value.toString(),
            userId = readerId.value.toString()
        )

        coEvery { messageRepository.findById(messageId) } returns message
        coEvery { readReceiptRepository.findByMessageIdAndUserId(messageId, readerId) } returns existingReceipt

        // when
        service.execute(command)

        // then - no save, no event published
        coVerify(exactly = 0) { messageRepository.save(any()) }
        coVerify(exactly = 0) { readReceiptRepository.save(any()) }
        coVerify(exactly = 0) { eventPublisher.publish(any()) }
    }

    @Test
    fun `should throw MessageNotFoundException when message does not exist`() = runTest {
        // given
        val messageId = MessageId.generate()
        val command = MarkReadCommand(
            messageId = messageId.value.toString(),
            userId = UserId.generate().value.toString()
        )

        coEvery { messageRepository.findById(messageId) } returns null

        // when / then
        assertFailsWith<DomainException.MessageNotFoundException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { readReceiptRepository.findByMessageIdAndUserId(any(), any()) }
        coVerify(exactly = 0) { messageRepository.save(any()) }
        coVerify(exactly = 0) { eventPublisher.publish(any()) }
    }
}
