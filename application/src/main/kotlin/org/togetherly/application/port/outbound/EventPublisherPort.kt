package org.togetherly.application.port.outbound

import org.togetherly.domain.event.DomainEvent

interface EventPublisherPort {
    suspend fun publish(event: DomainEvent)
}
