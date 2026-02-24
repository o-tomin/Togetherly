package org.togetherly.infrastructure.persistence.adapter

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.message.ReadReceipt
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.ReadReceiptRepository
import org.togetherly.infrastructure.persistence.mapper.ReadReceiptPersistenceMapper.toDomain
import org.togetherly.infrastructure.persistence.mapper.ReadReceiptPersistenceMapper.toJpa
import org.togetherly.infrastructure.persistence.repository.SpringDataReadReceiptRepository
import org.springframework.stereotype.Repository

/**
 * Infrastructure adapter that bridges the domain [ReadReceiptRepository] port to Spring Data JPA.
 *
 * Delegates all persistence operations to [SpringDataReadReceiptRepository] and uses
 * [ReadReceiptPersistenceMapper] to convert between domain and JPA entity representations.
 * All operations are dispatched on [Dispatchers.IO] to avoid blocking the caller's coroutine context.
 */
@Repository
class ReadReceiptRepositoryAdapter(
    private val springRepo: SpringDataReadReceiptRepository
) : ReadReceiptRepository {

    override suspend fun save(receipt: ReadReceipt): ReadReceipt = withContext(Dispatchers.IO) {
        springRepo.save(receipt.toJpa()).toDomain()
    }

    override suspend fun findByMessageId(messageId: MessageId): List<ReadReceipt> = withContext(Dispatchers.IO) {
        springRepo.findByMessageId(messageId.value).map { it.toDomain() }
    }

    override suspend fun findByMessageIdAndUserId(messageId: MessageId, userId: UserId): ReadReceipt? =
        withContext(Dispatchers.IO) {
            springRepo.findByMessageIdAndUserId(messageId.value, userId.value)?.toDomain()
        }
}
