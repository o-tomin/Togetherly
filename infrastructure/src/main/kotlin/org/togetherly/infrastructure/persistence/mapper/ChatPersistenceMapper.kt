package org.togetherly.infrastructure.persistence.mapper

import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.chat.ChatMember
import org.togetherly.domain.model.chat.ChatType
import org.togetherly.domain.model.chat.MemberRole
import org.togetherly.domain.model.user.UserId
import org.togetherly.infrastructure.persistence.entity.ChatJpaEntity
import org.togetherly.infrastructure.persistence.entity.ChatMemberJpaEntity

/**
 * Mapper that converts between chat/chat-member JPA entities and their domain counterparts.
 *
 * Handles the bidirectional mapping of [ChatJpaEntity] to [Chat] and
 * [ChatMemberJpaEntity] to [ChatMember], including the parent-child relationship
 * between chats and their members.
 */
object ChatPersistenceMapper {
    /** Converts this [ChatJpaEntity] to a domain [Chat], including all nested members. */
    fun ChatJpaEntity.toDomain(): Chat = Chat(
        id = ChatId(id),
        type = ChatType.valueOf(type),
        name = name,
        avatarUrl = avatarUrl,
        members = members.map { it.toDomain(ChatId(id)) },
        createdBy = UserId(createdBy),
        createdAt = createdAt
    )

    /**
     * Converts this [ChatMemberJpaEntity] to a domain [ChatMember].
     *
     * @param chatId The parent chat's domain ID, passed explicitly to avoid lazy-loading the entity.
     */
    fun ChatMemberJpaEntity.toDomain(chatId: ChatId): ChatMember = ChatMember(
        userId = UserId(userId),
        chatId = chatId,
        role = MemberRole.valueOf(role),
        joinedAt = joinedAt
    )

    /** Converts this domain [Chat] to a [ChatJpaEntity], including all member entities. */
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

    /**
     * Converts this domain [ChatMember] to a [ChatMemberJpaEntity].
     *
     * @param chatEntity The parent JPA entity to set on the many-to-one relationship.
     */
    fun ChatMember.toJpa(chatEntity: ChatJpaEntity): ChatMemberJpaEntity = ChatMemberJpaEntity(
        userId = userId.value,
        chat = chatEntity,
        role = role.name,
        joinedAt = joinedAt
    )
}
