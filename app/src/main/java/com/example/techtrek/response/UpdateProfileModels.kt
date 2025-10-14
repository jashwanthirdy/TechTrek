package com.example.techtrek.response

data class UpdateProfileRequest(
    val user_id: Int,
    val name: String,
    val email: String,
    val career_goal: String
)

data class UpdateProfileResponse(
    val success: Boolean,
    val message: String
)
