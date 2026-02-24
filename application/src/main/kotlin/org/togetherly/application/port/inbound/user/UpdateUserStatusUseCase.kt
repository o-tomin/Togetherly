package org.togetherly.application.port.inbound.user

import org.togetherly.application.dto.user.UpdateUserStatusCommand

/**
 * Inbound port for updating a user's presence status.
 */
interface UpdateUserStatusUseCase {

    /**
     * Updates the user's status and publishes a status change event.
     *
     * @param command the status update details including user ID and new status
     * @throws org.togetherly.domain.exception.DomainException.UserNotFoundException if the user does not exist
     */
    suspend fun execute(command: UpdateUserStatusCommand)
}
