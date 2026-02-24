package org.togetherly.presentation.rest.dto.response

/**
 * Response DTO representing a user's public profile.
 *
 * @property id unique user identifier
 * @property username the user's login name
 * @property displayName the user-visible display name
 * @property avatarUrl URL to the user's avatar image, or null if not set
 * @property status the user's current presence status (e.g., ONLINE, OFFLINE)
 * @property lastSeenAt ISO-8601 timestamp of when the user was last active, or null
 */
data class UserResponse(
    val id: String,
    val username: String,
    val displayName: String,
    val avatarUrl: String?,
    val status: String,
    val lastSeenAt: String?
)
