package org.togetherly.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * JPA entity mapped to the `chat_members` table.
 *
 * Represents the membership of a user in a chat, including their role and join timestamp.
 * Has a many-to-one relationship back to [ChatJpaEntity], lazily fetched.
 *
 * @property id Auto-generated surrogate primary key.
 * @property userId UUID of the member user.
 * @property chat The parent [ChatJpaEntity] this membership belongs to.
 * @property role Member's role in the chat (e.g., "ADMIN", "MEMBER").
 * @property joinedAt Timestamp when the user joined the chat.
 */
@Entity
@Table(name = "chat_members")
class ChatMemberJpaEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val userId: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id", nullable = false)
    val chat: ChatJpaEntity? = null,

    @Column(nullable = false)
    val role: String = "MEMBER",

    @Column(nullable = false)
    val joinedAt: Instant = Instant.now()
)
