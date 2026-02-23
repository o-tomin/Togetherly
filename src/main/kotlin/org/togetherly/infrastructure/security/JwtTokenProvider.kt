package org.togetherly.infrastructure.security

import org.springframework.stereotype.Component

@Component
class JwtTokenProvider {
    fun generateToken(userId: String): String = "stub-token-$userId"
    fun validateToken(token: String): Boolean = token.startsWith("stub-token-")
    fun getUserIdFromToken(token: String): String = token.removePrefix("stub-token-")
}
