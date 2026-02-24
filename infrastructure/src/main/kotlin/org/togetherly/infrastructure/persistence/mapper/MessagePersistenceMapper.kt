package org.togetherly.infrastructure.persistence.mapper

import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.message.MediaType
import org.togetherly.domain.model.message.Message
import org.togetherly.domain.model.message.MessageContent
import org.togetherly.domain.model.message.MessageId
import org.togetherly.domain.model.message.MessageStatus
import org.togetherly.domain.model.user.UserId
import org.togetherly.infrastructure.persistence.entity.MessageJpaEntity

/**
 * Mapper that converts between [MessageJpaEntity] (persistence model) and [Message] (domain model).
 *
 * Handles the polymorphic [MessageContent] mapping: the `contentType` discriminator column
 * determines whether the message is reconstructed as [MessageContent.Text] or [MessageContent.Media].
 */
object MessagePersistenceMapper {
    /**
     * Converts this [MessageJpaEntity] to a domain [Message].
     *
     * Reconstructs the appropriate [MessageContent] subtype based on the `contentType` discriminator.
     * Read receipts are initialized as empty and should be populated separately.
     *
     * @return The corresponding domain [Message].
     */
    fun MessageJpaEntity.toDomain(): Message {
        val content = when (contentType) {
            "TEXT" -> MessageContent.Text(textBody ?: "")
            "MEDIA" -> MessageContent.Media(
                mediaType = MediaType.valueOf(mediaType ?: "DOCUMENT"),
                url = mediaUrl ?: "",
                fileName = fileName ?: "unknown",
                fileSizeBytes = fileSizeBytes ?: 0L,
                caption = caption
            )
            else -> MessageContent.Text(textBody ?: "")
        }
        return Message(
            id = MessageId(id),
            chatId = ChatId(chatId),
            senderId = UserId(senderId),
            content = content,
            status = MessageStatus.valueOf(status),
            sentAt = sentAt,
            deliveredAt = deliveredAt,
            readReceipts = emptyList()
        )
    }

    /** Converts this domain [Message] to a [MessageJpaEntity], flattening [MessageContent] fields into columns. */
    fun Message.toJpa(): MessageJpaEntity = MessageJpaEntity(
        id = id.value,
        chatId = chatId.value,
        senderId = senderId.value,
        contentType = when (content) {
            is MessageContent.Text -> "TEXT"
            is MessageContent.Media -> "MEDIA"
        },
        textBody = (content as? MessageContent.Text)?.body,
        mediaType = (content as? MessageContent.Media)?.mediaType?.name,
        mediaUrl = (content as? MessageContent.Media)?.url,
        fileName = (content as? MessageContent.Media)?.fileName,
        fileSizeBytes = (content as? MessageContent.Media)?.fileSizeBytes,
        caption = (content as? MessageContent.Media)?.caption,
        status = status.name,
        sentAt = sentAt,
        deliveredAt = deliveredAt
    )
}
