package org.togetherly.presentation.websocket.dto

data class WebSocketNotification(
    val type: String,
    val payload: Map<String, Any?>
)
