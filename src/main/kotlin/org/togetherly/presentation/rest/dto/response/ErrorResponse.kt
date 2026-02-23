package org.togetherly.presentation.rest.dto.response

data class ErrorResponse(
    val status: Int,
    val error: String,
    val message: String,
    val timestamp: String
)
