package org.togetherly.infrastructure.adapter

import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.service.ChatDomainService
import org.springframework.stereotype.Component

@Component
class ChatDomainServiceImpl : ChatDomainService {

    override fun validateDirectChatCreation(existingChat: Chat?): Boolean =
        existingChat == null

    override fun canAddMember(chat: Chat, actorId: UserId): Boolean =
        chat.isAdmin(actorId)

    override fun canRemoveMember(chat: Chat, actorId: UserId, targetId: UserId): Boolean =
        chat.isAdmin(actorId) && actorId != targetId

    override fun validateGroupName(name: String): Boolean =
        name.isNotBlank() && name.length in 1..100
}
