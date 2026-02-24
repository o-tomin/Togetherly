package org.togetherly.infrastructure.security

import org.springframework.stereotype.Component

/**
 * Stub JWT token provider for development and testing.
 *
 * Generates and validates simple prefixed tokens without real cryptographic signing.
 * Replace with a production-grade implementation (e.g., using JJWT or Nimbus JOSE)
 * before deploying to production.
 */
@Component
class JwtTokenProvider {
    /**
     * Generates a stub token for the given user.
     *
     * @param userId The user identifier to embed in the token.
     * @return A stub token string prefixed with "stub-token-".
     */
    fun generateToken(userId: String): String = "stub-token-$userId"

    /**
     * Validates whether the given token has the expected stub prefix.
     *
     * @param token The token string to validate.
     * @return `true` if the token starts with "stub-token-".
     */
    fun validateToken(token: String): Boolean = token.startsWith("stub-token-")

    /**
     * Extracts the user ID from a stub token.
     *
     * @param token A valid stub token.
     * @return The user ID embedded in the token.
     */
    fun getUserIdFromToken(token: String): String = token.removePrefix("stub-token-")
}
