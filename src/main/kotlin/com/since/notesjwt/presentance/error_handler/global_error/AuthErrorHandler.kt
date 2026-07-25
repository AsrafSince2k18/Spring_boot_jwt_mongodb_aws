package com.since.notesjwt.presentance.error_handler.global_error

import com.since.notesjwt.domain.dao.ApiResponse
import com.since.notesjwt.presentance.error_handler.jwt.AccessTokenException
import com.since.notesjwt.presentance.error_handler.jwt.AlreadyHavenAccount
import com.since.notesjwt.presentance.error_handler.jwt.EmailNotFound
import com.since.notesjwt.presentance.error_handler.jwt.PasswordIncorrectException
import com.since.notesjwt.presentance.error_handler.jwt.RefreshTokenException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice


@RestControllerAdvice
class AuthErrorHandler {


    @ExceptionHandler(AccessTokenException::class)
    fun accessTokenException(e: AccessTokenException) : ResponseEntity<ApiResponse<Nothing>>{
        val response = ApiResponse<Nothing>(
            success = false,
            message = e.msg
        )
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response)
    }

    @ExceptionHandler(RefreshTokenException::class)
    fun refreshTokenException(e: RefreshTokenException) : ResponseEntity<ApiResponse<Nothing>>{
        val response = ApiResponse<Nothing>(
            success = false,
            message = e.msg
        )
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response)
    }


    @ExceptionHandler(EmailNotFound::class)
    fun emailNotFoundException(e: EmailNotFound) : ResponseEntity<ApiResponse<Nothing>>{
        val response = ApiResponse<Nothing>(
            success = false,
            message = e.msg
        )
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response)
    }

    @ExceptionHandler(PasswordIncorrectException::class)
    fun passwordIncorrectException(e: PasswordIncorrectException) : ResponseEntity<ApiResponse<Nothing>>{
        val response = ApiResponse<Nothing>(
            success = false,
            message = e.msg
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response)
    }


    @ExceptionHandler(AlreadyHavenAccount::class)
    fun alreadyHavenAccountException(e: AlreadyHavenAccount) : ResponseEntity<ApiResponse<Nothing>>{
        val response = ApiResponse<Nothing>(
            success = false,
            message = e.msg
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response)
    }



    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun userInputNotValidException(e: MethodArgumentNotValidException) : ResponseEntity<ApiResponse<Nothing>>{

        val error = e.fieldErrors.joinToString {
            "Filed ${it.field}: ${it.defaultMessage}"
        }
        val response = ApiResponse<Nothing>(
            success = false,
            message = error
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response)
    }

}