package org.togetherly.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * JPA entity mapped to the `messages` table.
 *
 * Stores a single message within a chat. Supports both text and media content types
 * via a discriminator column (`contentType`) with type-specific nullable fields.
 *
 * @property id Unique message identifier (UUID primary key).
 * @property chatId UUID of the chat this message belongs to.
 * @property senderId UUID of the user who sent the message.
 * @property contentType Discriminator: "TEXT" or "MEDIA".
 * @property textBody Message body for text messages (stored as TEXT column).
 * @property mediaType MIME-category for media messages (e.g., "IMAGE", "DOCUMENT").
 * @property mediaUrl URL where the media file is stored.
 * @property fileName Original file name for media uploads.
 * @property fileSizeBytes File size in bytes for media uploads.
 * @property caption Optional caption accompanying a media message.
 * @property status Delivery status (e.g., "SENT", "DELIVERED", "READ").
 * @property sentAt Timestamp when the message was sent.
 * @property deliveredAt Timestamp when the message was delivered, nullable until delivery occurs.
 */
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
