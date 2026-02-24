package org.togetherly.domain.exception

sealed class DomainException(override val message: String) : RuntimeException(message) {

    class UserNotFoundException(userId: String) :
        DomainException("User not found: $userId")

    class UsernameAlreadyExistsException(username: String) :
        DomainException("Username already taken: $username")

    class ChatNotFoundException(chatId: String) :
        DomainException("Chat not found: $chatId")

    class DirectChatAlreadyExistsException(userA: String, userB: String) :
        DomainException("Direct chat already exists between $userA and $userB")

    class NotChatMemberException(userId: String, chatId: String) :
        DomainException("User $userId is not a member of chat $chatId")

    class InsufficientChatPermissionException(userId: String, chatId: String) :
        DomainException("User $userId lacks permission in chat $chatId")

    class InvalidGroupNameException(name: String) :
        DomainException("Invalid group name: $name")

    class CannotRemoveChatOwnerException(chatId: String) :
        DomainException("Cannot remove the owner of chat $chatId")

    class MessageNotFoundException(messageId: String) :
        DomainException("Message not found: $messageId")

    class InvalidMessageContentException(reason: String) :
        DomainException("Invalid message content: $reason")

    class MessageTooLongException(maxLength: Int) :
        DomainException("Message exceeds maximum length of $maxLength characters")

    class FileTooLargeException(maxBytes: Long) :
        DomainException("File exceeds maximum size of $maxBytes bytes")
}
