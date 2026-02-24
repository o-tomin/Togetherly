package org.togetherly.infrastructure.persistence.repository

import org.togetherly.infrastructure.persistence.entity.ChatMemberJpaEntity
import org.springframework.data.jpa.repository.JpaRepository

interface SpringDataChatMemberRepository : JpaRepository<ChatMemberJpaEntity, Long>
