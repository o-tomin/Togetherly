package org.togetherly.presentation.rest.dto.request

data class SendMessageRequest(
    val textBody: String? = null,
    val mediaUrl: String? = null,
    val mediaType: String? = null,
    val fileName: String? = null,
    val fileSizeBytes: Long? = null,
    val caption: String? = null
)
