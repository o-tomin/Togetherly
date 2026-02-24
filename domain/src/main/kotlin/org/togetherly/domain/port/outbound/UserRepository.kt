package org.togetherly.domain.port.outbound

import org.togetherly.domain.model.user.User
import org.togetherly.domain.model.user.UserId

/**
 * Outbound port for persisting and retrieving [User] entities.
 *
 * Implementations are provided by the infrastructure layer (e.g., database adapters).
 */
interface UserRepository {
    /**
     * Finds a user by their unique identifier.
     *
     * @param id The user's [UserId].
     * @return The matching [User], or null if no user exists with this ID.
     */
    suspend fun findById(id: UserId): User?

    /**
     * Finds a user by their unique username.
     *
     * @param username The username to search for (case-sensitive).
     * @return The matching [User], or null if no user exists with this username.
     */
    suspend fun findByUsername(username: String): User?

    /**
     * Persists a user entity (insert or update).
     *
     * @param user The user to save.
     * @return The saved [User], potentially with server-generated fields populated.
     */
    suspend fun save(user: User): User

    /**
     * Checks whether a username is already taken.
     *
     * @param username The username to check.
     * @return `true` if a user with this username already exists.
     */
    suspend fun existsByUsername(username: String): Boolean
}
