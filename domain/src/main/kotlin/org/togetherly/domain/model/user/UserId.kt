package org.togetherly.domain.model.user

import java.util.UUID

/**
 * Type-safe wrapper around a [UUID] that uniquely identifies a [User][org.togetherly.domain.model.user.User].
 *
 * Using an inline value class eliminates runtime overhead while preventing accidental
 * misuse of raw UUIDs across different entity types (e.g., mixing up user and chat IDs).
 *
 * @property value The underlying UUID.
 */
@JvmInline
value class UserId(val value: UUID) {
    companion object {
        /** Generates a new [UserId] with a random UUID. */
        fun generate(): UserId = UserId(UUID.randomUUID())

        /**
         * Parses a [UserId] from its string representation.
         *
         * @param raw A string in standard UUID format.
         * @return The corresponding [UserId].
         * @throws IllegalArgumentException if [raw] is not a valid UUID string.
         */
        fun from(raw: String): UserId = UserId(UUID.fromString(raw))
    }
}
