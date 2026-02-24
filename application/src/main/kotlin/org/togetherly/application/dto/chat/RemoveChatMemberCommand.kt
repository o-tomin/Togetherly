package org.togetherly.application.dto.chat

data class RemoveChatMemberCommand(
    val chatId: String,
    val requesterId: String,
    val targetMemberId: String
)
