package org.togetherly.infrastructure.persistence.repository

import org.togetherly.infrastructure.persistence.entity.MessageJpaEntity
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.Instant
import java.util.UUID

interface SpringDataMessageRepository : JpaRepository<MessageJpaEntity, UUID> {
    @Query("""
        SELECT m FROM MessageJpaEntity m
        WHERE m.chatId = :chatId AND m.sentAt < :before
        ORDER BY m.sentAt DESC
    """)
    fun findByChatIdBefore(chatId: UUID, before: Instant, pageable: Pageable): List<MessageJpaEntity>

    fun findByChatIdOrderBySentAtDesc(chatId: UUID, pageable: Pageable): List<MessageJpaEntity>
}
