package org.togetherly.domain.port.outbound

import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.message.Message
import org.togetherly.domain.model.message.MessageId

/**
 * Outbound port for persisting and retrieving [Message] entities.
 *
 * Implementations are provided by the infrastructure layer (e.g., database adapters).
 */
interface MessageRepository {
    /**
     * Finds a message by its unique identifier.
     *
     * @param id The message's [MessageId].
     * @return The matching [Message], or null if no message exists with this ID.
     */
    suspend fun findById(id: MessageId): Message?

    /**
     * Retrieves messages from a chat with cursor-based pagination.
     *
     * Messages are returned in reverse chronological order (newest first).
     *
     * @param chatId The chat to load messages from.
     * @param limit Maximum number of messages to return.
     * @param beforeId If provided, only returns messages older than this ID (cursor for pagination).
     * @return A list of [Message] entities, possibly empty.
     */
    suspend fun findByChatId(chatId: ChatId, limit: Int, beforeId: MessageId?): List<Message>

    /**
     * Persists a message entity (insert or update).
     *
     * @param message The message to save.
     * @return The saved [Message], potentially with server-generated fields populated.
     */
    suspend fun save(message: Message): Message
}
