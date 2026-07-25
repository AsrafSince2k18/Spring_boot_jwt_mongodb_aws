package com.since.notesjwt.data.security

import com.since.notesjwt.data.security.service.JwtService
import com.since.notesjwt.domain.repo.UserRepo
import com.since.notesjwt.presentance.error_handler.jwt.AccessTokenException
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtFilter(
    @Value("\${API_KEY}") private val apiKey: String,
    private val jwtService: JwtService,
    private val userRepo: UserRepo
) : OncePerRequestFilter(){
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        try {
            val getApiKey = request.getHeader("x-api-key")
            when{
                getApiKey==null -> {
                    response.status= HttpStatus.UNAUTHORIZED.value()
                    response.writer.write("Enter the Api key")
                    return
                }
                getApiKey!=apiKey -> {
                    response.status= HttpStatus.UNAUTHORIZED.value()
                    response.writer.write("Please enter valid Api key")
                    return
                }
                getApiKey==apiKey ->{
                    filterChain.doFilter(request,response)
                }
            }

            val getBearer = request.getHeader(HttpHeaders.AUTHORIZATION)

            when{
                getBearer==null -> {
                    response.status= HttpStatus.UNAUTHORIZED.value()
                    response.writer.write("Enter the token")
                    return
                }
                !getBearer.startsWith("Bearer ") -> {
                    response.status= HttpStatus.UNAUTHORIZED.value()
                    response.writer.write("Does not starting from Bearer ")
                    return
                }
            }

            val validateToken = jwtService.validateAccessToken(getBearer)
            if(!validateToken){
                throw AccessTokenException("Token expiry or invalid")
            }

            val getUserIdFromToken = jwtService.getUserIdFromToken(getBearer)
                ?: throw AccessTokenException("Token expiry or invalid")

            val findUser = userRepo.findById(ObjectId(getUserIdFromToken))
                .orElseThrow {
                    AccessTokenException("Token expiry or invalid")
                }

            val securityContext = UsernamePasswordAuthenticationToken(findUser,null,emptyList())
            SecurityContextHolder.getContext().authentication=securityContext
            filterChain.doFilter(request,response)
        }catch (e: Exception){
            response.status= HttpStatus.UNAUTHORIZED.value()
            response.writer.write(e.message.toString())
        }
    }
}