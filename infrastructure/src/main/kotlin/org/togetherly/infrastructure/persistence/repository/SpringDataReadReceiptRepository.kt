package org.togetherly.infrastructure.persistence.repository

import org.togetherly.infrastructure.persistence.entity.ReadReceiptJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SpringDataReadReceiptRepository : JpaRepository<ReadReceiptJpaEntity, Long> {
    fun findByMessageId(messageId: UUID): List<ReadReceiptJpaEntity>
    fun findByMessageIdAndUserId(messageId: UUID, userId: UUID): ReadReceiptJpaEntity?
}
