package com.since.notesjwt.presentance.error_handler.todo

class NotesEmptyException(val msg: String) : RuntimeException(msg)

class NotesNotFoundException(val msg:String) : RuntimeException(msg)

class InvalidIdFormatException(val msg:String): RuntimeException(msg)


