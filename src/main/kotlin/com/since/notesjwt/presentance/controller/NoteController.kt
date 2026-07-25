package com.since.notesjwt.presentance.controller

import com.since.notesjwt.data.model.Todo
import com.since.notesjwt.data.model.User
import com.since.notesjwt.data.s3.service.AwsService
import com.since.notesjwt.domain.dao.ApiResponse
import com.since.notesjwt.domain.mapper.toNoteResponse
import com.since.notesjwt.domain.repo.NoteRepo
import com.since.notesjwt.presentance.error_handler.todo.InvalidIdFormatException
import com.since.notesjwt.presentance.error_handler.todo.NotesEmptyException
import com.since.notesjwt.presentance.error_handler.todo.NotesNotFoundException
import org.bson.types.ObjectId
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter


@RequestMapping("api/v1")
@RestController
class NoteController(
    private val noteRepo: NoteRepo,
    private val awsService: AwsService
) {

    private val dateTimeFormat = DateTimeFormatter
        .ofPattern("dd:MM:yyyy hh:mm:ss")
        .withZone(ZoneId.of("Asia/Kolkata"))

    data class NoteResponse(
        val id: String,
        val title: String,
        val content: String,
        val time: String,
        val s3Key: List<String>,
        val ownerId: String
    )


    @GetMapping
    fun getAllNotes(@AuthenticationPrincipal user: User):
            ResponseEntity<ApiResponse<List<NoteResponse>>> {

        val allNotes = noteRepo.getAllUserByOwnerId(user.id)
        return if (allNotes.isNotEmpty()) {
            val response = ApiResponse(
                success = true,
                message = "Total notes ${allNotes.size}",
                data = allNotes.map { it.toNoteResponse() }
            )
            ResponseEntity.status(HttpStatus.OK).body(response)
        } else {
            throw NotesEmptyException("Add new note")
        }
    }

    @GetMapping("/{id}")
    fun getNote(
        @PathVariable(value = "id") noteId: String
    ): ResponseEntity<ApiResponse<NoteResponse>> {

        if (!checkIdFormat(noteId)) {
            throw InvalidIdFormatException("Invalid id format $noteId")
        }
        val getNote = noteRepo.findById(ObjectId(noteId))
            .orElseThrow {
                NotesNotFoundException(msg = "Notes not found or invalid id")
            }


        val response = ApiResponse(
            success = true,
            message = "Successfully",
            data = getNote.toNoteResponse()
        )
        return ResponseEntity.status(HttpStatus.OK).body(response)
    }


    @PostMapping("/multiple")
    fun insertNote(
        @AuthenticationPrincipal user: User,
        @RequestParam title: String,
        @RequestParam("content") content: String,
        @RequestParam("file") image: List<MultipartFile>
    ): ResponseEntity<ApiResponse<NoteResponse>> {


        val getS3Key = awsService.insertMultipleImage(user.id.toHexString(), image)
            .s3UploadResponses.map {
                it.fileName
            }


        val todo = Todo(
            title = title,
            content = content,
            createAt = dateTimeFormat.format(Instant.now()),
            s3Key = getS3Key,
            ownerId = user.id
        )

        val saveNote = noteRepo.insert(todo)
        val response = ApiResponse(
            success = true,
            message = "Successfully created",
            data = saveNote.toNoteResponse()
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }




    @PutMapping("/{id}")
    fun updateNote(
        @AuthenticationPrincipal user: User,
        @PathVariable id : String,
        @RequestParam title: String,
        @RequestParam("content") content: String,
        @RequestParam file : List<MultipartFile> = emptyList()
    ): ResponseEntity<ApiResponse<NoteResponse>>{

        if(!checkIdFormat(id)){
            throw InvalidIdFormatException("Invalid id format $id")
        }

        val findNote = noteRepo.findById(ObjectId(id))
            .orElseThrow {
                NotesNotFoundException(msg = "Notes not found or invalid id")
            }

        if(findNote.ownerId != user.id){
            throw NotesNotFoundException(msg = "Mismatch current user id")
        }

        return if(file.isEmpty()){
            awsService.deleteImages(findNote.s3Key)
            val updateNote = findNote.copy(
                title = title,
                content = content,
                createAt = dateTimeFormat.format(Instant.now()),
                s3Key = emptyList()
            )

            val updated = noteRepo.save(updateNote)
            val response = ApiResponse(
                success = true,
                message = "Successfully update",
                data = updated.toNoteResponse()
            )
            ResponseEntity.status(HttpStatus.OK).body(response)
        }else {

            val getS3Key = awsService.insertMultipleImage(user.id.toHexString(), file).s3UploadResponses
                .map {
                    it.fileName
                }
            val updateNote = findNote.copy(
                title = title,
                content = content,
                createAt = dateTimeFormat.format(Instant.now()),
                s3Key = findNote.s3Key+getS3Key
            )
            val updated = noteRepo.save(updateNote)
            val response = ApiResponse(
                success = true,
                message = "Successfully update",
                data = updated.toNoteResponse()
            )
             ResponseEntity.status(HttpStatus.OK).body(response)
        }
    }


    @DeleteMapping("/{id}")
    fun deleteNote(
        @PathVariable id : String
    ): ResponseEntity<ApiResponse<Nothing>>{

        if(!checkIdFormat(id)){
            throw InvalidIdFormatException("Invalid id format $id")
        }

        val findNote = noteRepo.findById(ObjectId(id))
            .orElseThrow {
                NotesNotFoundException(msg = "Notes not found or invalid id")
            }

        if(!awsService.deleteImages(findNote.s3Key)){
            val apiResponse = ApiResponse(
                success = false,
                message = "Not found",
                data = null
            )
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiResponse)
        }
        noteRepo.delete(findNote)
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(
            ApiResponse(
                success = true,
                message = "Successfully deleted"
            )
        )
    }


    @DeleteMapping
    fun deleteAllNote(
        @AuthenticationPrincipal user: User
    ): ResponseEntity<ApiResponse<Nothing>>{

        val getAllNote = noteRepo.getAllUserByOwnerId(user.id)
        if(getAllNote.isEmpty()){
            throw NotesEmptyException("No notes, Add new note")
        }
        noteRepo.deleteAll(getAllNote)

        getAllNote.map {
            if(!awsService.deleteImages(it.s3Key)){
                val apiResponse = ApiResponse(
                    success = false,
                    message = "Not found",
                    data = null
                )
                ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiResponse)
            }
        }
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(
            ApiResponse(
                success = true,
                message = "Successfully deleted"
            )
        )
    }

    private fun checkIdFormat(id:String): Boolean{
        return ObjectId.isValid(id)
    }

}