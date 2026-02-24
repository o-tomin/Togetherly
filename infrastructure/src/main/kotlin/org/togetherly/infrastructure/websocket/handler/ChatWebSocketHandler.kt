package org.togetherly.infrastructure.websocket.handler

import org.togetherly.domain.event.MessageDeliveredEvent
import org.togetherly.domain.event.MessageReadEvent
import org.togetherly.domain.event.MessageSentEvent
import org.springframework.context.event.EventListener
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Component

@Component
class ChatWebSocketHandler(
    private val messagingTemplate: SimpMessagingTemplate
) {
    @EventListener
    fun handleMessageSent(event: MessageSentEvent) {
        messagingTemplate.convertAndSend(
            "/topic/chat/${event.chatId.value}/messages",
            mapOf("messageId" to event.messageId.value.toString(), "senderId" to event.senderId.value.toString())
        )
    }

    @EventListener
    fun handleMessageDelivered(event: MessageDeliveredEvent) {
        messagingTemplate.convertAndSend(
            "/topic/message/${event.messageId.value}/status",
            mapOf("status" to "DELIVERED", "recipientId" to event.recipientId.value.toString())
        )
    }

    @EventListener
    fun handleMessageRead(event: MessageReadEvent) {
        messagingTemplate.convertAndSend(
            "/topic/message/${event.messageId.value}/status",
            mapOf("status" to "READ", "readerId" to event.readerId.value.toString())
        )
    }
}
