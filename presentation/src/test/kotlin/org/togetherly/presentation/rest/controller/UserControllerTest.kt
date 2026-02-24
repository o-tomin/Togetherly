package org.togetherly.presentation.rest.controller

import com.ninjasquad.springmockk.MockkBean
import io.mockk.coEvery
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.togetherly.application.dto.user.UserProfileResult
import org.togetherly.application.port.inbound.user.GetUserProfileUseCase
import org.togetherly.application.port.inbound.user.RegisterUserUseCase
import org.togetherly.domain.model.user.UserStatus
import java.time.Instant

@WebMvcTest(
    controllers = [UserController::class],
    excludeAutoConfiguration = [SecurityAutoConfiguration::class]
)
class UserControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockkBean
    private lateinit var registerUser: RegisterUserUseCase

    @MockkBean
    private lateinit var getUserProfile: GetUserProfileUseCase

    @Test
    fun `POST api users should return 201 with created user`() {
        val profileResult = UserProfileResult(
            id = "user-123",
            username = "johndoe",
            displayName = "John Doe",
            avatarUrl = null,
            status = UserStatus.ONLINE,
            lastSeenAt = null
        )

        coEvery { registerUser.execute(any()) } returns profileResult

        mockMvc.post("/api/users") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                    "username": "johndoe",
                    "displayName": "John Doe"
                }
            """.trimIndent()
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id") { value("user-123") }
            jsonPath("$.username") { value("johndoe") }
            jsonPath("$.displayName") { value("John Doe") }
            jsonPath("$.avatarUrl") { doesNotExist() }
            jsonPath("$.status") { value("ONLINE") }
            jsonPath("$.lastSeenAt") { doesNotExist() }
        }
    }

    @Test
    fun `POST api users should return 201 with full user profile including optional fields`() {
        val lastSeen = Instant.parse("2026-02-20T10:00:00Z")
        val profileResult = UserProfileResult(
            id = "user-456",
            username = "janedoe",
            displayName = "Jane Doe",
            avatarUrl = "https://example.com/avatar.png",
            status = UserStatus.AWAY,
            lastSeenAt = lastSeen
        )

        coEvery { registerUser.execute(any()) } returns profileResult

        mockMvc.post("/api/users") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                    "username": "janedoe",
                    "displayName": "Jane Doe"
                }
            """.trimIndent()
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id") { value("user-456") }
            jsonPath("$.username") { value("janedoe") }
            jsonPath("$.displayName") { value("Jane Doe") }
            jsonPath("$.avatarUrl") { value("https://example.com/avatar.png") }
            jsonPath("$.status") { value("AWAY") }
            jsonPath("$.lastSeenAt") { value(lastSeen.toString()) }
        }
    }

    @Test
    fun `GET api users userId should return 200 with user profile`() {
        val lastSeen = Instant.parse("2026-02-20T15:30:00Z")
        val profileResult = UserProfileResult(
            id = "user-789",
            username = "alice",
            displayName = "Alice Smith",
            avatarUrl = "https://example.com/alice.jpg",
            status = UserStatus.OFFLINE,
            lastSeenAt = lastSeen
        )

        coEvery { getUserProfile.execute("user-789") } returns profileResult

        mockMvc.get("/api/users/user-789").andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id") { value("user-789") }
            jsonPath("$.username") { value("alice") }
            jsonPath("$.displayName") { value("Alice Smith") }
            jsonPath("$.avatarUrl") { value("https://example.com/alice.jpg") }
            jsonPath("$.status") { value("OFFLINE") }
            jsonPath("$.lastSeenAt") { value(lastSeen.toString()) }
        }
    }

    @Test
    fun `GET api users userId should return 200 with null optional fields`() {
        val profileResult = UserProfileResult(
            id = "user-100",
            username = "bob",
            displayName = "Bob",
            avatarUrl = null,
            status = UserStatus.ONLINE,
            lastSeenAt = null
        )

        coEvery { getUserProfile.execute("user-100") } returns profileResult

        mockMvc.get("/api/users/user-100").andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id") { value("user-100") }
            jsonPath("$.username") { value("bob") }
            jsonPath("$.displayName") { value("Bob") }
            jsonPath("$.avatarUrl") { doesNotExist() }
            jsonPath("$.status") { value("ONLINE") }
            jsonPath("$.lastSeenAt") { doesNotExist() }
        }
    }
}
