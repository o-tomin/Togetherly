package org.togetherly.application.port.inbound.chat

import org.togetherly.application.dto.chat.AddChatMemberCommand

/**
 * Inbound port for adding a new member to an existing group chat.
 */
interface AddChatMemberUseCase {

    /**
     * Adds a user to a group chat, subject to permission checks.
     *
     * @param command the member addition details including chat ID and new member ID
     * @throws org.togetherly.domain.exception.DomainException.ChatNotFoundException if the chat does not exist
     * @throws org.togetherly.domain.exception.DomainException.InsufficientChatPermissionException if the requester lacks permission
     * @throws org.togetherly.domain.exception.DomainException.UserNotFoundException if the new member does not exist
     */
    suspend fun execute(command: AddChatMemberCommand)
}
