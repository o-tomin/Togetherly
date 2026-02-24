package org.togetherly.application.service.chat

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.togetherly.application.dto.chat.RemoveChatMemberCommand
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.DomainEvent
import org.togetherly.domain.event.MemberLeftChatEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.chat.ChatMember
import org.togetherly.domain.model.chat.ChatType
import org.togetherly.domain.model.chat.MemberRole
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.ChatRepository
import org.togetherly.domain.service.ChatDomainService
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs

class RemoveChatMemberServiceTest {

    private val chatRepository: ChatRepository = mockk()
    private val chatDomainService: ChatDomainService = mockk()
    private val eventPublisher: EventPublisherPort = mockk(relaxed = true)
    private val service = RemoveChatMemberService(chatRepository, chatDomainService, eventPublisher)

    private fun createGroupChatWithMembers(
        chatId: ChatId,
        ownerId: UserId,
        memberIds: List<UserId> = emptyList()
    ): Chat {
        val now = Instant.now()
        val members = mutableListOf(ChatMember(ownerId, chatId, MemberRole.OWNER, now))
        memberIds.forEach { members.add(ChatMember(it, chatId, MemberRole.MEMBER, now)) }
        return Chat(
            id = chatId,
            type = ChatType.GROUP,
            name = "Test Group",
            avatarUrl = null,
            members = members,
            createdBy = ownerId,
            createdAt = now
        )
    }

    @Test
    fun `should remove member and publish MemberLeftChatEvent`() = runTest {
        // given
        val chatId = ChatId.generate()
        val ownerId = UserId.generate()
        val targetId = UserId.generate()
        val chat = createGroupChatWithMembers(chatId, ownerId, listOf(targetId))

        val command = RemoveChatMemberCommand(
            chatId = chatId.value.toString(),
            requesterId = ownerId.value.toString(),
            targetMemberId = targetId.value.toString()
        )

        coEvery { chatRepository.findById(chatId) } returns chat
        coEvery { chatDomainService.canRemoveMember(chat, ownerId, targetId) } returns true

        val savedChatSlot = slot<Chat>()
        coEvery { chatRepository.save(capture(savedChatSlot)) } answers { savedChatSlot.captured }

        val eventSlot = slot<DomainEvent>()
        coEvery { eventPublisher.publish(capture(eventSlot)) } returns Unit

        // when
        service.execute(command)

        // then
        val savedChat = savedChatSlot.captured
        assertEquals(1, savedChat.members.size)
        assertFalse(savedChat.isMember(targetId))

        val event = eventSlot.captured
        assertIs<MemberLeftChatEvent>(event)
        assertEquals(chatId, event.chatId)
        assertEquals(targetId, event.userId)
    }

    @Test
    fun `should throw ChatNotFoundException when chat does not exist`() = runTest {
        // given
        val chatId = ChatId.generate()
        val command = RemoveChatMemberCommand(
            chatId = chatId.value.toString(),
            requesterId = UserId.generate().value.toString(),
            targetMemberId = UserId.generate().value.toString()
        )

        coEvery { chatRepository.findById(chatId) } returns null

        // when / then
        assertFailsWith<DomainException.ChatNotFoundException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { chatRepository.save(any()) }
    }

    @Test
    fun `should throw InsufficientChatPermissionException when requester lacks permission`() = runTest {
        // given
        val chatId = ChatId.generate()
        val ownerId = UserId.generate()
        val requesterId = UserId.generate()
        val targetId = UserId.generate()
        val chat = createGroupChatWithMembers(chatId, ownerId, listOf(requesterId, targetId))

        val command = RemoveChatMemberCommand(
            chatId = chatId.value.toString(),
            requesterId = requesterId.value.toString(),
            targetMemberId = targetId.value.toString()
        )

        coEvery { chatRepository.findById(chatId) } returns chat
        coEvery { chatDomainService.canRemoveMember(chat, requesterId, targetId) } returns false

        // when / then
        assertFailsWith<DomainException.InsufficientChatPermissionException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { chatRepository.save(any()) }
        coVerify(exactly = 0) { eventPublisher.publish(any()) }
    }

    @Test
    fun `should throw CannotRemoveChatOwnerException when target is owner`() = runTest {
        // given
        val chatId = ChatId.generate()
        val ownerId = UserId.generate()
        val adminId = UserId.generate()

        val now = Instant.now()
        val chat = Chat(
            id = chatId,
            type = ChatType.GROUP,
            name = "Test Group",
            avatarUrl = null,
            members = listOf(
                ChatMember(ownerId, chatId, MemberRole.OWNER, now),
                ChatMember(adminId, chatId, MemberRole.ADMIN, now)
            ),
            createdBy = ownerId,
            createdAt = now
        )

        val command = RemoveChatMemberCommand(
            chatId = chatId.value.toString(),
            requesterId = adminId.value.toString(),
            targetMemberId = ownerId.value.toString()
        )

        coEvery { chatRepository.findById(chatId) } returns chat
        coEvery { chatDomainService.canRemoveMember(chat, adminId, ownerId) } returns true

        // when / then
        assertFailsWith<DomainException.CannotRemoveChatOwnerException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { chatRepository.save(any()) }
        coVerify(exactly = 0) { eventPublisher.publish(any()) }
    }
}
