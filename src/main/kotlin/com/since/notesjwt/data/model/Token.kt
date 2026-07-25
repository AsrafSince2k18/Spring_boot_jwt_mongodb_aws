package com.since.notesjwt.data.model

import org.bson.types.ObjectId
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant


@Document("token")
data class Token(
    val refreshToken:String,
    val ownerId: ObjectId,
    val createAt : Instant = Instant.now(),
    @Indexed(expireAfter = "0s")
    val expiryAt: Instant
)
