package org.togetherly.domain.model.chat

import org.togetherly.domain.model.user.UserId
import java.time.Instant

data class Chat(
    val id: ChatId,
    val type: ChatType,
    val name: String?,
    val avatarUrl: String?,
    val members: List<ChatMember>,
    val createdBy: UserId,
    val createdAt: Instant
) {
    fun isMember(userId: UserId): Boolean =
        members.any { it.userId == userId }

    fun isAdmin(userId: UserId): Boolean =
        members.any { it.userId == userId && it.role in listOf(MemberRole.OWNER, MemberRole.ADMIN) }

    fun addMember(userId: UserId, role: MemberRole = MemberRole.MEMBER): Chat =
        copy(members = members + ChatMember(userId, id, role, Instant.now()))

    fun removeMember(userId: UserId): Chat =
        copy(members = members.filter { it.userId != userId })

    companion object {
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
