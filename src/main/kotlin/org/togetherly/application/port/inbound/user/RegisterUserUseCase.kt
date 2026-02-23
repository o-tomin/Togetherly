package org.togetherly.application.port.inbound.user

import org.togetherly.application.dto.user.RegisterUserCommand
import org.togetherly.application.dto.user.UserProfileResult

interface RegisterUserUseCase {
    suspend fun execute(command: RegisterUserCommand): UserProfileResult
}
