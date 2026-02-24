package org.togetherly.infrastructure.adapter

import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.NotificationPort
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

/**
 * Stub implementation of [NotificationPort].
 *
 * Logs push notification requests instead of sending them. This placeholder is
 * ready for production replacement with a real push notification provider
 * (e.g., FCM, APNs).
 */
@Component
class NotificationAdapter : NotificationPort {
    private val log = LoggerFactory.getLogger(javaClass)

    override suspend fun sendPushNotification(
        userId: UserId, title: String, body: String, data: Map<String, String>
    ) {
        log.info("STUB push to {}: {} - {}", userId.value, title, body)
    }
}
