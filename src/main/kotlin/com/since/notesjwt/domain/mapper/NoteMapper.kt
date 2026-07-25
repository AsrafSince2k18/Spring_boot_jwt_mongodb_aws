package com.since.notesjwt.domain.mapper

import com.since.notesjwt.data.model.Todo
import com.since.notesjwt.domain.dao.AuthResponse
import com.since.notesjwt.domain.dao.TokenResponse
import com.since.notesjwt.presentance.controller.AuthController
import com.since.notesjwt.presentance.controller.NoteController


fun Todo.toNoteResponse(): NoteController.NoteResponse{
    return NoteController.NoteResponse(
        id = id.toHexString(),
        title = title,
        content = content,
        time = createAt,
        s3Key = s3Key,
        ownerId = ownerId.toHexString()
    )
}


fun TokenResponse.toTokenResponse(): AuthController.TokenResponse{
    return AuthController.TokenResponse(
        accessToken = accessToken,
        refreshToken = refreshToken
    )
}

fun AuthResponse.toAuthResponse(): AuthController.AuthResponse{
    return AuthController.AuthResponse(
        email = email,
        password=password,
        id=id
    )
}