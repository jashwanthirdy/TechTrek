package com.example.techtrek.retrofit

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val ambition: String
)
