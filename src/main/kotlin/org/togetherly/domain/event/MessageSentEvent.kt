package org.togetherly.domain.event

import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.user.UserId
import java.time.Instant

data class MessageSentEvent(
    val messageId: MessageId,
    val chatId: ChatId,
    val senderId: UserId,
    override val occurredAt: Instant = Instant.now()
) : DomainEvent
