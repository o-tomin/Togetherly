package org.togetherly.infrastructure.adapter

import org.togetherly.application.port.outbound.ClockPort
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class SystemClockAdapter : ClockPort {
    override fun now(): Instant = Instant.now()
}
