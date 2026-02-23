package org.togetherly.application.dto.user

import org.togetherly.domain.model.user.UserStatus

data class UpdateUserStatusCommand(
    val userId: String,
    val status: UserStatus
)
