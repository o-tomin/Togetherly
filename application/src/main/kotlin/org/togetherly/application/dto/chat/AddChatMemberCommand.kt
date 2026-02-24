package org.togetherly.application.dto.chat

/**
 * Command to add a new member to an existing group chat.
 *
 * @property chatId the ID of the chat to add the member to
 * @property requesterId the ID of the user requesting the addition (must have permission)
 * @property newMemberId the ID of the user to be added
 */
data class AddChatMemberCommand(
    val chatId: String,
    val requesterId: String,
    val newMemberId: String
)
