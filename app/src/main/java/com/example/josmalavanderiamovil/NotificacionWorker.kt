package com.example.josmalavanderiamovil

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class NotificacionWorker(context: Context, workerParams: WorkerParameters) : Worker(context, workerParams) {

    private val PREFS_NAME = "JosmaAlertasPrefs"

    override fun doWork(): Result {
        Log.d("JOSMA_WORKER", "--- Iniciando ciclo de revisión en segundo plano ---")

        val sessionManager = SessionManager(applicationContext)
        val token = sessionManager.fetchAuthToken()

        if (token == null) {
            return Result.failure()
        }

        try {
            // 1. REVISAR CORTES DE CAJA
            checkCortes(token)

            // 2. REVISAR MANTENIMIENTOS (La nueva lógica)
            checkMantenimientos(token)

        } catch (e: Exception) {
            Log.e("JOSMA_WORKER", "Error general en worker", e)
            return Result.retry()
        }

        return Result.success()
    }

    // --- LÓGICA CORTES DE CAJA ---
    private fun checkCortes(token: String) {
        val response = RetrofitClient.instance.getCortes("Bearer $token").execute()
        if (response.isSuccessful) {
            val lista = response.body()
            if (!lista.isNullOrEmpty()) {
                val ultimoCorte = lista[0] // Asumimos que la API los manda ordenados por fecha DESC
                val prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val ultimoIdGuardado = prefs.getInt("ultimo_corte_id", -1)

                if (ultimoCorte.id > ultimoIdGuardado) {
                    lanzarNotificacion(
                        1001,
                        "💰 Nuevo Corte: ${ultimoCorte.turno}",
                        "Diferencia: $${ultimoCorte.diferencia} | Total: $${ultimoCorte.total_general_reportado}",
                        CortesActivity::class.java
                    )
                    prefs.edit().putInt("ultimo_corte_id", ultimoCorte.id).apply()
                }
            }
        }
    }

    // --- LÓGICA MANTENIMIENTOS ---
    private fun checkMantenimientos(token: String) {
        // Asumo que tienes este endpoint en tu ApiService: getMantenimientos(token)
        val response = RetrofitClient.instance.getMantenimientos("Bearer $token").execute()

        if (response.isSuccessful) {
            val lista = response.body() ?: return
            val prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val editor = prefs.edit()

            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val hoy = Date()

            for (mant in lista) {
                // Clave única para saber si ya notificamos este mantenimiento hoy
                // Formato: "notified_mant_{ID}_{COLOR}"

                // A) Lógica de Días Restantes
                val diasRestantes = calcularDiasRestantes(mant.fecha_programada, sdf, hoy)

                // B) Determinar Color/Urgencia
                var esUrgente = false
                var esPorVencer = false

                // Regla 1: Si el tipo es explícitamente "urgente"
                if (mant.tipo.lowercase().contains("urgente")) {
                    esUrgente = true
                }

                // Regla 2: Semáforo de días (Rojo < 14, Amarillo 15-29)
                if (diasRestantes <= 14) {
                    esUrgente = true // Rojo
                } else if (diasRestantes in 15..29) {
                    esPorVencer = true // Amarillo
                }

                // C) Disparar Alertas (Evitando spam)
                if (esUrgente) {
                    val key = "notif_red_${mant.id}"
                    if (!prefs.getBoolean(key, false)) {
                        lanzarNotificacion(
                            mant.id, // ID único para que no se encimen
                            "🚨 Mantenimiento Urgente/Vencido",
                            "${mant.nombre} requiere atención inmediata. (${diasRestantes} días)",
                            MantenimientosActivity::class.java
                        )
                        editor.putBoolean(key, true) // Marcamos como notificado
                    }
                } else if (esPorVencer) {
                    val key = "notif_yellow_${mant.id}"
                    if (!prefs.getBoolean(key, false)) {
                        lanzarNotificacion(
                            mant.id,
                            "⚠️ Mantenimiento Próximo",
                            "${mant.nombre} vence en ${diasRestantes} días.",
                            MantenimientosActivity::class.java
                        )
                        editor.putBoolean(key, true)
                    }
                }
            }
            editor.apply()
        }
    }

    // Función auxiliar para calcular días
    private fun calcularDiasRestantes(fechaStr: String, sdf: SimpleDateFormat, hoy: Date): Long {
        return try {
            val fechaProg = sdf.parse(fechaStr)
            if (fechaProg != null) {
                val diff = fechaProg.time - hoy.time
                TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS)
            } else {
                999 // Si falla la fecha, asumimos que falta mucho
            }
        } catch (e: Exception) {
            999
        }
    }

    // Función genérica para mostrar notificaciones
    private fun lanzarNotificacion(id: Int, titulo: String, mensaje: String, destino: Class<*>) {
        val channelId = "josma_alertas"
        val context = applicationContext

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Alertas Josma"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, name, importance)
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, destino)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        val pendingIntent = PendingIntent.getActivity(context, id, intent, PendingIntent.FLAG_IMMUTABLE)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder) // Usa R.drawable.ic_tu_logo si tienes
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify(id, builder.build())
        } catch (e: SecurityException) {
            Log.e("JOSMA_WORKER", "Permiso denegado")
        }
    }
}