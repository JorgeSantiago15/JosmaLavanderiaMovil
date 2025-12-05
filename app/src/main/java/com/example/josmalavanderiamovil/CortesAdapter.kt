package com.example.josmalavanderiamovil

import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class CortesAdapter(private val listaCortes: List<CorteCaja>) :
    RecyclerView.Adapter<CortesAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvFecha: TextView = itemView.findViewById(R.id.tvFechaCorte)
        val tvTurno: TextView = itemView.findViewById(R.id.tvTurno)
        val tvTotalVentas: TextView = itemView.findViewById(R.id.tvTotalVentas)
        val tvDiferencia: TextView = itemView.findViewById(R.id.tvDiferencia)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_corte, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        try { // <--- ESCUDO DE PROTECCIÓN
            val corte = listaCortes[position]
            val formatoDinero = NumberFormat.getCurrencyInstance(Locale.US)

            holder.tvFecha.text = corte.fecha ?: "---"
            holder.tvTurno.text = (corte.turno ?: "Sin turno").uppercase()

            val ventas = corte.total_general_reportado ?: 0.0
            holder.tvTotalVentas.text = formatoDinero.format(ventas)

            val diferencia = corte.diferencia ?: 0.0
            holder.tvDiferencia.text = formatoDinero.format(diferencia)

            if (diferencia < -1.0) {
                holder.tvDiferencia.setTextColor(Color.parseColor("#D32F2F"))
            } else if (diferencia > 1.0) {
                holder.tvDiferencia.setTextColor(Color.parseColor("#1976D2"))
            } else {
                holder.tvDiferencia.setTextColor(Color.parseColor("#757575"))
            }
        } catch (e: Exception) {
            // Si algo falla al pintar una fila, no cerramos la app, solo mostramos error en esa fila
            Log.e("ADAPTER_ERROR", "Error pintando fila $position", e)
            holder.tvFecha.text = "Error visual"
        }
    }

    override fun getItemCount(): Int = listaCortes.size
}