package org.togetherly.infrastructure.persistence.adapter

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.message.Message
import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.port.outbound.MessageRepository
import org.togetherly.infrastructure.persistence.mapper.MessagePersistenceMapper.toDomain
import org.togetherly.infrastructure.persistence.mapper.MessagePersistenceMapper.toJpa
import org.togetherly.infrastructure.persistence.repository.SpringDataMessageRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Repository
import kotlin.jvm.optionals.getOrNull

/**
 * Infrastructure adapter that bridges the domain [MessageRepository] port to Spring Data JPA.
 *
 * Delegates all persistence operations to [SpringDataMessageRepository] and uses
 * [MessagePersistenceMapper] to convert between domain and JPA entity representations.
 * Supports cursor-based pagination via an optional `beforeId` parameter.
 * All operations are dispatched on [Dispatchers.IO] to avoid blocking the caller's coroutine context.
 */
@Repository
class MessageRepositoryAdapter(
    private val springRepo: SpringDataMessageRepository
) : MessageRepository {

    override suspend fun findById(id: MessageId): Message? = withContext(Dispatchers.IO) {
        springRepo.findById(id.value).getOrNull()?.toDomain()
    }

    override suspend fun findByChatId(chatId: ChatId, limit: Int, beforeId: MessageId?): List<Message> =
        withContext(Dispatchers.IO) {
            val pageable = PageRequest.of(0, limit)
            if (beforeId != null) {
                val beforeMessage = springRepo.findById(beforeId.value).getOrNull()
                if (beforeMessage != null) {
                    springRepo.findByChatIdBefore(chatId.value, beforeMessage.sentAt, pageable)
                        .map { it.toDomain() }
                } else {
                    emptyList()
                }
            } else {
                springRepo.findByChatIdOrderBySentAtDesc(chatId.value, pageable)
                    .map { it.toDomain() }
            }
        }

    override suspend fun save(message: Message): Message = withContext(Dispatchers.IO) {
        springRepo.save(message.toJpa()).toDomain()
    }
}
