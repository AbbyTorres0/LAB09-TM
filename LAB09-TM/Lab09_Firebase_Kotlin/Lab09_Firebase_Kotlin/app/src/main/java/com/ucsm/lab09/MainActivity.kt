package com.ucsm.lab09

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import com.ucsm.lab09.databinding.ActivityMainBinding

/**
 * MainActivity — Pantalla principal post-autenticación.
 *
 * También actúa como punto de entrada para el Ejercicio 2 (FCM):
 *  - Solicita permiso POST_NOTIFICATIONS en Android 13+.
 *  - Obtiene y muestra el token FCM del dispositivo para pruebas.
 *  - Permite cerrar sesión.
 *
 * Tecnologías Móviles — Lab. 09
 * UCSM · EPIS
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val auth = FirebaseAuth.getInstance()

    companion object {
        private const val TAG = "MainActivity"
        private const val NOTIF_PERMISSION_CODE = 1001
    }

    // ──────────────────────────────────────────────
    // Ciclo de vida
    // ──────────────────────────────────────────────

    override fun onStart() {
        super.onStart()
        // Si el usuario cerró sesión desde otro lugar, redirigir a Login
        if (auth.currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Mostrar email del usuario autenticado
        val email = auth.currentUser?.email ?: "Usuario"
        binding.tvWelcome.text = "Bienvenido, $email"

        // Solicitar permiso de notificaciones (Android 13+)
        requestNotificationPermission()

        // Obtener token FCM
        fetchFcmToken()

        // Botón cerrar sesión
        binding.btnLogout.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // Botón copiar token al portapapeles
        binding.btnCopyToken.setOnClickListener {
            val token = binding.tvToken.text.toString()
            if (token.isNotEmpty() && token != "Obteniendo token…") {
                val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("FCM Token", token))
                Toast.makeText(this, "Token copiado al portapapeles", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ──────────────────────────────────────────────
    // Firebase Cloud Messaging — Token
    // ──────────────────────────────────────────────

    private fun fetchFcmToken() {
        binding.tvToken.text = "Obteniendo token…"
        binding.btnCopyToken.visibility = View.GONE

        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w(TAG, "Error al obtener token FCM", task.exception)
                    binding.tvToken.text = "Error al obtener token"
                    return@addOnCompleteListener
                }
                val token = task.result
                Log.d(TAG, "Token FCM: $token")
                binding.tvToken.text = token
                binding.btnCopyToken.visibility = View.VISIBLE
            }
    }

    // ──────────────────────────────────────────────
    // Permiso POST_NOTIFICATIONS (Android 13+)
    // ──────────────────────────────────────────────

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                NOTIF_PERMISSION_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == NOTIF_PERMISSION_CODE) {
            val granted = grantResults.isNotEmpty() &&
                    grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED
            Log.d(TAG, "Permiso POST_NOTIFICATIONS: ${if (granted) "concedido" else "denegado"}")
        }
    }
}
