package org.togetherly.infrastructure.websocket.handler

import org.togetherly.domain.event.UserStatusChangedEvent
import org.springframework.context.event.EventListener
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Component

@Component
class PresenceWebSocketHandler(
    private val messagingTemplate: SimpMessagingTemplate
) {
    @EventListener
    fun handleUserStatusChanged(event: UserStatusChangedEvent) {
        messagingTemplate.convertAndSend(
            "/topic/presence/${event.userId.value}",
            mapOf("userId" to event.userId.value.toString(), "status" to event.newStatus.name)
        )
    }
}
