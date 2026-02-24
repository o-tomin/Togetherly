package org.togetherly.application.dto.chat

data class AddChatMemberCommand(
    val chatId: String,
    val requesterId: String,
    val newMemberId: String
)
