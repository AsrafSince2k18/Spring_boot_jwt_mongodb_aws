package com.since.notesjwt.data.s3.config

import com.since.notesjwt.data.s3.properties.AwsProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.presigner.S3Presigner


@Configuration
class AwsConfig(
    private val awsProperties: AwsProperties
) {

    private val awsCredential = AwsBasicCredentials.create(
        awsProperties.accessKey,
        awsProperties.secretKey
    )


    @Bean
    fun provideS3Client(): S3Client{
        return S3Client.builder()
            .credentialsProvider(StaticCredentialsProvider.create(awsCredential))
            .region(Region.of(awsProperties.region))
            .build()
    }

    @Bean
    fun provideS3PreSigner(): S3Presigner{
        return S3Presigner.builder()
            .credentialsProvider(StaticCredentialsProvider.create(awsCredential))
            .region(Region.of(awsProperties.region))
            .build()
    }

}