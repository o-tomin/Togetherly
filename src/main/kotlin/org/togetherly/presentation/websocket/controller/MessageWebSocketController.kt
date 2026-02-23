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

@Controller
class MessageWebSocketController(
    private val sendMessage: SendMessageUseCase,
    private val markDelivered: MarkMessageDeliveredUseCase,
    private val markRead: MarkMessageReadUseCase
) {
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

    @MessageMapping("/message/{messageId}/delivered")
    fun handleDelivered(
        @DestinationVariable messageId: String,
        principal: Principal
    ) = runBlocking {
        markDelivered.execute(MarkDeliveredCommand(messageId, principal.name))
    }

    @MessageMapping("/message/{messageId}/read")
    fun handleRead(
        @DestinationVariable messageId: String,
        principal: Principal
    ) = runBlocking {
        markRead.execute(MarkReadCommand(messageId, principal.name))
    }
}
