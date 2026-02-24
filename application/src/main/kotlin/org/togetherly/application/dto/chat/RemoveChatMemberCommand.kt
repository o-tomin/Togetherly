package org.togetherly.application.dto.chat

/**
 * Command to remove a member from a group chat.
 *
 * @property chatId the ID of the chat to remove the member from
 * @property requesterId the ID of the user requesting the removal (must have permission)
 * @property targetMemberId the ID of the member to be removed
 */
data class RemoveChatMemberCommand(
    val chatId: String,
    val requesterId: String,
    val targetMemberId: String
)
