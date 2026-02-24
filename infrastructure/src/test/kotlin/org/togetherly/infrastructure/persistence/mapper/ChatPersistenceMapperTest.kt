package org.togetherly.infrastructure.persistence.mapper

import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.chat.ChatMember
import org.togetherly.domain.model.chat.ChatType
import org.togetherly.domain.model.chat.MemberRole
import org.togetherly.domain.model.user.UserId
import org.togetherly.infrastructure.persistence.mapper.ChatPersistenceMapper.toDomain
import org.togetherly.infrastructure.persistence.mapper.ChatPersistenceMapper.toJpa
import java.time.Instant
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals

class ChatPersistenceMapperTest {

    @Test
    fun `domain to JPA to domain roundtrip preserves all fields for group chat`() {
        val chatId = ChatId(UUID.randomUUID())
        val ownerId = UserId(UUID.randomUUID())
        val memberId = UserId(UUID.randomUUID())
        val createdAt = Instant.parse("2025-04-01T10:00:00Z")
        val joinedAt = Instant.parse("2025-04-01T10:00:00Z")
        val memberJoinedAt = Instant.parse("2025-04-02T14:30:00Z")

        val original = Chat(
            id = chatId,
            type = ChatType.GROUP,
            name = "Team Chat",
            avatarUrl = "https://example.com/group.png",
            members = listOf(
                ChatMember(userId = ownerId, chatId = chatId, role = MemberRole.OWNER, joinedAt = joinedAt),
                ChatMember(userId = memberId, chatId = chatId, role = MemberRole.MEMBER, joinedAt = memberJoinedAt)
            ),
            createdBy = ownerId,
            createdAt = createdAt
        )

        val jpaEntity = original.toJpa()
        val restored = jpaEntity.toDomain()

        assertEquals(original.id, restored.id)
        assertEquals(original.type, restored.type)
        assertEquals(original.name, restored.name)
        assertEquals(original.avatarUrl, restored.avatarUrl)
        assertEquals(original.createdBy, restored.createdBy)
        assertEquals(original.createdAt, restored.createdAt)
        assertEquals(original.members.size, restored.members.size)

        for (i in original.members.indices) {
            assertEquals(original.members[i].userId, restored.members[i].userId)
            assertEquals(original.members[i].chatId, restored.members[i].chatId)
            assertEquals(original.members[i].role, restored.members[i].role)
            assertEquals(original.members[i].joinedAt, restored.members[i].joinedAt)
        }
    }

    @Test
    fun `domain to JPA to domain roundtrip preserves direct chat with null name and avatarUrl`() {
        val chatId = ChatId(UUID.randomUUID())
        val userA = UserId(UUID.randomUUID())
        val userB = UserId(UUID.randomUUID())
        val createdAt = Instant.parse("2025-05-10T08:00:00Z")
        val joinedAt = Instant.parse("2025-05-10T08:00:00Z")

        val original = Chat(
            id = chatId,
            type = ChatType.DIRECT,
            name = null,
            avatarUrl = null,
            members = listOf(
                ChatMember(userId = userA, chatId = chatId, role = MemberRole.MEMBER, joinedAt = joinedAt),
                ChatMember(userId = userB, chatId = chatId, role = MemberRole.MEMBER, joinedAt = joinedAt)
            ),
            createdBy = userA,
            createdAt = createdAt
        )

        val jpaEntity = original.toJpa()
        val restored = jpaEntity.toDomain()

        assertEquals(original.id, restored.id)
        assertEquals(original.type, restored.type)
        assertEquals(original.name, restored.name)
        assertEquals(original.avatarUrl, restored.avatarUrl)
        assertEquals(original.createdBy, restored.createdBy)
        assertEquals(original.createdAt, restored.createdAt)
        assertEquals(original.members.size, restored.members.size)

        for (i in original.members.indices) {
            assertEquals(original.members[i].userId, restored.members[i].userId)
            assertEquals(original.members[i].chatId, restored.members[i].chatId)
            assertEquals(original.members[i].role, restored.members[i].role)
            assertEquals(original.members[i].joinedAt, restored.members[i].joinedAt)
        }
    }

    @Test
    fun `domain to JPA to domain roundtrip preserves chat with no members`() {
        val chatId = ChatId(UUID.randomUUID())
        val creatorId = UserId(UUID.randomUUID())
        val createdAt = Instant.parse("2025-06-01T00:00:00Z")

        val original = Chat(
            id = chatId,
            type = ChatType.GROUP,
            name = "Empty Group",
            avatarUrl = null,
            members = emptyList(),
            createdBy = creatorId,
            createdAt = createdAt
        )

        val jpaEntity = original.toJpa()
        val restored = jpaEntity.toDomain()

        assertEquals(original.id, restored.id)
        assertEquals(original.type, restored.type)
        assertEquals(original.name, restored.name)
        assertEquals(original.avatarUrl, restored.avatarUrl)
        assertEquals(original.createdBy, restored.createdBy)
        assertEquals(original.createdAt, restored.createdAt)
        assertEquals(0, restored.members.size)
    }

    @Test
    fun `toJpa maps chat fields correctly`() {
        val chatUuid = UUID.randomUUID()
        val creatorUuid = UUID.randomUUID()
        val chatId = ChatId(chatUuid)
        val creatorId = UserId(creatorUuid)
        val createdAt = Instant.parse("2025-07-01T15:00:00Z")

        val chat = Chat(
            id = chatId,
            type = ChatType.GROUP,
            name = "Mapped Chat",
            avatarUrl = "https://example.com/avatar.png",
            members = emptyList(),
            createdBy = creatorId,
            createdAt = createdAt
        )

        val jpa = chat.toJpa()

        assertEquals(chatUuid, jpa.id)
        assertEquals("GROUP", jpa.type)
        assertEquals("Mapped Chat", jpa.name)
        assertEquals("https://example.com/avatar.png", jpa.avatarUrl)
        assertEquals(creatorUuid, jpa.createdBy)
        assertEquals(createdAt, jpa.createdAt)
    }

    @Test
    fun `toJpa maps member fields correctly including parent reference`() {
        val chatId = ChatId(UUID.randomUUID())
        val memberUuid = UUID.randomUUID()
        val memberId = UserId(memberUuid)
        val joinedAt = Instant.parse("2025-04-15T09:00:00Z")
        val createdAt = Instant.parse("2025-04-01T09:00:00Z")

        val chat = Chat(
            id = chatId,
            type = ChatType.GROUP,
            name = "Member Test",
            avatarUrl = null,
            members = listOf(
                ChatMember(userId = memberId, chatId = chatId, role = MemberRole.ADMIN, joinedAt = joinedAt)
            ),
            createdBy = memberId,
            createdAt = createdAt
        )

        val jpa = chat.toJpa()

        assertEquals(1, jpa.members.size)
        val memberJpa = jpa.members[0]
        assertEquals(memberUuid, memberJpa.userId)
        assertEquals("ADMIN", memberJpa.role)
        assertEquals(joinedAt, memberJpa.joinedAt)
        assertEquals(jpa, memberJpa.chat)
    }
}
