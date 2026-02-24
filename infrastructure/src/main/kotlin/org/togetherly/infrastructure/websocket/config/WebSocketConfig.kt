package org.togetherly.infrastructure.websocket.config

import org.togetherly.infrastructure.websocket.interceptor.AuthChannelInterceptor
import org.springframework.context.annotation.Configuration
import org.springframework.messaging.simp.config.ChannelRegistration
import org.springframework.messaging.simp.config.MessageBrokerRegistry
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker
import org.springframework.web.socket.config.annotation.StompEndpointRegistry
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer

/**
 * Configures WebSocket messaging with STOMP protocol support.
 *
 * Sets up:
 * - A simple in-memory message broker with `/topic` and `/queue` destination prefixes.
 * - Application destination prefix `/app` for messages routed to `@MessageMapping` methods.
 * - User destination prefix `/user` for user-targeted messaging.
 * - A SockJS-enabled STOMP endpoint at `/ws`.
 * - The [AuthChannelInterceptor] on the inbound client channel for JWT authentication
 *   during STOMP CONNECT.
 */
@Configuration
@EnableWebSocketMessageBroker
class WebSocketConfig(
    private val authInterceptor: AuthChannelInterceptor
) : WebSocketMessageBrokerConfigurer {

    override fun configureMessageBroker(registry: MessageBrokerRegistry) {
        registry.enableSimpleBroker("/topic", "/queue")
        registry.setApplicationDestinationPrefixes("/app")
        registry.setUserDestinationPrefix("/user")
    }

    override fun registerStompEndpoints(registry: StompEndpointRegistry) {
        registry.addEndpoint("/ws")
            .setAllowedOriginPatterns("*")
            .withSockJS()
    }

    override fun configureClientInboundChannel(registration: ChannelRegistration) {
        registration.interceptors(authInterceptor)
    }
}
