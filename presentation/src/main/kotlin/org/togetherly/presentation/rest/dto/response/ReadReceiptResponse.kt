package org.togetherly.presentation.rest.dto.response

/**
 * Response DTO representing a read receipt for a message.
 *
 * @property messageId the identifier of the message that was read
 * @property userId the identifier of the user who read the message
 * @property readAt ISO-8601 timestamp of when the message was read
 */
data class ReadReceiptResponse(
    val messageId: String,
    val userId: String,
    val readAt: String
)
