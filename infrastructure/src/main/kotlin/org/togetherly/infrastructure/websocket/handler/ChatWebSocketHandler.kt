package org.togetherly.infrastructure.websocket.handler

import org.togetherly.domain.event.MessageDeliveredEvent
import org.togetherly.domain.event.MessageReadEvent
import org.togetherly.domain.event.MessageSentEvent
import org.springframework.context.event.EventListener
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Component

/**
 * Listens for chat-related domain events and broadcasts them to WebSocket subscribers.
 *
 * Converts [MessageSentEvent], [MessageDeliveredEvent], and [MessageReadEvent] into
 * STOMP messages sent to topic destinations so connected clients receive real-time updates.
 */
@Component
class ChatWebSocketHandler(
    private val messagingTemplate: SimpMessagingTemplate
) {
    /**
     * Handles a [MessageSentEvent] by broadcasting a notification to
     * `/topic/chat/{chatId}/messages` with the message and sender IDs.
     */
    @EventListener
    fun handleMessageSent(event: MessageSentEvent) {
        messagingTemplate.convertAndSend(
            "/topic/chat/${event.chatId.value}/messages",
            mapOf("messageId" to event.messageId.value.toString(), "senderId" to event.senderId.value.toString())
        )
    }

    /**
     * Handles a [MessageDeliveredEvent] by broadcasting a delivery status update to
     * `/topic/message/{messageId}/status`.
     */
    @EventListener
    fun handleMessageDelivered(event: MessageDeliveredEvent) {
        messagingTemplate.convertAndSend(
            "/topic/message/${event.messageId.value}/status",
            mapOf("status" to "DELIVERED", "recipientId" to event.recipientId.value.toString())
        )
    }

    /**
     * Handles a [MessageReadEvent] by broadcasting a read status update to
     * `/topic/message/{messageId}/status`.
     */
    @EventListener
    fun handleMessageRead(event: MessageReadEvent) {
        messagingTemplate.convertAndSend(
            "/topic/message/${event.messageId.value}/status",
            mapOf("status" to "READ", "readerId" to event.readerId.value.toString())
        )
    }
}
