package org.togetherly.application.dto.chat

import org.togetherly.domain.model.chat.ChatType
import java.time.Instant

/**
 * Result containing summary information about a chat.
 *
 * @property id the unique identifier of the chat
 * @property type the chat type (DIRECT or GROUP)
 * @property name the chat name, or null for direct chats
 * @property avatarUrl URL to the chat's avatar image, or null if not set
 * @property memberCount the total number of members in the chat
 * @property createdAt timestamp when the chat was created
 */
data class ChatResult(
    val id: String,
    val type: ChatType,
    val name: String?,
    val avatarUrl: String?,
    val memberCount: Int,
    val createdAt: Instant
)
