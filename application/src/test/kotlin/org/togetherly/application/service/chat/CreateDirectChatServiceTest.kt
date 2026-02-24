package org.togetherly.application.service.chat

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.togetherly.application.dto.chat.CreateDirectChatCommand
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.ChatCreatedEvent
import org.togetherly.domain.event.DomainEvent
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
import kotlin.test.assertNull

class CreateDirectChatServiceTest {

    private val chatRepository: ChatRepository = mockk()
    private val userRepository: UserRepository = mockk()
    private val chatDomainService: ChatDomainService = mockk()
    private val eventPublisher: EventPublisherPort = mockk(relaxed = true)
    private val service = CreateDirectChatService(chatRepository, userRepository, chatDomainService, eventPublisher)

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
    fun `should create direct chat and publish ChatCreatedEvent`() = runTest {
        // given
        val requesterId = UserId.generate()
        val otherId = UserId.generate()
        val command = CreateDirectChatCommand(
            requesterId = requesterId.value.toString(),
            otherUserId = otherId.value.toString()
        )

        coEvery { userRepository.findById(requesterId) } returns createUser(requesterId)
        coEvery { userRepository.findById(otherId) } returns createUser(otherId)
        coEvery { chatRepository.findDirectChatBetween(requesterId, otherId) } returns null
        coEvery { chatDomainService.validateDirectChatCreation(null) } returns true

        val chatSlot = slot<Chat>()
        coEvery { chatRepository.save(capture(chatSlot)) } answers { chatSlot.captured }

        val eventSlot = slot<DomainEvent>()
        coEvery { eventPublisher.publish(capture(eventSlot)) } returns Unit

        // when
        val result = service.execute(command)

        // then
        assertEquals(ChatType.DIRECT, result.type)
        assertNull(result.name)
        assertNull(result.avatarUrl)
        assertEquals(2, result.memberCount)

        val event = eventSlot.captured
        assertIs<ChatCreatedEvent>(event)
        assertEquals(ChatType.DIRECT, event.chatType)
        assertEquals(requesterId, event.createdBy)

        coVerify { chatRepository.save(any()) }
        coVerify { eventPublisher.publish(any()) }
    }

    @Test
    fun `should throw UserNotFoundException when requester does not exist`() = runTest {
        // given
        val requesterId = UserId.generate()
        val otherId = UserId.generate()
        val command = CreateDirectChatCommand(
            requesterId = requesterId.value.toString(),
            otherUserId = otherId.value.toString()
        )

        coEvery { userRepository.findById(requesterId) } returns null

        // when / then
        assertFailsWith<DomainException.UserNotFoundException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { chatRepository.save(any()) }
    }

    @Test
    fun `should throw UserNotFoundException when other user does not exist`() = runTest {
        // given
        val requesterId = UserId.generate()
        val otherId = UserId.generate()
        val command = CreateDirectChatCommand(
            requesterId = requesterId.value.toString(),
            otherUserId = otherId.value.toString()
        )

        coEvery { userRepository.findById(requesterId) } returns createUser(requesterId)
        coEvery { userRepository.findById(otherId) } returns null

        // when / then
        assertFailsWith<DomainException.UserNotFoundException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { chatRepository.save(any()) }
    }

    @Test
    fun `should throw DirectChatAlreadyExistsException when chat already exists`() = runTest {
        // given
        val requesterId = UserId.generate()
        val otherId = UserId.generate()
        val command = CreateDirectChatCommand(
            requesterId = requesterId.value.toString(),
            otherUserId = otherId.value.toString()
        )

        coEvery { userRepository.findById(requesterId) } returns createUser(requesterId)
        coEvery { userRepository.findById(otherId) } returns createUser(otherId)

        val existingChat = Chat.createDirect(requesterId, otherId)
        coEvery { chatRepository.findDirectChatBetween(requesterId, otherId) } returns existingChat
        coEvery { chatDomainService.validateDirectChatCreation(existingChat) } returns false

        // when / then
        assertFailsWith<DomainException.DirectChatAlreadyExistsException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { chatRepository.save(any()) }
        coVerify(exactly = 0) { eventPublisher.publish(any()) }
    }
}
