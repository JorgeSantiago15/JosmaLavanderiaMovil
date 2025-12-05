package com.example.josmalavanderiamovil

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class MantenimientosAdapter(
    private val context: Context,
    private val listaMantenimientos: List<Mantenimiento>
) : RecyclerView.Adapter<MantenimientosAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_mantenimiento, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listaMantenimientos[position]

        // 1. Datos Básicos (Usando tus nombres de models.kt)
        holder.tvTitle.text = item.nombre  // Antes era item.titulo
        holder.tvDate.text = item.fecha_programada // Antes era item.fechaProgramada

        // 2. LÓGICA DE NEGOCIO: CALCULAR DÍAS RESTANTES
        val diasRestantes = calcularDiasRestantes(item.fecha_programada)

        val colorRes: Int
        val textoEstado: String
        val textoColor: Int

        // REGLAS JOSMA (Rojo < 15, Amarillo 15-29, Verde >= 30)
        when {
            diasRestantes < 15 -> {
                colorRes = R.color.danger
                textoEstado = "URGENTE" // O usa item.estado si prefieres
                textoColor = R.color.white
            }
            diasRestantes in 15..29 -> {
                colorRes = R.color.warning
                textoEstado = "PRÓXIMO A VENCER"
                textoColor = R.color.black
            }
            else -> {
                colorRes = R.color.success
                textoEstado = "A TIEMPO"
                textoColor = R.color.white
            }
        }

        // 3. Aplicar Colores
        val colorReal = ContextCompat.getColor(context, colorRes)
        val colorTextoReal = ContextCompat.getColor(context, textoColor)

        holder.viewStatusStrip.setBackgroundColor(colorReal)
        holder.chipStatus.setChipBackgroundColorResource(colorRes)
        holder.chipStatus.setTextColor(colorTextoReal)
        holder.chipStatus.text = textoEstado

        // 4. Iconografía
        // Usamos 'tipo' o 'descripcion' para adivinar el icono, ya que tu modelo no tiene 'categoria'
        // Si la descripción o el nombre mencionan "lavadora", "secadora" o "máquina", ponemos engrane.
        val textoParaIcono = (item.nombre + " " + (item.descripcion ?: "")).lowercase()

        if (textoParaIcono.contains("lavadora") || textoParaIcono.contains("secadora") || textoParaIcono.contains("maquina")) {
            holder.imgCategoryIcon.setImageResource(R.drawable.ic_maintenance) // Engrane
        } else {
            holder.imgCategoryIcon.setImageResource(R.drawable.ic_maintenance) // Icono genérico/Edificio
        }

        holder.itemView.animation = AnimationUtils.loadAnimation(context, android.R.anim.fade_in)



        // 4. Click Listener (ACCIÓN DEL BOTÓN VER DETALLE)
        holder.btnAction.setOnClickListener {
            // Creamos un cuadro de diálogo bonito
            val builder = androidx.appcompat.app.AlertDialog.Builder(context)
            builder.setTitle(item.nombre)

            // Preparamos el mensaje
            val mensaje = StringBuilder()
            mensaje.append("📅 Fecha: ${item.fecha_programada}\n\n")
            mensaje.append("📝 Descripción:\n${item.descripcion ?: "Sin descripción disponible."}\n\n")

            // Si tuvieras instrucciones en el modelo, las pondríamos aquí
            // mensaje.append("🛠️ Instrucciones:\n${item.instrucciones ?: "Contactar al técnico."}")

            builder.setMessage(mensaje.toString())

            builder.setPositiveButton("ENTENDIDO") { dialog, _ ->
                dialog.dismiss()
            }

            // Mostramos el diálogo
            val dialog = builder.create()
            dialog.show()
        }

// ... resto del código ...
    }

    override fun getItemCount(): Int = listaMantenimientos.size

    private fun calcularDiasRestantes(fechaString: String?): Long {
        if (fechaString.isNullOrEmpty()) return 0
        // Ajusta el formato si tu servidor manda otro (ej. "yyyy-MM-dd HH:mm:ss")
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return try {
            val fechaVencimiento = formato.parse(fechaString)
            val fechaHoy = Date()
            val diferenciaMill = fechaVencimiento!!.time - fechaHoy.time
            TimeUnit.DAYS.convert(diferenciaMill, TimeUnit.MILLISECONDS)
        } catch (e: Exception) {
            0
        }
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val viewStatusStrip: View = itemView.findViewById(R.id.viewStatusStrip)
        val imgCategoryIcon: ImageView = itemView.findViewById(R.id.imgCategoryIcon)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val chipStatus: Chip = itemView.findViewById(R.id.chipStatus)
        val btnAction: MaterialButton = itemView.findViewById(R.id.btnAction)
    }
}