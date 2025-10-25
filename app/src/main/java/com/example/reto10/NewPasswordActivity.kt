package com.example.reto10


import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.reto10.LoginActivity
import com.example.reto10.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import org.json.JSONObject

class NewPasswordActivity : AppCompatActivity() {

    private lateinit var etNuevaPassword: TextInputEditText
    private lateinit var etConfirmarPassword: TextInputEditText
    private lateinit var btnCambiarPassword: MaterialButton
    private lateinit var btnCancelar: MaterialButton

    private var userId: Int = -1
    private var resetToken: String = ""
    private val apiUrl = "https://flexible-hermit-allegedly.ngrok-free.app/server/api.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_password) // Crear este layout

        initViews()
        getIntentData()
        setupClickListeners()
    }

    private fun initViews() {
        etNuevaPassword = findViewById(R.id.etNuevaPassword)
        etConfirmarPassword = findViewById(R.id.etConfirmarPassword)
        btnCambiarPassword = findViewById(R.id.btnCambiarPassword)
        btnCancelar = findViewById(R.id.btnCancelar)
    }

    private fun getIntentData() {
        userId = intent.getIntExtra("user_id", -1)
        resetToken = intent.getStringExtra("reset_token") ?: ""
    }

    private fun setupClickListeners() {
        btnCambiarPassword.setOnClickListener {
            val nuevaPassword = etNuevaPassword.text.toString().trim()
            val confirmarPassword = etConfirmarPassword.text.toString().trim()

            if (validatePasswords(nuevaPassword, confirmarPassword)) {
                cambiarPassword(nuevaPassword)
            }
        }

        btnCancelar.setOnClickListener {
            finish()
        }
    }

    private fun validatePasswords(nueva: String, confirmar: String): Boolean {
        return when {
            nueva.isEmpty() -> {
                etNuevaPassword.error = "Ingresa la nueva contraseña"
                false
            }
            nueva.length < 6 -> {
                etNuevaPassword.error = "La contraseña debe tener al menos 6 caracteres"
                false
            }
            confirmar.isEmpty() -> {
                etConfirmarPassword.error = "Confirma la contraseña"
                false
            }
            nueva != confirmar -> {
                etConfirmarPassword.error = "Las contraseñas no coinciden"
                false
            }
            else -> true
        }
    }

    private fun cambiarPassword(nuevaPassword: String) {
        btnCambiarPassword.isEnabled = false
        btnCambiarPassword.text = "Cambiando..."

        val requestData = JSONObject().apply {
            //put("action", "cambiar_password")
            put("user_id", userId)
            put("reset_token", resetToken)
            put("nueva_password", nuevaPassword)
        }

        val request = JsonObjectRequest(
            Request.Method.POST,
            apiUrl+"?action=cambiar_password",
            requestData,
            { response ->
                enableButton()
                try {
                    if (response.getBoolean("success")) {
                        Toast.makeText(this, "Contraseña cambiada exitosamente", Toast.LENGTH_LONG).show()

                        // Redirigir al login
                        val intent = Intent(this, LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()

                    } else {
                        Toast.makeText(this, response.getString("message"), Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al procesar la respuesta", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                enableButton()
                Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        )

        Volley.newRequestQueue(this).add(request)
    }

    private fun enableButton() {
        btnCambiarPassword.isEnabled = true
        btnCambiarPassword.text = "Cambiar Contraseña"
    }
}