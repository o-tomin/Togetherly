package org.togetherly.domain.model.chat

import org.togetherly.domain.model.user.UserId
import java.time.Instant

/**
 * Core domain entity representing a conversation between users.
 *
 * A chat can be either a [ChatType.DIRECT] (one-to-one) or [ChatType.GROUP] conversation.
 * All mutation methods return new immutable instances, preserving domain invariants.
 *
 * @property id Unique identifier for this chat.
 * @property type Whether this is a direct or group conversation.
 * @property name Display name for the chat; null for direct chats.
 * @property avatarUrl Optional URL to the chat's group avatar.
 * @property members Current list of participants and their roles.
 * @property createdBy The user who initiated the chat.
 * @property createdAt Timestamp when the chat was created.
 */
data class Chat(
    val id: ChatId,
    val type: ChatType,
    val name: String?,
    val avatarUrl: String?,
    val members: List<ChatMember>,
    val createdBy: UserId,
    val createdAt: Instant
) {
    /** Checks whether the given [userId] is a participant in this chat. */
    fun isMember(userId: UserId): Boolean =
        members.any { it.userId == userId }

    /** Checks whether the given [userId] holds [MemberRole.OWNER] or [MemberRole.ADMIN] privileges. */
    fun isAdmin(userId: UserId): Boolean =
        members.any { it.userId == userId && it.role in listOf(MemberRole.OWNER, MemberRole.ADMIN) }

    /**
     * Adds a new member to this chat with the specified [role].
     *
     * @param userId The user to add.
     * @param role The role to assign; defaults to [MemberRole.MEMBER].
     * @return A new [Chat] instance with the member added.
     */
    fun addMember(userId: UserId, role: MemberRole = MemberRole.MEMBER): Chat =
        copy(members = members + ChatMember(userId, id, role, Instant.now()))

    /**
     * Removes a member from this chat.
     *
     * @param userId The user to remove.
     * @return A new [Chat] instance with the member removed.
     */
    fun removeMember(userId: UserId): Chat =
        copy(members = members.filter { it.userId != userId })

    companion object {
        /**
         * Creates a new direct (one-to-one) chat between two users.
         *
         * Both users are assigned the [MemberRole.MEMBER] role. The resulting chat has
         * no name or avatar, as direct chats derive their display from the participants.
         *
         * @param userA The user initiating the chat.
         * @param userB The other participant.
         * @return A new [Chat] of type [ChatType.DIRECT].
         */
        fun createDirect(userA: UserId, userB: UserId): Chat {
            val chatId = ChatId.generate()
            val now = Instant.now()
            return Chat(
                id = chatId,
                type = ChatType.DIRECT,
                name = null,
                avatarUrl = null,
                members = listOf(
                    ChatMember(userA, chatId, MemberRole.MEMBER, now),
                    ChatMember(userB, chatId, MemberRole.MEMBER, now)
                ),
                createdBy = userA,
                createdAt = now
            )
        }

        /**
         * Creates a new group chat with the given [name].
         *
         * The creator is automatically added as the [MemberRole.OWNER].
         *
         * @param name The display name for the group chat.
         * @param creatorId The user creating the group.
         * @return A new [Chat] of type [ChatType.GROUP].
         */
        fun createGroup(name: String, creatorId: UserId): Chat {
            val chatId = ChatId.generate()
            val now = Instant.now()
            return Chat(
                id = chatId,
                type = ChatType.GROUP,
                name = name,
                avatarUrl = null,
                members = listOf(
                    ChatMember(creatorId, chatId, MemberRole.OWNER, now)
                ),
                createdBy = creatorId,
                createdAt = now
            )
        }
    }
}
