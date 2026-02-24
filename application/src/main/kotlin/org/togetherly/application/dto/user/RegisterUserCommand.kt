package org.togetherly.application.dto.user

/**
 * Command to register a new user in the system.
 *
 * @property username the unique username for the new user
 * @property displayName the user's display name shown to other users
 */
data class RegisterUserCommand(
    val username: String,
    val displayName: String
)
