package org.togetherly.domain.model.message

sealed class MessageContent {
    data class Text(val body: String) : MessageContent()

    data class Media(
        val mediaType: MediaType,
        val url: String,
        val fileName: String,
        val fileSizeBytes: Long,
        val caption: String?
    ) : MessageContent()
}
