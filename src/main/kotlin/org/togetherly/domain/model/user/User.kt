package org.togetherly.domain.model.user

import java.time.Instant

data class User(
    val id: UserId,
    val username: String,
    val displayName: String,
    val avatarUrl: String?,
    val status: UserStatus,
    val lastSeenAt: Instant?,
    val createdAt: Instant
) {
    fun goOnline(): User = copy(status = UserStatus.ONLINE, lastSeenAt = Instant.now())
    fun goOffline(): User = copy(status = UserStatus.OFFLINE, lastSeenAt = Instant.now())
    fun goAway(): User = copy(status = UserStatus.AWAY, lastSeenAt = Instant.now())
    fun updateDisplayName(name: String): User = copy(displayName = name)
    fun updateAvatar(url: String): User = copy(avatarUrl = url)

    companion object {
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
