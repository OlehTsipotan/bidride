package com.bidride.config

import com.bidride.auth.JwtAuthenticationFilter
import com.bidride.auth.OAuth2SuccessHandler
import jakarta.servlet.http.Cookie
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val jwtAuthenticationFilter: JwtAuthenticationFilter,
    private val oAuth2SuccessHandler: OAuth2SuccessHandler
) {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests {
                it
                    .requestMatchers("/lots/new", "/my/**").authenticated()
                    .requestMatchers("/lots/*/bid").authenticated()
                    .anyRequest().permitAll()
            }
            .oauth2Login {
                it.successHandler(oAuth2SuccessHandler)
            }
            .logout {
                it.logoutUrl("/logout")
                it.logoutSuccessUrl("/")
                it.addLogoutHandler { _, response, _ ->
                    val cookie = Cookie("jwt", "").apply {
                        isHttpOnly = true
                        path = "/"
                        maxAge = 0
                    }
                    response.addCookie(cookie)
                }
            }
            .exceptionHandling {
                it.authenticationEntryPoint { _, response, _ ->
                    response.sendRedirect("/oauth2/authorization/google")
                }
            }
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }
}
