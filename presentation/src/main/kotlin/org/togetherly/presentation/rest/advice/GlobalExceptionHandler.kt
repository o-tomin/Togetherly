package org.togetherly.presentation.rest.advice

import org.togetherly.domain.exception.DomainException
import org.togetherly.presentation.rest.dto.response.ErrorResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.Instant

/**
 * Global exception handler that translates domain and validation exceptions into
 * standardized [ErrorResponse] payloads with appropriate HTTP status codes.
 *
 * Exception-to-status mapping:
 * - **404 Not Found**: [DomainException.UserNotFoundException], [DomainException.ChatNotFoundException], [DomainException.MessageNotFoundException]
 * - **409 Conflict**: [DomainException.UsernameAlreadyExistsException], [DomainException.DirectChatAlreadyExistsException]
 * - **403 Forbidden**: [DomainException.NotChatMemberException], [DomainException.InsufficientChatPermissionException], [DomainException.CannotRemoveChatOwnerException]
 * - **400 Bad Request**: [DomainException.InvalidMessageContentException], [DomainException.MessageTooLongException], [DomainException.FileTooLargeException], [DomainException.InvalidGroupNameException], [MethodArgumentNotValidException]
 */
@RestControllerAdvice
class GlobalExceptionHandler {

    /**
     * Handles resource-not-found domain exceptions.
     *
     * @param ex the domain exception indicating a missing resource
     * @return HTTP 404 with error details
     */
    @ExceptionHandler(
        DomainException.UserNotFoundException::class,
        DomainException.ChatNotFoundException::class,
        DomainException.MessageNotFoundException::class
    )
    fun handleNotFound(ex: DomainException): ResponseEntity<ErrorResponse> =
        buildResponse(HttpStatus.NOT_FOUND, ex.message)

    /**
     * Handles conflict domain exceptions for duplicate resources.
     *
     * @param ex the domain exception indicating a conflicting resource
     * @return HTTP 409 with error details
     */
    @ExceptionHandler(
        DomainException.UsernameAlreadyExistsException::class,
        DomainException.DirectChatAlreadyExistsException::class
    )
    fun handleConflict(ex: DomainException): ResponseEntity<ErrorResponse> =
        buildResponse(HttpStatus.CONFLICT, ex.message)

    /**
     * Handles authorization-related domain exceptions.
     *
     * @param ex the domain exception indicating insufficient permissions
     * @return HTTP 403 with error details
     */
    @ExceptionHandler(
        DomainException.NotChatMemberException::class,
        DomainException.InsufficientChatPermissionException::class,
        DomainException.CannotRemoveChatOwnerException::class
    )
    fun handleForbidden(ex: DomainException): ResponseEntity<ErrorResponse> =
        buildResponse(HttpStatus.FORBIDDEN, ex.message)

    /**
     * Handles domain exceptions for invalid input data.
     *
     * @param ex the domain exception indicating invalid request content
     * @return HTTP 400 with error details
     */
    @ExceptionHandler(
        DomainException.InvalidMessageContentException::class,
        DomainException.MessageTooLongException::class,
        DomainException.FileTooLargeException::class,
        DomainException.InvalidGroupNameException::class
    )
    fun handleBadRequest(ex: DomainException): ResponseEntity<ErrorResponse> =
        buildResponse(HttpStatus.BAD_REQUEST, ex.message)

    /**
     * Handles Bean Validation failures on request DTOs.
     *
     * @param ex the validation exception containing field-level errors
     * @return HTTP 400 with a semicolon-delimited summary of validation errors
     */
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val message = ex.bindingResult.fieldErrors.joinToString("; ") { "${it.field}: ${it.defaultMessage}" }
        return buildResponse(HttpStatus.BAD_REQUEST, message)
    }

    /**
     * Constructs a standardized [ErrorResponse] with the given status and message.
     *
     * @param status the HTTP status to return
     * @param message a human-readable error description
     * @return a [ResponseEntity] containing the error response
     */
    private fun buildResponse(status: HttpStatus, message: String) =
        ResponseEntity.status(status).body(
            ErrorResponse(
                status = status.value(),
                error = status.reasonPhrase,
                message = message,
                timestamp = Instant.now().toString()
            )
        )
}
