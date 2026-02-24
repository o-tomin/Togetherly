package org.togetherly.infrastructure.persistence.mapper

import org.togetherly.domain.model.user.User
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.model.user.UserStatus
import org.togetherly.infrastructure.persistence.mapper.UserPersistenceMapper.toDomain
import org.togetherly.infrastructure.persistence.mapper.UserPersistenceMapper.toJpa
import java.time.Instant
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals

class UserPersistenceMapperTest {

    @Test
    fun `domain to JPA to domain roundtrip preserves all fields`() {
        val original = User(
            id = UserId(UUID.randomUUID()),
            username = "johndoe",
            displayName = "John Doe",
            avatarUrl = "https://example.com/avatar.png",
            status = UserStatus.ONLINE,
            lastSeenAt = Instant.parse("2025-06-15T10:30:00Z"),
            createdAt = Instant.parse("2025-01-01T00:00:00Z")
        )

        val jpaEntity = original.toJpa()
        val restored = jpaEntity.toDomain()

        assertEquals(original.id, restored.id)
        assertEquals(original.username, restored.username)
        assertEquals(original.displayName, restored.displayName)
        assertEquals(original.avatarUrl, restored.avatarUrl)
        assertEquals(original.status, restored.status)
        assertEquals(original.lastSeenAt, restored.lastSeenAt)
        assertEquals(original.createdAt, restored.createdAt)
    }

    @Test
    fun `roundtrip preserves null avatarUrl and null lastSeenAt`() {
        val original = User(
            id = UserId(UUID.randomUUID()),
            username = "janedoe",
            displayName = "Jane Doe",
            avatarUrl = null,
            status = UserStatus.OFFLINE,
            lastSeenAt = null,
            createdAt = Instant.parse("2025-03-10T12:00:00Z")
        )

        val jpaEntity = original.toJpa()
        val restored = jpaEntity.toDomain()

        assertEquals(original.id, restored.id)
        assertEquals(original.username, restored.username)
        assertEquals(original.displayName, restored.displayName)
        assertEquals(original.avatarUrl, restored.avatarUrl)
        assertEquals(original.status, restored.status)
        assertEquals(original.lastSeenAt, restored.lastSeenAt)
        assertEquals(original.createdAt, restored.createdAt)
    }

    @Test
    fun `roundtrip preserves AWAY status`() {
        val original = User(
            id = UserId(UUID.randomUUID()),
            username = "awayuser",
            displayName = "Away User",
            avatarUrl = null,
            status = UserStatus.AWAY,
            lastSeenAt = Instant.parse("2025-05-20T08:00:00Z"),
            createdAt = Instant.parse("2025-02-14T09:00:00Z")
        )

        val jpaEntity = original.toJpa()
        val restored = jpaEntity.toDomain()

        assertEquals(original, restored)
    }

    @Test
    fun `toJpa maps fields correctly`() {
        val id = UUID.randomUUID()
        val createdAt = Instant.parse("2025-01-01T00:00:00Z")
        val lastSeenAt = Instant.parse("2025-06-01T12:00:00Z")

        val user = User(
            id = UserId(id),
            username = "testuser",
            displayName = "Test User",
            avatarUrl = "https://example.com/pic.jpg",
            status = UserStatus.ONLINE,
            lastSeenAt = lastSeenAt,
            createdAt = createdAt
        )

        val jpa = user.toJpa()

        assertEquals(id, jpa.id)
        assertEquals("testuser", jpa.username)
        assertEquals("Test User", jpa.displayName)
        assertEquals("https://example.com/pic.jpg", jpa.avatarUrl)
        assertEquals("ONLINE", jpa.status)
        assertEquals(lastSeenAt, jpa.lastSeenAt)
        assertEquals(createdAt, jpa.createdAt)
    }
}
