package com.example.techtrek.response

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val user_id: Int?,
    val name: String?,
    val email: String?
)
