package org.togetherly.application.port.inbound.user

import org.togetherly.application.dto.user.UserProfileResult

/**
 * Inbound port for retrieving a user's profile information.
 */
interface GetUserProfileUseCase {

    /**
     * Retrieves the profile for the specified user.
     *
     * @param userId the ID of the user whose profile is requested
     * @return the user's profile information
     * @throws org.togetherly.domain.exception.DomainException.UserNotFoundException if the user does not exist
     */
    suspend fun execute(userId: String): UserProfileResult
}
