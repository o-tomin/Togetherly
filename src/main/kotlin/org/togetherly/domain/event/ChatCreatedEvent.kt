package org.togetherly.domain.event

import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.chat.ChatType
import org.togetherly.domain.model.user.UserId
import java.time.Instant

data class ChatCreatedEvent(
    val chatId: ChatId,
    val chatType: ChatType,
    val createdBy: UserId,
    override val occurredAt: Instant = Instant.now()
) : DomainEvent
