package org.togetherly.presentation.rest.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

/**
 * Request payload for registering a new user account.
 *
 * @property username unique login name (3-30 characters)
 * @property displayName user-visible name shown in chats (1-50 characters)
 */
data class RegisterUserRequest(
    @field:NotBlank
    @field:Size(min = 3, max = 30)
    val username: String,

    @field:NotBlank
    @field:Size(min = 1, max = 50)
    val displayName: String
)
