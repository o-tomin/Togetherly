package org.togetherly.domain.event

import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.model.user.UserStatus
import java.time.Instant

data class UserStatusChangedEvent(
    val userId: UserId,
    val newStatus: UserStatus,
    override val occurredAt: Instant = Instant.now()
) : DomainEvent
