package org.togetherly.application.dto.message

import org.togetherly.domain.model.message.MessageStatus
import java.time.Instant

data class MessageResult(
    val id: String,
    val chatId: String,
    val senderId: String,
    val contentType: String,
    val textBody: String?,
    val mediaType: String?,
    val mediaUrl: String?,
    val fileName: String?,
    val caption: String?,
    val status: MessageStatus,
    val sentAt: Instant,
    val deliveredAt: Instant?,
    val readByCount: Int
)
