package org.togetherly.domain.model.message

import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.user.UserId
import java.time.Instant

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
    fun markDelivered(at: Instant): Message =
        copy(status = MessageStatus.DELIVERED, deliveredAt = at)

    fun addReadReceipt(userId: UserId, at: Instant): Message =
        copy(
            readReceipts = readReceipts + ReadReceipt(id, userId, at),
            status = MessageStatus.READ
        )

    companion object {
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
