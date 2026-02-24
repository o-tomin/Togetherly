package org.togetherly.domain.model.chat

import org.togetherly.domain.model.user.UserId
import java.time.Instant

data class ChatMember(
    val userId: UserId,
    val chatId: ChatId,
    val role: MemberRole,
    val joinedAt: Instant
)
