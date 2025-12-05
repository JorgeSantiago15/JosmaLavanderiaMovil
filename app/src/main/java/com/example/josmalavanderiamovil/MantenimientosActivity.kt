package com.example.josmalavanderiamovil

import android.os.Bundle
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MantenimientosActivity : AppCompatActivity() {

    private lateinit var rvMantenimientos: RecyclerView
    private lateinit var progressBar: ProgressBar // Agregué esto para UX
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mantenimientos)

        // Configuración Inicial
        sessionManager = SessionManager(this)

        rvMantenimientos = findViewById(R.id.rvMantenimientos)
        // IMPORTANTE: findViewById para un ProgressBar en tu layout (si no tienes, quita estas lineas)
        // progressBar = findViewById(R.id.progressBar)

        rvMantenimientos.layoutManager = LinearLayoutManager(this)

        cargarMantenimientos()
    }

    private fun cargarMantenimientos() {
        val token = sessionManager.fetchAuthToken()

        if (token == null) {
            Toast.makeText(this, "Sesión expirada, por favor reingrese", Toast.LENGTH_LONG).show()
            finish() // Cierra la actividad si no hay token
            return
        }

        // progressBar.visibility = View.VISIBLE // Mostrar carga

        // Nota: Asegúrate que tu endpoint Retrofit espere el header correcto
        RetrofitClient.instance.getMantenimientos("Bearer $token").enqueue(object : Callback<List<Mantenimiento>> {
            override fun onResponse(call: Call<List<Mantenimiento>>, response: Response<List<Mantenimiento>>) {
                // progressBar.visibility = View.GONE // Ocultar carga

                if (response.isSuccessful && response.body() != null) {
                    val lista = response.body()!!

                    // CORRECCIÓN AQUÍ: Usamos MantenimientosAdapter (Plural)
                    val adapter = MantenimientosAdapter(this@MantenimientosActivity, lista)
                    rvMantenimientos.adapter = adapter

                } else {
                    Toast.makeText(applicationContext, "Error al cargar datos: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Mantenimiento>>, t: Throwable) {
                // progressBar.visibility = View.GONE
                Toast.makeText(applicationContext, "Error de conexión con el servidor", Toast.LENGTH_SHORT).show()
                t.printStackTrace() // Para ver el error en Logcat
            }
        })
    }
}