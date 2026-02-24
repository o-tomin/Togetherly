package org.togetherly.application.service.user

import org.togetherly.application.dto.user.UpdateUserStatusCommand
import org.togetherly.application.port.inbound.user.UpdateUserStatusUseCase
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.UserStatusChangedEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.model.user.UserStatus
import org.togetherly.domain.port.outbound.UserPresencePort
import org.togetherly.domain.port.outbound.UserRepository
import org.springframework.stereotype.Service

/**
 * Service implementation of [UpdateUserStatusUseCase].
 *
 * Updates a user's presence status, persists the change, updates the presence store,
 * and publishes a status change event.
 */
@Service
class UpdateUserStatusService(
    private val userRepository: UserRepository,
    private val userPresencePort: UserPresencePort,
    private val eventPublisher: EventPublisherPort
) : UpdateUserStatusUseCase {

    /**
     * Updates the user's status to the specified value and notifies subscribers.
     *
     * @param command the status update details
     * @throws DomainException.UserNotFoundException if the user does not exist
     */
    override suspend fun execute(command: UpdateUserStatusCommand) {
        val userId = UserId.from(command.userId)
        val user = userRepository.findById(userId)
            ?: throw DomainException.UserNotFoundException(command.userId)

        val updatedUser = when (command.status) {
            UserStatus.ONLINE -> user.goOnline()
            UserStatus.OFFLINE -> user.goOffline()
            UserStatus.AWAY -> user.goAway()
        }
        userRepository.save(updatedUser)
        userPresencePort.setStatus(userId, command.status)
        eventPublisher.publish(UserStatusChangedEvent(userId, command.status))
    }
}
