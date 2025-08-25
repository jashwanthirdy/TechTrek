package com.example.techtrek

data class Course(
    val id: String,
    val title: String,
    val subtitle: String,
    var isFavorite: Boolean = false
)
