package org.togetherly.infrastructure.persistence.mapper

import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.chat.ChatMember
import org.togetherly.domain.model.chat.ChatType
import org.togetherly.domain.model.chat.MemberRole
import org.togetherly.domain.model.user.UserId
import org.togetherly.infrastructure.persistence.entity.ChatJpaEntity
import org.togetherly.infrastructure.persistence.entity.ChatMemberJpaEntity

object ChatPersistenceMapper {
    fun ChatJpaEntity.toDomain(): Chat = Chat(
        id = ChatId(id),
        type = ChatType.valueOf(type),
        name = name,
        avatarUrl = avatarUrl,
        members = members.map { it.toDomain(ChatId(id)) },
        createdBy = UserId(createdBy),
        createdAt = createdAt
    )

    fun ChatMemberJpaEntity.toDomain(chatId: ChatId): ChatMember = ChatMember(
        userId = UserId(userId),
        chatId = chatId,
        role = MemberRole.valueOf(role),
        joinedAt = joinedAt
    )

    fun Chat.toJpa(): ChatJpaEntity {
        val chatEntity = ChatJpaEntity(
            id = id.value,
            type = type.name,
            name = name,
            avatarUrl = avatarUrl,
            createdBy = createdBy.value,
            createdAt = createdAt
        )
        chatEntity.members.addAll(members.map { it.toJpa(chatEntity) })
        return chatEntity
    }

    fun ChatMember.toJpa(chatEntity: ChatJpaEntity): ChatMemberJpaEntity = ChatMemberJpaEntity(
        userId = userId.value,
        chat = chatEntity,
        role = role.name,
        joinedAt = joinedAt
    )
}
