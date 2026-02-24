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

    @GetMapping
    fun listMyChats(auth: Authentication): ResponseEntity<List<ChatResponse>> = runBlocking {
        val results = getUserChats.execute(auth.name)
        ResponseEntity.ok(results.map { it.toResponse() })
    }

    @GetMapping("/{chatId}")
    fun getChatDetail(
        @PathVariable chatId: String,
        auth: Authentication
    ): ResponseEntity<ChatDetailResponse> = runBlocking {
        val result = getChatDetails.execute(chatId, auth.name)
        ResponseEntity.ok(result.toDetailResponse())
    }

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
