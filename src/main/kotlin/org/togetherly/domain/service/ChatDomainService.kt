package org.togetherly.domain.service

import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.user.UserId

interface ChatDomainService {
    fun validateDirectChatCreation(existingChat: Chat?): Boolean
    fun canAddMember(chat: Chat, actorId: UserId): Boolean
    fun canRemoveMember(chat: Chat, actorId: UserId, targetId: UserId): Boolean
    fun validateGroupName(name: String): Boolean
}
