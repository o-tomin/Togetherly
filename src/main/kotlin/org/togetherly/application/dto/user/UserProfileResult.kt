package org.togetherly.application.dto.user

import org.togetherly.domain.model.user.UserStatus
import java.time.Instant

data class UserProfileResult(
    val id: String,
    val username: String,
    val displayName: String,
    val avatarUrl: String?,
    val status: UserStatus,
    val lastSeenAt: Instant?
)
