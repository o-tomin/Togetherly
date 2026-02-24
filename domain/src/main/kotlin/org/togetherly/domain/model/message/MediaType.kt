package org.togetherly.domain.model.message

/**
 * Categorizes the types of media files that can be attached to a message.
 */
enum class MediaType {
    /** Still image formats (e.g., JPEG, PNG, WebP). */
    IMAGE,

    /** Video formats (e.g., MP4, WebM). */
    VIDEO,

    /** Audio formats (e.g., MP3, OGG, voice notes). */
    AUDIO,

    /** General file attachments (e.g., PDF, DOCX, ZIP). */
    DOCUMENT
}
