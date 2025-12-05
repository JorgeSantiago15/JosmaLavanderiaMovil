package com.example.josmalavanderiamovil

import retrofit2.Call
import retrofit2.http.*

interface ApiService {
    // Login
    @POST("login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("login-google")
    fun loginGoogle(@Body request: GoogleLoginRequest): Call<LoginResponse>

    // Mantenimientos
    @GET("mantenimientos")
    fun getMantenimientos(@Header("Authorization") token: String): Call<List<Mantenimiento>>

    // Cortes
    @GET("cortes")
    fun getCortes(@Header("Authorization") token: String): Call<List<CorteCaja>>

    // --- USUARIOS CRUD ---
    @GET("users")
    fun getUsers(@Header("Authorization") token: String): Call<List<User>>

    // Crear Usuario (Usamos UserCreateRequest en lugar de User)
    @POST("users")
    fun createUser(
        @Header("Authorization") token: String,
        @Body user: UserCreateRequest
    ): Call<Void>

    // Eliminar Usuario (Nuevo)
    @DELETE("users/{id}")
    fun deleteUser(@Header("Authorization") token: String, @Path("id") id: Int): Call<Void>
    // Cerrar Sesión
    @POST("logout")
    fun logout(@Header("Authorization") token: String): Call<Void>
}
