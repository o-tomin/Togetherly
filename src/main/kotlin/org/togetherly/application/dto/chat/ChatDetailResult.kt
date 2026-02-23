package org.togetherly.application.dto.chat

import org.togetherly.domain.model.chat.ChatType
import org.togetherly.domain.model.chat.MemberRole
import java.time.Instant

data class ChatDetailResult(
    val id: String,
    val type: ChatType,
    val name: String?,
    val avatarUrl: String?,
    val members: List<ChatMemberResult>,
    val createdAt: Instant
)

data class ChatMemberResult(
    val userId: String,
    val displayName: String,
    val role: MemberRole,
    val joinedAt: Instant
)
