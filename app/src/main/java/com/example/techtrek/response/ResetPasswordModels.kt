package com.example.techtrek.response

data class ResetPasswordRequest(
    val email: String,
    val password: String
)

data class User(
    val id: Int,
    val name: String,
    val email: String
)

data class ResetPasswordResponse(
    val status: String,   // "success" or "error"
    val message: String,
    val user: User?       // ✅ Nullable user object returned from backend
)
