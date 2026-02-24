package org.togetherly.application.port.outbound

import java.time.Instant

/**
 * Outbound port providing the current time. Enables testability by abstracting time access.
 */
interface ClockPort {

    /**
     * Returns the current timestamp.
     *
     * @return the current [Instant]
     */
    fun now(): Instant
}
