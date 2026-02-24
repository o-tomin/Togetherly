package org.togetherly.application.service.chat

import org.togetherly.application.dto.chat.AddChatMemberCommand
import org.togetherly.application.port.inbound.chat.AddChatMemberUseCase
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.MemberJoinedChatEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.ChatRepository
import org.togetherly.domain.port.outbound.UserRepository
import org.togetherly.domain.service.ChatDomainService
import org.springframework.stereotype.Service

/**
 * Service implementation of [AddChatMemberUseCase].
 *
 * Verifies permissions, validates the new member exists, adds them to the chat,
 * and publishes a member-joined event.
 */
@Service
class AddChatMemberService(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository,
    private val chatDomainService: ChatDomainService,
    private val eventPublisher: EventPublisherPort
) : AddChatMemberUseCase {

    /**
     * Adds a new member to a group chat after verifying the requester has permission.
     *
     * @param command the member addition details
     * @throws DomainException.ChatNotFoundException if the chat does not exist
     * @throws DomainException.InsufficientChatPermissionException if the requester lacks permission
     * @throws DomainException.UserNotFoundException if the new member does not exist
     */
    override suspend fun execute(command: AddChatMemberCommand) {
        val chatId = ChatId.from(command.chatId)
        val requesterId = UserId.from(command.requesterId)
        val newMemberId = UserId.from(command.newMemberId)

        val chat = chatRepository.findById(chatId)
            ?: throw DomainException.ChatNotFoundException(command.chatId)

        if (!chatDomainService.canAddMember(chat, requesterId)) {
            throw DomainException.InsufficientChatPermissionException(command.requesterId, command.chatId)
        }

        userRepository.findById(newMemberId)
            ?: throw DomainException.UserNotFoundException(command.newMemberId)

        val updated = chat.addMember(newMemberId)
        chatRepository.save(updated)

        eventPublisher.publish(MemberJoinedChatEvent(chatId, newMemberId))
    }
}
