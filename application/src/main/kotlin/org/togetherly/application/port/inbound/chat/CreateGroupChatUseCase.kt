package org.togetherly.application.port.inbound.chat

import org.togetherly.application.dto.chat.ChatResult
import org.togetherly.application.dto.chat.CreateGroupChatCommand

/**
 * Inbound port for creating a new group chat.
 */
interface CreateGroupChatUseCase {

    /**
     * Creates a new group chat with the specified name and initial members.
     *
     * @param command the group chat creation details including name and initial member IDs
     * @return the newly created group chat's summary
     * @throws org.togetherly.domain.exception.DomainException.InvalidGroupNameException if the group name is invalid
     * @throws org.togetherly.domain.exception.DomainException.UserNotFoundException if the creator or any member does not exist
     */
    suspend fun execute(command: CreateGroupChatCommand): ChatResult
}
