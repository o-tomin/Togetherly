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

@Service
class MarkMessageDeliveredService(
    private val messageRepository: MessageRepository,
    private val eventPublisher: EventPublisherPort
) : MarkMessageDeliveredUseCase {

    override suspend fun execute(command: MarkDeliveredCommand) {
        val messageId = MessageId.from(command.messageId)
        val message = messageRepository.findById(messageId)
            ?: throw DomainException.MessageNotFoundException(command.messageId)

        val updated = message.markDelivered(Instant.now())
        messageRepository.save(updated)

        eventPublisher.publish(MessageDeliveredEvent(messageId, UserId.from(command.userId)))
    }
}
