package org.togetherly.presentation.websocket.controller

import kotlinx.coroutines.runBlocking
import org.togetherly.application.dto.message.MarkDeliveredCommand
import org.togetherly.application.dto.message.MarkReadCommand
import org.togetherly.application.dto.message.SendMessageCommand
import org.togetherly.application.port.inbound.message.MarkMessageDeliveredUseCase
import org.togetherly.application.port.inbound.message.MarkMessageReadUseCase
import org.togetherly.application.port.inbound.message.SendMessageUseCase
import org.togetherly.presentation.websocket.dto.WebSocketMessagePayload
import org.springframework.messaging.handler.annotation.DestinationVariable
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.stereotype.Controller
import java.security.Principal

/**
 * WebSocket controller for real-time message operations including sending messages
 * and updating delivery/read status via STOMP message mapping.
 */
@Controller
class MessageWebSocketController(
    private val sendMessage: SendMessageUseCase,
    private val markDelivered: MarkMessageDeliveredUseCase,
    private val markRead: MarkMessageReadUseCase
) {
    /**
     * Handles an incoming message sent over WebSocket to a specific chat.
     *
     * Destination: `/chat/{chatId}/send`
     *
     * @param chatId the target chat identifier
     * @param payload the message content payload
     * @param principal the authenticated WebSocket user
     */
    @MessageMapping("/chat/{chatId}/send")
    fun handleSendMessage(
        @DestinationVariable chatId: String,
        @Payload payload: WebSocketMessagePayload,
        principal: Principal
    ) = runBlocking {
        sendMessage.execute(
            SendMessageCommand(
                chatId = chatId,
                senderId = principal.name,
                textBody = payload.textBody,
                mediaUrl = payload.mediaUrl,
                mediaType = payload.mediaType,
                fileName = payload.fileName,
                fileSizeBytes = payload.fileSizeBytes,
                caption = payload.caption
            )
        )
    }

    /**
     * Marks a message as delivered to the connected user.
     *
     * Destination: `/message/{messageId}/delivered`
     *
     * @param messageId the identifier of the delivered message
     * @param principal the authenticated WebSocket user
     */
    @MessageMapping("/message/{messageId}/delivered")
    fun handleDelivered(
        @DestinationVariable messageId: String,
        principal: Principal
    ) = runBlocking {
        markDelivered.execute(MarkDeliveredCommand(messageId, principal.name))
    }

    /**
     * Marks a message as read by the connected user.
     *
     * Destination: `/message/{messageId}/read`
     *
     * @param messageId the identifier of the read message
     * @param principal the authenticated WebSocket user
     */
    @MessageMapping("/message/{messageId}/read")
    fun handleRead(
        @DestinationVariable messageId: String,
        principal: Principal
    ) = runBlocking {
        markRead.execute(MarkReadCommand(messageId, principal.name))
    }
}
