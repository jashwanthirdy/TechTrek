package com.example.techtrek.retrofit

import com.example.techtrek.retrofit.ChatRequest
import com.example.techtrek.retrofit.ChatResponse
import com.example.techtrek.response.*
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

    @Headers("Content-Type: application/json")
    @POST("sendOtp.php")
    fun sendOtp(@Body request: ForgotPasswordRequest): Call<ForgotPasswordResponse>

    @Headers("Content-Type: application/json")
    @POST("verifyOtp.php")
    fun verifyOtp(@Body request: VerifyOtpRequest): Call<VerifyOtpResponse>

    @Headers("Content-Type: application/json")
    @POST("feedback.php")
    fun sendFeedback(@Body request: FeedbackRequest): Call<FeedbackResponse>

    @Headers("Content-Type: application/json")
    @POST("update_profile.php")
    fun updateProfile(@Body request: UpdateProfileRequest): Call<UpdateProfileResponse>

    @Headers("Content-Type: application/json")
    @POST("resetPassword.php")
    fun resetPassword(@Body request: ResetPasswordRequest): Call<ResetPasswordResponse>

    // ✅ Chatbot endpoint
    @Headers("Content-Type: application/json")
    @POST("chatbot.php")
    fun sendMessage(@Body request: ChatRequest): Call<ChatResponse>
}
