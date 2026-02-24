package org.togetherly.presentation.rest.mapper

import org.togetherly.application.dto.chat.ChatDetailResult
import org.togetherly.application.dto.chat.ChatResult
import org.togetherly.presentation.rest.dto.response.ChatDetailResponse
import org.togetherly.presentation.rest.dto.response.ChatMemberResponse
import org.togetherly.presentation.rest.dto.response.ChatResponse

/**
 * Maps between chat-related application-layer results and API response DTOs.
 */
object ChatApiMapper {
    /**
     * Converts a [ChatResult] from the application layer to a [ChatResponse] summary DTO.
     */
    fun ChatResult.toResponse() = ChatResponse(
        id = id,
        type = type.name,
        name = name,
        avatarUrl = avatarUrl,
        memberCount = memberCount,
        createdAt = createdAt.toString()
    )

    /**
     * Converts a [ChatDetailResult] from the application layer to a [ChatDetailResponse] DTO
     * including the full member list.
     */
    fun ChatDetailResult.toDetailResponse() = ChatDetailResponse(
        id = id,
        type = type.name,
        name = name,
        avatarUrl = avatarUrl,
        members = members.map {
            ChatMemberResponse(
                userId = it.userId,
                displayName = it.displayName,
                role = it.role.name,
                joinedAt = it.joinedAt.toString()
            )
        },
        createdAt = createdAt.toString()
    )
}
