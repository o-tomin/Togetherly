package org.togetherly.domain.model.user

/**
 * Represents the online presence state of a user.
 */
enum class UserStatus {
    /** The user is actively connected and available. */
    ONLINE,

    /** The user is disconnected or has signed out. */
    OFFLINE,

    /** The user is connected but inactive or has manually set away status. */
    AWAY
}
