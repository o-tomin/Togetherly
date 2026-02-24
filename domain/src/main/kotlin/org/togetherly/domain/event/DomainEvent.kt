package org.togetherly.domain.event

import java.time.Instant

/**
 * Base sealed interface for all domain events in the Togetherly platform.
 *
 * Domain events represent significant state changes that have occurred within the domain.
 * They are raised by domain operations and consumed by application-layer handlers to
 * trigger side effects (e.g., notifications, projections, analytics).
 *
 * All subtypes must specify when the event [occurredAt].
 */
sealed interface DomainEvent {
    /** The timestamp when this domain event occurred. */
    val occurredAt: Instant
}
