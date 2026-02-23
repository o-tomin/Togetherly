package org.togetherly.application.dto.message

data class MarkReadCommand(
    val messageId: String,
    val userId: String
)
