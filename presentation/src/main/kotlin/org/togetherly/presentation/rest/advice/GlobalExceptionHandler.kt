package org.togetherly.presentation.rest.advice

import org.togetherly.domain.exception.DomainException
import org.togetherly.presentation.rest.dto.response.ErrorResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.Instant

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(
        DomainException.UserNotFoundException::class,
        DomainException.ChatNotFoundException::class,
        DomainException.MessageNotFoundException::class
    )
    fun handleNotFound(ex: DomainException): ResponseEntity<ErrorResponse> =
        buildResponse(HttpStatus.NOT_FOUND, ex.message)

    @ExceptionHandler(
        DomainException.UsernameAlreadyExistsException::class,
        DomainException.DirectChatAlreadyExistsException::class
    )
    fun handleConflict(ex: DomainException): ResponseEntity<ErrorResponse> =
        buildResponse(HttpStatus.CONFLICT, ex.message)

    @ExceptionHandler(
        DomainException.NotChatMemberException::class,
        DomainException.InsufficientChatPermissionException::class,
        DomainException.CannotRemoveChatOwnerException::class
    )
    fun handleForbidden(ex: DomainException): ResponseEntity<ErrorResponse> =
        buildResponse(HttpStatus.FORBIDDEN, ex.message)

    @ExceptionHandler(
        DomainException.InvalidMessageContentException::class,
        DomainException.MessageTooLongException::class,
        DomainException.FileTooLargeException::class,
        DomainException.InvalidGroupNameException::class
    )
    fun handleBadRequest(ex: DomainException): ResponseEntity<ErrorResponse> =
        buildResponse(HttpStatus.BAD_REQUEST, ex.message)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val message = ex.bindingResult.fieldErrors.joinToString("; ") { "${it.field}: ${it.defaultMessage}" }
        return buildResponse(HttpStatus.BAD_REQUEST, message)
    }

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
