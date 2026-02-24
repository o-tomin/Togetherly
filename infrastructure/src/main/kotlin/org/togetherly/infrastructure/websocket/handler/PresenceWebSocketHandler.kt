package org.togetherly.infrastructure.websocket.handler

import org.togetherly.domain.event.UserStatusChangedEvent
import org.springframework.context.event.EventListener
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Component

/**
 * Listens for user presence domain events and broadcasts them to WebSocket subscribers.
 *
 * Converts [UserStatusChangedEvent] into STOMP messages sent to `/topic/presence/{userId}`
 * so connected clients can display real-time online/offline status changes.
 */
@Component
class PresenceWebSocketHandler(
    private val messagingTemplate: SimpMessagingTemplate
) {
    /**
     * Handles a [UserStatusChangedEvent] by broadcasting the new status to
     * `/topic/presence/{userId}`.
     */
    @EventListener
    fun handleUserStatusChanged(event: UserStatusChangedEvent) {
        messagingTemplate.convertAndSend(
            "/topic/presence/${event.userId.value}",
            mapOf("userId" to event.userId.value.toString(), "status" to event.newStatus.name)
        )
    }
}
