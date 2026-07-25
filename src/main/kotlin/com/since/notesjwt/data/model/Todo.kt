package com.since.notesjwt.data.model

import org.bson.types.ObjectId
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document("todo")
data class Todo(
    val title:String,
    val content:String,
    val createAt: String,
    val s3Key: List<String>,
    val ownerId: ObjectId,
    @Id
    val id: ObjectId  = ObjectId.get()

)
