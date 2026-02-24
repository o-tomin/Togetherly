package org.togetherly.application.port.inbound.chat

import org.togetherly.application.dto.chat.ChatResult
import org.togetherly.application.dto.chat.CreateDirectChatCommand

interface CreateDirectChatUseCase {
    suspend fun execute(command: CreateDirectChatCommand): ChatResult
}
