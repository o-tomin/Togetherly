package org.togetherly.application.port.inbound.message

import org.togetherly.application.dto.message.MarkReadCommand

interface MarkMessageReadUseCase {
    suspend fun execute(command: MarkReadCommand)
}
