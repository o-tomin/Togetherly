package org.togetherly.application.service.message

import org.togetherly.application.dto.message.MessageResult
import org.togetherly.application.port.inbound.message.GetChatMessagesUseCase
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.message.Message
import org.togetherly.domain.model.message.MessageContent
import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.ChatRepository
import org.togetherly.domain.port.outbound.MessageRepository
import org.springframework.stereotype.Service

/**
 * Service implementation of [GetChatMessagesUseCase].
 *
 * Retrieves a paginated list of messages from a chat with cursor-based pagination.
 */
@Service
class GetChatMessagesService(
    private val messageRepository: MessageRepository,
    private val chatRepository: ChatRepository
) : GetChatMessagesUseCase {

    /**
     * Retrieves messages from a chat, verifying the requester is a member.
     *
     * @param chatId the ID of the chat
     * @param requesterId the ID of the requesting user
     * @param limit the maximum number of messages to return
     * @param beforeMessageId optional cursor for pagination
     * @return a list of messages
     * @throws DomainException.ChatNotFoundException if the chat does not exist
     * @throws DomainException.NotChatMemberException if the requester is not a chat member
     */
    override suspend fun execute(
        chatId: String,
        requesterId: String,
        limit: Int,
        beforeMessageId: String?
    ): List<MessageResult> {
        val chatIdValue = ChatId.from(chatId)

        val chat = chatRepository.findById(chatIdValue)
            ?: throw DomainException.ChatNotFoundException(chatId)
        if (!chat.isMember(UserId.from(requesterId))) {
            throw DomainException.NotChatMemberException(requesterId, chatId)
        }

        val beforeId = beforeMessageId?.let { MessageId.from(it) }
        val messages = messageRepository.findByChatId(chatIdValue, limit, beforeId)

        return messages.map { it.toResult() }
    }

    private fun Message.toResult() = MessageResult(
        id = id.value.toString(),
        chatId = this.chatId.value.toString(),
        senderId = this.senderId.value.toString(),
        contentType = when (content) {
            is MessageContent.Text -> "TEXT"
            is MessageContent.Media -> "MEDIA"
        },
        textBody = (content as? MessageContent.Text)?.body,
        mediaType = (content as? MessageContent.Media)?.mediaType?.name,
        mediaUrl = (content as? MessageContent.Media)?.url,
        fileName = (content as? MessageContent.Media)?.fileName,
        caption = (content as? MessageContent.Media)?.caption,
        status = status,
        sentAt = sentAt,
        deliveredAt = deliveredAt,
        readByCount = readReceipts.size
    )
}
