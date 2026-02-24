package org.togetherly.domain.model.chat

import java.util.UUID

/**
 * Type-safe wrapper around a [UUID] that uniquely identifies a [Chat][org.togetherly.domain.model.chat.Chat].
 *
 * Using an inline value class eliminates runtime overhead while preventing accidental
 * misuse of raw UUIDs across different entity types.
 *
 * @property value The underlying UUID.
 */
@JvmInline
value class ChatId(val value: UUID) {
    companion object {
        /** Generates a new [ChatId] with a random UUID. */
        fun generate(): ChatId = ChatId(UUID.randomUUID())

        /**
         * Parses a [ChatId] from its string representation.
         *
         * @param raw A string in standard UUID format.
         * @return The corresponding [ChatId].
         * @throws IllegalArgumentException if [raw] is not a valid UUID string.
         */
        fun from(raw: String): ChatId = ChatId(UUID.fromString(raw))
    }
}
