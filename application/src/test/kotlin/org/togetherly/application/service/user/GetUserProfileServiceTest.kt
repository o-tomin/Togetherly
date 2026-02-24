package org.togetherly.application.service.user

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.user.User
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.model.user.UserStatus
import org.togetherly.domain.port.outbound.UserRepository
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class GetUserProfileServiceTest {

    private val userRepository: UserRepository = mockk()
    private val service = GetUserProfileService(userRepository)

    @Test
    fun `should return user profile when user exists`() = runTest {
        // given
        val userId = UserId.generate()
        val now = Instant.now()
        val user = User(
            id = userId,
            username = "jane_doe",
            displayName = "Jane Doe",
            avatarUrl = "https://example.com/avatar.png",
            status = UserStatus.ONLINE,
            lastSeenAt = now,
            createdAt = now
        )

        coEvery { userRepository.findById(userId) } returns user

        // when
        val result = service.execute(userId.value.toString())

        // then
        assertEquals(userId.value.toString(), result.id)
        assertEquals("jane_doe", result.username)
        assertEquals("Jane Doe", result.displayName)
        assertEquals("https://example.com/avatar.png", result.avatarUrl)
        assertEquals(UserStatus.ONLINE, result.status)
        assertEquals(now, result.lastSeenAt)

        coVerify { userRepository.findById(userId) }
    }

    @Test
    fun `should throw UserNotFoundException when user does not exist`() = runTest {
        // given
        val userId = UserId.generate()

        coEvery { userRepository.findById(userId) } returns null

        // when / then
        assertFailsWith<DomainException.UserNotFoundException> {
            service.execute(userId.value.toString())
        }
    }

    @Test
    fun `should return profile with null optional fields`() = runTest {
        // given
        val userId = UserId.generate()
        val now = Instant.now()
        val user = User(
            id = userId,
            username = "new_user",
            displayName = "New User",
            avatarUrl = null,
            status = UserStatus.OFFLINE,
            lastSeenAt = null,
            createdAt = now
        )

        coEvery { userRepository.findById(userId) } returns user

        // when
        val result = service.execute(userId.value.toString())

        // then
        assertNull(result.avatarUrl)
        assertNull(result.lastSeenAt)
        assertEquals(UserStatus.OFFLINE, result.status)
    }
}
