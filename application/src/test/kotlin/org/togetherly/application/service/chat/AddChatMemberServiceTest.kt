package org.togetherly.application.service.chat

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.togetherly.application.dto.chat.AddChatMemberCommand
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.DomainEvent
import org.togetherly.domain.event.MemberJoinedChatEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.chat.ChatMember
import org.togetherly.domain.model.chat.ChatType
import org.togetherly.domain.model.chat.MemberRole
import org.togetherly.domain.model.user.User
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.model.user.UserStatus
import org.togetherly.domain.port.outbound.ChatRepository
import org.togetherly.domain.port.outbound.UserRepository
import org.togetherly.domain.service.ChatDomainService
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class AddChatMemberServiceTest {

    private val chatRepository: ChatRepository = mockk()
    private val userRepository: UserRepository = mockk()
    private val chatDomainService: ChatDomainService = mockk()
    private val eventPublisher: EventPublisherPort = mockk(relaxed = true)
    private val service = AddChatMemberService(chatRepository, userRepository, chatDomainService, eventPublisher)

    private fun createGroupChat(chatId: ChatId, ownerId: UserId): Chat {
        val now = Instant.now()
        return Chat(
            id = chatId,
            type = ChatType.GROUP,
            name = "Test Group",
            avatarUrl = null,
            members = listOf(ChatMember(ownerId, chatId, MemberRole.OWNER, now)),
            createdBy = ownerId,
            createdAt = now
        )
    }

    private fun createUser(userId: UserId): User = User(
        id = userId,
        username = "user_${userId.value.toString().take(4)}",
        displayName = "User",
        avatarUrl = null,
        status = UserStatus.OFFLINE,
        lastSeenAt = null,
        createdAt = Instant.now()
    )

    @Test
    fun `should add member and publish MemberJoinedChatEvent`() = runTest {
        // given
        val chatId = ChatId.generate()
        val requesterId = UserId.generate()
        val newMemberId = UserId.generate()
        val chat = createGroupChat(chatId, requesterId)

        val command = AddChatMemberCommand(
            chatId = chatId.value.toString(),
            requesterId = requesterId.value.toString(),
            newMemberId = newMemberId.value.toString()
        )

        coEvery { chatRepository.findById(chatId) } returns chat
        coEvery { chatDomainService.canAddMember(chat, requesterId) } returns true
        coEvery { userRepository.findById(newMemberId) } returns createUser(newMemberId)

        val savedChatSlot = slot<Chat>()
        coEvery { chatRepository.save(capture(savedChatSlot)) } answers { savedChatSlot.captured }

        val eventSlot = slot<DomainEvent>()
        coEvery { eventPublisher.publish(capture(eventSlot)) } returns Unit

        // when
        service.execute(command)

        // then
        val savedChat = savedChatSlot.captured
        assertEquals(2, savedChat.members.size)
        assertEquals(true, savedChat.isMember(newMemberId))

        val event = eventSlot.captured
        assertIs<MemberJoinedChatEvent>(event)
        assertEquals(chatId, event.chatId)
        assertEquals(newMemberId, event.userId)
    }

    @Test
    fun `should throw ChatNotFoundException when chat does not exist`() = runTest {
        // given
        val chatId = ChatId.generate()
        val command = AddChatMemberCommand(
            chatId = chatId.value.toString(),
            requesterId = UserId.generate().value.toString(),
            newMemberId = UserId.generate().value.toString()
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
        val newMemberId = UserId.generate()
        val chat = createGroupChat(chatId, ownerId)

        val command = AddChatMemberCommand(
            chatId = chatId.value.toString(),
            requesterId = requesterId.value.toString(),
            newMemberId = newMemberId.value.toString()
        )

        coEvery { chatRepository.findById(chatId) } returns chat
        coEvery { chatDomainService.canAddMember(chat, requesterId) } returns false

        // when / then
        assertFailsWith<DomainException.InsufficientChatPermissionException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { chatRepository.save(any()) }
        coVerify(exactly = 0) { eventPublisher.publish(any()) }
    }

    @Test
    fun `should throw UserNotFoundException when new member does not exist`() = runTest {
        // given
        val chatId = ChatId.generate()
        val requesterId = UserId.generate()
        val newMemberId = UserId.generate()
        val chat = createGroupChat(chatId, requesterId)

        val command = AddChatMemberCommand(
            chatId = chatId.value.toString(),
            requesterId = requesterId.value.toString(),
            newMemberId = newMemberId.value.toString()
        )

        coEvery { chatRepository.findById(chatId) } returns chat
        coEvery { chatDomainService.canAddMember(chat, requesterId) } returns true
        coEvery { userRepository.findById(newMemberId) } returns null

        // when / then
        assertFailsWith<DomainException.UserNotFoundException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { chatRepository.save(any()) }
        coVerify(exactly = 0) { eventPublisher.publish(any()) }
    }
}
