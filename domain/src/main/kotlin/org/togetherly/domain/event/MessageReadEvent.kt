package org.togetherly.domain.event

import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.user.UserId
import java.time.Instant

/**
 * Raised when a recipient has read a message.
 *
 * @property messageId identifier of the message that was read
 * @property readerId identifier of the user who read the message
 * @property occurredAt timestamp when the event occurred
 */
data class MessageReadEvent(
    val messageId: MessageId,
    val readerId: UserId,
    override val occurredAt: Instant = Instant.now()
) : DomainEvent
