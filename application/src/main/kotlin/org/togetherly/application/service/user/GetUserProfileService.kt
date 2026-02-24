package org.togetherly.application.service.user

import org.togetherly.application.dto.user.UserProfileResult
import org.togetherly.application.port.inbound.user.GetUserProfileUseCase
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.UserRepository
import org.springframework.stereotype.Service

@Service
class GetUserProfileService(
    private val userRepository: UserRepository
) : GetUserProfileUseCase {

    override suspend fun execute(userId: String): UserProfileResult {
        val user = userRepository.findById(UserId.from(userId))
            ?: throw DomainException.UserNotFoundException(userId)
        return UserProfileResult(
            id = user.id.value.toString(),
            username = user.username,
            displayName = user.displayName,
            avatarUrl = user.avatarUrl,
            status = user.status,
            lastSeenAt = user.lastSeenAt
        )
    }
}
