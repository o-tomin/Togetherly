package org.togetherly.domain.event

import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.user.UserId
import java.time.Instant

/**
 * Raised when a user leaves or is removed from a chat.
 *
 * @property chatId The chat the user left.
 * @property userId The user who was removed or left voluntarily.
 * @property occurredAt Timestamp of the event.
 */
data class MemberLeftChatEvent(
    val chatId: ChatId,
    val userId: UserId,
    override val occurredAt: Instant = Instant.now()
) : DomainEvent
