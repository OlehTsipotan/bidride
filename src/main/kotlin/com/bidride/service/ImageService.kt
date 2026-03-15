package com.bidride.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest
import java.time.Duration
import java.util.*

@Service
class ImageService(
    @param:Value("\${app.s3.bucket}") private val bucket: String,
    private val s3Client: S3Client,
    private val s3Presigner: S3Presigner
) {
    companion object {
        private val ALLOWED_TYPES = setOf("image/jpeg", "image/png", "image/webp", "image/gif")
        private val EXT_MAP = mapOf(
            "image/jpeg" to "jpg",
            "image/png" to "png",
            "image/webp" to "webp",
            "image/gif" to "gif"
        )
    }

    fun save(file: MultipartFile): String {
        val contentType = file.contentType
            ?: throw IllegalArgumentException("File has no content type")
        if (contentType !in ALLOWED_TYPES) {
            throw IllegalArgumentException("Only JPEG, PNG, WebP, and GIF images are allowed")
        }

        val ext = EXT_MAP[contentType] ?: "jpg"
        val key = "lots/${UUID.randomUUID()}.$ext"

        s3Client.putObject(
            PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(contentType)
                .build(),
            RequestBody.fromInputStream(file.inputStream, file.size)
        )

        return key
    }

    fun getPresignedUrl(key: String): String {
        val request = GetObjectPresignRequest.builder()
            .signatureDuration(Duration.ofHours(1))
            .getObjectRequest(
                GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .build()
            )
            .build()

        return s3Presigner.presignGetObject(request).url().toString()
    }
}
