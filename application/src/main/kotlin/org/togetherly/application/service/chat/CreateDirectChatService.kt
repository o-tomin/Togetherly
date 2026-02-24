package org.togetherly.application.service.chat

import org.togetherly.application.dto.chat.ChatResult
import org.togetherly.application.dto.chat.CreateDirectChatCommand
import org.togetherly.application.port.inbound.chat.CreateDirectChatUseCase
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.ChatCreatedEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.chat.ChatType
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.ChatRepository
import org.togetherly.domain.port.outbound.UserRepository
import org.togetherly.domain.service.ChatDomainService
import org.springframework.stereotype.Service

/**
 * Service implementation of [CreateDirectChatUseCase].
 *
 * Validates both users exist and no duplicate direct chat exists, then creates the chat
 * and publishes a creation event.
 */
@Service
class CreateDirectChatService(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository,
    private val chatDomainService: ChatDomainService,
    private val eventPublisher: EventPublisherPort
) : CreateDirectChatUseCase {

    /**
     * Creates a direct chat between two users.
     *
     * @param command the direct chat creation details
     * @return the newly created chat's summary
     * @throws DomainException.UserNotFoundException if either user does not exist
     * @throws DomainException.DirectChatAlreadyExistsException if a direct chat already exists between the users
     */
    override suspend fun execute(command: CreateDirectChatCommand): ChatResult {
        val requesterId = UserId.from(command.requesterId)
        val otherId = UserId.from(command.otherUserId)

        userRepository.findById(requesterId)
            ?: throw DomainException.UserNotFoundException(command.requesterId)
        userRepository.findById(otherId)
            ?: throw DomainException.UserNotFoundException(command.otherUserId)

        val existing = chatRepository.findDirectChatBetween(requesterId, otherId)
        if (!chatDomainService.validateDirectChatCreation(existing)) {
            throw DomainException.DirectChatAlreadyExistsException(command.requesterId, command.otherUserId)
        }

        val chat = Chat.createDirect(requesterId, otherId)
        val saved = chatRepository.save(chat)

        eventPublisher.publish(ChatCreatedEvent(saved.id, ChatType.DIRECT, requesterId))

        return saved.toResult()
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
