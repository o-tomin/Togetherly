package org.togetherly.infrastructure.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.springframework.web.filter.CorsFilter

/**
 * Configures Cross-Origin Resource Sharing (CORS) for the application.
 *
 * Permits all origins, standard HTTP methods, and all headers with credentials support.
 * This permissive configuration is suitable for development; restrict allowed origins
 * before deploying to production.
 */
@Configuration
class CorsConfig {
    /**
     * Creates a [CorsFilter] bean that applies the CORS configuration to all endpoints.
     *
     * @return The configured [CorsFilter].
     */
    @Bean
    fun corsFilter(): CorsFilter {
        val config = CorsConfiguration().apply {
            allowedOriginPatterns = listOf("*")
            allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
            allowedHeaders = listOf("*")
            allowCredentials = true
        }
        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", config)
        return CorsFilter(source)
    }
}
