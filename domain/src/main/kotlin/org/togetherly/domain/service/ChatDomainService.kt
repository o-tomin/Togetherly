package org.togetherly.domain.service

import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.user.UserId

/**
 * Domain service encapsulating chat-related business rules that don't belong to a single entity.
 *
 * Provides validation and authorization logic for chat operations such as creation,
 * member management, and naming.
 */
interface ChatDomainService {
    /**
     * Validates whether a direct chat can be created, given any existing chat between the same users.
     *
     * @param existingChat An existing direct chat between the two users, or null if none exists.
     * @return `true` if creation is allowed (i.e., no existing chat), `false` otherwise.
     */
    fun validateDirectChatCreation(existingChat: Chat?): Boolean

    /**
     * Checks whether the given actor has permission to add members to the chat.
     *
     * @param chat The target chat.
     * @param actorId The user attempting to add a member.
     * @return `true` if the actor is authorized to add members.
     */
    fun canAddMember(chat: Chat, actorId: UserId): Boolean

    /**
     * Checks whether the given actor has permission to remove a specific member from the chat.
     *
     * Owners cannot be removed. The actor must hold sufficient privileges.
     *
     * @param chat The target chat.
     * @param actorId The user attempting the removal.
     * @param targetId The user to be removed.
     * @return `true` if the removal is authorized.
     */
    fun canRemoveMember(chat: Chat, actorId: UserId, targetId: UserId): Boolean

    /**
     * Validates a group chat name against business rules (e.g., length, allowed characters).
     *
     * @param name The proposed group name.
     * @return `true` if the name is valid.
     */
    fun validateGroupName(name: String): Boolean
}
