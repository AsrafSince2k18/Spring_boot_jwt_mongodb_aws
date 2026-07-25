package com.since.notesjwt.domain.repo

import com.since.notesjwt.data.model.Token
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository


@Repository
interface TokenRepo : MongoRepository<Token, ObjectId>{

    fun findByOwnerIdAndRefreshToken(ownerId: ObjectId,refreshToken:String) : Token?
    fun deleteByOwnerIdAndRefreshToken(ownerId: ObjectId,refreshToken:String)

}