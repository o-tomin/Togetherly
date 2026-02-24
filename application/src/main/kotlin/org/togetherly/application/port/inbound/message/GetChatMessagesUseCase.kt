package org.togetherly.application.port.inbound.message

import org.togetherly.application.dto.message.MessageResult

/**
 * Inbound port for retrieving messages from a chat with cursor-based pagination.
 */
interface GetChatMessagesUseCase {

    /**
     * Retrieves a paginated list of messages from a chat.
     *
     * @param chatId the ID of the chat to retrieve messages from
     * @param requesterId the ID of the user requesting the messages (must be a member)
     * @param limit the maximum number of messages to return
     * @param beforeMessageId optional cursor; if provided, returns messages older than this message ID
     * @return a list of messages ordered by timestamp
     * @throws org.togetherly.domain.exception.DomainException.ChatNotFoundException if the chat does not exist
     * @throws org.togetherly.domain.exception.DomainException.NotChatMemberException if the requester is not a chat member
     */
    suspend fun execute(chatId: String, requesterId: String, limit: Int, beforeMessageId: String?): List<MessageResult>
}
