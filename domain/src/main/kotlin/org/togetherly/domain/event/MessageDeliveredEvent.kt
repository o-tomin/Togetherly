package org.togetherly.domain.event

import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.user.UserId
import java.time.Instant

/**
 * Raised when a message has been delivered to a recipient's device.
 *
 * @property messageId The identifier of the delivered message.
 * @property recipientId The user who received the message.
 * @property occurredAt Timestamp of the event.
 */
data class MessageDeliveredEvent(
    val messageId: MessageId,
    val recipientId: UserId,
    override val occurredAt: Instant = Instant.now()
) : DomainEvent
