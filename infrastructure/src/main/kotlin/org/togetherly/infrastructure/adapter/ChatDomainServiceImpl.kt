package org.togetherly.infrastructure.adapter

import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.service.ChatDomainService
import org.springframework.stereotype.Component

/**
 * Infrastructure implementation of [ChatDomainService].
 *
 * Encapsulates chat-related business rules such as authorization checks for
 * member management and validation of group chat names and direct chat uniqueness.
 */
@Component
class ChatDomainServiceImpl : ChatDomainService {

    /**
     * Validates that a direct chat can be created between two users.
     *
     * @param existingChat An existing direct chat between the two users, or null if none exists.
     * @return `true` if no existing direct chat was found, indicating creation is allowed.
     */
    override fun validateDirectChatCreation(existingChat: Chat?): Boolean =
        existingChat == null

    /**
     * Checks whether the actor has permission to add a member to the given chat.
     *
     * @param chat The chat to add a member to.
     * @param actorId The user attempting the operation.
     * @return `true` if the actor is an admin of the chat.
     */
    override fun canAddMember(chat: Chat, actorId: UserId): Boolean =
        chat.isAdmin(actorId)

    /**
     * Checks whether the actor has permission to remove a target member from the chat.
     * An admin cannot remove themselves.
     *
     * @param chat The chat from which to remove a member.
     * @param actorId The user attempting the removal.
     * @param targetId The user to be removed.
     * @return `true` if the actor is an admin and is not trying to remove themselves.
     */
    override fun canRemoveMember(chat: Chat, actorId: UserId, targetId: UserId): Boolean =
        chat.isAdmin(actorId) && actorId != targetId

    /**
     * Validates that a group chat name is non-blank and within the allowed length (1-100 characters).
     *
     * @param name The proposed group name.
     * @return `true` if the name passes validation.
     */
    override fun validateGroupName(name: String): Boolean =
        name.isNotBlank() && name.length in 1..100
}
