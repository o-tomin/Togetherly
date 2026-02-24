package org.togetherly.application.port.inbound.user

import org.togetherly.application.dto.user.RegisterUserCommand
import org.togetherly.application.dto.user.UserProfileResult

/**
 * Inbound port for registering a new user account.
 */
interface RegisterUserUseCase {

    /**
     * Registers a new user with the given credentials.
     *
     * @param command the registration details including username and display name
     * @return the newly created user's profile
     * @throws org.togetherly.domain.exception.DomainException.UsernameAlreadyExistsException if the username is taken
     */
    suspend fun execute(command: RegisterUserCommand): UserProfileResult
}
