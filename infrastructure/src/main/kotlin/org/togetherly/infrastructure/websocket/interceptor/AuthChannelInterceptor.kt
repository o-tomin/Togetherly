package org.togetherly.infrastructure.websocket.interceptor

import org.togetherly.infrastructure.security.JwtTokenProvider
import org.springframework.messaging.Message
import org.springframework.messaging.MessageChannel
import org.springframework.messaging.simp.stomp.StompCommand
import org.springframework.messaging.simp.stomp.StompHeaderAccessor
import org.springframework.messaging.support.ChannelInterceptor
import org.springframework.messaging.support.MessageHeaderAccessor
import org.springframework.stereotype.Component

/**
 * STOMP channel interceptor that authenticates WebSocket connections using JWT tokens.
 *
 * Intercepts STOMP CONNECT frames, extracts the JWT from the `Authorization` native header,
 * validates it via [JwtTokenProvider], and if valid, sets the authenticated user principal
 * on the STOMP session. Subsequent messages on the session can then access the user identity.
 */
@Component
class AuthChannelInterceptor(
    private val jwtTokenProvider: JwtTokenProvider
) : ChannelInterceptor {

    /**
     * Intercepts outbound messages before they are sent to the channel.
     * On STOMP CONNECT, extracts and validates the JWT bearer token from headers
     * and sets the user principal if authentication succeeds.
     *
     * @param message The STOMP message being sent.
     * @param channel The message channel.
     * @return The original message (authentication is set via header mutation).
     */
    override fun preSend(message: Message<*>, channel: MessageChannel): Message<*>? {
        val accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor::class.java)
        if (accessor?.command == StompCommand.CONNECT) {
            val token = accessor.getFirstNativeHeader("Authorization")?.removePrefix("Bearer ")
            if (token != null && jwtTokenProvider.validateToken(token)) {
                val userId = jwtTokenProvider.getUserIdFromToken(token)
                accessor.user = java.security.Principal { userId }
            }
        }
        return message
    }
}
