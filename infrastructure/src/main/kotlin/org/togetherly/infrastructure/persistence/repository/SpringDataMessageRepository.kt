package org.togetherly.infrastructure.persistence.repository

import org.togetherly.infrastructure.persistence.entity.MessageJpaEntity
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.Instant
import java.util.UUID

/**
 * Spring Data JPA repository for [MessageJpaEntity].
 *
 * Provides standard CRUD operations plus paginated queries for fetching
 * messages by chat, ordered by sent time descending, with optional cursor-based
 * pagination (before a given timestamp).
 * Used internally by [org.togetherly.infrastructure.persistence.adapter.MessageRepositoryAdapter].
 */
interface SpringDataMessageRepository : JpaRepository<MessageJpaEntity, UUID> {
    @Query("""
        SELECT m FROM MessageJpaEntity m
        WHERE m.chatId = :chatId AND m.sentAt < :before
        ORDER BY m.sentAt DESC
    """)
    fun findByChatIdBefore(chatId: UUID, before: Instant, pageable: Pageable): List<MessageJpaEntity>

    fun findByChatIdOrderBySentAtDesc(chatId: UUID, pageable: Pageable): List<MessageJpaEntity>
}
