package org.togetherly.application.dto.message

/**
 * Command to mark a message as read by a specific user.
 *
 * @property messageId the ID of the message to mark as read
 * @property userId the ID of the user who read the message
 */
data class MarkReadCommand(
    val messageId: String,
    val userId: String
)
