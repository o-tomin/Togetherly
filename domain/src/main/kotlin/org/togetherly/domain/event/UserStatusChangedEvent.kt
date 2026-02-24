package org.togetherly.domain.event

import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.model.user.UserStatus
import java.time.Instant

/**
 * Raised when a user's presence status changes (e.g., online, offline, away).
 *
 * @property userId identifier of the user whose status changed
 * @property newStatus the updated presence status
 * @property occurredAt timestamp when the event occurred
 */
data class UserStatusChangedEvent(
    val userId: UserId,
    val newStatus: UserStatus,
    override val occurredAt: Instant = Instant.now()
) : DomainEvent
