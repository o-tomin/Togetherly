package org.togetherly.application.port.inbound.chat

import org.togetherly.application.dto.chat.ChatResult
import org.togetherly.application.dto.chat.CreateGroupChatCommand

interface CreateGroupChatUseCase {
    suspend fun execute(command: CreateGroupChatCommand): ChatResult
}
