package org.togetherly.domain.event

import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.user.UserId
import java.time.Instant

data class MessageDeliveredEvent(
    val messageId: MessageId,
    val recipientId: UserId,
    override val occurredAt: Instant = Instant.now()
) : DomainEvent
