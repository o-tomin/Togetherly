package org.togetherly.infrastructure.adapter

import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.DomainEvent
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component

/**
 * Adapter that implements [EventPublisherPort] by delegating to Spring's [ApplicationEventPublisher].
 *
 * Bridges domain events into the Spring event system, allowing other infrastructure
 * components (e.g., WebSocket handlers) to listen for and react to domain events
 * via `@EventListener`.
 */
@Component
class SpringEventPublisherAdapter(
    private val publisher: ApplicationEventPublisher
) : EventPublisherPort {
    override suspend fun publish(event: DomainEvent) {
        publisher.publishEvent(event)
    }
}
