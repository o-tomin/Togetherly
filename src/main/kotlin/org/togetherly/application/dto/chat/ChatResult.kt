package org.togetherly.application.dto.chat

import org.togetherly.domain.model.chat.ChatType
import java.time.Instant

data class ChatResult(
    val id: String,
    val type: ChatType,
    val name: String?,
    val avatarUrl: String?,
    val memberCount: Int,
    val createdAt: Instant
)
