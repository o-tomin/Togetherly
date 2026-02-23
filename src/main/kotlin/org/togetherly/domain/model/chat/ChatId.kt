package org.togetherly.domain.model.chat

import java.util.UUID

@JvmInline
value class ChatId(val value: UUID) {
    companion object {
        fun generate(): ChatId = ChatId(UUID.randomUUID())
        fun from(raw: String): ChatId = ChatId(UUID.fromString(raw))
    }
}
