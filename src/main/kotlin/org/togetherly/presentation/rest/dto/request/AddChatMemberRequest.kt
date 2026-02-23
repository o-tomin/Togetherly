package org.togetherly.presentation.rest.dto.request

import jakarta.validation.constraints.NotBlank

data class AddChatMemberRequest(
    @field:NotBlank
    val userId: String
)
