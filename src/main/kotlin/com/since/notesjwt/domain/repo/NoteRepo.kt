package com.since.notesjwt.domain.repo

import com.since.notesjwt.data.model.Todo
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface NoteRepo : MongoRepository<Todo, ObjectId> {

    fun getAllUserByOwnerId(ownerId: ObjectId): List<Todo>

}