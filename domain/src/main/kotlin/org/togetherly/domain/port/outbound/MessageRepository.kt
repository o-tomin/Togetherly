package org.togetherly.domain.port.outbound

import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.message.Message
import org.togetherly.domain.model.message.MessageId

interface MessageRepository {
    suspend fun findById(id: MessageId): Message?
    suspend fun findByChatId(chatId: ChatId, limit: Int, beforeId: MessageId?): List<Message>
    suspend fun save(message: Message): Message
}
