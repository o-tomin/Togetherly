package org.togetherly.application.port.inbound.chat

import org.togetherly.application.dto.chat.ChatResult

interface GetUserChatsUseCase {
    suspend fun execute(userId: String): List<ChatResult>
}
