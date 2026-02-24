package org.togetherly.presentation.rest.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

/**
 * Request payload for creating a new group chat.
 *
 * @property name display name for the group chat (1-100 characters)
 * @property initialMemberIds optional list of user IDs to add as members at creation time
 */
data class CreateGroupChatRequest(
    @field:NotBlank
    @field:Size(min = 1, max = 100)
    val name: String,

    val initialMemberIds: List<String> = emptyList()
)
