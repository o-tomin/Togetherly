package org.togetherly.application.dto.user

data class RegisterUserCommand(
    val username: String,
    val displayName: String
)
