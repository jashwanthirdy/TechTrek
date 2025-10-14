package com.example.techtrek.response

data class ResetPasswordRequest(
    val email: String,
    val password: String
)

data class ResetPasswordResponse(
    val status: String,   // "success" or "error"
    val message: String
)

