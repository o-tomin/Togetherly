package org.togetherly.presentation.rest.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreateGroupChatRequest(
    @field:NotBlank
    @field:Size(min = 1, max = 100)
    val name: String,

    val initialMemberIds: List<String> = emptyList()
)
