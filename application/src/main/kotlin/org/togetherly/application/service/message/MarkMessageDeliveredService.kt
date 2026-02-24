package org.togetherly.application.service.message

import org.togetherly.application.dto.message.MarkDeliveredCommand
import org.togetherly.application.port.inbound.message.MarkMessageDeliveredUseCase
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.MessageDeliveredEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.MessageRepository
import org.springframework.stereotype.Service
import java.time.Instant

/**
 * Service implementation of [MarkMessageDeliveredUseCase].
 *
 * Marks a message as delivered and publishes a delivery event.
 */
@Service
class MarkMessageDeliveredService(
    private val messageRepository: MessageRepository,
    private val eventPublisher: EventPublisherPort
) : MarkMessageDeliveredUseCase {

    /**
     * Marks the specified message as delivered to a user.
     *
     * @param command the delivery details
     * @throws DomainException.MessageNotFoundException if the message does not exist
     */
    override suspend fun execute(command: MarkDeliveredCommand) {
        val messageId = MessageId.from(command.messageId)
        val message = messageRepository.findById(messageId)
            ?: throw DomainException.MessageNotFoundException(command.messageId)

        val updated = message.markDelivered(Instant.now())
        messageRepository.save(updated)

        eventPublisher.publish(MessageDeliveredEvent(messageId, UserId.from(command.userId)))
    }
}
