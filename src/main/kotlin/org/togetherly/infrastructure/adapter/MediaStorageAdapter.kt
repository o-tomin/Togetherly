package org.togetherly.infrastructure.adapter

import org.togetherly.domain.model.message.MediaType
import org.togetherly.domain.port.outbound.MediaStoragePort
import org.springframework.stereotype.Component

@Component
class MediaStorageAdapter : MediaStoragePort {
    override suspend fun upload(fileName: String, mediaType: MediaType, data: ByteArray): String =
        "https://storage.togetherly.local/$mediaType/$fileName"

    override suspend fun generateDownloadUrl(storedUrl: String): String = storedUrl

    override suspend fun delete(storedUrl: String) { /* no-op stub */ }
}
