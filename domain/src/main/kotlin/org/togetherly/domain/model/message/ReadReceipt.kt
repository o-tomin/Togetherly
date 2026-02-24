package org.togetherly.domain.model.message

import org.togetherly.domain.model.user.UserId
import java.time.Instant

data class ReadReceipt(
    val messageId: MessageId,
    val userId: UserId,
    val readAt: Instant
)
