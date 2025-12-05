package com.example.josmalavanderiamovil

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // CORRECCIÓN: Solo la URL, sin flechas, y terminando en /api/
    private const val BASE_URL = "https://melonie-generable-kamila.ngrok-free.dev/api/"

    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit.create(ApiService::class.java)
    }
}