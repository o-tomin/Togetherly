package org.togetherly.presentation.websocket.controller

import kotlinx.coroutines.runBlocking
import org.togetherly.application.dto.user.UpdateUserStatusCommand
import org.togetherly.application.port.inbound.user.UpdateUserStatusUseCase
import org.togetherly.domain.model.user.UserStatus
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.stereotype.Controller
import java.security.Principal

/**
 * WebSocket controller for real-time user presence updates via STOMP message mapping.
 */
@Controller
class PresenceWebSocketController(
    private val updateUserStatus: UpdateUserStatusUseCase
) {
    /**
     * Updates the authenticated user's presence status.
     *
     * Destination: `/presence/update`
     *
     * @param status the new presence status as a string (must match a [UserStatus] enum value)
     * @param principal the authenticated WebSocket user
     */
    @MessageMapping("/presence/update")
    fun handlePresenceUpdate(
        @Payload status: String,
        principal: Principal
    ) = runBlocking {
        updateUserStatus.execute(
            UpdateUserStatusCommand(userId = principal.name, status = UserStatus.valueOf(status))
        )
    }
}
