package org.togetherly.domain.model.user

import java.util.UUID

@JvmInline
value class UserId(val value: UUID) {
    companion object {
        fun generate(): UserId = UserId(UUID.randomUUID())
        fun from(raw: String): UserId = UserId(UUID.fromString(raw))
    }
}
