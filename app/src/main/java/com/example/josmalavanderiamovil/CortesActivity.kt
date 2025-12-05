package com.example.josmalavanderiamovil

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CortesActivity : AppCompatActivity() {

    private lateinit var rvCortes: RecyclerView
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🛡️ BLOQUE DE SEGURIDAD 1: Try-Catch para el diseño
        try {
            setContentView(R.layout.activity_cortes)

            sessionManager = SessionManager(this)

            // Verificamos que el RecyclerView exista en el XML
            val rvPosible = findViewById<RecyclerView>(R.id.rvCortes)
            if (rvPosible == null) {
                Toast.makeText(this, "Error: No encuentro el ID rvCortes en el XML", Toast.LENGTH_LONG).show()
                return
            }
            rvCortes = rvPosible
            rvCortes.layoutManager = LinearLayoutManager(this)

            cargarCortes()

        } catch (e: Exception) {
            Log.e("CORTES_ERROR", "Error al abrir pantalla", e)
            Toast.makeText(this, "Error visual: ${e.message}", Toast.LENGTH_LONG).show()
            finish() // Cierra la actividad suavemente en vez de crashear
        }
    }

    private fun cargarCortes() {
        val token = sessionManager.fetchAuthToken()
        if (token == null) {
            Toast.makeText(this, "Sin sesión", Toast.LENGTH_SHORT).show()
            return
        }

        RetrofitClient.instance.getCortes("Bearer $token").enqueue(object : Callback<List<CorteCaja>> {
            override fun onResponse(call: Call<List<CorteCaja>>, response: Response<List<CorteCaja>>) {
                if (response.isSuccessful) {
                    // 🛡️ BLOQUE DE SEGURIDAD 2: Manejo de nulos seguro (Sin !!)
                    val lista = response.body() ?: emptyList()

                    if (lista.isEmpty()) {
                        Toast.makeText(applicationContext, "No hay cortes registrados", Toast.LENGTH_SHORT).show()
                    }

                    rvCortes.adapter = CortesAdapter(lista)

                } else {
                    Toast.makeText(applicationContext, "Error del servidor: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<CorteCaja>>, t: Throwable) {
                Toast.makeText(applicationContext, "Fallo de red: ${t.message}", Toast.LENGTH_LONG).show()
                Log.e("CORTES_NET", "Error red", t)
            }
        })
    }
}