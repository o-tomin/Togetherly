package org.togetherly.application.dto.user

import org.togetherly.domain.model.user.UserStatus

/**
 * Command to update a user's presence status.
 *
 * @property userId the ID of the user whose status is being updated
 * @property status the new status to set (ONLINE, OFFLINE, or AWAY)
 */
data class UpdateUserStatusCommand(
    val userId: String,
    val status: UserStatus
)
