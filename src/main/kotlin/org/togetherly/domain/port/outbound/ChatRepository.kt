package org.togetherly.domain.port.outbound

import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.user.UserId

interface ChatRepository {
    suspend fun findById(id: ChatId): Chat?
    suspend fun findDirectChatBetween(userA: UserId, userB: UserId): Chat?
    suspend fun findAllByUserId(userId: UserId): List<Chat>
    suspend fun save(chat: Chat): Chat
}
