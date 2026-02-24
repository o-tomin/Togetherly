package org.togetherly.presentation.rest.mapper

import org.togetherly.application.dto.user.RegisterUserCommand
import org.togetherly.application.dto.user.UserProfileResult
import org.togetherly.presentation.rest.dto.request.RegisterUserRequest
import org.togetherly.presentation.rest.dto.response.UserResponse

/**
 * Maps between user-related API DTOs and application-layer commands/results.
 */
object UserApiMapper {
    /**
     * Converts a [RegisterUserRequest] to a [RegisterUserCommand] for the application layer.
     */
    fun RegisterUserRequest.toCommand() = RegisterUserCommand(
        username = username,
        displayName = displayName
    )

    /**
     * Converts a [UserProfileResult] from the application layer to a [UserResponse] API DTO.
     */
    fun UserProfileResult.toResponse() = UserResponse(
        id = id,
        username = username,
        displayName = displayName,
        avatarUrl = avatarUrl,
        status = status.name,
        lastSeenAt = lastSeenAt?.toString()
    )
}
