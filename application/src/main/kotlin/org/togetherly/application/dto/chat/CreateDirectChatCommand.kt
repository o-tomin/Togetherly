package org.togetherly.application.dto.chat

data class CreateDirectChatCommand(
    val requesterId: String,
    val otherUserId: String
)
