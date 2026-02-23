package org.togetherly.presentation.rest.dto.response

data class MessageResponse(
    val id: String,
    val chatId: String,
    val senderId: String,
    val contentType: String,
    val textBody: String?,
    val mediaType: String?,
    val mediaUrl: String?,
    val fileName: String?,
    val caption: String?,
    val status: String,
    val sentAt: String,
    val deliveredAt: String?,
    val readByCount: Int
)
