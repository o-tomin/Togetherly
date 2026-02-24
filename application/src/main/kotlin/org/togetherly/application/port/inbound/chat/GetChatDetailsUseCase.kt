package org.togetherly.application.port.inbound.chat

import org.togetherly.application.dto.chat.ChatDetailResult

interface GetChatDetailsUseCase {
    suspend fun execute(chatId: String, requesterId: String): ChatDetailResult
}
