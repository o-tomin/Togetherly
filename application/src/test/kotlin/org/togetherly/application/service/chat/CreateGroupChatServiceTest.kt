package org.togetherly.application.service.chat

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.togetherly.application.dto.chat.CreateGroupChatCommand
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.ChatCreatedEvent
import org.togetherly.domain.event.DomainEvent
import org.togetherly.domain.event.MemberJoinedChatEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.chat.ChatType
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

class CreateGroupChatServiceTest {

    private val chatRepository: ChatRepository = mockk()
    private val userRepository: UserRepository = mockk()
    private val chatDomainService: ChatDomainService = mockk()
    private val eventPublisher: EventPublisherPort = mockk(relaxed = true)
    private val service = CreateGroupChatService(chatRepository, userRepository, chatDomainService, eventPublisher)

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
    fun `should create group chat with members and publish events`() = runTest {
        // given
        val creatorId = UserId.generate()
        val memberId1 = UserId.generate()
        val memberId2 = UserId.generate()
        val command = CreateGroupChatCommand(
            creatorId = creatorId.value.toString(),
            name = "Test Group",
            initialMemberIds = listOf(memberId1.value.toString(), memberId2.value.toString())
        )

        coEvery { chatDomainService.validateGroupName("Test Group") } returns true
        coEvery { userRepository.findById(creatorId) } returns createUser(creatorId)
        coEvery { userRepository.findById(memberId1) } returns createUser(memberId1)
        coEvery { userRepository.findById(memberId2) } returns createUser(memberId2)

        val chatSlot = slot<Chat>()
        coEvery { chatRepository.save(capture(chatSlot)) } answers { chatSlot.captured }

        val events = mutableListOf<DomainEvent>()
        coEvery { eventPublisher.publish(capture(events)) } returns Unit

        // when
        val result = service.execute(command)

        // then
        assertEquals(ChatType.GROUP, result.type)
        assertEquals("Test Group", result.name)
        // owner + 2 members = 3
        assertEquals(3, result.memberCount)

        // Should have published: 1 ChatCreatedEvent + 2 MemberJoinedChatEvent
        assertEquals(3, events.size)
        assertIs<ChatCreatedEvent>(events[0])
        assertEquals(ChatType.GROUP, (events[0] as ChatCreatedEvent).chatType)
        assertEquals(creatorId, (events[0] as ChatCreatedEvent).createdBy)

        assertIs<MemberJoinedChatEvent>(events[1])
        assertEquals(memberId1, (events[1] as MemberJoinedChatEvent).userId)

        assertIs<MemberJoinedChatEvent>(events[2])
        assertEquals(memberId2, (events[2] as MemberJoinedChatEvent).userId)
    }

    @Test
    fun `should throw InvalidGroupNameException for invalid name`() = runTest {
        // given
        val command = CreateGroupChatCommand(
            creatorId = UserId.generate().value.toString(),
            name = "",
            initialMemberIds = emptyList()
        )

        coEvery { chatDomainService.validateGroupName("") } returns false

        // when / then
        assertFailsWith<DomainException.InvalidGroupNameException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { chatRepository.save(any()) }
    }

    @Test
    fun `should throw UserNotFoundException when creator does not exist`() = runTest {
        // given
        val creatorId = UserId.generate()
        val command = CreateGroupChatCommand(
            creatorId = creatorId.value.toString(),
            name = "Valid Group",
            initialMemberIds = emptyList()
        )

        coEvery { chatDomainService.validateGroupName("Valid Group") } returns true
        coEvery { userRepository.findById(creatorId) } returns null

        // when / then
        assertFailsWith<DomainException.UserNotFoundException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { chatRepository.save(any()) }
    }

    @Test
    fun `should throw UserNotFoundException when initial member does not exist`() = runTest {
        // given
        val creatorId = UserId.generate()
        val missingMemberId = UserId.generate()
        val command = CreateGroupChatCommand(
            creatorId = creatorId.value.toString(),
            name = "Valid Group",
            initialMemberIds = listOf(missingMemberId.value.toString())
        )

        coEvery { chatDomainService.validateGroupName("Valid Group") } returns true
        coEvery { userRepository.findById(creatorId) } returns createUser(creatorId)
        coEvery { userRepository.findById(missingMemberId) } returns null

        // when / then
        assertFailsWith<DomainException.UserNotFoundException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { chatRepository.save(any()) }
    }

    @Test
    fun `should create group chat with no initial members`() = runTest {
        // given
        val creatorId = UserId.generate()
        val command = CreateGroupChatCommand(
            creatorId = creatorId.value.toString(),
            name = "Solo Group",
            initialMemberIds = emptyList()
        )

        coEvery { chatDomainService.validateGroupName("Solo Group") } returns true
        coEvery { userRepository.findById(creatorId) } returns createUser(creatorId)

        val chatSlot = slot<Chat>()
        coEvery { chatRepository.save(capture(chatSlot)) } answers { chatSlot.captured }

        val events = mutableListOf<DomainEvent>()
        coEvery { eventPublisher.publish(capture(events)) } returns Unit

        // when
        val result = service.execute(command)

        // then
        assertEquals(1, result.memberCount)
        // Only ChatCreatedEvent, no MemberJoinedChatEvent
        assertEquals(1, events.size)
        assertIs<ChatCreatedEvent>(events[0])
    }
}
