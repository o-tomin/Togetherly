package org.togetherly.infrastructure.adapter

import org.togetherly.application.port.outbound.ClockPort
import org.springframework.stereotype.Component
import java.time.Instant

/**
 * Adapter that implements [ClockPort] using the system clock.
 *
 * Provides the current UTC timestamp via [Instant.now]. This indirection allows
 * application-layer code to remain testable with a substituted clock.
 */
@Component
class SystemClockAdapter : ClockPort {
    override fun now(): Instant = Instant.now()
}
