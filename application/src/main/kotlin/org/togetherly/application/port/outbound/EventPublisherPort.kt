package org.togetherly.application.port.outbound

import org.togetherly.domain.event.DomainEvent

/**
 * Outbound port for publishing domain events to external consumers.
 */
interface EventPublisherPort {

    /**
     * Publishes a domain event for asynchronous processing by subscribers.
     *
     * @param event the domain event to publish
     */
    suspend fun publish(event: DomainEvent)
}
