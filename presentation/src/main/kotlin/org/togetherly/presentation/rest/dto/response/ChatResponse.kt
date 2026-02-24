package org.togetherly.presentation.rest.dto.response

/**
 * Response DTO representing a chat summary.
 *
 * @property id unique chat identifier
 * @property type the chat type (e.g., DIRECT, GROUP)
 * @property name display name of the chat, or null for direct chats
 * @property avatarUrl URL to the chat's avatar image, or null if not set
 * @property memberCount total number of members in the chat
 * @property createdAt ISO-8601 timestamp of when the chat was created
 */
data class ChatResponse(
    val id: String,
    val type: String,
    val name: String?,
    val avatarUrl: String?,
    val memberCount: Int,
    val createdAt: String
)
