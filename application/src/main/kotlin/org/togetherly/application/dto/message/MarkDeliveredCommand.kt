package org.togetherly.application.dto.message

/**
 * Command to mark a message as delivered to a specific user.
 *
 * @property messageId the ID of the message to mark as delivered
 * @property userId the ID of the user who received the message
 */
data class MarkDeliveredCommand(
    val messageId: String,
    val userId: String
)
