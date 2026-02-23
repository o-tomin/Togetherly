package org.togetherly.presentation.rest.dto.response

data class ChatDetailResponse(
    val id: String,
    val type: String,
    val name: String?,
    val avatarUrl: String?,
    val members: List<ChatMemberResponse>,
    val createdAt: String
)

data class ChatMemberResponse(
    val userId: String,
    val displayName: String,
    val role: String,
    val joinedAt: String
)
