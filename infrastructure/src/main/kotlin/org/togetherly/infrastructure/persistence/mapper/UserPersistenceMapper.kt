package org.togetherly.infrastructure.persistence.mapper

import org.togetherly.domain.model.user.User
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.model.user.UserStatus
import org.togetherly.infrastructure.persistence.entity.UserJpaEntity

/**
 * Mapper that converts between [UserJpaEntity] (persistence model) and [User] (domain model).
 *
 * Declared as an `object` with extension functions so conversions can be invoked
 * directly on entity or domain instances after importing the relevant function.
 */
object UserPersistenceMapper {
    /** Converts this [UserJpaEntity] to a domain [User], mapping the status string to [UserStatus]. */
    fun UserJpaEntity.toDomain(): User = User(
        id = UserId(id),
        username = username,
        displayName = displayName,
        avatarUrl = avatarUrl,
        status = UserStatus.valueOf(status),
        lastSeenAt = lastSeenAt,
        createdAt = createdAt
    )

    /** Converts this domain [User] to a [UserJpaEntity] for persistence. */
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
