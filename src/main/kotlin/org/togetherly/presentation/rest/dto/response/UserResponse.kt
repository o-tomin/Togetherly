package org.togetherly.presentation.rest.dto.response

data class UserResponse(
    val id: String,
    val username: String,
    val displayName: String,
    val avatarUrl: String?,
    val status: String,
    val lastSeenAt: String?
)
