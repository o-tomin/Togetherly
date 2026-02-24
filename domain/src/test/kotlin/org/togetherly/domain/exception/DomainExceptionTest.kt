package org.togetherly.domain.exception

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DomainExceptionTest {

    @Test
    fun `UserNotFoundException has correct message and extends RuntimeException`() {
        val ex = DomainException.UserNotFoundException("user-123")

        assertEquals("User not found: user-123", ex.message)
        assertIs<RuntimeException>(ex)
        assertIs<DomainException>(ex)
    }

    @Test
    fun `UsernameAlreadyExistsException has correct message`() {
        val ex = DomainException.UsernameAlreadyExistsException("alice")

        assertEquals("Username already taken: alice", ex.message)
        assertIs<RuntimeException>(ex)
    }

    @Test
    fun `ChatNotFoundException has correct message`() {
        val ex = DomainException.ChatNotFoundException("chat-456")

        assertEquals("Chat not found: chat-456", ex.message)
        assertIs<RuntimeException>(ex)
    }

    @Test
    fun `DirectChatAlreadyExistsException has correct message`() {
        val ex = DomainException.DirectChatAlreadyExistsException("userA", "userB")

        assertEquals("Direct chat already exists between userA and userB", ex.message)
        assertIs<RuntimeException>(ex)
    }

    @Test
    fun `NotChatMemberException has correct message`() {
        val ex = DomainException.NotChatMemberException("user-1", "chat-2")

        assertEquals("User user-1 is not a member of chat chat-2", ex.message)
        assertIs<RuntimeException>(ex)
    }

    @Test
    fun `InsufficientChatPermissionException has correct message`() {
        val ex = DomainException.InsufficientChatPermissionException("user-1", "chat-2")

        assertEquals("User user-1 lacks permission in chat chat-2", ex.message)
        assertIs<RuntimeException>(ex)
    }

    @Test
    fun `InvalidGroupNameException has correct message`() {
        val ex = DomainException.InvalidGroupNameException("")

        assertEquals("Invalid group name: ", ex.message)
        assertIs<RuntimeException>(ex)
    }

    @Test
    fun `CannotRemoveChatOwnerException has correct message`() {
        val ex = DomainException.CannotRemoveChatOwnerException("chat-99")

        assertEquals("Cannot remove the owner of chat chat-99", ex.message)
        assertIs<RuntimeException>(ex)
    }

    @Test
    fun `MessageNotFoundException has correct message`() {
        val ex = DomainException.MessageNotFoundException("msg-42")

        assertEquals("Message not found: msg-42", ex.message)
        assertIs<RuntimeException>(ex)
    }

    @Test
    fun `InvalidMessageContentException has correct message`() {
        val ex = DomainException.InvalidMessageContentException("body is empty")

        assertEquals("Invalid message content: body is empty", ex.message)
        assertIs<RuntimeException>(ex)
    }

    @Test
    fun `MessageTooLongException has correct message`() {
        val ex = DomainException.MessageTooLongException(5000)

        assertEquals("Message exceeds maximum length of 5000 characters", ex.message)
        assertIs<RuntimeException>(ex)
    }

    @Test
    fun `FileTooLargeException has correct message`() {
        val ex = DomainException.FileTooLargeException(10_485_760L)

        assertEquals("File exceeds maximum size of 10485760 bytes", ex.message)
        assertIs<RuntimeException>(ex)
    }

    @Test
    fun `all exception subtypes are instances of DomainException`() {
        val exceptions: List<DomainException> = listOf(
            DomainException.UserNotFoundException("u"),
            DomainException.UsernameAlreadyExistsException("u"),
            DomainException.ChatNotFoundException("c"),
            DomainException.DirectChatAlreadyExistsException("a", "b"),
            DomainException.NotChatMemberException("u", "c"),
            DomainException.InsufficientChatPermissionException("u", "c"),
            DomainException.InvalidGroupNameException("n"),
            DomainException.CannotRemoveChatOwnerException("c"),
            DomainException.MessageNotFoundException("m"),
            DomainException.InvalidMessageContentException("r"),
            DomainException.MessageTooLongException(100),
            DomainException.FileTooLargeException(100L)
        )

        exceptions.forEach { ex ->
            assertIs<DomainException>(ex)
            assertIs<RuntimeException>(ex)
        }
    }
}
