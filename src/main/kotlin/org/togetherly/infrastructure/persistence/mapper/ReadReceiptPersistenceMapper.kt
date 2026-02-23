package org.togetherly.infrastructure.persistence.mapper

import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.message.ReadReceipt
import org.togetherly.domain.model.user.UserId
import org.togetherly.infrastructure.persistence.entity.ReadReceiptJpaEntity

object ReadReceiptPersistenceMapper {
    fun ReadReceiptJpaEntity.toDomain(): ReadReceipt = ReadReceipt(
        messageId = MessageId(messageId),
        userId = UserId(userId),
        readAt = readAt
    )

    fun ReadReceipt.toJpa(): ReadReceiptJpaEntity = ReadReceiptJpaEntity(
        messageId = messageId.value,
        userId = userId.value,
        readAt = readAt
    )
}
