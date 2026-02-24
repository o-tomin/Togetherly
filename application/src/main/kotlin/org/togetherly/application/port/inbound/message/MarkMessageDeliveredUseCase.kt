package org.togetherly.application.port.inbound.message

import org.togetherly.application.dto.message.MarkDeliveredCommand

interface MarkMessageDeliveredUseCase {
    suspend fun execute(command: MarkDeliveredCommand)
}
