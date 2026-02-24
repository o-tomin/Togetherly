package org.togetherly.application.service.chat

import org.togetherly.application.dto.chat.ChatDetailResult
import org.togetherly.application.dto.chat.ChatMemberResult
import org.togetherly.application.port.inbound.chat.GetChatDetailsUseCase
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.ChatRepository
import org.togetherly.domain.port.outbound.UserRepository
import org.springframework.stereotype.Service

/**
 * Service implementation of [GetChatDetailsUseCase].
 *
 * Retrieves detailed chat information including the full member list with display names.
 */
@Service
class GetChatDetailsService(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository
) : GetChatDetailsUseCase {

    /**
     * Returns the chat details including all members, after verifying the requester is a member.
     *
     * @param chatId the ID of the chat
     * @param requesterId the ID of the requesting user
     * @return the detailed chat information
     * @throws DomainException.ChatNotFoundException if the chat does not exist
     * @throws DomainException.NotChatMemberException if the requester is not a chat member
     */
    override suspend fun execute(chatId: String, requesterId: String): ChatDetailResult {
        val chat = chatRepository.findById(ChatId.from(chatId))
            ?: throw DomainException.ChatNotFoundException(chatId)

        if (!chat.isMember(UserId.from(requesterId))) {
            throw DomainException.NotChatMemberException(requesterId, chatId)
        }

        val memberResults = chat.members.map { member ->
            val user = userRepository.findById(member.userId)
            ChatMemberResult(
                userId = member.userId.value.toString(),
                displayName = user?.displayName ?: "Unknown",
                role = member.role,
                joinedAt = member.joinedAt
            )
        }

        return ChatDetailResult(
            id = chat.id.value.toString(),
            type = chat.type,
            name = chat.name,
            avatarUrl = chat.avatarUrl,
            members = memberResults,
            createdAt = chat.createdAt
        )
    }
}
