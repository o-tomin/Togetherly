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
