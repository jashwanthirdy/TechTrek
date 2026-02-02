package com.example.techtrek.response

data class CareerSuggestionResponse(
    val ok: Boolean,
    val report: String?,
    val error: String?,
    val ai_error: String?
)
