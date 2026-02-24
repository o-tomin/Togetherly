package org.togetherly.infrastructure.persistence.repository

import org.togetherly.infrastructure.persistence.entity.UserJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

/**
 * Spring Data JPA repository for [UserJpaEntity].
 *
 * Provides standard CRUD operations plus custom finders for user lookup by username.
 * Used internally by [org.togetherly.infrastructure.persistence.adapter.UserRepositoryAdapter]
 * to fulfill the domain's [org.togetherly.domain.port.outbound.UserRepository] port.
 */
interface SpringDataUserRepository : JpaRepository<UserJpaEntity, UUID> {
    fun findByUsername(username: String): UserJpaEntity?
    fun existsByUsername(username: String): Boolean
}
