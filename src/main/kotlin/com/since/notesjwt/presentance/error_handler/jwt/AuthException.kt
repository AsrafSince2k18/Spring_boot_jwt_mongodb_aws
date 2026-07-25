package com.since.notesjwt.presentance.error_handler.jwt

class AccessTokenException(val msg: String) : RuntimeException(msg)
class RefreshTokenException(val msg: String) : RuntimeException(msg)
class EmailNotFound(val msg: String) : RuntimeException(msg)
class PasswordIncorrectException(val msg: String) : RuntimeException(msg)
class AlreadyHavenAccount(val msg: String) : RuntimeException(msg)