package org.togetherly.presentation.rest.dto.response

/**
 * Response DTO representing detailed chat information, including its full member list.
 *
 * @property id unique chat identifier
 * @property type the chat type (e.g., DIRECT, GROUP)
 * @property name display name of the chat, or null for direct chats
 * @property avatarUrl URL to the chat's avatar image, or null if not set
 * @property members list of all chat members with their roles
 * @property createdAt ISO-8601 timestamp of when the chat was created
 */
data class ChatDetailResponse(
    val id: String,
    val type: String,
    val name: String?,
    val avatarUrl: String?,
    val members: List<ChatMemberResponse>,
    val createdAt: String
)

/**
 * Response DTO representing a single member within a chat.
 *
 * @property userId unique identifier of the member
 * @property displayName the member's display name
 * @property role the member's role in the chat (e.g., OWNER, MEMBER)
 * @property joinedAt ISO-8601 timestamp of when the member joined the chat
 */
data class ChatMemberResponse(
    val userId: String,
    val displayName: String,
    val role: String,
    val joinedAt: String
)
