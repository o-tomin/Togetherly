package org.togetherly.infrastructure.persistence.adapter

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.ChatRepository
import org.togetherly.infrastructure.persistence.mapper.ChatPersistenceMapper.toDomain
import org.togetherly.infrastructure.persistence.mapper.ChatPersistenceMapper.toJpa
import org.togetherly.infrastructure.persistence.repository.SpringDataChatRepository
import org.springframework.stereotype.Repository
import kotlin.jvm.optionals.getOrNull

/**
 * Infrastructure adapter that bridges the domain [ChatRepository] port to Spring Data JPA.
 *
 * Delegates all persistence operations to [SpringDataChatRepository] and uses
 * [ChatPersistenceMapper] to convert between domain and JPA entity representations.
 * All operations are dispatched on [Dispatchers.IO] to avoid blocking the caller's coroutine context.
 */
@Repository
class ChatRepositoryAdapter(
    private val springRepo: SpringDataChatRepository
) : ChatRepository {

    override suspend fun findById(id: ChatId): Chat? = withContext(Dispatchers.IO) {
        springRepo.findById(id.value).getOrNull()?.toDomain()
    }

    override suspend fun findDirectChatBetween(userA: UserId, userB: UserId): Chat? = withContext(Dispatchers.IO) {
        springRepo.findDirectChatBetween(userA.value, userB.value)?.toDomain()
    }

    override suspend fun findAllByUserId(userId: UserId): List<Chat> = withContext(Dispatchers.IO) {
        springRepo.findAllByMemberUserId(userId.value).map { it.toDomain() }
    }

    override suspend fun save(chat: Chat): Chat = withContext(Dispatchers.IO) {
        springRepo.save(chat.toJpa()).toDomain()
    }
}
