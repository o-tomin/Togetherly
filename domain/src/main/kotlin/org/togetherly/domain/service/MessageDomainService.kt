package org.togetherly.domain.service

import org.togetherly.domain.model.message.MessageContent

/**
 * Domain service encapsulating message-related business rules and constraints.
 *
 * Provides validation logic for message content, including text length limits
 * and file size restrictions.
 */
interface MessageDomainService {
    /**
     * Validates message content against business rules.
     *
     * For [MessageContent.Text], checks that the body does not exceed [maxTextLength].
     * For [MessageContent.Media], checks that the file size does not exceed [maxFileSizeBytes].
     *
     * @param content The message content to validate.
     * @return `true` if the content is valid.
     */
    fun validateContent(content: MessageContent): Boolean

    /** Returns the maximum allowed length (in characters) for text messages. */
    fun maxTextLength(): Int

    /** Returns the maximum allowed file size (in bytes) for media attachments. */
    fun maxFileSizeBytes(): Long
}
