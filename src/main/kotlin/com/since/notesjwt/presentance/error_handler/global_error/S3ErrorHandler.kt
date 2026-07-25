package com.since.notesjwt.presentance.error_handler.global_error

import com.since.notesjwt.domain.dao.ApiResponse
import com.since.notesjwt.presentance.error_handler.aws.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class S3ErrorHandler {


    @ExceptionHandler(S3UploadException::class)
    fun s3UploadException(e: S3UploadException): ResponseEntity<ApiResponse<Nothing>>{
        val response = ApiResponse(
            success = false,
            message = e.msg,
            data = null
        )
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response)
    }


    @ExceptionHandler(S3GetException::class)
    fun s3GetException(e: S3GetException): ResponseEntity<ApiResponse<Nothing>>{
        val response = ApiResponse(
            success = false,
            message = e.msg,
            data = null
        )
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response)
    }


    @ExceptionHandler(S3DeleteException::class)
    fun s3DeleteException(e: S3DeleteException): ResponseEntity<ApiResponse<Nothing>>{
        val response = ApiResponse(
            success = false,
            message = e.msg,
            data = null
        )
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response)
    }


    @ExceptionHandler(S3MaxFileSizeException::class)
    fun s3MaxFileSizeException(e: S3MaxFileSizeException): ResponseEntity<ApiResponse<Nothing>>{
        val response = ApiResponse(
            success = false,
            message = e.msg,
            data = null
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response)
    }


    @ExceptionHandler(S3EmptyException::class)
    fun s3FileEmptyException(e: S3EmptyException): ResponseEntity<ApiResponse<Nothing>>{
        val response = ApiResponse(
            success = false,
            message = e.msg,
            data = null
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response)
    }


    @ExceptionHandler(S3InvalidContentTypeException::class)
    fun s3InvalidContentTypeException(e: S3InvalidContentTypeException): ResponseEntity<ApiResponse<Nothing>>{
        val response = ApiResponse(
            success = false,
            message = e.msg,
            data = null
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response)
    }


}