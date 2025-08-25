package com.example.techtrek.response

data class SignupResponse(
    val success: Boolean,
    val message: String,
    val user_id: Int? = null
)
