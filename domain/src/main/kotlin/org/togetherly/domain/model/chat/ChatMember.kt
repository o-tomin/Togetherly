package org.togetherly.domain.model.chat

import org.togetherly.domain.model.user.UserId
import java.time.Instant

/**
 * Represents a user's membership in a specific chat, including their role and join timestamp.
 *
 * This is a value object that links a [User][org.togetherly.domain.model.user.User] to a
 * [Chat] with a particular [MemberRole].
 *
 * @property userId The member's user identifier.
 * @property chatId The chat this membership belongs to.
 * @property role The member's permission level within the chat.
 * @property joinedAt Timestamp when the user joined the chat.
 */
data class ChatMember(
    val userId: UserId,
    val chatId: ChatId,
    val role: MemberRole,
    val joinedAt: Instant
)
