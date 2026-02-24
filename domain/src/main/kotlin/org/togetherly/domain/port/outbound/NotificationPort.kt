package org.togetherly.domain.port.outbound

import org.togetherly.domain.model.user.UserId

/**
 * Outbound port for delivering push notifications to users.
 *
 * The domain uses this port to request notification delivery without coupling
 * to any specific push notification provider (e.g., FCM, APNs).
 */
interface NotificationPort {
    /**
     * Sends a push notification to a specific user's devices.
     *
     * @param userId The target user to notify.
     * @param title The notification title/headline.
     * @param body The notification body text.
     * @param data Arbitrary key-value metadata for client-side routing (e.g., chat ID, message ID).
     */
    suspend fun sendPushNotification(userId: UserId, title: String, body: String, data: Map<String, String>)
}
