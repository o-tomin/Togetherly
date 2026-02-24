package org.togetherly.domain.model.chat

/**
 * Distinguishes the two kinds of conversations supported by the platform.
 */
enum class ChatType {
    /** A one-to-one conversation between exactly two users. */
    DIRECT,

    /** A named conversation with one or more members and role-based permissions. */
    GROUP
}
