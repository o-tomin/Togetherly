package org.togetherly.presentation.rest.dto.request

import jakarta.validation.constraints.NotBlank

/**
 * Request payload for adding a member to an existing chat.
 *
 * @property userId the unique identifier of the user to add
 */
data class AddChatMemberRequest(
    @field:NotBlank
    val userId: String
)
