package com.example.josmalavanderiamovil

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private var prefs: SharedPreferences = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)

    companion object {
        const val USER_TOKEN = "user_token"
    }

    // Guardar Token
    fun saveAuthToken(token: String?) {
        val editor = prefs.edit()
        if (token == null) {
            editor.remove(USER_TOKEN) // Borrar si es nulo
        } else {
            editor.putString(USER_TOKEN, token)
        }
        editor.apply()
    }

    // Obtener Token
    fun fetchAuthToken(): String? {
        return prefs.getString(USER_TOKEN, null)
    }

    // Cerrar sesión (borrar token)
    fun clearSession() {
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
    }
}