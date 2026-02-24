package org.togetherly.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "messages")
class MessageJpaEntity(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    val chatId: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    val senderId: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    val contentType: String = "TEXT",

    @Column(columnDefinition = "TEXT")
    val textBody: String? = null,

    val mediaType: String? = null,
    val mediaUrl: String? = null,
    val fileName: String? = null,
    val fileSizeBytes: Long? = null,
    val caption: String? = null,

    @Column(nullable = false)
    val status: String = "SENT",

    @Column(nullable = false)
    val sentAt: Instant = Instant.now(),

    val deliveredAt: Instant? = null
)
