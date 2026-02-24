package org.togetherly.domain.port.outbound

import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.message.ReadReceipt
import org.togetherly.domain.model.user.UserId

/**
 * Outbound port for persisting and retrieving [ReadReceipt] entities.
 *
 * Implementations are provided by the infrastructure layer (e.g., database adapters).
 */
interface ReadReceiptRepository {
    /**
     * Persists a read receipt.
     *
     * @param receipt The read receipt to save.
     * @return The saved [ReadReceipt].
     */
    suspend fun save(receipt: ReadReceipt): ReadReceipt

    /**
     * Retrieves all read receipts for a given message.
     *
     * @param messageId The message to look up receipts for.
     * @return A list of [ReadReceipt] entries, one per reader, possibly empty.
     */
    suspend fun findByMessageId(messageId: MessageId): List<ReadReceipt>

    /**
     * Finds a specific user's read receipt for a specific message.
     *
     * Useful for checking whether a user has already read a message before creating a duplicate receipt.
     *
     * @param messageId The message to check.
     * @param userId The user to check.
     * @return The [ReadReceipt] if it exists, or null.
     */
    suspend fun findByMessageIdAndUserId(messageId: MessageId, userId: UserId): ReadReceipt?
}
