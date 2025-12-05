package com.example.josmalavanderiamovil

import android.app.AlertDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class UsersActivity : AppCompatActivity() {

    private lateinit var rvUsuarios: RecyclerView
    private lateinit var sessionManager: SessionManager
    private lateinit var fabAddUser: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_users)

        sessionManager = SessionManager(this)
        rvUsuarios = findViewById(R.id.rvUsuarios)
        fabAddUser = findViewById(R.id.fabAddUser)

        rvUsuarios.layoutManager = LinearLayoutManager(this)

        cargarUsuarios()

        // Acción del botón flotante
        fabAddUser.setOnClickListener {
            mostrarDialogoCrear()
        }
    }

    // --- FUNCIÓN 1: CARGAR LISTA ---
    private fun cargarUsuarios() {
        val token = sessionManager.fetchAuthToken() ?: return

        RetrofitClient.instance.getUsers("Bearer $token").enqueue(object : Callback<List<User>> {
            override fun onResponse(call: Call<List<User>>, response: Response<List<User>>) {
                if (response.isSuccessful) {
                    val lista = response.body() ?: emptyList()
                    // Aquí pasamos una función lambda para manejar el "click largo" (Eliminar)
                    rvUsuarios.adapter = UserAdapter(lista) { usuarioAEliminar ->
                        confirmarEliminacion(usuarioAEliminar)
                    }
                }
            }
            override fun onFailure(call: Call<List<User>>, t: Throwable) {
                Toast.makeText(applicationContext, "Error red", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // --- FUNCIÓN 2: VENTANITA PARA CREAR ---
    private fun mostrarDialogoCrear() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Nuevo Empleado")

        // Creamos el formulario por código (para no hacer otro XML)
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val inputNombre = EditText(this)
        inputNombre.hint = "Nombre Completo"
        layout.addView(inputNombre)

        val inputUsuario = EditText(this)
        inputUsuario.hint = "Usuario (Login)"
        layout.addView(inputUsuario)

        val inputPass = EditText(this)
        inputPass.hint = "Contraseña"
        layout.addView(inputPass)

        builder.setView(layout)

        // Botones del diálogo
        builder.setPositiveButton("Guardar") { _, _ ->
            val nombre = inputNombre.text.toString()
            val usuario = inputUsuario.text.toString()
            val pass = inputPass.text.toString()

            if(nombre.isNotEmpty() && usuario.isNotEmpty() && pass.isNotEmpty()) {
                crearUsuarioAPI(nombre, usuario, pass)
            } else {
                Toast.makeText(this, "Faltan datos", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancelar", null)
        builder.show()
    }

    private fun crearUsuarioAPI(nombre: String, usuario: String, pass: String) {
        val token = sessionManager.fetchAuthToken() ?: return

        // CAMBIO: Usamos la nueva clase que sí tiene el campo 'password'
        val request = UserCreateRequest(
            nombre = nombre,
            usuario = usuario,
            password = pass, // Aquí enviamos la contraseña como Laravel la espera
            tipo = "empleada"
        )

        RetrofitClient.instance.createUser("Bearer $token", request).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(applicationContext, "Usuario Creado", Toast.LENGTH_SHORT).show()
                    cargarUsuarios() // Recargar lista
                } else {
                    // Si falla, mostramos el código de error para saber qué pasó (422, 500, etc.)
                    Toast.makeText(applicationContext, "Error del servidor: ${response.code()}", Toast.LENGTH_LONG).show()
                }
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {
                // Imprimimos el error real en Logcat para verlo
                android.util.Log.e("CREAR_USER", "Fallo: ${t.message}")
                Toast.makeText(applicationContext, "Fallo técnico: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    // --- FUNCIÓN 3: ELIMINAR ---
    private fun confirmarEliminacion(user: User) {
        AlertDialog.Builder(this)
            .setTitle("¿Eliminar usuario?")
            .setMessage("Se borrará a ${user.nombre}")
            .setPositiveButton("Sí, borrar") { _, _ ->
                eliminarUsuarioAPI(user.id)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun eliminarUsuarioAPI(id: Int) {
        val token = sessionManager.fetchAuthToken() ?: return
        RetrofitClient.instance.deleteUser("Bearer $token", id).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if(response.isSuccessful) {
                    Toast.makeText(applicationContext, "Eliminado", Toast.LENGTH_SHORT).show()
                    cargarUsuarios() // Recargar lista
                }
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {}
        })
    }
}