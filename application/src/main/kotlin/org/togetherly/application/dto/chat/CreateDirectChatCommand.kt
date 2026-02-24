package org.togetherly.application.dto.chat

/**
 * Command to create a direct (one-on-one) chat between two users.
 *
 * @property requesterId the ID of the user initiating the chat
 * @property otherUserId the ID of the other participant
 */
data class CreateDirectChatCommand(
    val requesterId: String,
    val otherUserId: String
)
