package com.example.techtrek

data class Message(
    val sender: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)




