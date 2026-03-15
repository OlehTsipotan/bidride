package com.bidride.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.S3Configuration
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import java.net.URI

@Configuration
class S3Config(
    @param:Value("\${app.s3.region}") private val region: String,
    @param:Value("\${app.s3.endpoint:}") private val endpoint: String,
    @param:Value("\${app.s3.access-key:}") private val accessKey: String,
    @param:Value("\${app.s3.secret-key:}") private val secretKey: String
) {
    @Bean
    fun s3Client(): S3Client {
        val builder = S3Client.builder().region(Region.of(region))

        if (endpoint.isNotBlank()) {
            builder
                .endpointOverride(URI.create(endpoint))
                .forcePathStyle(true)
        }

        if (accessKey.isNotBlank() && secretKey.isNotBlank()) {
            builder.credentialsProvider(
                StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey))
            )
        }

        return builder.build()
    }

    @Bean
    fun s3Presigner(): S3Presigner {
        val builder = S3Presigner.builder().region(Region.of(region))

        if (endpoint.isNotBlank()) {
            builder
                .endpointOverride(URI.create(endpoint))
                .serviceConfiguration(
                    S3Configuration.builder().pathStyleAccessEnabled(true).build()
                )
        }

        if (accessKey.isNotBlank() && secretKey.isNotBlank()) {
            builder.credentialsProvider(
                StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey))
            )
        }

        return builder.build()
    }
}
