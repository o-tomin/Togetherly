package org.togetherly.presentation.rest.dto.response

/**
 * Response DTO representing a single chat message.
 *
 * @property id unique message identifier
 * @property chatId identifier of the chat this message belongs to
 * @property senderId identifier of the user who sent the message
 * @property contentType the type of content (e.g., TEXT, MEDIA, MIXED)
 * @property textBody the text content, or null if the message is media-only
 * @property mediaType MIME type of the attached media, or null
 * @property mediaUrl URL to the attached media, or null
 * @property fileName original file name of the attachment, or null
 * @property caption caption for a media attachment, or null
 * @property status delivery status of the message (e.g., SENT, DELIVERED, READ)
 * @property sentAt ISO-8601 timestamp of when the message was sent
 * @property deliveredAt ISO-8601 timestamp of when the message was delivered, or null
 * @property readByCount number of recipients who have read the message
 */
data class MessageResponse(
    val id: String,
    val chatId: String,
    val senderId: String,
    val contentType: String,
    val textBody: String?,
    val mediaType: String?,
    val mediaUrl: String?,
    val fileName: String?,
    val caption: String?,
    val status: String,
    val sentAt: String,
    val deliveredAt: String?,
    val readByCount: Int
)
