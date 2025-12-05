package com.example.josmalavanderiamovil

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        try {
            sessionManager = SessionManager(this)

            // Verificar sesión existente
            if (sessionManager.fetchAuthToken() != null) {
                goToDashboard()
            }

            // OJO: Ahora buscamos EditText normales, no TextInputEditText
            val etUsuario = findViewById<EditText>(R.id.etUsuario)
            val etPassword = findViewById<EditText>(R.id.etPassword)
            val btnLogin = findViewById<Button>(R.id.btnLogin)

            btnLogin.setOnClickListener {
                try {
                    val usuario = etUsuario.text.toString().trim()
                    val pass = etPassword.text.toString().trim()

                    if (usuario.isEmpty() || pass.isEmpty()) {
                        Toast.makeText(this, "Complete los campos", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }

                    performLogin(usuario, pass)
                } catch (e: Exception) {
                    Log.e("LOGIN_CLICK", "Error al hacer click", e)
                    Toast.makeText(this, "Error interno: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error al iniciar pantalla: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun performLogin(usuario: String, pass: String) {
        val request = LoginRequest(usuario, pass)

        // IMPORTANTE: Asegúrate que RetrofitClient tenga la URL de Ngrok bien puesta
        RetrofitClient.instance.login(request).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val loginResponse = response.body()!!

                    // 1. Guardar Token
                    sessionManager.saveAuthToken(loginResponse.token)

                    // 2. Navegar
                    Toast.makeText(applicationContext, "Bienvenido ${loginResponse.user.nombre}", Toast.LENGTH_LONG).show()
                    goToDashboard()
                } else {
                    val errorCode = response.code()
                    Toast.makeText(applicationContext, "Credenciales Incorrectas ($errorCode)", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                Toast.makeText(applicationContext, "Fallo de red: ${t.message}", Toast.LENGTH_LONG).show()
                Log.e("LOGIN_NET", "Fallo Retrofit", t)
            }
        })
    }

    private fun goToDashboard() {
        val intent = Intent(this, DashboardActivity::class.java)
        startActivity(intent)
        finish()
    }
}