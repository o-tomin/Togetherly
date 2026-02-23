package org.togetherly.domain.port.outbound

import org.togetherly.domain.model.message.MediaType

interface MediaStoragePort {
    suspend fun upload(fileName: String, mediaType: MediaType, data: ByteArray): String
    suspend fun generateDownloadUrl(storedUrl: String): String
    suspend fun delete(storedUrl: String)
}
