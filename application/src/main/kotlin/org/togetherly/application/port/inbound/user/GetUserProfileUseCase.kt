package org.togetherly.application.port.inbound.user

import org.togetherly.application.dto.user.UserProfileResult

interface GetUserProfileUseCase {
    suspend fun execute(userId: String): UserProfileResult
}
