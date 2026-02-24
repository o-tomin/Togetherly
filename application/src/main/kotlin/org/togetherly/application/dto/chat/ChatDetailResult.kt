package org.togetherly.application.dto.chat

import org.togetherly.domain.model.chat.ChatType
import org.togetherly.domain.model.chat.MemberRole
import java.time.Instant

/**
 * Result containing detailed information about a chat, including its full member list.
 *
 * @property id the unique identifier of the chat
 * @property type the chat type (DIRECT or GROUP)
 * @property name the chat name, or null for direct chats
 * @property avatarUrl URL to the chat's avatar image, or null if not set
 * @property members the list of chat members with their roles and join timestamps
 * @property createdAt timestamp when the chat was created
 */
data class ChatDetailResult(
    val id: String,
    val type: ChatType,
    val name: String?,
    val avatarUrl: String?,
    val members: List<ChatMemberResult>,
    val createdAt: Instant
)

/**
 * Result containing information about a single chat member.
 *
 * @property userId the unique identifier of the member
 * @property displayName the member's display name
 * @property role the member's role within the chat (e.g., OWNER, MEMBER)
 * @property joinedAt timestamp when the member joined the chat
 */
data class ChatMemberResult(
    val userId: String,
    val displayName: String,
    val role: MemberRole,
    val joinedAt: Instant
)
