package org.togetherly.domain.exception

/**
 * Sealed hierarchy of all domain-level exceptions.
 *
 * Using a sealed class enables exhaustive handling in exception mappers (e.g.,
 * [org.togetherly.presentation.rest.advice.GlobalExceptionHandler]) and ensures
 * every domain error is explicitly accounted for at compile time.
 *
 * @property message human-readable description of the error
 */
sealed class DomainException(override val message: String) : RuntimeException(message) {

    /** Thrown when a user cannot be found by their identifier. */
    class UserNotFoundException(userId: String) :
        DomainException("User not found: $userId")

    /** Thrown when attempting to register a username that is already taken. */
    class UsernameAlreadyExistsException(username: String) :
        DomainException("Username already taken: $username")

    /** Thrown when a chat cannot be found by its identifier. */
    class ChatNotFoundException(chatId: String) :
        DomainException("Chat not found: $chatId")

    /** Thrown when a direct chat between two users already exists. */
    class DirectChatAlreadyExistsException(userA: String, userB: String) :
        DomainException("Direct chat already exists between $userA and $userB")

    /** Thrown when a user attempts an action in a chat they do not belong to. */
    class NotChatMemberException(userId: String, chatId: String) :
        DomainException("User $userId is not a member of chat $chatId")

    /** Thrown when a user lacks the required role to perform a chat operation. */
    class InsufficientChatPermissionException(userId: String, chatId: String) :
        DomainException("User $userId lacks permission in chat $chatId")

    /** Thrown when a group chat name fails validation rules. */
    class InvalidGroupNameException(name: String) :
        DomainException("Invalid group name: $name")

    /** Thrown when attempting to remove the owner from their own chat. */
    class CannotRemoveChatOwnerException(chatId: String) :
        DomainException("Cannot remove the owner of chat $chatId")

    /** Thrown when a message cannot be found by its identifier. */
    class MessageNotFoundException(messageId: String) :
        DomainException("Message not found: $messageId")

    /** Thrown when message content is invalid (e.g., missing required fields). */
    class InvalidMessageContentException(reason: String) :
        DomainException("Invalid message content: $reason")

    /** Thrown when a text message exceeds the allowed character limit. */
    class MessageTooLongException(maxLength: Int) :
        DomainException("Message exceeds maximum length of $maxLength characters")

    /** Thrown when a media attachment exceeds the allowed file size. */
    class FileTooLargeException(maxBytes: Long) :
        DomainException("File exceeds maximum size of $maxBytes bytes")
}
