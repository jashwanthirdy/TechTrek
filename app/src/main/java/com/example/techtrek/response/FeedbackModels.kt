package com.example.techtrek.response

data class FeedbackRequest(
    val user_name: String,
    val user_email: String,
    val feedback_text: String
)

data class FeedbackResponse(
    val success: Boolean,
    val message: String
)
