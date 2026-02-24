package org.togetherly.domain.event

import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.user.UserId
import java.time.Instant

/**
 * Raised when a user is added to a chat as a new member.
 *
 * @property chatId The chat the user joined.
 * @property userId The user who was added.
 * @property occurredAt Timestamp of the event.
 */
data class MemberJoinedChatEvent(
    val chatId: ChatId,
    val userId: UserId,
    override val occurredAt: Instant = Instant.now()
) : DomainEvent
