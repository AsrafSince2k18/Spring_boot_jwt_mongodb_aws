package com.since.notesjwt.data.security.service

import io.jsonwebtoken.ClaimJwtException
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.Base64
import java.util.Date


@Service
class JwtService(
    @Value("\${SECRET_KEY_JWT}") private val key:String
) {

    companion object{
        private const val ACCESS_TOKEN = "accessToken"
        private const val REFRESH_TOKEN= "refresh_token"

        private const val ACCESS_TOKEN_EXPIRY = 20L*60L*1000L
        const val REFRESH_TOKEN_EXPIRY = 7L*60L*1000L
    }

    private val secretKey = Keys.hmacShaKeyFor(
        Base64.getDecoder().decode(key)
    )

    private fun generateToken(
        userId: String,
        tokenType:String,
        expiryToken: Long
    ):String{
        val issuedAt = Date()
        val expiryAt = Date(issuedAt.time + expiryToken)
        return Jwts.builder()
            .header()
            .type("Jwt")
            .and()
            .claim("type",tokenType)
            .subject(userId)
            .issuedAt(issuedAt)
            .expiration(expiryAt)
            .signWith(secretKey, Jwts.SIG.HS256)
            .compact()
    }



     fun generateAccessToken(userId: String) : String{
        return generateToken(userId = userId, tokenType = ACCESS_TOKEN, expiryToken = ACCESS_TOKEN_EXPIRY)
    }


     fun generateRefreshToken(userId: String) : String{
        return generateToken(userId = userId, tokenType = REFRESH_TOKEN, expiryToken = REFRESH_TOKEN_EXPIRY)
    }


    private fun validateToken(token:String): Claims?{
        return try {
            val rawToken = if(token.startsWith("Bearer ")){
                token.removePrefix("Bearer ")
            }else{
                token
            }
            Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(rawToken)
                .payload
        }catch (e: ClaimJwtException){
            e.printStackTrace()
            null
        }
    }



    fun validateAccessToken(token: String) : Boolean{
        val claims = validateToken(token = token) ?: return false
        val type = claims["type"] as String
        return ACCESS_TOKEN == type
    }

    fun validateRefreshToken(token: String) : Boolean{
        val claims = validateToken(token = token) ?: return false
        val type = claims["type"] as String
        return REFRESH_TOKEN == type
    }

    fun getUserIdFromToken(token: String) : String?{
        val claims = validateToken(token = token) ?: return null
        return claims.subject
    }

}