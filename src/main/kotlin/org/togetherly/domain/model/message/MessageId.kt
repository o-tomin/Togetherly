package org.togetherly.domain.model.message

import java.util.UUID

@JvmInline
value class MessageId(val value: UUID) {
    companion object {
        fun generate(): MessageId = MessageId(UUID.randomUUID())
        fun from(raw: String): MessageId = MessageId(UUID.fromString(raw))
    }
}
