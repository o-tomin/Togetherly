package org.togetherly.infrastructure.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

/**
 * Spring Security configuration for the Togetherly application.
 *
 * Configures a stateless security filter chain with:
 * - CSRF disabled (stateless JWT-based auth, no server-side sessions).
 * - Session management set to [SessionCreationPolicy.STATELESS].
 * - Frame options disabled (for H2 console access during development).
 * - All requests permitted (authorization enforced at the application layer).
 * - [JwtAuthenticationFilter] registered before the default username/password filter
 *   to extract and validate JWT tokens from the `Authorization` header.
 */
@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val jwtAuthFilter: JwtAuthenticationFilter
) {
    /**
     * Builds and returns the [SecurityFilterChain] bean with the configured security rules.
     *
     * @param http The [HttpSecurity] builder provided by Spring Security.
     * @return The constructed [SecurityFilterChain].
     */
    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .headers { it.frameOptions { frame -> frame.disable() } }
            .authorizeHttpRequests {
                it.anyRequest().permitAll()
            }
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter::class.java)
        return http.build()
    }
}
