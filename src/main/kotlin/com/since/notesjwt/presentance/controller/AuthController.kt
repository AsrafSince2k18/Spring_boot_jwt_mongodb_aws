package com.since.notesjwt.presentance.controller

import com.since.notesjwt.data.security.service.AuthService
import com.since.notesjwt.domain.dao.ApiResponse
import com.since.notesjwt.domain.mapper.toAuthResponse
import com.since.notesjwt.domain.mapper.toTokenResponse
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.hibernate.validator.constraints.Length
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


@RequestMapping("/auth")
@RestController
class AuthController {

    private lateinit var authService: AuthService
    @Autowired
    fun setterInjection(authService: AuthService){
        this.authService=authService
    }


    data class AuthRequest(
        @field:NotBlank(message = "Must enter the email")
        val email:String,
        @field:Length(min = 5, max = 8, message = "Password min 5 to max 8")
        val password:String
    )


    data class TokenRequest(
        @field:NotBlank(message = "Must enter refresh token")
        val refreshToken:String
    )

    data class TokenResponse(
        val accessToken:String,
        val refreshToken:String
    )


    data class AuthResponse(
        val email: String,
        val password: String,
        val id: String
    )

    @PostMapping("/signin")
    fun signIn(
        @RequestBody @Valid body : AuthRequest
    ): ResponseEntity<ApiResponse<TokenResponse>>{


        val user = authService.signIn(
            email = body.email,
            password = body.password
        )
        val response = ApiResponse<TokenResponse>(
            success = true,
            message = "Welcome back",
            data = user.toTokenResponse()
        )
        return ResponseEntity.status(HttpStatus.OK).body(response)
    }


    @PostMapping("/signup")
    fun signUp(
        @RequestBody @Valid body: AuthRequest
    ): ResponseEntity<ApiResponse<AuthResponse>>{
        val user = authService.signUp(
            email = body.email,
            password = body.password
        )
        val response = ApiResponse(
            success = true,
            message = "Successfully created",
            data = user.toAuthResponse()
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }


    @PostMapping("/refresh")
    fun refreshToken(
        @RequestBody @Valid body: TokenRequest
    ): ResponseEntity<ApiResponse<TokenResponse>>{
        val tokenResponse = authService.refreshToken(
            token = body.refreshToken
        )
        val response = ApiResponse(
            success = true,
            message = "Welcome back",
            data = tokenResponse.toTokenResponse()
        )
        return ResponseEntity.status(HttpStatus.OK).body(response)
    }


}