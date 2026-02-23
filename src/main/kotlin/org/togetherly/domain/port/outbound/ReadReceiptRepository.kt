package org.togetherly.domain.port.outbound

import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.message.ReadReceipt
import org.togetherly.domain.model.user.UserId

interface ReadReceiptRepository {
    suspend fun save(receipt: ReadReceipt): ReadReceipt
    suspend fun findByMessageId(messageId: MessageId): List<ReadReceipt>
    suspend fun findByMessageIdAndUserId(messageId: MessageId, userId: UserId): ReadReceipt?
}
