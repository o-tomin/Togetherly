package org.togetherly.application.service.message

import org.togetherly.application.dto.message.MessageResult
import org.togetherly.application.dto.message.SendMessageCommand
import org.togetherly.application.port.inbound.message.SendMessageUseCase
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.MessageSentEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.message.MediaType
import org.togetherly.domain.model.message.Message
import org.togetherly.domain.model.message.MessageContent
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.ChatRepository
import org.togetherly.domain.port.outbound.MessageRepository
import org.togetherly.domain.service.MessageDomainService
import org.springframework.stereotype.Service

/**
 * Service implementation of [SendMessageUseCase].
 *
 * Validates chat membership, builds message content, persists the message,
 * and publishes a message-sent event.
 */
@Service
class SendMessageService(
    private val messageRepository: MessageRepository,
    private val chatRepository: ChatRepository,
    private val messageDomainService: MessageDomainService,
    private val eventPublisher: EventPublisherPort
) : SendMessageUseCase {

    /**
     * Sends a new message to a chat after validating membership and content.
     *
     * @param command the message details
     * @return the sent message's details
     * @throws DomainException.ChatNotFoundException if the chat does not exist
     * @throws DomainException.NotChatMemberException if the sender is not a chat member
     * @throws DomainException.InvalidMessageContentException if the content fails validation
     */
    override suspend fun execute(command: SendMessageCommand): MessageResult {
        val chatId = ChatId.from(command.chatId)
        val senderId = UserId.from(command.senderId)

        val chat = chatRepository.findById(chatId)
            ?: throw DomainException.ChatNotFoundException(command.chatId)
        if (!chat.isMember(senderId)) {
            throw DomainException.NotChatMemberException(command.senderId, command.chatId)
        }

        val content = buildContent(command)

        if (!messageDomainService.validateContent(content)) {
            throw DomainException.InvalidMessageContentException("Content failed validation")
        }

        val message = Message.create(chatId, senderId, content)
        val saved = messageRepository.save(message)

        eventPublisher.publish(MessageSentEvent(saved.id, chatId, senderId))

        return saved.toResult()
    }

    private fun buildContent(command: SendMessageCommand): MessageContent {
        return if (command.textBody != null) {
            MessageContent.Text(command.textBody)
        } else if (command.mediaUrl != null && command.mediaType != null) {
            MessageContent.Media(
                mediaType = MediaType.valueOf(command.mediaType),
                url = command.mediaUrl,
                fileName = command.fileName ?: "unknown",
                fileSizeBytes = command.fileSizeBytes ?: 0L,
                caption = command.caption
            )
        } else {
            throw DomainException.InvalidMessageContentException("Must provide textBody or media fields")
        }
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
