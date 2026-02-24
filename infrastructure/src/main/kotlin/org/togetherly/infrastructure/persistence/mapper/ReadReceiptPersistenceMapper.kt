package org.togetherly.infrastructure.persistence.mapper

import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.message.ReadReceipt
import org.togetherly.domain.model.user.UserId
import org.togetherly.infrastructure.persistence.entity.ReadReceiptJpaEntity

/**
 * Mapper that converts between [ReadReceiptJpaEntity] (persistence model) and [ReadReceipt] (domain model).
 */
object ReadReceiptPersistenceMapper {
    /** Converts this [ReadReceiptJpaEntity] to a domain [ReadReceipt]. */
    fun ReadReceiptJpaEntity.toDomain(): ReadReceipt = ReadReceipt(
        messageId = MessageId(messageId),
        userId = UserId(userId),
        readAt = readAt
    )

    /** Converts this domain [ReadReceipt] to a [ReadReceiptJpaEntity] for persistence. */
    fun ReadReceipt.toJpa(): ReadReceiptJpaEntity = ReadReceiptJpaEntity(
        messageId = messageId.value,
        userId = userId.value,
        readAt = readAt
    )
}
