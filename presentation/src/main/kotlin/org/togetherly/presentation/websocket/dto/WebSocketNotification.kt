package org.togetherly.presentation.websocket.dto

/**
 * Generic wrapper for outbound WebSocket notifications pushed to clients.
 *
 * @property type the notification type identifier (e.g., "NEW_MESSAGE", "PRESENCE_UPDATE")
 * @property payload a map of key-value pairs carrying the notification data
 */
data class WebSocketNotification(
    val type: String,
    val payload: Map<String, Any?>
)
