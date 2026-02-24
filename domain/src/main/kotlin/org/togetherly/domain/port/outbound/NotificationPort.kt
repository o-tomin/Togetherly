package org.togetherly.domain.port.outbound

import org.togetherly.domain.model.user.UserId

interface NotificationPort {
    suspend fun sendPushNotification(userId: UserId, title: String, body: String, data: Map<String, String>)
}
