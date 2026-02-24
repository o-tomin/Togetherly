package org.togetherly.presentation.websocket.dto

/**
 * Payload received over WebSocket when a client sends a message.
 * At least one of [textBody] or [mediaUrl] should be provided.
 *
 * @property textBody the text content of the message
 * @property mediaUrl URL pointing to an attached media file
 * @property mediaType MIME type of the media attachment (e.g., "image/png")
 * @property fileName original file name of the attachment
 * @property fileSizeBytes size of the attached file in bytes
 * @property caption optional caption for media attachments
 */
data class WebSocketMessagePayload(
    val textBody: String? = null,
    val mediaUrl: String? = null,
    val mediaType: String? = null,
    val fileName: String? = null,
    val fileSizeBytes: Long? = null,
    val caption: String? = null
)
