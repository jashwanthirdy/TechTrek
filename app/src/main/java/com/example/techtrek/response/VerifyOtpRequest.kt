package com.example.techtrek.response

data class VerifyOtpRequest(
    val email: String,
    val otp: String
)
