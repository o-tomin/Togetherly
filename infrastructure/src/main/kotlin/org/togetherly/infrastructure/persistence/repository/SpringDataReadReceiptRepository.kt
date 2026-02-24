package org.togetherly.infrastructure.persistence.repository

import org.togetherly.infrastructure.persistence.entity.ReadReceiptJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

/**
 * Spring Data JPA repository for [ReadReceiptJpaEntity].
 *
 * Provides standard CRUD operations plus finders for retrieving read receipts
 * by message ID and by the combination of message ID and user ID.
 * Used internally by [org.togetherly.infrastructure.persistence.adapter.ReadReceiptRepositoryAdapter].
 */
interface SpringDataReadReceiptRepository : JpaRepository<ReadReceiptJpaEntity, Long> {
    fun findByMessageId(messageId: UUID): List<ReadReceiptJpaEntity>
    fun findByMessageIdAndUserId(messageId: UUID, userId: UUID): ReadReceiptJpaEntity?
}
