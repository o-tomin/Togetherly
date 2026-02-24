package org.togetherly.infrastructure.persistence.mapper

import org.togetherly.domain.model.user.User
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.model.user.UserStatus
import org.togetherly.infrastructure.persistence.entity.UserJpaEntity

object UserPersistenceMapper {
    fun UserJpaEntity.toDomain(): User = User(
        id = UserId(id),
        username = username,
        displayName = displayName,
        avatarUrl = avatarUrl,
        status = UserStatus.valueOf(status),
        lastSeenAt = lastSeenAt,
        createdAt = createdAt
    )

    fun User.toJpa(): UserJpaEntity = UserJpaEntity(
        id = id.value,
        username = username,
        displayName = displayName,
        avatarUrl = avatarUrl,
        status = status.name,
        lastSeenAt = lastSeenAt,
        createdAt = createdAt
    )
}
