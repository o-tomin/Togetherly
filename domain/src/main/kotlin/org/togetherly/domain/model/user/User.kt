package org.togetherly.domain.model.user

import java.time.Instant

/**
 * Core domain entity representing a user in the Togetherly messaging platform.
 *
 * Encapsulates user identity, profile information, and presence state. All state transitions
 * return new immutable instances, preserving domain invariants.
 *
 * @property id Unique identifier for this user.
 * @property username Unique login handle; must not change after creation.
 * @property displayName User-visible name shown in chats and profiles.
 * @property avatarUrl Optional URL to the user's profile picture.
 * @property status Current online presence status.
 * @property lastSeenAt Timestamp of the most recent presence change, or null if never seen.
 * @property createdAt Timestamp when the user account was created.
 */
data class User(
    val id: UserId,
    val username: String,
    val displayName: String,
    val avatarUrl: String?,
    val status: UserStatus,
    val lastSeenAt: Instant?,
    val createdAt: Instant
) {
    /** Transitions the user to [UserStatus.ONLINE] and records the current time as last seen. */
    fun goOnline(): User = copy(status = UserStatus.ONLINE, lastSeenAt = Instant.now())

    /** Transitions the user to [UserStatus.OFFLINE] and records the current time as last seen. */
    fun goOffline(): User = copy(status = UserStatus.OFFLINE, lastSeenAt = Instant.now())

    /** Transitions the user to [UserStatus.AWAY] and records the current time as last seen. */
    fun goAway(): User = copy(status = UserStatus.AWAY, lastSeenAt = Instant.now())

    /** Returns a copy of this user with the given [name] as the new display name. */
    fun updateDisplayName(name: String): User = copy(displayName = name)

    /** Returns a copy of this user with the given [url] as the new avatar URL. */
    fun updateAvatar(url: String): User = copy(avatarUrl = url)

    companion object {
        /**
         * Factory method to create a new user with a generated ID and default state.
         *
         * The user starts as [UserStatus.OFFLINE] with no avatar and no last-seen timestamp.
         *
         * @param username Unique login handle for the new user.
         * @param displayName Initial display name.
         * @return A new [User] instance ready to be persisted.
         */
        fun create(username: String, displayName: String): User = User(
            id = UserId.generate(),
            username = username,
            displayName = displayName,
            avatarUrl = null,
            status = UserStatus.OFFLINE,
            lastSeenAt = null,
            createdAt = Instant.now()
        )
    }
}
