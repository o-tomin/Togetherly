package org.togetherly.presentation.rest.dto.response

/**
 * Standardized error response returned by the API when a request fails.
 *
 * @property status the HTTP status code
 * @property error the HTTP status reason phrase (e.g., "Not Found")
 * @property message a human-readable description of the error
 * @property timestamp ISO-8601 timestamp of when the error occurred
 */
data class ErrorResponse(
    val status: Int,
    val error: String,
    val message: String,
    val timestamp: String
)
