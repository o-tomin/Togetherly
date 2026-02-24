package org.togetherly.application.service.chat

import org.togetherly.application.dto.chat.ChatResult
import org.togetherly.application.port.inbound.chat.GetUserChatsUseCase
import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.ChatRepository
import org.springframework.stereotype.Service

/**
 * Service implementation of [GetUserChatsUseCase].
 *
 * Retrieves all chats that a user is a member of.
 */
@Service
class GetUserChatsService(
    private val chatRepository: ChatRepository
) : GetUserChatsUseCase {

    /**
     * Returns all chats the specified user belongs to.
     *
     * @param userId the ID of the user
     * @return a list of chat summaries
     */
    override suspend fun execute(userId: String): List<ChatResult> {
        val chats = chatRepository.findAllByUserId(UserId.from(userId))
        return chats.map { it.toResult() }
    }

    private fun Chat.toResult() = ChatResult(
        id = id.value.toString(),
        type = type,
        name = name,
        avatarUrl = avatarUrl,
        memberCount = members.size,
        createdAt = createdAt
    )
}
