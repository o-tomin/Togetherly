package org.togetherly.infrastructure.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Configures the Jackson [ObjectMapper] bean for JSON serialization/deserialization.
 *
 * Registers the Kotlin module for proper data class support and auto-discovers
 * additional modules (e.g., JavaTimeModule) on the classpath via [ObjectMapper.findAndRegisterModules].
 */
@Configuration
class JacksonConfig {
    /**
     * Creates an [ObjectMapper] with Kotlin module and all auto-discoverable modules registered.
     *
     * @return The configured [ObjectMapper] instance.
     */
    @Bean
    fun objectMapper(): ObjectMapper = ObjectMapper()
        .registerKotlinModule()
        .findAndRegisterModules()
}
