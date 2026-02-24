package org.togetherly.domain.model.chat

/**
 * Defines the permission level of a user within a group chat.
 *
 * Roles are ordered from most privileged to least privileged.
 */
enum class MemberRole {
    /** The creator of the chat. Has full control and cannot be removed. */
    OWNER,

    /** A promoted member who can add/remove other members. */
    ADMIN,

    /** A regular participant with no administrative privileges. */
    MEMBER
}
