package org.togetherly.domain.model.message

import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.user.UserId
import java.time.Instant

/**
 * Core domain entity representing a single message within a chat.
 *
 * A message carries [content][MessageContent], tracks its [delivery status][MessageStatus],
 * and accumulates [read receipts][ReadReceipt] from recipients. All mutation methods return
 * new immutable instances.
 *
 * @property id Unique identifier for this message.
 * @property chatId The chat this message belongs to.
 * @property senderId The user who sent this message.
 * @property content The message payload (text or media).
 * @property status Current delivery lifecycle state.
 * @property sentAt Timestamp when the message was created.
 * @property deliveredAt Timestamp when the message was first delivered, or null if not yet delivered.
 * @property readReceipts Per-user records of when the message was read.
 */
data class Message(
    val id: MessageId,
    val chatId: ChatId,
    val senderId: UserId,
    val content: MessageContent,
    val status: MessageStatus,
    val sentAt: Instant,
    val deliveredAt: Instant?,
    val readReceipts: List<ReadReceipt>
) {
    /**
     * Transitions the message to [MessageStatus.DELIVERED].
     *
     * @param at The timestamp of delivery.
     * @return A new [Message] with updated status and delivery time.
     */
    fun markDelivered(at: Instant): Message =
        copy(status = MessageStatus.DELIVERED, deliveredAt = at)

    /**
     * Records that a user has read this message and transitions the status to [MessageStatus.READ].
     *
     * @param userId The user who read the message.
     * @param at The timestamp when the message was read.
     * @return A new [Message] with the read receipt appended.
     */
    fun addReadReceipt(userId: UserId, at: Instant): Message =
        copy(
            readReceipts = readReceipts + ReadReceipt(id, userId, at),
            status = MessageStatus.READ
        )

    companion object {
        /**
         * Factory method to create a new message with a generated ID and [MessageStatus.SENT] status.
         *
         * @param chatId The chat to send the message in.
         * @param senderId The author of the message.
         * @param content The message payload.
         * @return A new [Message] ready to be persisted.
         */
        fun create(chatId: ChatId, senderId: UserId, content: MessageContent): Message =
            Message(
                id = MessageId.generate(),
                chatId = chatId,
                senderId = senderId,
                content = content,
                status = MessageStatus.SENT,
                sentAt = Instant.now(),
                deliveredAt = null,
                readReceipts = emptyList()
            )
    }
}
