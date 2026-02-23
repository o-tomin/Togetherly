package org.togetherly.application.port.outbound

import java.time.Instant

interface ClockPort {
    fun now(): Instant
}
