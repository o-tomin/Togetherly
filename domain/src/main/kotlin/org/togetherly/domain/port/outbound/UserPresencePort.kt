package org.togetherly.domain.port.outbound

import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.model.user.UserStatus

interface UserPresencePort {
    suspend fun setStatus(userId: UserId, status: UserStatus)
    suspend fun getStatus(userId: UserId): UserStatus
    suspend fun getStatuses(userIds: List<UserId>): Map<UserId, UserStatus>
}
