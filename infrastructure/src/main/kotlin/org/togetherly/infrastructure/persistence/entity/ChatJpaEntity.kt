package org.togetherly.infrastructure.persistence.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * JPA entity mapped to the `chats` table.
 *
 * Represents a chat conversation (direct or group). Owns a one-to-many relationship
 * with [ChatMemberJpaEntity] via the `members` collection, eagerly fetched with
 * cascade-all and orphan removal semantics.
 *
 * @property id Unique chat identifier (UUID primary key).
 * @property type Chat type discriminator, e.g. "DIRECT" or "GROUP".
 * @property name Optional display name (typically set for group chats).
 * @property avatarUrl Optional group avatar URL.
 * @property createdBy UUID of the user who created this chat.
 * @property createdAt Timestamp of chat creation.
 * @property members Mutable list of [ChatMemberJpaEntity] representing participants in this chat.
 */
@Entity
@Table(name = "chats")
class ChatJpaEntity(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    val type: String = "DIRECT",

    val name: String? = null,
    val avatarUrl: String? = null,

    @Column(nullable = false)
    val createdBy: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    val createdAt: Instant = Instant.now(),

    @OneToMany(mappedBy = "chat", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.EAGER)
    val members: MutableList<ChatMemberJpaEntity> = mutableListOf()
)
