package org.togetherly.application.port.inbound.user

import org.togetherly.application.dto.user.UpdateUserStatusCommand

interface UpdateUserStatusUseCase {
    suspend fun execute(command: UpdateUserStatusCommand)
}
