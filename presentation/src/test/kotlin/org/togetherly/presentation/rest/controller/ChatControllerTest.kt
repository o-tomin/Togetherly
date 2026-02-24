package org.togetherly.presentation.rest.controller

import com.ninjasquad.springmockk.MockkBean
import io.mockk.coEvery
import io.mockk.coJustRun
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.togetherly.application.dto.chat.ChatDetailResult
import org.togetherly.application.dto.chat.ChatMemberResult
import org.togetherly.application.dto.chat.ChatResult
import org.togetherly.application.port.inbound.chat.AddChatMemberUseCase
import org.togetherly.application.port.inbound.chat.CreateDirectChatUseCase
import org.togetherly.application.port.inbound.chat.CreateGroupChatUseCase
import org.togetherly.application.port.inbound.chat.GetChatDetailsUseCase
import org.togetherly.application.port.inbound.chat.GetUserChatsUseCase
import org.togetherly.application.port.inbound.chat.RemoveChatMemberUseCase
import org.togetherly.domain.model.chat.ChatType
import org.togetherly.domain.model.chat.MemberRole
import java.time.Instant

@WebMvcTest(
    controllers = [ChatController::class],
    excludeAutoConfiguration = [SecurityAutoConfiguration::class]
)
class ChatControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockkBean
    private lateinit var createDirectChat: CreateDirectChatUseCase

    @MockkBean
    private lateinit var createGroupChat: CreateGroupChatUseCase

    @MockkBean
    private lateinit var addChatMember: AddChatMemberUseCase

    @MockkBean
    private lateinit var removeChatMember: RemoveChatMemberUseCase

    @MockkBean
    private lateinit var getUserChats: GetUserChatsUseCase

    @MockkBean
    private lateinit var getChatDetails: GetChatDetailsUseCase

    private val authenticatedUser = UsernamePasswordAuthenticationToken("user-1", null, emptyList())

    private val chatCreatedAt = Instant.parse("2026-02-20T12:00:00Z")

    @Test
    fun `POST api chats direct otherUserId should return 201 with created chat`() {
        val chatResult = ChatResult(
            id = "chat-100",
            type = ChatType.DIRECT,
            name = null,
            avatarUrl = null,
            memberCount = 2,
            createdAt = chatCreatedAt
        )

        coEvery { createDirectChat.execute(any()) } returns chatResult

        mockMvc.post("/api/chats/direct/user-2") {
            principal = authenticatedUser
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id") { value("chat-100") }
            jsonPath("$.type") { value("DIRECT") }
            jsonPath("$.name") { doesNotExist() }
            jsonPath("$.avatarUrl") { doesNotExist() }
            jsonPath("$.memberCount") { value(2) }
            jsonPath("$.createdAt") { value(chatCreatedAt.toString()) }
        }
    }

    @Test
    fun `POST api chats group should return 201 with created group chat`() {
        val chatResult = ChatResult(
            id = "chat-200",
            type = ChatType.GROUP,
            name = "Project Team",
            avatarUrl = "https://example.com/group.png",
            memberCount = 3,
            createdAt = chatCreatedAt
        )

        coEvery { createGroupChat.execute(any()) } returns chatResult

        mockMvc.post("/api/chats/group") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                    "name": "Project Team",
                    "initialMemberIds": ["user-2", "user-3"]
                }
            """.trimIndent()
            principal = authenticatedUser
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id") { value("chat-200") }
            jsonPath("$.type") { value("GROUP") }
            jsonPath("$.name") { value("Project Team") }
            jsonPath("$.avatarUrl") { value("https://example.com/group.png") }
            jsonPath("$.memberCount") { value(3) }
            jsonPath("$.createdAt") { value(chatCreatedAt.toString()) }
        }
    }

    @Test
    fun `POST api chats group with empty initial members should return 201`() {
        val chatResult = ChatResult(
            id = "chat-201",
            type = ChatType.GROUP,
            name = "Solo Group",
            avatarUrl = null,
            memberCount = 1,
            createdAt = chatCreatedAt
        )

        coEvery { createGroupChat.execute(any()) } returns chatResult

        mockMvc.post("/api/chats/group") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                    "name": "Solo Group"
                }
            """.trimIndent()
            principal = authenticatedUser
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id") { value("chat-201") }
            jsonPath("$.type") { value("GROUP") }
            jsonPath("$.name") { value("Solo Group") }
            jsonPath("$.memberCount") { value(1) }
        }
    }

    @Test
    fun `GET api chats should return 200 with list of chats`() {
        val chats = listOf(
            ChatResult(
                id = "chat-100",
                type = ChatType.DIRECT,
                name = null,
                avatarUrl = null,
                memberCount = 2,
                createdAt = chatCreatedAt
            ),
            ChatResult(
                id = "chat-200",
                type = ChatType.GROUP,
                name = "Team Chat",
                avatarUrl = "https://example.com/team.png",
                memberCount = 5,
                createdAt = Instant.parse("2026-02-21T09:00:00Z")
            )
        )

        coEvery { getUserChats.execute("user-1") } returns chats

        mockMvc.get("/api/chats") {
            principal = authenticatedUser
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(2) }
            jsonPath("$[0].id") { value("chat-100") }
            jsonPath("$[0].type") { value("DIRECT") }
            jsonPath("$[0].memberCount") { value(2) }
            jsonPath("$[1].id") { value("chat-200") }
            jsonPath("$[1].type") { value("GROUP") }
            jsonPath("$[1].name") { value("Team Chat") }
            jsonPath("$[1].memberCount") { value(5) }
        }
    }

    @Test
    fun `GET api chats should return 200 with empty list when user has no chats`() {
        coEvery { getUserChats.execute("user-1") } returns emptyList()

        mockMvc.get("/api/chats") {
            principal = authenticatedUser
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(0) }
        }
    }

    @Test
    fun `GET api chats chatId should return 200 with chat detail`() {
        val memberJoinedAt = Instant.parse("2026-02-20T12:00:00Z")
        val chatDetail = ChatDetailResult(
            id = "chat-200",
            type = ChatType.GROUP,
            name = "Project Team",
            avatarUrl = "https://example.com/group.png",
            members = listOf(
                ChatMemberResult(
                    userId = "user-1",
                    displayName = "Alice",
                    role = MemberRole.OWNER,
                    joinedAt = memberJoinedAt
                ),
                ChatMemberResult(
                    userId = "user-2",
                    displayName = "Bob",
                    role = MemberRole.MEMBER,
                    joinedAt = Instant.parse("2026-02-20T13:00:00Z")
                )
            ),
            createdAt = chatCreatedAt
        )

        coEvery { getChatDetails.execute("chat-200", "user-1") } returns chatDetail

        mockMvc.get("/api/chats/chat-200") {
            principal = authenticatedUser
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id") { value("chat-200") }
            jsonPath("$.type") { value("GROUP") }
            jsonPath("$.name") { value("Project Team") }
            jsonPath("$.avatarUrl") { value("https://example.com/group.png") }
            jsonPath("$.createdAt") { value(chatCreatedAt.toString()) }
            jsonPath("$.members.length()") { value(2) }
            jsonPath("$.members[0].userId") { value("user-1") }
            jsonPath("$.members[0].displayName") { value("Alice") }
            jsonPath("$.members[0].role") { value("OWNER") }
            jsonPath("$.members[0].joinedAt") { value(memberJoinedAt.toString()) }
            jsonPath("$.members[1].userId") { value("user-2") }
            jsonPath("$.members[1].displayName") { value("Bob") }
            jsonPath("$.members[1].role") { value("MEMBER") }
        }
    }

    @Test
    fun `POST api chats chatId members should return 204 on success`() {
        coJustRun { addChatMember.execute(any()) }

        mockMvc.post("/api/chats/chat-200/members") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                    "userId": "user-3"
                }
            """.trimIndent()
            principal = authenticatedUser
        }.andExpect {
            status { isNoContent() }
        }
    }

    @Test
    fun `DELETE api chats chatId members memberId should return 204 on success`() {
        coJustRun { removeChatMember.execute(any()) }

        mockMvc.delete("/api/chats/chat-200/members/user-3") {
            principal = authenticatedUser
        }.andExpect {
            status { isNoContent() }
        }
    }
}
