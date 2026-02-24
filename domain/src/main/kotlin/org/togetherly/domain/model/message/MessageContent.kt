package org.togetherly.domain.model.message

/**
 * Sealed hierarchy representing the different types of content a message can carry.
 *
 * Each subtype encapsulates the data specific to that content kind, enabling exhaustive
 * handling via `when` expressions without a default branch.
 */
sealed class MessageContent {
    /**
     * A plain-text message.
     *
     * @property body The text content of the message.
     */
    data class Text(val body: String) : MessageContent()

    /**
     * A media attachment (image, video, audio, or document).
     *
     * @property mediaType The category of media.
     * @property url Storage URL where the media file is located.
     * @property fileName Original name of the uploaded file.
     * @property fileSizeBytes Size of the file in bytes.
     * @property caption Optional text description accompanying the media.
     */
    data class Media(
        val mediaType: MediaType,
        val url: String,
        val fileName: String,
        val fileSizeBytes: Long,
        val caption: String?
    ) : MessageContent()
}
