package org.togetherly.presentation.rest.mapper

import org.togetherly.application.dto.message.MessageResult
import org.togetherly.presentation.rest.dto.response.MessageResponse

object MessageApiMapper {
    fun MessageResult.toResponse() = MessageResponse(
        id = id,
        chatId = chatId,
        senderId = senderId,
        contentType = contentType,
        textBody = textBody,
        mediaType = mediaType,
        mediaUrl = mediaUrl,
        fileName = fileName,
        caption = caption,
        status = status.name,
        sentAt = sentAt.toString(),
        deliveredAt = deliveredAt?.toString(),
        readByCount = readByCount
    )
}
