package org.togetherly.application.service.message

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.togetherly.application.dto.message.MarkDeliveredCommand
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.DomainEvent
import org.togetherly.domain.event.MessageDeliveredEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.message.Message
import org.togetherly.domain.model.message.MessageContent
import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.message.MessageStatus
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.MessageRepository
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotNull

class MarkMessageDeliveredServiceTest {

    private val messageRepository: MessageRepository = mockk()
    private val eventPublisher: EventPublisherPort = mockk(relaxed = true)
    private val service = MarkMessageDeliveredService(messageRepository, eventPublisher)

    private fun createMessage(messageId: MessageId, chatId: ChatId, senderId: UserId): Message = Message(
        id = messageId,
        chatId = chatId,
        senderId = senderId,
        content = MessageContent.Text("Hello"),
        status = MessageStatus.SENT,
        sentAt = Instant.now(),
        deliveredAt = null,
        readReceipts = emptyList()
    )

    @Test
    fun `should mark message as delivered and publish MessageDeliveredEvent`() = runTest {
        // given
        val messageId = MessageId.generate()
        val chatId = ChatId.generate()
        val senderId = UserId.generate()
        val recipientId = UserId.generate()
        val message = createMessage(messageId, chatId, senderId)

        val command = MarkDeliveredCommand(
            messageId = messageId.value.toString(),
            userId = recipientId.value.toString()
        )

        coEvery { messageRepository.findById(messageId) } returns message

        val savedMessageSlot = slot<Message>()
        coEvery { messageRepository.save(capture(savedMessageSlot)) } answers { savedMessageSlot.captured }

        val eventSlot = slot<DomainEvent>()
        coEvery { eventPublisher.publish(capture(eventSlot)) } returns Unit

        // when
        service.execute(command)

        // then
        val savedMessage = savedMessageSlot.captured
        assertEquals(MessageStatus.DELIVERED, savedMessage.status)
        assertNotNull(savedMessage.deliveredAt)

        val event = eventSlot.captured
        assertIs<MessageDeliveredEvent>(event)
        assertEquals(messageId, event.messageId)
        assertEquals(recipientId, event.recipientId)

        coVerify { messageRepository.save(any()) }
        coVerify { eventPublisher.publish(any()) }
    }

    @Test
    fun `should throw MessageNotFoundException when message does not exist`() = runTest {
        // given
        val messageId = MessageId.generate()
        val command = MarkDeliveredCommand(
            messageId = messageId.value.toString(),
            userId = UserId.generate().value.toString()
        )

        coEvery { messageRepository.findById(messageId) } returns null

        // when / then
        assertFailsWith<DomainException.MessageNotFoundException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { messageRepository.save(any()) }
        coVerify(exactly = 0) { eventPublisher.publish(any()) }
    }
}
