package org.togetherly.domain.port.outbound

import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.user.UserId

/**
 * Outbound port for persisting and retrieving [Chat] entities.
 *
 * Implementations are provided by the infrastructure layer (e.g., database adapters).
 */
interface ChatRepository {
    /**
     * Finds a chat by its unique identifier.
     *
     * @param id The chat's [ChatId].
     * @return The matching [Chat], or null if no chat exists with this ID.
     */
    suspend fun findById(id: ChatId): Chat?

    /**
     * Finds the existing direct chat between two users, if one exists.
     *
     * The order of [userA] and [userB] should not affect the result.
     *
     * @param userA One participant.
     * @param userB The other participant.
     * @return The existing [Chat] of type [ChatType.DIRECT][org.togetherly.domain.model.chat.ChatType.DIRECT],
     *         or null if no direct chat exists between these users.
     */
    suspend fun findDirectChatBetween(userA: UserId, userB: UserId): Chat?

    /**
     * Retrieves all chats that a user is a member of.
     *
     * @param userId The user whose chats to retrieve.
     * @return A list of [Chat] entities the user belongs to, possibly empty.
     */
    suspend fun findAllByUserId(userId: UserId): List<Chat>

    /**
     * Persists a chat entity (insert or update).
     *
     * @param chat The chat to save.
     * @return The saved [Chat], potentially with server-generated fields populated.
     */
    suspend fun save(chat: Chat): Chat
}
