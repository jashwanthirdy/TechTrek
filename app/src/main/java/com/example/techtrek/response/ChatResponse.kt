// app/src/main/java/com/example/techtrek/retrofit/ChatResponse.kt
package com.example.techtrek.retrofit
data class ChatResponse(
    val success: Boolean,
    val reply: String? = null,
    val message: String? = null
)
