package com.example.techtrek.retrofit

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Real device:
    private const val BASE_URL = "http:// 10.125.115.71/app_db/"
    // Emulator (if using it):
    // private const val BASE_URL = "http://10.0.2.2/app_db/"

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
