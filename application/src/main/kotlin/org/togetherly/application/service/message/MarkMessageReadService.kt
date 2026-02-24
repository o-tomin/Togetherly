package org.togetherly.application.service.message

import org.togetherly.application.dto.message.MarkReadCommand
import org.togetherly.application.port.inbound.message.MarkMessageReadUseCase
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.MessageReadEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.message.ReadReceipt
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.MessageRepository
import org.togetherly.domain.port.outbound.ReadReceiptRepository
import org.springframework.stereotype.Service
import java.time.Instant

/**
 * Service implementation of [MarkMessageReadUseCase].
 *
 * Records a read receipt for a message, skipping if the user has already read it,
 * and publishes a read event.
 */
@Service
class MarkMessageReadService(
    private val messageRepository: MessageRepository,
    private val readReceiptRepository: ReadReceiptRepository,
    private val eventPublisher: EventPublisherPort
) : MarkMessageReadUseCase {

    /**
     * Records a read receipt for the specified message. No-op if the user has already read it.
     *
     * @param command the read receipt details
     * @throws DomainException.MessageNotFoundException if the message does not exist
     */
    override suspend fun execute(command: MarkReadCommand) {
        val messageId = MessageId.from(command.messageId)
        val userId = UserId.from(command.userId)

        val message = messageRepository.findById(messageId)
            ?: throw DomainException.MessageNotFoundException(command.messageId)

        val existingReceipt = readReceiptRepository.findByMessageIdAndUserId(messageId, userId)
        if (existingReceipt != null) return

        val now = Instant.now()
        val updated = message.addReadReceipt(userId, now)
        messageRepository.save(updated)

        readReceiptRepository.save(ReadReceipt(messageId, userId, now))

        eventPublisher.publish(MessageReadEvent(messageId, userId))
    }
}
