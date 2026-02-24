package org.togetherly.application.dto.chat

data class CreateGroupChatCommand(
    val creatorId: String,
    val name: String,
    val initialMemberIds: List<String>
)
