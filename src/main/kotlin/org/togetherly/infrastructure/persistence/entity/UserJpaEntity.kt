package org.togetherly.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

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
