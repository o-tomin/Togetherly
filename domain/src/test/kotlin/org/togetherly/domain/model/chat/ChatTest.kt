package org.togetherly.domain.model.chat

import org.togetherly.domain.model.user.UserId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ChatTest {

    @Test
    fun `createDirect creates a DIRECT chat with two MEMBER-role participants`() {
        val userA = UserId.generate()
        val userB = UserId.generate()

        val chat = Chat.createDirect(userA, userB)

        assertNotNull(chat.id)
        assertEquals(ChatType.DIRECT, chat.type)
        assertNull(chat.name)
        assertNull(chat.avatarUrl)
        assertEquals(2, chat.members.size)
        assertEquals(userA, chat.createdBy)
        assertNotNull(chat.createdAt)

        val memberUserIds = chat.members.map { it.userId }
        assertTrue(userA in memberUserIds)
        assertTrue(userB in memberUserIds)

        chat.members.forEach { member ->
            assertEquals(MemberRole.MEMBER, member.role)
            assertEquals(chat.id, member.chatId)
            assertNotNull(member.joinedAt)
        }
    }

    @Test
    fun `createGroup creates a GROUP chat with creator as OWNER`() {
        val creatorId = UserId.generate()

        val chat = Chat.createGroup("Test Group", creatorId)

        assertNotNull(chat.id)
        assertEquals(ChatType.GROUP, chat.type)
        assertEquals("Test Group", chat.name)
        assertNull(chat.avatarUrl)
        assertEquals(1, chat.members.size)
        assertEquals(creatorId, chat.createdBy)
        assertNotNull(chat.createdAt)

        val ownerMember = chat.members.first()
        assertEquals(creatorId, ownerMember.userId)
        assertEquals(MemberRole.OWNER, ownerMember.role)
        assertEquals(chat.id, ownerMember.chatId)
    }

    @Test
    fun `isMember returns true for existing member`() {
        val userA = UserId.generate()
        val userB = UserId.generate()
        val chat = Chat.createDirect(userA, userB)

        assertTrue(chat.isMember(userA))
        assertTrue(chat.isMember(userB))
    }

    @Test
    fun `isMember returns false for non-member`() {
        val userA = UserId.generate()
        val userB = UserId.generate()
        val outsider = UserId.generate()
        val chat = Chat.createDirect(userA, userB)

        assertFalse(chat.isMember(outsider))
    }

    @Test
    fun `isAdmin returns true for OWNER`() {
        val creatorId = UserId.generate()
        val chat = Chat.createGroup("Admins", creatorId)

        assertTrue(chat.isAdmin(creatorId))
    }

    @Test
    fun `isAdmin returns true for ADMIN role`() {
        val creatorId = UserId.generate()
        val adminId = UserId.generate()
        val chat = Chat.createGroup("Admins", creatorId)
            .addMember(adminId, MemberRole.ADMIN)

        assertTrue(chat.isAdmin(adminId))
    }

    @Test
    fun `isAdmin returns false for regular MEMBER`() {
        val userA = UserId.generate()
        val userB = UserId.generate()
        val chat = Chat.createDirect(userA, userB)

        assertFalse(chat.isAdmin(userA))
        assertFalse(chat.isAdmin(userB))
    }

    @Test
    fun `isAdmin returns false for non-member`() {
        val creatorId = UserId.generate()
        val outsider = UserId.generate()
        val chat = Chat.createGroup("Group", creatorId)

        assertFalse(chat.isAdmin(outsider))
    }

    @Test
    fun `addMember adds a new member with default MEMBER role`() {
        val creatorId = UserId.generate()
        val newUserId = UserId.generate()
        val chat = Chat.createGroup("Group", creatorId)

        val updatedChat = chat.addMember(newUserId)

        assertEquals(2, updatedChat.members.size)
        assertTrue(updatedChat.isMember(newUserId))

        val newMember = updatedChat.members.find { it.userId == newUserId }!!
        assertEquals(MemberRole.MEMBER, newMember.role)
        assertEquals(updatedChat.id, newMember.chatId)
    }

    @Test
    fun `addMember adds a new member with specified role`() {
        val creatorId = UserId.generate()
        val adminId = UserId.generate()
        val chat = Chat.createGroup("Group", creatorId)

        val updatedChat = chat.addMember(adminId, MemberRole.ADMIN)

        val adminMember = updatedChat.members.find { it.userId == adminId }!!
        assertEquals(MemberRole.ADMIN, adminMember.role)
    }

    @Test
    fun `removeMember removes the specified member`() {
        val userA = UserId.generate()
        val userB = UserId.generate()
        val chat = Chat.createDirect(userA, userB)

        val updatedChat = chat.removeMember(userB)

        assertEquals(1, updatedChat.members.size)
        assertTrue(updatedChat.isMember(userA))
        assertFalse(updatedChat.isMember(userB))
    }

    @Test
    fun `removeMember on non-member returns chat with same members`() {
        val creatorId = UserId.generate()
        val outsider = UserId.generate()
        val chat = Chat.createGroup("Group", creatorId)

        val updatedChat = chat.removeMember(outsider)

        assertEquals(chat.members.size, updatedChat.members.size)
    }

    @Test
    fun `addMember preserves existing members`() {
        val creatorId = UserId.generate()
        val user1 = UserId.generate()
        val user2 = UserId.generate()
        val chat = Chat.createGroup("Group", creatorId)
            .addMember(user1)

        val updatedChat = chat.addMember(user2)

        assertEquals(3, updatedChat.members.size)
        assertTrue(updatedChat.isMember(creatorId))
        assertTrue(updatedChat.isMember(user1))
        assertTrue(updatedChat.isMember(user2))
    }
}
