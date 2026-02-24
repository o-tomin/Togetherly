package org.togetherly.presentation.websocket.dto

data class WebSocketMessagePayload(
    val textBody: String? = null,
    val mediaUrl: String? = null,
    val mediaType: String? = null,
    val fileName: String? = null,
    val fileSizeBytes: Long? = null,
    val caption: String? = null
)
