package com.since.notesjwt.presentance.error_handler.global_error

import com.since.notesjwt.domain.dao.ApiResponse
import com.since.notesjwt.presentance.error_handler.todo.InvalidIdFormatException
import com.since.notesjwt.presentance.error_handler.todo.NotesEmptyException
import com.since.notesjwt.presentance.error_handler.todo.NotesNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice


@RestControllerAdvice
class TodoErrorHandler {


    @ExceptionHandler(NotesEmptyException::class)
    fun noteEmptyException(e: NotesEmptyException) : ResponseEntity<ApiResponse<Nothing>>{
        val response = ApiResponse<Nothing>(
            success = true,
            message = e.msg
        )
        return ResponseEntity.status(HttpStatus.OK).body(response)
    }


    @ExceptionHandler(NotesNotFoundException::class)
    fun noteNotFoundException(e: NotesNotFoundException) : ResponseEntity<ApiResponse<Nothing>>{
        val response = ApiResponse<Nothing>(
            success = false,
            message = e.msg
        )
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response)
    }


    @ExceptionHandler(InvalidIdFormatException::class)
    fun invalidIdFormatException(e: InvalidIdFormatException) : ResponseEntity<ApiResponse<Nothing>>{
        val response = ApiResponse<Nothing>(
            success = false,
            message = e.msg
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response)
    }

}