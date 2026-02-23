package org.togetherly.infrastructure.persistence.repository

import org.togetherly.infrastructure.persistence.entity.ChatJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.util.UUID

interface SpringDataChatRepository : JpaRepository<ChatJpaEntity, UUID> {
    @Query("SELECT c FROM ChatJpaEntity c JOIN c.members m WHERE m.userId = :userId")
    fun findAllByMemberUserId(userId: UUID): List<ChatJpaEntity>

    @Query("""
        SELECT c FROM ChatJpaEntity c
        WHERE c.type = 'DIRECT'
        AND EXISTS (SELECT 1 FROM ChatMemberJpaEntity m1 WHERE m1.chat = c AND m1.userId = :userA)
        AND EXISTS (SELECT 1 FROM ChatMemberJpaEntity m2 WHERE m2.chat = c AND m2.userId = :userB)
    """)
    fun findDirectChatBetween(userA: UUID, userB: UUID): ChatJpaEntity?
}
