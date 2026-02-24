package org.togetherly.infrastructure.persistence.adapter

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.togetherly.domain.model.user.User
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.UserRepository
import org.togetherly.infrastructure.persistence.mapper.UserPersistenceMapper.toDomain
import org.togetherly.infrastructure.persistence.mapper.UserPersistenceMapper.toJpa
import org.togetherly.infrastructure.persistence.repository.SpringDataUserRepository
import org.springframework.stereotype.Repository
import kotlin.jvm.optionals.getOrNull

/**
 * Infrastructure adapter that bridges the domain [UserRepository] port to Spring Data JPA.
 *
 * Delegates all persistence operations to [SpringDataUserRepository] and uses
 * [UserPersistenceMapper] to convert between domain and JPA entity representations.
 * All operations are dispatched on [Dispatchers.IO] to avoid blocking the caller's coroutine context.
 */
@Repository
class UserRepositoryAdapter(
    private val springRepo: SpringDataUserRepository
) : UserRepository {

    override suspend fun findById(id: UserId): User? = withContext(Dispatchers.IO) {
        springRepo.findById(id.value).getOrNull()?.toDomain()
    }

    override suspend fun findByUsername(username: String): User? = withContext(Dispatchers.IO) {
        springRepo.findByUsername(username)?.toDomain()
    }

    override suspend fun save(user: User): User = withContext(Dispatchers.IO) {
        springRepo.save(user.toJpa()).toDomain()
    }

    override suspend fun existsByUsername(username: String): Boolean = withContext(Dispatchers.IO) {
        springRepo.existsByUsername(username)
    }
}
