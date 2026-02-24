package org.togetherly.presentation.rest.controller

import jakarta.validation.Valid
import kotlinx.coroutines.runBlocking
import org.togetherly.application.dto.chat.AddChatMemberCommand
import org.togetherly.application.dto.chat.CreateDirectChatCommand
import org.togetherly.application.dto.chat.CreateGroupChatCommand
import org.togetherly.application.dto.chat.RemoveChatMemberCommand
import org.togetherly.application.port.inbound.chat.AddChatMemberUseCase
import org.togetherly.application.port.inbound.chat.CreateDirectChatUseCase
import org.togetherly.application.port.inbound.chat.CreateGroupChatUseCase
import org.togetherly.application.port.inbound.chat.GetChatDetailsUseCase
import org.togetherly.application.port.inbound.chat.GetUserChatsUseCase
import org.togetherly.application.port.inbound.chat.RemoveChatMemberUseCase
import org.togetherly.presentation.rest.dto.request.AddChatMemberRequest
import org.togetherly.presentation.rest.dto.request.CreateGroupChatRequest
import org.togetherly.presentation.rest.dto.response.ChatDetailResponse
import org.togetherly.presentation.rest.dto.response.ChatResponse
import org.togetherly.presentation.rest.mapper.ChatApiMapper.toDetailResponse
import org.togetherly.presentation.rest.mapper.ChatApiMapper.toResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * REST controller for chat lifecycle management, including creation, membership, and retrieval.
 *
 * Base path: `/api/chats`
 */
@RestController
@RequestMapping("/api/chats")
class ChatController(
    private val createDirectChat: CreateDirectChatUseCase,
    private val createGroupChat: CreateGroupChatUseCase,
    private val addChatMember: AddChatMemberUseCase,
    private val removeChatMember: RemoveChatMemberUseCase,
    private val getUserChats: GetUserChatsUseCase,
    private val getChatDetails: GetChatDetailsUseCase
) {
    /**
     * Creates a one-on-one direct chat between the authenticated user and another user.
     *
     * **POST /api/chats/direct/{otherUserId}**
     *
     * @param otherUserId the ID of the user to start a direct chat with
     * @param auth the authenticated user's security context
     * @return the created chat with HTTP 201
     */
    @PostMapping("/direct/{otherUserId}")
    fun createDirect(
        @PathVariable otherUserId: String,
        auth: Authentication
    ): ResponseEntity<ChatResponse> = runBlocking {
        val result = createDirectChat.execute(
            CreateDirectChatCommand(requesterId = auth.name, otherUserId = otherUserId)
        )
        ResponseEntity.status(HttpStatus.CREATED).body(result.toResponse())
    }

    /**
     * Creates a new group chat with an optional set of initial members.
     *
     * **POST /api/chats/group**
     *
     * @param request the group chat creation payload containing name and initial member IDs
     * @param auth the authenticated user's security context
     * @return the created group chat with HTTP 201
     */
    @PostMapping("/group")
    fun createGroup(
        @Valid @RequestBody request: CreateGroupChatRequest,
        auth: Authentication
    ): ResponseEntity<ChatResponse> = runBlocking {
        val result = createGroupChat.execute(
            CreateGroupChatCommand(
                creatorId = auth.name,
                name = request.name,
                initialMemberIds = request.initialMemberIds
            )
        )
        ResponseEntity.status(HttpStatus.CREATED).body(result.toResponse())
    }

    /**
     * Lists all chats the authenticated user is a member of.
     *
     * **GET /api/chats**
     *
     * @param auth the authenticated user's security context
     * @return a list of chat summaries with HTTP 200
     */
    @GetMapping
    fun listMyChats(auth: Authentication): ResponseEntity<List<ChatResponse>> = runBlocking {
        val results = getUserChats.execute(auth.name)
        ResponseEntity.ok(results.map { it.toResponse() })
    }

    /**
     * Retrieves detailed information about a specific chat, including its member list.
     *
     * **GET /api/chats/{chatId}**
     *
     * @param chatId the unique identifier of the chat
     * @param auth the authenticated user's security context
     * @return the chat detail with HTTP 200
     */
    @GetMapping("/{chatId}")
    fun getChatDetail(
        @PathVariable chatId: String,
        auth: Authentication
    ): ResponseEntity<ChatDetailResponse> = runBlocking {
        val result = getChatDetails.execute(chatId, auth.name)
        ResponseEntity.ok(result.toDetailResponse())
    }

    /**
     * Adds a new member to an existing chat.
     *
     * **POST /api/chats/{chatId}/members**
     *
     * @param chatId the unique identifier of the chat
     * @param request the payload containing the user ID to add
     * @param auth the authenticated user's security context
     * @return HTTP 204 on success
     */
    @PostMapping("/{chatId}/members")
    fun addMember(
        @PathVariable chatId: String,
        @Valid @RequestBody request: AddChatMemberRequest,
        auth: Authentication
    ): ResponseEntity<Void> = runBlocking {
        addChatMember.execute(
            AddChatMemberCommand(chatId = chatId, requesterId = auth.name, newMemberId = request.userId)
        )
        ResponseEntity.noContent().build()
    }

    /**
     * Removes a member from a chat.
     *
     * **DELETE /api/chats/{chatId}/members/{memberId}**
     *
     * @param chatId the unique identifier of the chat
     * @param memberId the user ID of the member to remove
     * @param auth the authenticated user's security context
     * @return HTTP 204 on success
     */
    @DeleteMapping("/{chatId}/members/{memberId}")
    fun removeMember(
        @PathVariable chatId: String,
        @PathVariable memberId: String,
        auth: Authentication
    ): ResponseEntity<Void> = runBlocking {
        removeChatMember.execute(
            RemoveChatMemberCommand(chatId = chatId, requesterId = auth.name, targetMemberId = memberId)
        )
        ResponseEntity.noContent().build()
    }
}
