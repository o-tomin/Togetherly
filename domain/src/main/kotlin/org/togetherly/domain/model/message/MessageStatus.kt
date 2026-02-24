package org.togetherly.domain.model.message

/**
 * Tracks the delivery lifecycle of a message.
 *
 * Statuses progress in order: [SENT] -> [DELIVERED] -> [READ].
 */
enum class MessageStatus {
    /** The message has been persisted and dispatched by the server. */
    SENT,

    /** The message has been received by the recipient's device. */
    DELIVERED,

    /** The message has been seen by at least one recipient. */
    READ
}
