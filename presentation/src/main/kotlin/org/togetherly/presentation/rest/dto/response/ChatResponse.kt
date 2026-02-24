package org.togetherly.presentation.rest.dto.response

data class ChatResponse(
    val id: String,
    val type: String,
    val name: String?,
    val avatarUrl: String?,
    val memberCount: Int,
    val createdAt: String
)
