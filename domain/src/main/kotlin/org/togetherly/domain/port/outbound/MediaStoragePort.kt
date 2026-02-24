package org.togetherly.domain.port.outbound

import org.togetherly.domain.model.message.MediaType

/**
 * Outbound port for media file storage operations.
 *
 * The domain uses this port to upload, download, and delete media attachments
 * without coupling to any specific storage provider (e.g., S3, GCS, local filesystem).
 */
interface MediaStoragePort {
    /**
     * Uploads a media file to storage.
     *
     * @param fileName The original file name.
     * @param mediaType The category of the media being uploaded.
     * @param data The raw file bytes.
     * @return A storage URL that can be used to reference the uploaded file.
     */
    suspend fun upload(fileName: String, mediaType: MediaType, data: ByteArray): String

    /**
     * Generates a time-limited download URL for an existing stored file.
     *
     * @param storedUrl The internal storage URL returned by [upload].
     * @return A publicly accessible (typically pre-signed) download URL.
     */
    suspend fun generateDownloadUrl(storedUrl: String): String

    /**
     * Permanently deletes a file from storage.
     *
     * @param storedUrl The internal storage URL of the file to delete.
     */
    suspend fun delete(storedUrl: String)
}
