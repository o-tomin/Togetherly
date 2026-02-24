package org.togetherly.application.port.inbound.chat

import org.togetherly.application.dto.chat.RemoveChatMemberCommand

/**
 * Inbound port for removing a member from a group chat.
 */
interface RemoveChatMemberUseCase {

    /**
     * Removes a member from a group chat, subject to permission checks.
     *
     * @param command the member removal details including chat ID and target member ID
     * @throws org.togetherly.domain.exception.DomainException.ChatNotFoundException if the chat does not exist
     * @throws org.togetherly.domain.exception.DomainException.InsufficientChatPermissionException if the requester lacks permission
     * @throws org.togetherly.domain.exception.DomainException.CannotRemoveChatOwnerException if the target is the chat owner
     */
    suspend fun execute(command: RemoveChatMemberCommand)
}
