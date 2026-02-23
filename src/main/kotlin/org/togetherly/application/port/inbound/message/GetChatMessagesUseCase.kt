package org.togetherly.application.port.inbound.message

import org.togetherly.application.dto.message.MessageResult

interface GetChatMessagesUseCase {
    suspend fun execute(chatId: String, requesterId: String, limit: Int, beforeMessageId: String?): List<MessageResult>
}
