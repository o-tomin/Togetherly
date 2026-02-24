package org.togetherly.application.service.user

import org.togetherly.application.dto.user.RegisterUserCommand
import org.togetherly.application.dto.user.UserProfileResult
import org.togetherly.application.port.inbound.user.RegisterUserUseCase
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.user.User
import org.togetherly.domain.port.outbound.UserRepository
import org.springframework.stereotype.Service

/**
 * Service implementation of [RegisterUserUseCase].
 *
 * Validates username uniqueness and creates a new user account.
 */
@Service
class RegisterUserService(
    private val userRepository: UserRepository
) : RegisterUserUseCase {

    /**
     * Registers a new user after verifying the username is not already taken.
     *
     * @param command the registration details
     * @return the newly created user's profile
     * @throws DomainException.UsernameAlreadyExistsException if the username is already in use
     */
    override suspend fun execute(command: RegisterUserCommand): UserProfileResult {
        if (userRepository.existsByUsername(command.username)) {
            throw DomainException.UsernameAlreadyExistsException(command.username)
        }
        val user = User.create(
            username = command.username,
            displayName = command.displayName
        )
        val saved = userRepository.save(user)
        return saved.toResult()
    }

    private fun User.toResult() = UserProfileResult(
        id = id.value.toString(),
        username = username,
        displayName = displayName,
        avatarUrl = avatarUrl,
        status = status,
        lastSeenAt = lastSeenAt
    )
}
