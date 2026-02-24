package org.togetherly.presentation.rest.advice

import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.togetherly.domain.exception.DomainException
import org.togetherly.presentation.rest.dto.response.ErrorResponse
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class GlobalExceptionHandlerTest {

    private val handler = GlobalExceptionHandler()

    // --- 404 Not Found ---

    @Test
    fun `handleNotFound returns 404 for UserNotFoundException`() {
        val ex = DomainException.UserNotFoundException("user-1")
        val response = handler.handleNotFound(ex)

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
        val body = response.body!!
        assertEquals(404, body.status)
        assertEquals("Not Found", body.error)
        assertEquals("User not found: user-1", body.message)
        assertNotNull(body.timestamp)
    }

    @Test
    fun `handleNotFound returns 404 for ChatNotFoundException`() {
        val ex = DomainException.ChatNotFoundException("chat-99")
        val response = handler.handleNotFound(ex)

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
        val body = response.body!!
        assertEquals(404, body.status)
        assertEquals("Not Found", body.error)
        assertEquals("Chat not found: chat-99", body.message)
        assertNotNull(body.timestamp)
    }

    @Test
    fun `handleNotFound returns 404 for MessageNotFoundException`() {
        val ex = DomainException.MessageNotFoundException("msg-42")
        val response = handler.handleNotFound(ex)

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
        val body = response.body!!
        assertEquals(404, body.status)
        assertEquals("Not Found", body.error)
        assertEquals("Message not found: msg-42", body.message)
        assertNotNull(body.timestamp)
    }

    // --- 409 Conflict ---

    @Test
    fun `handleConflict returns 409 for UsernameAlreadyExistsException`() {
        val ex = DomainException.UsernameAlreadyExistsException("johndoe")
        val response = handler.handleConflict(ex)

        assertEquals(HttpStatus.CONFLICT, response.statusCode)
        val body = response.body!!
        assertEquals(409, body.status)
        assertEquals("Conflict", body.error)
        assertEquals("Username already taken: johndoe", body.message)
        assertNotNull(body.timestamp)
    }

    @Test
    fun `handleConflict returns 409 for DirectChatAlreadyExistsException`() {
        val ex = DomainException.DirectChatAlreadyExistsException("user-1", "user-2")
        val response = handler.handleConflict(ex)

        assertEquals(HttpStatus.CONFLICT, response.statusCode)
        val body = response.body!!
        assertEquals(409, body.status)
        assertEquals("Conflict", body.error)
        assertEquals("Direct chat already exists between user-1 and user-2", body.message)
        assertNotNull(body.timestamp)
    }

    // --- 403 Forbidden ---

    @Test
    fun `handleForbidden returns 403 for NotChatMemberException`() {
        val ex = DomainException.NotChatMemberException("user-5", "chat-10")
        val response = handler.handleForbidden(ex)

        assertEquals(HttpStatus.FORBIDDEN, response.statusCode)
        val body = response.body!!
        assertEquals(403, body.status)
        assertEquals("Forbidden", body.error)
        assertEquals("User user-5 is not a member of chat chat-10", body.message)
        assertNotNull(body.timestamp)
    }

    @Test
    fun `handleForbidden returns 403 for InsufficientChatPermissionException`() {
        val ex = DomainException.InsufficientChatPermissionException("user-5", "chat-10")
        val response = handler.handleForbidden(ex)

        assertEquals(HttpStatus.FORBIDDEN, response.statusCode)
        val body = response.body!!
        assertEquals(403, body.status)
        assertEquals("Forbidden", body.error)
        assertEquals("User user-5 lacks permission in chat chat-10", body.message)
        assertNotNull(body.timestamp)
    }

    @Test
    fun `handleForbidden returns 403 for CannotRemoveChatOwnerException`() {
        val ex = DomainException.CannotRemoveChatOwnerException("chat-10")
        val response = handler.handleForbidden(ex)

        assertEquals(HttpStatus.FORBIDDEN, response.statusCode)
        val body = response.body!!
        assertEquals(403, body.status)
        assertEquals("Forbidden", body.error)
        assertEquals("Cannot remove the owner of chat chat-10", body.message)
        assertNotNull(body.timestamp)
    }

    // --- 400 Bad Request ---

    @Test
    fun `handleBadRequest returns 400 for InvalidMessageContentException`() {
        val ex = DomainException.InvalidMessageContentException("empty body")
        val response = handler.handleBadRequest(ex)

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
        val body = response.body!!
        assertEquals(400, body.status)
        assertEquals("Bad Request", body.error)
        assertEquals("Invalid message content: empty body", body.message)
        assertNotNull(body.timestamp)
    }

    @Test
    fun `handleBadRequest returns 400 for MessageTooLongException`() {
        val ex = DomainException.MessageTooLongException(5000)
        val response = handler.handleBadRequest(ex)

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
        val body = response.body!!
        assertEquals(400, body.status)
        assertEquals("Bad Request", body.error)
        assertEquals("Message exceeds maximum length of 5000 characters", body.message)
        assertNotNull(body.timestamp)
    }

    @Test
    fun `handleBadRequest returns 400 for FileTooLargeException`() {
        val ex = DomainException.FileTooLargeException(10_000_000L)
        val response = handler.handleBadRequest(ex)

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
        val body = response.body!!
        assertEquals(400, body.status)
        assertEquals("Bad Request", body.error)
        assertEquals("File exceeds maximum size of 10000000 bytes", body.message)
        assertNotNull(body.timestamp)
    }

    @Test
    fun `handleBadRequest returns 400 for InvalidGroupNameException`() {
        val ex = DomainException.InvalidGroupNameException("")
        val response = handler.handleBadRequest(ex)

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
        val body = response.body!!
        assertEquals(400, body.status)
        assertEquals("Bad Request", body.error)
        assertEquals("Invalid group name: ", body.message)
        assertNotNull(body.timestamp)
    }

    // --- Timestamp validation ---

    @Test
    fun `all error responses include a non-empty timestamp`() {
        val exceptions = listOf<Pair<(DomainException) -> org.springframework.http.ResponseEntity<ErrorResponse>, DomainException>>(
            handler::handleNotFound to DomainException.UserNotFoundException("u1"),
            handler::handleConflict to DomainException.UsernameAlreadyExistsException("usr"),
            handler::handleForbidden to DomainException.NotChatMemberException("u1", "c1"),
            handler::handleBadRequest to DomainException.InvalidMessageContentException("x")
        )

        for ((handlerFn, ex) in exceptions) {
            val body = handlerFn(ex).body!!
            assertNotNull(body.timestamp)
            assert(body.timestamp.isNotBlank()) { "Timestamp should not be blank for ${ex::class.simpleName}" }
        }
    }
}
