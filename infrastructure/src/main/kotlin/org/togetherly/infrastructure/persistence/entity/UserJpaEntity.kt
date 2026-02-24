package org.togetherly.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * JPA entity mapped to the `users` table.
 *
 * Represents a persistent user record including profile information and presence state.
 * Serves as the relational model counterpart to the [org.togetherly.domain.model.user.User] domain object.
 *
 * @property id Unique user identifier (UUID primary key).
 * @property username Unique login/handle for the user.
 * @property displayName Human-readable name shown in the UI.
 * @property avatarUrl Optional URL to the user's profile image.
 * @property status Current presence status (e.g., ONLINE, OFFLINE). Stored as a string.
 * @property lastSeenAt Timestamp of the user's last activity, nullable for users who have never been online.
 * @property createdAt Timestamp when the user account was created.
 */
@Entity
@Table(name = "users")
class UserJpaEntity(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false, unique = true)
    val username: String = "",

    @Column(nullable = false)
    val displayName: String = "",

    val avatarUrl: String? = null,

    @Column(nullable = false)
    val status: String = "OFFLINE",

    val lastSeenAt: Instant? = null,

    @Column(nullable = false)
    val createdAt: Instant = Instant.now()
)
