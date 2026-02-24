package org.togetherly.domain.event

import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.user.UserId
import java.time.Instant

/**
 * Raised when a new message is sent in a chat.
 *
 * @property messageId The identifier of the sent message.
 * @property chatId The chat the message was sent in.
 * @property senderId The user who sent the message.
 * @property occurredAt Timestamp of the event.
 */
data class MessageSentEvent(
    val messageId: MessageId,
    val chatId: ChatId,
    val senderId: UserId,
    override val occurredAt: Instant = Instant.now()
) : DomainEvent
