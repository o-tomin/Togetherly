package org.togetherly.application.service.chat

import org.togetherly.application.dto.chat.RemoveChatMemberCommand
import org.togetherly.application.port.inbound.chat.RemoveChatMemberUseCase
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.MemberLeftChatEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.chat.MemberRole
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.ChatRepository
import org.togetherly.domain.service.ChatDomainService
import org.springframework.stereotype.Service

@Service
class RemoveChatMemberService(
    private val chatRepository: ChatRepository,
    private val chatDomainService: ChatDomainService,
    private val eventPublisher: EventPublisherPort
) : RemoveChatMemberUseCase {

    override suspend fun execute(command: RemoveChatMemberCommand) {
        val chatId = ChatId.from(command.chatId)
        val requesterId = UserId.from(command.requesterId)
        val targetId = UserId.from(command.targetMemberId)

        val chat = chatRepository.findById(chatId)
            ?: throw DomainException.ChatNotFoundException(command.chatId)

        if (!chatDomainService.canRemoveMember(chat, requesterId, targetId)) {
            throw DomainException.InsufficientChatPermissionException(command.requesterId, command.chatId)
        }

        val targetMember = chat.members.find { it.userId == targetId }
        if (targetMember?.role == MemberRole.OWNER) {
            throw DomainException.CannotRemoveChatOwnerException(command.chatId)
        }

        val updated = chat.removeMember(targetId)
        chatRepository.save(updated)

        eventPublisher.publish(MemberLeftChatEvent(chatId, targetId))
    }
}
