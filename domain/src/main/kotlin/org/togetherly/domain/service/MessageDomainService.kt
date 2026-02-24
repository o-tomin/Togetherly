package org.togetherly.domain.service

import org.togetherly.domain.model.message.MessageContent

interface MessageDomainService {
    fun validateContent(content: MessageContent): Boolean
    fun maxTextLength(): Int
    fun maxFileSizeBytes(): Long
}
