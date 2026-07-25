package com.since.notesjwt.data.s3.service

import com.since.notesjwt.data.s3.properties.AwsProperties
import com.since.notesjwt.domain.dao.FileInfo
import com.since.notesjwt.domain.dao.FilesInfo
import com.since.notesjwt.domain.dao.S3DownloadResponse
import com.since.notesjwt.domain.dao.S3FailedResponse
import com.since.notesjwt.domain.dao.S3UploadMultipleResponse
import com.since.notesjwt.domain.dao.S3UploadResponse
import com.since.notesjwt.presentance.error_handler.aws.S3DeleteException
import com.since.notesjwt.presentance.error_handler.aws.S3EmptyException
import com.since.notesjwt.presentance.error_handler.aws.S3GetException
import com.since.notesjwt.presentance.error_handler.aws.S3InvalidContentTypeException
import com.since.notesjwt.presentance.error_handler.aws.S3MaxFileSizeException
import com.since.notesjwt.presentance.error_handler.aws.S3UploadException
import mu.KotlinLogging
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.Delete
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest
import software.amazon.awssdk.services.s3.model.DeleteObjectsRequest
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.HeadObjectRequest
import software.amazon.awssdk.services.s3.model.HeadObjectResponse
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request
import software.amazon.awssdk.services.s3.model.NoSuchKeyException
import software.amazon.awssdk.services.s3.model.ObjectIdentifier
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.model.S3Exception
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.math.log


@Service
class AwsService(
    private val awsProperties: AwsProperties,
    private val s3Client: S3Client,
    private val s3PreSigner: S3Presigner
) {

    private val logger = KotlinLogging.logger { }

    private val dataTimeFormat = DateTimeFormatter.ofPattern("dd:MM:yyyy hh:mm:ss")
        .withZone(ZoneId.of("Asia/Kolkata"))

    private val allowedContent = setOf(
        "image/jpg",
        "image/jpeg",
        "image/png",
        "image/svg"
    )

    private val maxSize = 5 * 1024 * 1024

    private fun generateUniqueFileName(fileName: String): String {

        val uuid = UUID.randomUUID().toString()
        val getImageType = fileName.substringAfterLast(".", "")
        val getRawFileName = fileName.substringBeforeLast(".")
        val uniqueFileName = getRawFileName.replace(Regex("[^a-zA-Z-0-9_-]"), replacement = "_")
        return if (getImageType.isNotEmpty()) "$uuid-$uniqueFileName-$getImageType" else "$uuid-$uniqueFileName"
    }


    private fun validateFile(file: MultipartFile) {

        if (file.isEmpty) {
            throw S3EmptyException("file is empty")
        }

        if (file.size >= maxSize) {
            throw S3MaxFileSizeException("Maximum file size 5MB")
        }


        if (file.contentType !in allowedContent) {
            throw S3InvalidContentTypeException("Invald file content ${file.contentType}")
        }

    }

    private fun checkExists(s3Key: String): Boolean {
        return try {
            val headObject = HeadObjectRequest.builder()
                .bucket(awsProperties.bucketName)
                .key(s3Key)
                .build()
            s3Client.headObject(headObject)
            true
        } catch (e: NoSuchKeyException) {
            logger.error(e.message)
            false
        }
    }

    private fun getMetaData(s3Key: String): HeadObjectResponse? {
        return try {
            val headObject = HeadObjectRequest.builder()
                .bucket(awsProperties.bucketName)
                .key(s3Key)
                .build()
            s3Client.headObject(headObject)
        } catch (e: NoSuchKeyException) {
            logger.error(e.message)
            null
        }
    }


    fun getImage(s3Key: String, existsFile: Boolean = true): S3DownloadResponse? {
        return try {

            if (existsFile && !checkExists(s3Key)) {
                throw S3GetException("File is not found $s3Key")
            }

            val getObjectRequest = GetObjectRequest.builder()
                .key(s3Key)
                .bucket(awsProperties.bucketName)
                .build()

            val preSignGetObject = GetObjectPresignRequest.builder()
                .getObjectRequest(getObjectRequest)
                .signatureDuration(Duration.ofMinutes(awsProperties.preSignedUrlExpiry))
                .build()
            val preSignUrl = s3PreSigner.presignGetObject(preSignGetObject)

            val metaData = if (existsFile) getMetaData(s3Key) else null


            println(dataTimeFormat.format(metaData?.lastModified() ?: Instant.now()))
            S3DownloadResponse(
                s3Key = getObjectRequest.key(),
                lastModify = dataTimeFormat.format(metaData?.lastModified() ?: Instant.now()),
                contentType = metaData?.contentType() ?: "unknow_content_type",
                preSignedUrl = preSignUrl.url().toString(),
                preSignedUrlExpiry = dataTimeFormat.format(preSignUrl.expiration()),
                fileSize = metaData?.contentLength() ?: 0L
            )
        } catch (e: NoSuchKeyException) {
            logger.error("GetImageMethod ${e.message}")
            null
        }
    }


    private fun insertSingeImage(userId: String, file: MultipartFile): S3UploadResponse {
        return try {
            validateFile(file)
            val s3Key = "$userId/${generateUniqueFileName(file.originalFilename ?: "file")}"
            val putObjectRequest = PutObjectRequest.builder()
                .bucket(awsProperties.bucketName)
                .key(s3Key)
                .contentType(file.contentType)
                .contentLength(file.size)
                .metadata(
                    mapOf(
                        "ownerId" to userId,
                        "Upload_At" to dataTimeFormat.format(Instant.now())
                    )
                )
                .build()

            s3Client.putObject(
                putObjectRequest,
                RequestBody.fromInputStream(file.inputStream, file.size)
            )



            S3UploadResponse(
                fileName = s3Key,
                originalFileName = file.originalFilename ?: "file",
                uploadAt = dataTimeFormat.format(Instant.now()),
                contentType = file.contentType ?: "unknow",
                preSignedUrl = getImage(s3Key, false)?.preSignedUrlExpiry ?: "cannot generate url",
                preSignedUrlExpiry = awsProperties.preSignedUrlExpiry,
                fileSize = file.size
            )

        } catch (e: S3Exception) {
            logger.error("InsertImageMethod ${e.message}")
            throw S3UploadException(e.message.toString())
        }
    }


    fun insertMultipleImage(
        userId: String,
        files: List<MultipartFile>
    ): S3UploadMultipleResponse {

        val successResult = mutableListOf<S3UploadResponse>()
        val failedResult = mutableListOf<S3FailedResponse>()
        files.forEach { file ->
            try {
                val response = insertSingeImage(userId = userId, file = file)
                successResult.add(response)
            } catch (e: Exception) {
                logger.error("insertMultiple method ${e.message}")
                failedResult.add(
                    S3FailedResponse(
                        s3Key = file.originalFilename ?: "un_know file",
                        message = e.message.toString(),
                    )
                )
            }
        }
        return S3UploadMultipleResponse(
            totalFile = files.size,
            s3UploadResponses = successResult,
            s3FailedResponse = failedResult.joinToString {
                "key ${it.s3Key} message ${it.message}"
            },
            totalSuccess = successResult.size,
            totalFailed = failedResult.size
        )

    }


    fun deleteImage(s3Key: String): Boolean {
        return try {
            if (!checkExists(s3Key)) {
                throw S3DeleteException("Not found S3Key: $s3Key")
            }
            val deleteRequest = DeleteObjectRequest.builder()
                .bucket(awsProperties.bucketName)
                .key(s3Key)
                .build()
            s3Client.deleteObject(deleteRequest)
            true
        } catch (e: NoSuchKeyException) {
            logger.error { e.message }
            false
        }
    }


    fun deleteImages(s3Key: List<String>): Boolean {
        return try {
            val objectIdentifier = s3Key.map {
                if (!checkExists(it)) {
                    throw S3DeleteException("Not found S3Key: $it")
                }
                ObjectIdentifier.builder()
                    .key(it)
                    .build()
            }

            val delete = Delete.builder()
                .objects(objectIdentifier)
                .quiet(false)
                .build()

            val deleteObjectRequest = DeleteObjectsRequest.builder()
                .bucket(awsProperties.bucketName)
                .delete(delete)
                .build()
            val response = s3Client.deleteObjects(deleteObjectRequest)

            if (response.errors().isNotEmpty()) {
                val errorMsg = response.errors().joinToString {
                    "key ${it.key()} message ${it.message()}"
                }
                throw S3DeleteException("Not found S3Key: $errorMsg")
            }
            true
        } catch (e: NoSuchKeyException) {
            logger.error(e.message)
            false
        }
    }


    private fun checkContentType(key: String): String {
        return when (key.substringAfterLast("-")) {
            "jpg" -> "image/jpg"
            "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "svg" -> "image/svg"
            else -> "application/octal stream"
        }
    }


    fun getImageInfo(prefix: String, maxKey: Int = 100): FilesInfo? {
        return try {
            val listObjectV2 = ListObjectsV2Request.builder()
                .bucket(awsProperties.bucketName)
                .maxKeys(maxKey)
                .apply { if (prefix.isNotEmpty()) prefix(prefix) }
                .build()

            val response = s3Client.listObjectsV2(listObjectV2)

            val fileInfo = response.contents().map {
                FileInfo(
                    s3Key = it.key(),
                    lastModify = dataTimeFormat.format(it.lastModified()),
                    contentType = checkContentType(it.key()),
                    size = it.size(),
                    preSignedUrl = getImage(it.key(), false)?.preSignedUrl ?: "cannot generate url"
                )
            }

            return FilesInfo(
                filesInfo = fileInfo,
                totalFile = fileInfo.size
            )

        } catch (e: NoSuchKeyException) {
            logger.error(e.message)
            null
        }
    }

}