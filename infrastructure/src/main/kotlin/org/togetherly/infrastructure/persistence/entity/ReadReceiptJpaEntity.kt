package org.togetherly.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.Instant
import java.util.UUID

/**
 * JPA entity mapped to the `read_receipts` table.
 *
 * Records that a specific user has read a specific message. A unique constraint
 * on (`messageId`, `userId`) ensures at most one receipt per user per message.
 *
 * @property id Auto-generated surrogate primary key.
 * @property messageId UUID of the message that was read.
 * @property userId UUID of the user who read the message.
 * @property readAt Timestamp when the message was read.
 */
@Entity
@Table(
    name = "read_receipts",
    uniqueConstraints = [UniqueConstraint(columnNames = ["messageId", "userId"])]
)
class ReadReceiptJpaEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val messageId: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    val userId: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    val readAt: Instant = Instant.now()
)
