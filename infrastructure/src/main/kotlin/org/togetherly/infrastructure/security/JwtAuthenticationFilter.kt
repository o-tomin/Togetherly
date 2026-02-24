package org.togetherly.infrastructure.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

/**
 * Servlet filter that authenticates HTTP requests using JWT bearer tokens.
 *
 * On each request, extracts the `Authorization: Bearer <token>` header, validates the
 * token via [JwtTokenProvider], and if valid, sets a [UsernamePasswordAuthenticationToken]
 * on the [SecurityContextHolder] with the user ID as the principal. Requests without
 * a token or with an invalid token proceed unauthenticated.
 *
 * Extends [OncePerRequestFilter] to guarantee single execution per request.
 */
@Component
class JwtAuthenticationFilter(
    private val jwtTokenProvider: JwtTokenProvider
) : OncePerRequestFilter() {

    /**
     * Extracts and validates the JWT from the request header, setting the security
     * context if the token is valid, then continues the filter chain.
     */
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val token = request.getHeader("Authorization")?.removePrefix("Bearer ")
        if (token != null && jwtTokenProvider.validateToken(token)) {
            val userId = jwtTokenProvider.getUserIdFromToken(token)
            val auth = UsernamePasswordAuthenticationToken(userId, null, emptyList())
            SecurityContextHolder.getContext().authentication = auth
        }
        filterChain.doFilter(request, response)
    }
}
