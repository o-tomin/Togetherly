package org.togetherly.application.dto.message

/**
 * Command to send a message to a chat. Either [textBody] or media fields
 * ([mediaUrl] and [mediaType]) must be provided.
 *
 * @property chatId the ID of the chat to send the message to
 * @property senderId the ID of the user sending the message
 * @property textBody the text content of the message, or null for media-only messages
 * @property mediaUrl URL of the attached media, or null for text-only messages
 * @property mediaType the MIME type of the attached media (e.g., IMAGE, VIDEO)
 * @property fileName the original filename of the attached media
 * @property fileSizeBytes the size of the attached media in bytes
 * @property caption an optional caption for media messages
 */
data class SendMessageCommand(
    val chatId: String,
    val senderId: String,
    val textBody: String?,
    val mediaUrl: String?,
    val mediaType: String?,
    val fileName: String?,
    val fileSizeBytes: Long?,
    val caption: String?
)
