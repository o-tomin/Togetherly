package org.togetherly.infrastructure.adapter

import org.togetherly.domain.model.message.MessageContent
import org.togetherly.domain.service.MessageDomainService
import org.springframework.stereotype.Component

/**
 * Infrastructure implementation of [MessageDomainService].
 *
 * Encapsulates message validation rules including maximum text length and file size limits.
 */
@Component
class MessageDomainServiceImpl : MessageDomainService {

    /**
     * Validates message content based on its type.
     *
     * - Text messages must be non-blank and not exceed [maxTextLength] characters.
     * - Media messages must have a non-blank URL and file size within [maxFileSizeBytes].
     *
     * @param content The message content to validate.
     * @return `true` if the content passes validation.
     */
    override fun validateContent(content: MessageContent): Boolean = when (content) {
        is MessageContent.Text -> content.body.isNotBlank() && content.body.length <= maxTextLength()
        is MessageContent.Media -> content.url.isNotBlank() && content.fileSizeBytes <= maxFileSizeBytes()
    }

    /** @return Maximum allowed text message length: 10,000 characters. */
    override fun maxTextLength(): Int = 10_000

    /** @return Maximum allowed media file size: 100 MB. */
    override fun maxFileSizeBytes(): Long = 100 * 1024 * 1024 // 100 MB
}
