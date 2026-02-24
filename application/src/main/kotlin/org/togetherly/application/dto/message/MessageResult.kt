package org.togetherly.application.dto.message

import org.togetherly.domain.model.message.MessageStatus
import java.time.Instant

/**
 * Result containing the full details of a message.
 *
 * @property id the unique identifier of the message
 * @property chatId the ID of the chat this message belongs to
 * @property senderId the ID of the user who sent the message
 * @property contentType the type of content ("TEXT" or "MEDIA")
 * @property textBody the text content, or null for media messages
 * @property mediaType the media type name, or null for text messages
 * @property mediaUrl the media URL, or null for text messages
 * @property fileName the media filename, or null for text messages
 * @property caption the media caption, or null if not provided
 * @property status the current delivery status of the message
 * @property sentAt timestamp when the message was sent
 * @property deliveredAt timestamp when the message was delivered, or null if not yet delivered
 * @property readByCount the number of recipients who have read the message
 */
data class MessageResult(
    val id: String,
    val chatId: String,
    val senderId: String,
    val contentType: String,
    val textBody: String?,
    val mediaType: String?,
    val mediaUrl: String?,
    val fileName: String?,
    val caption: String?,
    val status: MessageStatus,
    val sentAt: Instant,
    val deliveredAt: Instant?,
    val readByCount: Int
)
