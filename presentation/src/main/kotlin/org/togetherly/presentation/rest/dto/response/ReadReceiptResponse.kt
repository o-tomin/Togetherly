package org.togetherly.presentation.rest.dto.response

data class ReadReceiptResponse(
    val messageId: String,
    val userId: String,
    val readAt: String
)
