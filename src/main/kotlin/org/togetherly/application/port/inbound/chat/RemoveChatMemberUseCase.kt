package org.togetherly.application.port.inbound.chat

import org.togetherly.application.dto.chat.RemoveChatMemberCommand

interface RemoveChatMemberUseCase {
    suspend fun execute(command: RemoveChatMemberCommand)
}
