package org.togetherly.domain.event

import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.user.UserId
import java.time.Instant

data class MemberLeftChatEvent(
    val chatId: ChatId,
    val userId: UserId,
    override val occurredAt: Instant = Instant.now()
) : DomainEvent
