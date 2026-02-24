package org.togetherly.application.service.chat

import org.togetherly.application.dto.chat.ChatResult
import org.togetherly.application.dto.chat.CreateGroupChatCommand
import org.togetherly.application.port.inbound.chat.CreateGroupChatUseCase
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.ChatCreatedEvent
import org.togetherly.domain.event.MemberJoinedChatEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.chat.ChatType
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.ChatRepository
import org.togetherly.domain.port.outbound.UserRepository
import org.togetherly.domain.service.ChatDomainService
import org.springframework.stereotype.Service

/**
 * Service implementation of [CreateGroupChatUseCase].
 *
 * Validates the group name, verifies all members exist, creates the group chat,
 * and publishes creation and member-joined events.
 */
@Service
class CreateGroupChatService(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository,
    private val chatDomainService: ChatDomainService,
    private val eventPublisher: EventPublisherPort
) : CreateGroupChatUseCase {

    /**
     * Creates a new group chat with the specified name and initial members.
     *
     * @param command the group creation details
     * @return the newly created group chat's summary
     * @throws DomainException.InvalidGroupNameException if the group name fails validation
     * @throws DomainException.UserNotFoundException if the creator or any initial member does not exist
     */
    override suspend fun execute(command: CreateGroupChatCommand): ChatResult {
        if (!chatDomainService.validateGroupName(command.name)) {
            throw DomainException.InvalidGroupNameException(command.name)
        }

        val creatorId = UserId.from(command.creatorId)
        userRepository.findById(creatorId)
            ?: throw DomainException.UserNotFoundException(command.creatorId)

        var chat = Chat.createGroup(command.name, creatorId)

        for (memberIdStr in command.initialMemberIds) {
            val memberId = UserId.from(memberIdStr)
            userRepository.findById(memberId)
                ?: throw DomainException.UserNotFoundException(memberIdStr)
            chat = chat.addMember(memberId)
        }

        val saved = chatRepository.save(chat)

        eventPublisher.publish(ChatCreatedEvent(saved.id, ChatType.GROUP, creatorId))
        for (memberIdStr in command.initialMemberIds) {
            eventPublisher.publish(MemberJoinedChatEvent(saved.id, UserId.from(memberIdStr)))
        }

        return ChatResult(
            id = saved.id.value.toString(),
            type = saved.type,
            name = saved.name,
            avatarUrl = saved.avatarUrl,
            memberCount = saved.members.size,
            createdAt = saved.createdAt
        )
    }
}
