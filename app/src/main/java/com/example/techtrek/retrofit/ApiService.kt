package com.example.techtrek.retrofit

import com.example.techtrek.response.LoginResponse
import com.example.techtrek.response.SignupResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface ApiService {

    @Headers("Content-Type: application/json")
    @POST("register.php")
    fun registerUser(@Body request: RegisterRequest): Call<SignupResponse>

    @Headers("Content-Type: application/json")
    @POST("login.php")
    fun loginUser(@Body request: LoginRequest): Call<LoginResponse>

    // chatbot endpoint (career_suggestion.php)
    @Headers("Content-Type: application/json")
    @POST("career_suggestion.php")
    fun askBot(@Body request: ChatRequest): Call<ChatResponse>
}
