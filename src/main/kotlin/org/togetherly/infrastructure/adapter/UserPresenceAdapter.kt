package org.togetherly.infrastructure.adapter

import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.model.user.UserStatus
import org.togetherly.domain.port.outbound.UserPresencePort
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

@Component
class UserPresenceAdapter : UserPresencePort {
    private val presenceMap = ConcurrentHashMap<UserId, UserStatus>()

    override suspend fun setStatus(userId: UserId, status: UserStatus) {
        presenceMap[userId] = status
    }

    override suspend fun getStatus(userId: UserId): UserStatus =
        presenceMap[userId] ?: UserStatus.OFFLINE

    override suspend fun getStatuses(userIds: List<UserId>): Map<UserId, UserStatus> =
        userIds.associateWith { presenceMap[it] ?: UserStatus.OFFLINE }
}
