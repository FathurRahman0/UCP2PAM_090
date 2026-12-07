package com.example.ternakku.data.model


import com.google.gson.annotations.SerializedName

// Data untuk registrasi
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)
