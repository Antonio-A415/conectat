package com.example.reto10

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import org.json.JSONObject

class RecoverPasswordActivity : AppCompatActivity() {

    private lateinit var etEmailRecuperar: TextInputEditText
    private lateinit var btnEnviarCodigo: MaterialButton
    private lateinit var btnCancelar: MaterialButton
    private val apiUrl = "https://flexible-hermit-allegedly.ngrok-free.app/server/api.php?action=reset_password"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recuperar_password)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        etEmailRecuperar = findViewById(R.id.etEmailTelefono) // Cambiar el ID aquí
        btnEnviarCodigo = findViewById(R.id.btnEnviarCodigo)
        btnCancelar = findViewById(R.id.btnCancelar)
    }

    private fun setupClickListeners() {
        btnEnviarCodigo.setOnClickListener {
            val email = etEmailRecuperar.text.toString().trim()

            if (validateEmail(email)) {
                enviarCodigoRecuperacion(email)
            }
        }

        btnCancelar.setOnClickListener {
            finish()
        }
    }

    private fun validateEmail(email: String): Boolean {
        return when {
            email.isEmpty() -> {
                etEmailRecuperar.error = "Ingresa tu correo electrónico"
                false
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                etEmailRecuperar.error = "Formato de correo inválido"
                false
            }
            else -> true
        }
    }

    private fun enviarCodigoRecuperacion(email: String) {
        btnEnviarCodigo.isEnabled = false
        btnEnviarCodigo.text = "Enviando..."

        val requestData = JSONObject().apply {
            //put("action", "reset_password")
            put("correo", email)
        }

        val request = object : JsonObjectRequest(
            Request.Method.POST,
            apiUrl,
            requestData,
            { response ->
                enableButton()
                try {
                    if (response.getBoolean("success")) {
                        val data = response.getJSONObject("data")
                        val userId = data.getInt("user_id")

                        Toast.makeText(this, "Código enviado a tu correo", Toast.LENGTH_LONG).show()

                        val intent = Intent(this, OtpActivity2::class.java)
                        intent.putExtra("user_id", userId)
                        intent.putExtra("email", email)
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
                val message = when (error.networkResponse?.statusCode) {
                    404 -> "No se encontró una cuenta con este correo"
                    else -> "Error de conexión. Intenta de nuevo"
                }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                headers["Content-Type"] = "application/json"
                return headers
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun enableButton() {
        btnEnviarCodigo.isEnabled = true
        btnEnviarCodigo.text = "Enviar Código"
    }
}