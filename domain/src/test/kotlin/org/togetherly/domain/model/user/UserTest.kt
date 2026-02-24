package org.togetherly.domain.model.user

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class UserTest {

    @Test
    fun `create generates ID, sets OFFLINE status, null lastSeenAt, and sets createdAt`() {
        val user = User.create(username = "alice", displayName = "Alice A")

        assertNotNull(user.id)
        assertEquals("alice", user.username)
        assertEquals("Alice A", user.displayName)
        assertNull(user.avatarUrl)
        assertEquals(UserStatus.OFFLINE, user.status)
        assertNull(user.lastSeenAt)
        assertNotNull(user.createdAt)
    }

    @Test
    fun `goOnline sets status to ONLINE and records lastSeenAt`() {
        val user = User.create(username = "bob", displayName = "Bob B")

        val onlineUser = user.goOnline()

        assertEquals(UserStatus.ONLINE, onlineUser.status)
        assertNotNull(onlineUser.lastSeenAt)
    }

    @Test
    fun `goOffline sets status to OFFLINE and records lastSeenAt`() {
        val user = User.create(username = "carol", displayName = "Carol C").goOnline()

        val offlineUser = user.goOffline()

        assertEquals(UserStatus.OFFLINE, offlineUser.status)
        assertNotNull(offlineUser.lastSeenAt)
    }

    @Test
    fun `goAway sets status to AWAY and records lastSeenAt`() {
        val user = User.create(username = "dave", displayName = "Dave D").goOnline()

        val awayUser = user.goAway()

        assertEquals(UserStatus.AWAY, awayUser.status)
        assertNotNull(awayUser.lastSeenAt)
    }

    @Test
    fun `updateDisplayName returns user with new display name`() {
        val user = User.create(username = "eve", displayName = "Eve E")

        val updated = user.updateDisplayName("Eve Updated")

        assertEquals("Eve Updated", updated.displayName)
        assertEquals(user.id, updated.id)
        assertEquals(user.username, updated.username)
    }

    @Test
    fun `updateAvatar returns user with new avatar URL`() {
        val user = User.create(username = "frank", displayName = "Frank F")
        assertNull(user.avatarUrl)

        val updated = user.updateAvatar("https://example.com/avatar.png")

        assertEquals("https://example.com/avatar.png", updated.avatarUrl)
        assertEquals(user.id, updated.id)
    }

    @Test
    fun `goOnline preserves other fields`() {
        val user = User.create(username = "grace", displayName = "Grace G")

        val onlineUser = user.goOnline()

        assertEquals(user.id, onlineUser.id)
        assertEquals(user.username, onlineUser.username)
        assertEquals(user.displayName, onlineUser.displayName)
        assertEquals(user.avatarUrl, onlineUser.avatarUrl)
        assertEquals(user.createdAt, onlineUser.createdAt)
    }
}
