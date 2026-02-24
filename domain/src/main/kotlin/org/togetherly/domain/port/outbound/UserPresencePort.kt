package org.togetherly.domain.port.outbound

import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.model.user.UserStatus

/**
 * Outbound port for managing real-time user presence state.
 *
 * The domain uses this port to read and update online/offline/away status
 * without coupling to any specific presence infrastructure (e.g., Redis, WebSocket tracker).
 */
interface UserPresencePort {
    /**
     * Updates a user's presence status.
     *
     * @param userId The user whose status to update.
     * @param status The new presence status.
     */
    suspend fun setStatus(userId: UserId, status: UserStatus)

    /**
     * Retrieves the current presence status for a single user.
     *
     * @param userId The user to query.
     * @return The user's current [UserStatus].
     */
    suspend fun getStatus(userId: UserId): UserStatus

    /**
     * Retrieves the current presence status for multiple users in a single call.
     *
     * @param userIds The users to query.
     * @return A map from each [UserId] to their current [UserStatus].
     */
    suspend fun getStatuses(userIds: List<UserId>): Map<UserId, UserStatus>
}
