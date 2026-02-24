package org.togetherly.application.dto.user

import org.togetherly.domain.model.user.UserStatus
import java.time.Instant

/**
 * Result containing a user's profile information.
 *
 * @property id the unique identifier of the user
 * @property username the user's unique username
 * @property displayName the user's display name
 * @property avatarUrl URL to the user's avatar image, or null if not set
 * @property status the user's current online status
 * @property lastSeenAt timestamp of the user's last activity, or null if never seen
 */
data class UserProfileResult(
    val id: String,
    val username: String,
    val displayName: String,
    val avatarUrl: String?,
    val status: UserStatus,
    val lastSeenAt: Instant?
)
