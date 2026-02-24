package org.togetherly.application.dto.message

data class SendMessageCommand(
    val chatId: String,
    val senderId: String,
    val textBody: String?,
    val mediaUrl: String?,
    val mediaType: String?,
    val fileName: String?,
    val fileSizeBytes: Long?,
    val caption: String?
)
