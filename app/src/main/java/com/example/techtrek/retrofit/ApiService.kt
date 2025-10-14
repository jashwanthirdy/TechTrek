package com.example.techtrek.retrofit

import com.example.techtrek.response.*
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

// Request/Response models for chatbot
data class ChatRequest(val message: String)
data class ChatResponse(val reply: String)

interface ApiService {

    @Headers("Content-Type: application/json")
    @POST("register.php")
    fun registerUser(@Body request: RegisterRequest): Call<SignupResponse>

    @Headers("Content-Type: application/json")
    @POST("login.php")
    fun loginUser(@Body request: LoginRequest): Call<LoginResponse>

    // ✅ New endpoint for chatbot
    @Headers("Content-Type: application/json")
    @POST("chatbot.php")
    fun sendMessage(@Body request: ChatRequest): Call<ChatResponse>

    // ✅ Endpoint to send OTP (sends email + stores in DB)
    @Headers("Content-Type: application/json")
    @POST("sendOtp.php")
    fun sendOtp(@Body request: ForgotPasswordRequest): Call<ForgotPasswordResponse>

    // ✅ Endpoint to verify OTP (checks DB)
    @Headers("Content-Type: application/json")
    @POST("verifyOtp.php")
    fun verifyOtp(@Body request: VerifyOtpRequest): Call<VerifyOtpResponse>

    // ✅ New endpoint for feedback submission
    @Headers("Content-Type: application/json")
    @POST("feedback.php")
    fun sendFeedback(@Body request: FeedbackRequest): Call<FeedbackResponse>

    @Headers("Content-Type: application/json")
    @POST("update_profile.php")
    fun updateProfile(@Body request: UpdateProfileRequest): Call<UpdateProfileResponse>

    @Headers("Content-Type: application/json")
    @POST("resetPassword.php")
    fun resetPassword(@Body request: ResetPasswordRequest): Call<ResetPasswordResponse>


}
