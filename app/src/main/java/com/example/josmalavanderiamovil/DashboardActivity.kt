package com.example.josmalavanderiamovil

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import java.util.concurrent.Executor
import java.util.concurrent.TimeUnit

class DashboardActivity : AppCompatActivity() {

    // Variables para la biometría 🔒
    private lateinit var executor: Executor
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo

    // Variable para manejar la sesión (Logout) 🚪
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        // 0. Inicializar SessionManager
        sessionManager = SessionManager(this)

        // 1. Inicializar UI
        val btnUsuarios = findViewById<Button>(R.id.btnUsuarios)
        val btnMantenimientos = findViewById<Button>(R.id.btnMantenimientos)
        val btnCortes = findViewById<Button>(R.id.btnCortes)
        val btnLogout = findViewById<ImageButton>(R.id.btnLogout)

        // Elementos para el "Botón Oculto" 🕵️
        val tvBrandTitle = findViewById<TextView>(R.id.tvBrandTitle)
        val imgLogo = findViewById<ImageView>(R.id.imgLogoDash)

        // 2. Configurar Biometría
        setupBiometric()

        // 3. Iniciar el Worker automático (Ciclo normal de 15 min) ⏱️
        pedirPermisosNotificacion()
        iniciarWorkerEnSegundoPlano()

        // --- LISTENERS ---

        btnUsuarios.setOnClickListener { verificarYAutenticar() }

        btnMantenimientos.setOnClickListener {
            startActivity(Intent(this, MantenimientosActivity::class.java))
        }

        btnCortes.setOnClickListener {
            startActivity(Intent(this, CortesActivity::class.java))
        }

        // --- ARREGLO LOGOUT ---
        btnLogout.setOnClickListener {
            cerrarSesion()
        }

        // --- TRUCO PARA LA PRESENTACIÓN (BOTÓN OCULTO) ---
        // Al tocar el título "Panel de Control", forzamos la notificación ya
        tvBrandTitle.setOnClickListener {
            forzarActualizacionDemo()
        }

        // También al tocar el logo, por si acaso
        imgLogo.setOnClickListener {
            forzarActualizacionDemo()
        }
    }

    // --- LÓGICA DEL TRUCO DE LA DEMO ---
    private fun forzarActualizacionDemo() {
        Toast.makeText(this, "🔄 Sincronizando con Servidor Linux...", Toast.LENGTH_SHORT).show()

        // Creamos una petición de UNA SOLA VEZ (OneTime) que se ejecuta YA
        val workRequest = OneTimeWorkRequest.Builder(NotificacionWorker::class.java)
            .build()

        WorkManager.getInstance(this).enqueue(workRequest)
    }

    // --- LÓGICA DE NOTIFICACIONES AUTOMÁTICAS ---
    private fun iniciarWorkerEnSegundoPlano() {
        // Configuramos el Worker para que corra cada 15 minutos (mínimo de Android)
        val notificacionRequest = PeriodicWorkRequest.Builder(
            NotificacionWorker::class.java,
            15, TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "JosmaAlertasWork",
            ExistingPeriodicWorkPolicy.KEEP,
            notificacionRequest
        )
    }

    private fun pedirPermisosNotificacion() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
    }

    // --- LÓGICA BIOMÉTRICA ---
    private fun setupBiometric() {
        executor = ContextCompat.getMainExecutor(this)
        biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    Toast.makeText(applicationContext, "Acceso Autorizado", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@DashboardActivity, UsersActivity::class.java))
                }
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    // Ignoramos el error si el usuario cancela voluntariamente
                    if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON && errorCode != BiometricPrompt.ERROR_USER_CANCELED) {
                        Toast.makeText(applicationContext, "Error: $errString", Toast.LENGTH_SHORT).show()
                    }
                }
            })

        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Acceso Restringido")
            .setSubtitle("Utilice su huella digital")
            .setNegativeButtonText("Cancelar")
            .build()
    }

    private fun verificarYAutenticar() {
        val biometricManager = BiometricManager.from(this)
        when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> biometricPrompt.authenticate(promptInfo)
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                // Si no hay hardware, dejamos pasar (útil para emuladores viejos)
                Toast.makeText(this, "Modo Emulador: Pase Directo", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, UsersActivity::class.java))
            }
            else -> Toast.makeText(this, "Huella no disponible o no configurada", Toast.LENGTH_SHORT).show()
        }
    }

    // --- ARREGLO FINAL DEL LOGOUT ---
    private fun cerrarSesion() {
        // 1. Borrar Token de SharedPreferences
        sessionManager.saveAuthToken(null)

        // 2. Feedback visual
        Toast.makeText(this, "Cerrando sesión...", Toast.LENGTH_SHORT).show()

        // 3. Ir al Login y BORRAR EL HISTORIAL de pantallas (para que no puedan volver atrás)
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}