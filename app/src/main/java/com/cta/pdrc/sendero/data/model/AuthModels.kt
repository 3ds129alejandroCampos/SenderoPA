package com.cta.pdrc.sendero.data.model

data class CreateAccountRequest(
    val name: String,
    val email: String,
    val password: String
)

data class CreateAccountResponse(
    val id: String,
    val name: String,
    val email: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val id: String,
    val name: String,
    val email: String
)

data class ErrorResponse(
    val status: Int,
    val message: String,
    val errors: Map<String, String>? = null
)

data class UserSession(
    val id: String,
    val name: String,
    val email: String
)
