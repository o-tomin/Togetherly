package org.togetherly.application.port.inbound.message

import org.togetherly.application.dto.message.MessageResult
import org.togetherly.application.dto.message.SendMessageCommand

interface SendMessageUseCase {
    suspend fun execute(command: SendMessageCommand): MessageResult
}
