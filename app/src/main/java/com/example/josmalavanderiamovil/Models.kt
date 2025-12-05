package com.example.josmalavanderiamovil // <--- Verifica que este sea tu paquete

// --- AUTENTICACIÓN ---
data class LoginResponse(val token: String, val user: User)
data class LoginRequest(val usuario: String, val password: String)
data class GoogleLoginRequest(val email: String)

// --- USUARIOS ---
data class User(
    val id: Int,
    val nombre: String,
    val usuario: String,
    val clave_visible: String?,
    val tipo: String
)

// --- MANTENIMIENTOS (¡Este era el que faltaba!) ---
data class Mantenimiento(
    val id: Int,
    val nombre: String,
    val descripcion: String?, // Puede venir vacío
    val tipo: String,         // preventivo/urgente
    val fecha_programada: String,
    val estado: String
)

// --- CORTES DE CAJA (Lo ponemos de una vez para prevenir errores futuros) ---

data class CorteCaja(
    val id: Int,
    val fecha: String?,   // <--- IMPORTANTE: ?
    val turno: String?,   // <--- IMPORTANTE: ?
    val total_ventas_calculado: Double?,  // <--- IMPORTANTE: ?
    val total_general_reportado: Double?, // <--- IMPORTANTE: ?
    val diferencia: Double?               // <--- IMPORTANTE: ?
)
// CLASE USERS
data class UserCreateRequest(
    val nombre: String,
    val usuario: String,
    val password: String, // <--- Laravel exige que se llame 'password'
    val tipo: String
)