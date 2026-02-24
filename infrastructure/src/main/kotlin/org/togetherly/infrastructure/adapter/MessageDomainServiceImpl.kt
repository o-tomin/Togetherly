package org.togetherly.infrastructure.adapter

import org.togetherly.domain.model.message.MessageContent
import org.togetherly.domain.service.MessageDomainService
import org.springframework.stereotype.Component

@Component
class MessageDomainServiceImpl : MessageDomainService {

    override fun validateContent(content: MessageContent): Boolean = when (content) {
        is MessageContent.Text -> content.body.isNotBlank() && content.body.length <= maxTextLength()
        is MessageContent.Media -> content.url.isNotBlank() && content.fileSizeBytes <= maxFileSizeBytes()
    }

    override fun maxTextLength(): Int = 10_000

    override fun maxFileSizeBytes(): Long = 100 * 1024 * 1024 // 100 MB
}
