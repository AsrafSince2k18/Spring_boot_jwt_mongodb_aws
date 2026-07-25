package com.since.notesjwt.domain.dao



data class S3UploadResponse(
    val fileName:String,
    val originalFileName:String,
    val uploadAt:String,
    val contentType:String,
    val preSignedUrl:String,
    val preSignedUrlExpiry:Long,
    val fileSize:Long
)

data class S3DownloadResponse(
    val s3Key:String,
    val lastModify:String,
    val contentType:String,
    val preSignedUrl:String,
    val preSignedUrlExpiry:String,
    val fileSize:Long
)


data class S3UploadMultipleResponse(
    val totalFile:Int,
    val s3UploadResponses: List<S3UploadResponse>,
    val s3FailedResponse: String,
    val totalSuccess:Int,
    val totalFailed:Int
)


data class S3FailedResponse(
    val s3Key: String,
    val message:String
)


data class FileInfo(
    val s3Key: String,
    val lastModify: String,
    val contentType: String,
    val size:Long,
    val preSignedUrl: String
)


data class FilesInfo(
    val filesInfo : List<FileInfo>,
    val totalFile:Int

)

data class ApiResponse<T>(
    val success: Boolean,
    val message:String,
    val data:T?=null
)


//todo Auth

data class AuthRequest(
    val email:String,
    val password: String
)

data class AuthResponse(
    val email:String,
    val password: String,
    val id:String
)

data class TokenResponse(
    val accessToken:String,
    val refreshToken:String
)