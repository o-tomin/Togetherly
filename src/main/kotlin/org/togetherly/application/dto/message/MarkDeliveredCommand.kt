package org.togetherly.application.dto.message

data class MarkDeliveredCommand(
    val messageId: String,
    val userId: String
)
