package org.togetherly.application.service.user

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.togetherly.application.dto.user.RegisterUserCommand
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.user.User
import org.togetherly.domain.model.user.UserStatus
import org.togetherly.domain.port.outbound.UserRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class RegisterUserServiceTest {

    private val userRepository: UserRepository = mockk()
    private val service = RegisterUserService(userRepository)

    @Test
    fun `should register user and return profile result`() = runTest {
        // given
        val command = RegisterUserCommand(username = "john_doe", displayName = "John Doe")
        val userSlot = slot<User>()

        coEvery { userRepository.existsByUsername("john_doe") } returns false
        coEvery { userRepository.save(capture(userSlot)) } answers { userSlot.captured }

        // when
        val result = service.execute(command)

        // then
        assertEquals("john_doe", result.username)
        assertEquals("John Doe", result.displayName)
        assertNull(result.avatarUrl)
        assertEquals(UserStatus.OFFLINE, result.status)
        assertNull(result.lastSeenAt)

        coVerify { userRepository.existsByUsername("john_doe") }
        coVerify { userRepository.save(any()) }
    }

    @Test
    fun `should throw UsernameAlreadyExistsException when username is taken`() = runTest {
        // given
        val command = RegisterUserCommand(username = "existing_user", displayName = "Test")

        coEvery { userRepository.existsByUsername("existing_user") } returns true

        // when / then
        assertFailsWith<DomainException.UsernameAlreadyExistsException> {
            service.execute(command)
        }

        coVerify { userRepository.existsByUsername("existing_user") }
        coVerify(exactly = 0) { userRepository.save(any()) }
    }
}
