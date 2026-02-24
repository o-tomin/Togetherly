package org.togetherly.infrastructure.persistence.repository

import org.togetherly.infrastructure.persistence.entity.ChatMemberJpaEntity
import org.springframework.data.jpa.repository.JpaRepository

/**
 * Spring Data JPA repository for [ChatMemberJpaEntity].
 *
 * Provides standard CRUD operations for chat membership records.
 * Chat members are typically managed through the [ChatJpaEntity] aggregate
 * via its cascade configuration.
 */
interface SpringDataChatMemberRepository : JpaRepository<ChatMemberJpaEntity, Long>
