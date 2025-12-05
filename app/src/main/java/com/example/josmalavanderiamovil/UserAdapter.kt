package com.example.josmalavanderiamovil

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Ahora recibimos una función "onLongClick"
class UserAdapter(
    private val listaUsuarios: List<User>,
    private val onLongClick: (User) -> Unit // Función para eliminar
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvUsuario: TextView = itemView.findViewById(R.id.tvUsuario)
        val tvRol: TextView = itemView.findViewById(R.id.chipRol)
        val tvPassword: TextView = itemView.findViewById(R.id.tvPassword)
        val btnVerClave: Button = itemView.findViewById(R.id.btnVerClave)
        val card: View = itemView // Para detectar el clic en toda la tarjeta
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val usuario = listaUsuarios[position]

        holder.tvNombre.text = usuario.nombre
        holder.tvUsuario.text = "User: ${usuario.usuario}"
        holder.tvRol.text = usuario.tipo.uppercase()
        holder.tvPassword.text = "••••••••"

        var esVisible = false
        holder.btnVerClave.setOnClickListener {
            if (esVisible) {
                holder.tvPassword.text = "••••••••"
                holder.btnVerClave.text = "VER"
                esVisible = false
            } else {
                holder.tvPassword.text = usuario.clave_visible ?: "No disponible"
                holder.btnVerClave.text = "OCULTAR"
                esVisible = true
            }
        }

        // DETECTAR CLIC LARGO PARA BORRAR
        holder.itemView.setOnLongClickListener {
            onLongClick(usuario) // Llamamos a la función de la Activity
            true // Indica que consumimos el evento
        }
    }

    override fun getItemCount(): Int = listaUsuarios.size
}