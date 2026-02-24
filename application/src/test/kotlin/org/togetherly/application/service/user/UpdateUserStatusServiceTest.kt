package org.togetherly.application.service.user

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.togetherly.application.dto.user.UpdateUserStatusCommand
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.DomainEvent
import org.togetherly.domain.event.UserStatusChangedEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.user.User
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.model.user.UserStatus
import org.togetherly.domain.port.outbound.UserPresencePort
import org.togetherly.domain.port.outbound.UserRepository
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class UpdateUserStatusServiceTest {

    private val userRepository: UserRepository = mockk()
    private val userPresencePort: UserPresencePort = mockk(relaxed = true)
    private val eventPublisher: EventPublisherPort = mockk(relaxed = true)
    private val service = UpdateUserStatusService(userRepository, userPresencePort, eventPublisher)

    private fun createUser(userId: UserId, status: UserStatus = UserStatus.OFFLINE): User = User(
        id = userId,
        username = "test_user",
        displayName = "Test User",
        avatarUrl = null,
        status = status,
        lastSeenAt = null,
        createdAt = Instant.now()
    )

    @Test
    fun `should update status to ONLINE and publish event`() = runTest {
        // given
        val userId = UserId.generate()
        val user = createUser(userId, UserStatus.OFFLINE)
        val command = UpdateUserStatusCommand(userId = userId.value.toString(), status = UserStatus.ONLINE)
        val savedUserSlot = slot<User>()
        val eventSlot = slot<DomainEvent>()

        coEvery { userRepository.findById(userId) } returns user
        coEvery { userRepository.save(capture(savedUserSlot)) } answers { savedUserSlot.captured }
        coEvery { userPresencePort.setStatus(userId, UserStatus.ONLINE) } returns Unit
        coEvery { eventPublisher.publish(capture(eventSlot)) } returns Unit

        // when
        service.execute(command)

        // then
        assertEquals(UserStatus.ONLINE, savedUserSlot.captured.status)
        coVerify { userRepository.save(any()) }
        coVerify { userPresencePort.setStatus(userId, UserStatus.ONLINE) }

        val event = eventSlot.captured
        assertIs<UserStatusChangedEvent>(event)
        assertEquals(userId, event.userId)
        assertEquals(UserStatus.ONLINE, event.newStatus)
    }

    @Test
    fun `should update status to AWAY and publish event`() = runTest {
        // given
        val userId = UserId.generate()
        val user = createUser(userId, UserStatus.ONLINE)
        val command = UpdateUserStatusCommand(userId = userId.value.toString(), status = UserStatus.AWAY)
        val savedUserSlot = slot<User>()

        coEvery { userRepository.findById(userId) } returns user
        coEvery { userRepository.save(capture(savedUserSlot)) } answers { savedUserSlot.captured }
        coEvery { userPresencePort.setStatus(userId, UserStatus.AWAY) } returns Unit
        coEvery { eventPublisher.publish(any()) } returns Unit

        // when
        service.execute(command)

        // then
        assertEquals(UserStatus.AWAY, savedUserSlot.captured.status)
        coVerify { userPresencePort.setStatus(userId, UserStatus.AWAY) }
    }

    @Test
    fun `should update status to OFFLINE and publish event`() = runTest {
        // given
        val userId = UserId.generate()
        val user = createUser(userId, UserStatus.ONLINE)
        val command = UpdateUserStatusCommand(userId = userId.value.toString(), status = UserStatus.OFFLINE)
        val savedUserSlot = slot<User>()

        coEvery { userRepository.findById(userId) } returns user
        coEvery { userRepository.save(capture(savedUserSlot)) } answers { savedUserSlot.captured }
        coEvery { userPresencePort.setStatus(userId, UserStatus.OFFLINE) } returns Unit
        coEvery { eventPublisher.publish(any()) } returns Unit

        // when
        service.execute(command)

        // then
        assertEquals(UserStatus.OFFLINE, savedUserSlot.captured.status)
        coVerify { userPresencePort.setStatus(userId, UserStatus.OFFLINE) }
    }

    @Test
    fun `should throw UserNotFoundException when user does not exist`() = runTest {
        // given
        val userId = UserId.generate()
        val command = UpdateUserStatusCommand(userId = userId.value.toString(), status = UserStatus.ONLINE)

        coEvery { userRepository.findById(userId) } returns null

        // when / then
        assertFailsWith<DomainException.UserNotFoundException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { userRepository.save(any()) }
        coVerify(exactly = 0) { userPresencePort.setStatus(any(), any()) }
        coVerify(exactly = 0) { eventPublisher.publish(any()) }
    }
}
