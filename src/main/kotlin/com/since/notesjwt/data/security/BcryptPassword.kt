package com.since.notesjwt.data.security

import org.springframework.security.crypto.bcrypt.BCrypt
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component


@Component
class BcryptPassword {

    private val bcrypt = BCryptPasswordEncoder()

    val encodePassword : (rawPassword:String) -> String? ={
        bcrypt.encode(it)
    }

    val decodePassword : (rawPassword:String,encodePassword:String) -> Boolean = {rawPassword,encodePassword->
        bcrypt.matches(rawPassword,encodePassword)
    }




}