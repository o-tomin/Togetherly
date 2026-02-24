package org.togetherly.application.dto.chat

/**
 * Command to create a new group chat with initial members.
 *
 * @property creatorId the ID of the user creating the group (becomes the owner)
 * @property name the display name for the group chat
 * @property initialMemberIds IDs of users to add as initial members (excluding the creator)
 */
data class CreateGroupChatCommand(
    val creatorId: String,
    val name: String,
    val initialMemberIds: List<String>
)
