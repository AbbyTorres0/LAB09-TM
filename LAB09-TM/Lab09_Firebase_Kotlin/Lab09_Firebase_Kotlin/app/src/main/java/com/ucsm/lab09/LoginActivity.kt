package com.ucsm.lab09

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.ucsm.lab09.databinding.ActivityLoginBinding

/**
 * LoginActivity — Ejercicio 1: Autenticación con Firebase Authentication.
 *
 * Permite al usuario:
 *  - Registrarse con correo electrónico y contraseña (createUserWithEmailAndPassword).
 *  - Iniciar sesión con una cuenta existente (signInWithEmailAndPassword).
 *
 * Tecnologías Móviles — Lab. 09
 * UCSM · EPIS
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth

    // ──────────────────────────────────────────────
    // Ciclo de vida
    // ──────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Instancia de FirebaseAuth
        auth = FirebaseAuth.getInstance()

        // Si ya hay sesión activa, ir directamente a MainActivity
        if (auth.currentUser != null) {
            navigateToMain()
            return
        }

        setupListeners()
    }

    // ──────────────────────────────────────────────
    // Configuración de listeners
    // ──────────────────────────────────────────────

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            showLoading(true)
            registerUser()
        }
        binding.btnLogin.setOnClickListener {
            showLoading(true)
            loginUser()
        }
    }

    // ──────────────────────────────────────────────
    // Registro de nuevo usuario
    // ──────────────────────────────────────────────

    private fun registerUser() {
        val email    = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (!validateInputs(email, password)) {
            showLoading(false)
            return
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                showLoading(false)
                if (task.isSuccessful) {
                    Toast.makeText(this, "¡Registro exitoso!", Toast.LENGTH_SHORT).show()
                    navigateToMain()
                } else {
                    Toast.makeText(
                        this,
                        "Error al registrar: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    // ──────────────────────────────────────────────
    // Inicio de sesión de usuario existente
    // ──────────────────────────────────────────────

    private fun loginUser() {
        val email    = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (!validateInputs(email, password)) {
            showLoading(false)
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                showLoading(false)
                if (task.isSuccessful) {
                    Toast.makeText(this, "¡Bienvenido!", Toast.LENGTH_SHORT).show()
                    navigateToMain()
                } else {
                    Toast.makeText(
                        this,
                        "Credenciales incorrectas: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    // ──────────────────────────────────────────────
    // Validación de entradas
    // ──────────────────────────────────────────────

    private fun validateInputs(email: String, password: String): Boolean {
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Formato de email inválido"
            return false
        } else {
            binding.tilEmail.error = null
        }

        if (password.length < 6) {
            binding.tilPassword.error = "La contraseña debe tener al menos 6 caracteres"
            return false
        } else {
            binding.tilPassword.error = null
        }

        return true
    }

    // ──────────────────────────────────────────────
    // Helpers
    // ──────────────────────────────────────────────

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled  = !show
        binding.btnLogin.isEnabled     = !show
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
