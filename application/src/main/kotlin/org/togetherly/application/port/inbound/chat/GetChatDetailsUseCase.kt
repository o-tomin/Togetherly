package org.togetherly.application.port.inbound.chat

import org.togetherly.application.dto.chat.ChatDetailResult

/**
 * Inbound port for retrieving detailed information about a specific chat.
 */
interface GetChatDetailsUseCase {

    /**
     * Retrieves full chat details including the member list.
     *
     * @param chatId the ID of the chat to retrieve
     * @param requesterId the ID of the user requesting the details (must be a member)
     * @return the detailed chat information including members
     * @throws org.togetherly.domain.exception.DomainException.ChatNotFoundException if the chat does not exist
     * @throws org.togetherly.domain.exception.DomainException.NotChatMemberException if the requester is not a chat member
     */
    suspend fun execute(chatId: String, requesterId: String): ChatDetailResult
}
