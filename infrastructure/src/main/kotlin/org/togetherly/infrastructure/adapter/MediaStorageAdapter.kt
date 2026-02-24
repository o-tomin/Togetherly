package org.togetherly.infrastructure.adapter

import org.togetherly.domain.model.message.MediaType
import org.togetherly.domain.port.outbound.MediaStoragePort
import org.springframework.stereotype.Component

/**
 * Stub implementation of [MediaStoragePort].
 *
 * Returns deterministic fake URLs for uploaded media without performing actual storage.
 * This placeholder is ready for production replacement with a real object storage
 * provider (e.g., AWS S3, Google Cloud Storage).
 */
@Component
class MediaStorageAdapter : MediaStoragePort {
    override suspend fun upload(fileName: String, mediaType: MediaType, data: ByteArray): String =
        "https://storage.togetherly.local/$mediaType/$fileName"

    override suspend fun generateDownloadUrl(storedUrl: String): String = storedUrl

    override suspend fun delete(storedUrl: String) { /* no-op stub */ }
}
