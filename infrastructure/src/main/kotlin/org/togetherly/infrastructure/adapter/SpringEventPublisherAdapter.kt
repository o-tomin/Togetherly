package org.togetherly.infrastructure.adapter

import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.DomainEvent
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component

@Component
class SpringEventPublisherAdapter(
    private val publisher: ApplicationEventPublisher
) : EventPublisherPort {
    override suspend fun publish(event: DomainEvent) {
        publisher.publishEvent(event)
    }
}
