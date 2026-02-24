package org.togetherly.domain.event

import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.chat.ChatType
import org.togetherly.domain.model.user.UserId
import java.time.Instant

/**
 * Raised when a new chat (direct or group) is created.
 *
 * @property chatId The identifier of the newly created chat.
 * @property chatType Whether the chat is direct or group.
 * @property createdBy The user who created the chat.
 * @property occurredAt Timestamp of the event.
 */
data class ChatCreatedEvent(
    val chatId: ChatId,
    val chatType: ChatType,
    val createdBy: UserId,
    override val occurredAt: Instant = Instant.now()
) : DomainEvent
