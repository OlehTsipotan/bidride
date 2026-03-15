package com.bidride.auth

import com.bidride.config.JwtService
import com.bidride.entity.User
import com.bidride.repository.UserRepository
import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.stereotype.Component

@Component
class OAuth2SuccessHandler(
    private val userRepository: UserRepository,
    private val jwtService: JwtService
) : AuthenticationSuccessHandler {

    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication
    ) {
        val oauth2User = authentication.principal as OAuth2User
        val email = oauth2User.getAttribute<String>("email")!!
        val name = oauth2User.getAttribute<String>("name") ?: email
        val picture = oauth2User.getAttribute<String>("picture")

        val user = userRepository.findByEmail(email)?.apply {
            this.name = name
            this.avatarUrl = picture
        } ?: User(email = email, name = name, avatarUrl = picture)

        val saved = userRepository.save(user)
        val token = jwtService.generateToken(saved.id, saved.email)

        val cookie = Cookie("jwt", token).apply {
            isHttpOnly = true
            path = "/"
            maxAge = 86400
        }
        response.addCookie(cookie)
        response.sendRedirect("/")
    }
}
