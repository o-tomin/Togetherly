package org.togetherly.domain.port.outbound

import org.togetherly.domain.model.user.User
import org.togetherly.domain.model.user.UserId

interface UserRepository {
    suspend fun findById(id: UserId): User?
    suspend fun findByUsername(username: String): User?
    suspend fun save(user: User): User
    suspend fun existsByUsername(username: String): Boolean
}
