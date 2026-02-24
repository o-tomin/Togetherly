package org.togetherly.infrastructure.adapter

import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.chat.ChatMember
import org.togetherly.domain.model.chat.ChatType
import org.togetherly.domain.model.chat.MemberRole
import org.togetherly.domain.model.user.UserId
import java.time.Instant
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ChatDomainServiceImplTest {

    private val service = ChatDomainServiceImpl()

    private val chatId = ChatId(UUID.randomUUID())
    private val now = Instant.now()

    private fun userId(): UserId = UserId(UUID.randomUUID())

    private fun buildChat(
        members: List<ChatMember>,
        type: ChatType = ChatType.GROUP,
        createdBy: UserId = members.firstOrNull()?.userId ?: userId()
    ): Chat = Chat(
        id = chatId,
        type = type,
        name = "Test Chat",
        avatarUrl = null,
        members = members,
        createdBy = createdBy,
        createdAt = now
    )

    private fun member(userId: UserId, role: MemberRole): ChatMember =
        ChatMember(userId = userId, chatId = chatId, role = role, joinedAt = now)

    // --- validateDirectChatCreation ---

    @Test
    fun `validateDirectChatCreation returns true when no existing chat`() {
        assertTrue(service.validateDirectChatCreation(null))
    }

    @Test
    fun `validateDirectChatCreation returns false when existing chat found`() {
        val userA = userId()
        val userB = userId()
        val existingChat = buildChat(
            members = listOf(member(userA, MemberRole.MEMBER), member(userB, MemberRole.MEMBER)),
            type = ChatType.DIRECT
        )
        assertFalse(service.validateDirectChatCreation(existingChat))
    }

    // --- canAddMember ---

    @Test
    fun `canAddMember returns true for owner`() {
        val owner = userId()
        val chat = buildChat(members = listOf(member(owner, MemberRole.OWNER)))
        assertTrue(service.canAddMember(chat, owner))
    }

    @Test
    fun `canAddMember returns true for admin`() {
        val admin = userId()
        val chat = buildChat(members = listOf(member(admin, MemberRole.ADMIN)))
        assertTrue(service.canAddMember(chat, admin))
    }

    @Test
    fun `canAddMember returns false for regular member`() {
        val regular = userId()
        val chat = buildChat(members = listOf(member(regular, MemberRole.MEMBER)))
        assertFalse(service.canAddMember(chat, regular))
    }

    @Test
    fun `canAddMember returns false for non-member`() {
        val owner = userId()
        val stranger = userId()
        val chat = buildChat(members = listOf(member(owner, MemberRole.OWNER)))
        assertFalse(service.canAddMember(chat, stranger))
    }

    // --- canRemoveMember ---

    @Test
    fun `canRemoveMember returns true for admin removing another member`() {
        val admin = userId()
        val target = userId()
        val chat = buildChat(
            members = listOf(member(admin, MemberRole.ADMIN), member(target, MemberRole.MEMBER))
        )
        assertTrue(service.canRemoveMember(chat, admin, target))
    }

    @Test
    fun `canRemoveMember returns true for owner removing another member`() {
        val owner = userId()
        val target = userId()
        val chat = buildChat(
            members = listOf(member(owner, MemberRole.OWNER), member(target, MemberRole.MEMBER))
        )
        assertTrue(service.canRemoveMember(chat, owner, target))
    }

    @Test
    fun `canRemoveMember returns false for self-removal by admin`() {
        val admin = userId()
        val chat = buildChat(members = listOf(member(admin, MemberRole.ADMIN)))
        assertFalse(service.canRemoveMember(chat, admin, admin))
    }

    @Test
    fun `canRemoveMember returns false for self-removal by owner`() {
        val owner = userId()
        val chat = buildChat(members = listOf(member(owner, MemberRole.OWNER)))
        assertFalse(service.canRemoveMember(chat, owner, owner))
    }

    @Test
    fun `canRemoveMember returns false for non-admin trying to remove`() {
        val regular = userId()
        val target = userId()
        val chat = buildChat(
            members = listOf(member(regular, MemberRole.MEMBER), member(target, MemberRole.MEMBER))
        )
        assertFalse(service.canRemoveMember(chat, regular, target))
    }

    // --- validateGroupName ---

    @Test
    fun `validateGroupName returns true for valid name`() {
        assertTrue(service.validateGroupName("My Group Chat"))
    }

    @Test
    fun `validateGroupName returns true for single character name`() {
        assertTrue(service.validateGroupName("A"))
    }

    @Test
    fun `validateGroupName returns true for name at max length of 100`() {
        val name = "a".repeat(100)
        assertTrue(service.validateGroupName(name))
    }

    @Test
    fun `validateGroupName returns false for blank name`() {
        assertFalse(service.validateGroupName(""))
    }

    @Test
    fun `validateGroupName returns false for whitespace-only name`() {
        assertFalse(service.validateGroupName("   "))
    }

    @Test
    fun `validateGroupName returns false for name exceeding 100 characters`() {
        val name = "a".repeat(101)
        assertFalse(service.validateGroupName(name))
    }
}
