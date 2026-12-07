package com.example.ternakku.data.model


import com.google.gson.annotations.SerializedName

// Data untuk registrasi
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

// Data untuk login
data class LoginRequest(
    val email: String,
    val password: String
)

// Respons data user
data class UserResponse(
    val id: String,
    val username: String,
    val email: String? = null
)

// Respons registrasi
data class RegisterResponse(
    val message: String,
    val data: UserResponse
)

// Respons login
data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserResponse
)
