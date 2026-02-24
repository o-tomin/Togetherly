package org.togetherly.application.port.inbound.chat

import org.togetherly.application.dto.chat.ChatResult

/**
 * Inbound port for retrieving all chats a user participates in.
 */
interface GetUserChatsUseCase {

    /**
     * Retrieves the list of all chats the specified user is a member of.
     *
     * @param userId the ID of the user whose chats are requested
     * @return a list of chat summaries the user belongs to
     */
    suspend fun execute(userId: String): List<ChatResult>
}
