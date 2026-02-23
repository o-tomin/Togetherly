package org.togetherly.application.port.inbound.chat

import org.togetherly.application.dto.chat.AddChatMemberCommand

interface AddChatMemberUseCase {
    suspend fun execute(command: AddChatMemberCommand)
}
