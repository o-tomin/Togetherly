package org.togetherly.domain.model.message

import org.togetherly.domain.model.user.UserId
import java.time.Instant

/**
 * Records that a specific user has read a specific message.
 *
 * Read receipts are immutable once created and are used to track per-user read status
 * in both direct and group conversations.
 *
 * @property messageId The message that was read.
 * @property userId The user who read the message.
 * @property readAt Timestamp when the user read the message.
 */
data class ReadReceipt(
    val messageId: MessageId,
    val userId: UserId,
    val readAt: Instant
)
