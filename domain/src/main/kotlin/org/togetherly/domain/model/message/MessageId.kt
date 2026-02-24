package org.togetherly.domain.model.message

import java.util.UUID

/**
 * Type-safe wrapper around a [UUID] that uniquely identifies a [Message][org.togetherly.domain.model.message.Message].
 *
 * Using an inline value class eliminates runtime overhead while preventing accidental
 * misuse of raw UUIDs across different entity types.
 *
 * @property value The underlying UUID.
 */
@JvmInline
value class MessageId(val value: UUID) {
    companion object {
        /** Generates a new [MessageId] with a random UUID. */
        fun generate(): MessageId = MessageId(UUID.randomUUID())

        /**
         * Parses a [MessageId] from its string representation.
         *
         * @param raw A string in standard UUID format.
         * @return The corresponding [MessageId].
         * @throws IllegalArgumentException if [raw] is not a valid UUID string.
         */
        fun from(raw: String): MessageId = MessageId(UUID.fromString(raw))
    }
}
