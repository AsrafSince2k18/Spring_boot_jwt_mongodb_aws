package com.since.notesjwt.data.security.service

import com.since.notesjwt.data.model.Token
import com.since.notesjwt.data.model.User
import com.since.notesjwt.data.security.BcryptPassword
import com.since.notesjwt.domain.dao.AuthResponse
import com.since.notesjwt.domain.dao.TokenResponse
import com.since.notesjwt.domain.repo.TokenRepo
import com.since.notesjwt.domain.repo.UserRepo
import com.since.notesjwt.presentance.error_handler.jwt.AlreadyHavenAccount
import com.since.notesjwt.presentance.error_handler.jwt.EmailNotFound
import com.since.notesjwt.presentance.error_handler.jwt.PasswordIncorrectException
import com.since.notesjwt.presentance.error_handler.jwt.RefreshTokenException
import org.bson.types.ObjectId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.security.MessageDigest
import java.time.Instant
import java.util.Base64
import kotlin.math.exp


@Service
class AuthService(
    private val userRepo: UserRepo,
    private val jwtService: JwtService,
    private val bcryptPassword: BcryptPassword,
    private val tokenRepo: TokenRepo
) {


    fun signIn(email: String,
                password:String) : TokenResponse{

        val findUser = userRepo.findByEmail(email.trim())
            ?: throw EmailNotFound("Email not found")

        if(!bcryptPassword.decodePassword(password,findUser.password)){
            throw PasswordIncorrectException("Invalid password")
        }

        val generateAccessToken  =jwtService.generateAccessToken(findUser.id.toHexString())
        val generateRefreshToken  =jwtService.generateRefreshToken(findUser.id.toHexString())
        saveRefreshToken(generateRefreshToken)
        return TokenResponse(
            accessToken = generateAccessToken,
            refreshToken = generateRefreshToken
        )
    }


    fun signUp(email: String,
               password: String) : AuthResponse{
        if(userRepo.findByEmail(email.trim())!=null){
            throw AlreadyHavenAccount("This email $email already register, please try different email address")
        }
        val user = User(
            email = email.trim(),
            password = bcryptPassword.encodePassword(password)!!
        )

        val saveUser=userRepo.save(user)

        return AuthResponse(
            email = saveUser.email,
            password = saveUser.password,
            id = saveUser.id.toHexString()
        )
    }



    @Transactional
    fun refreshToken(token:String): TokenResponse{

        val encodeToken = encodeToken(token)

        val userId = jwtService.getUserIdFromToken(token)
            ?: throw RefreshTokenException("Invalid token or expiry")
        val findToken = tokenRepo.findByOwnerIdAndRefreshToken(
            ownerId = ObjectId(userId),
            refreshToken = encodeToken)

        if(findToken!=null){
            tokenRepo.deleteByOwnerIdAndRefreshToken(
                ownerId = ObjectId(userId),
                refreshToken = encodeToken)
        }else{
            throw RefreshTokenException("Invalid token or expiry")
        }

        val newAccessToken = jwtService.generateAccessToken(userId)
        val newRefreshToken = jwtService.generateRefreshToken(userId)
        saveRefreshToken(newRefreshToken)

        return TokenResponse(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )

    }


    private fun saveRefreshToken(token:String){
        val encodeToken = encodeToken(token)
        val userId = jwtService.getUserIdFromToken(token)
            ?: throw RefreshTokenException("Invalid token or expiry")
        val expiry = Instant.now().plusMillis(JwtService.REFRESH_TOKEN_EXPIRY)
        val tokenModel = Token(
            refreshToken = encodeToken,
            ownerId = ObjectId(userId),
            expiryAt = expiry
        )

        tokenRepo.save(tokenModel)
    }


    private fun encodeToken(token:String):String{
        val messageDigest = MessageDigest.getInstance("SHA-256")
        val byteArray = messageDigest.digest(token.toByteArray())
        val encode = Base64.getEncoder().encodeToString(byteArray)
        return encode
    }


}