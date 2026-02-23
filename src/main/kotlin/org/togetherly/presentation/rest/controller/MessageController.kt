package org.togetherly.presentation.rest.controller

import jakarta.validation.Valid
import kotlinx.coroutines.runBlocking
import org.togetherly.application.dto.message.MarkDeliveredCommand
import org.togetherly.application.dto.message.MarkReadCommand
import org.togetherly.application.dto.message.SendMessageCommand
import org.togetherly.application.port.inbound.message.GetChatMessagesUseCase
import org.togetherly.application.port.inbound.message.MarkMessageDeliveredUseCase
import org.togetherly.application.port.inbound.message.MarkMessageReadUseCase
import org.togetherly.application.port.inbound.message.SendMessageUseCase
import org.togetherly.presentation.rest.dto.request.SendMessageRequest
import org.togetherly.presentation.rest.dto.response.MessageResponse
import org.togetherly.presentation.rest.mapper.MessageApiMapper.toResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/chats/{chatId}/messages")
class MessageController(
    private val sendMessage: SendMessageUseCase,
    private val getChatMessages: GetChatMessagesUseCase,
    private val markDelivered: MarkMessageDeliveredUseCase,
    private val markRead: MarkMessageReadUseCase
) {
    @PostMapping
    fun send(
        @PathVariable chatId: String,
        @Valid @RequestBody request: SendMessageRequest,
        auth: Authentication
    ): ResponseEntity<MessageResponse> = runBlocking {
        val result = sendMessage.execute(
            SendMessageCommand(
                chatId = chatId,
                senderId = auth.name,
                textBody = request.textBody,
                mediaUrl = request.mediaUrl,
                mediaType = request.mediaType,
                fileName = request.fileName,
                fileSizeBytes = request.fileSizeBytes,
                caption = request.caption
            )
        )
        ResponseEntity.status(HttpStatus.CREATED).body(result.toResponse())
    }

    @GetMapping
    fun list(
        @PathVariable chatId: String,
        @RequestParam(defaultValue = "50") limit: Int,
        @RequestParam(required = false) before: String?,
        auth: Authentication
    ): ResponseEntity<List<MessageResponse>> = runBlocking {
        val results = getChatMessages.execute(chatId, auth.name, limit, before)
        ResponseEntity.ok(results.map { it.toResponse() })
    }

    @PatchMapping("/{messageId}/delivered")
    fun markAsDelivered(
        @PathVariable messageId: String,
        auth: Authentication
    ): ResponseEntity<Void> = runBlocking {
        markDelivered.execute(MarkDeliveredCommand(messageId, auth.name))
        ResponseEntity.noContent().build()
    }

    @PatchMapping("/{messageId}/read")
    fun markAsRead(
        @PathVariable messageId: String,
        auth: Authentication
    ): ResponseEntity<Void> = runBlocking {
        markRead.execute(MarkReadCommand(messageId, auth.name))
        ResponseEntity.noContent().build()
    }
}
