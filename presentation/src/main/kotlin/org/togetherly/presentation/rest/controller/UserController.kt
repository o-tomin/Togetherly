package org.togetherly.presentation.rest.controller

import jakarta.validation.Valid
import kotlinx.coroutines.runBlocking
import org.togetherly.application.port.inbound.user.GetUserProfileUseCase
import org.togetherly.application.port.inbound.user.RegisterUserUseCase
import org.togetherly.presentation.rest.dto.request.RegisterUserRequest
import org.togetherly.presentation.rest.dto.response.UserResponse
import org.togetherly.presentation.rest.mapper.UserApiMapper.toCommand
import org.togetherly.presentation.rest.mapper.UserApiMapper.toResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * REST controller for user registration and profile retrieval.
 *
 * Base path: `/api/users`
 */
@RestController
@RequestMapping("/api/users")
class UserController(
    private val registerUser: RegisterUserUseCase,
    private val getUserProfile: GetUserProfileUseCase
) {
    /**
     * Registers a new user account.
     *
     * **POST /api/users**
     *
     * @param request the registration payload containing username and display name
     * @return the created user profile with HTTP 201
     */
    @PostMapping
    fun register(@Valid @RequestBody request: RegisterUserRequest): ResponseEntity<UserResponse> =
        runBlocking {
            val result = registerUser.execute(request.toCommand())
            ResponseEntity.status(HttpStatus.CREATED).body(result.toResponse())
        }

    /**
     * Retrieves a user's public profile.
     *
     * **GET /api/users/{userId}**
     *
     * @param userId the unique identifier of the user
     * @return the user profile with HTTP 200
     */
    @GetMapping("/{userId}")
    fun getProfile(@PathVariable userId: String): ResponseEntity<UserResponse> =
        runBlocking {
            val result = getUserProfile.execute(userId)
            ResponseEntity.ok(result.toResponse())
        }
}
