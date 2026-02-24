package org.togetherly.application.port.inbound.chat

import org.togetherly.application.dto.chat.ChatResult
import org.togetherly.application.dto.chat.CreateDirectChatCommand

/**
 * Inbound port for creating a direct (one-on-one) chat between two users.
 */
interface CreateDirectChatUseCase {

    /**
     * Creates a new direct chat between the requester and another user.
     *
     * @param command the direct chat creation details
     * @return the newly created chat's summary
     * @throws org.togetherly.domain.exception.DomainException.UserNotFoundException if either user does not exist
     * @throws org.togetherly.domain.exception.DomainException.DirectChatAlreadyExistsException if a direct chat already exists between the two users
     */
    suspend fun execute(command: CreateDirectChatCommand): ChatResult
}
