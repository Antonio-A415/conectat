package com.example.reto10

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.button.MaterialButton
import org.json.JSONObject

class OtpActivity2 : AppCompatActivity() {

    private lateinit var etOtp1: EditText
    private lateinit var etOtp2: EditText
    private lateinit var etOtp3: EditText
    private lateinit var etOtp4: EditText
    private lateinit var etOtp5: EditText
    private lateinit var etOtp6: EditText
    private lateinit var btnValidar: MaterialButton
    private lateinit var btnReenviar: MaterialButton
    private lateinit var btnCancelar: MaterialButton

    private var userId: Int = -1
    private var email: String = ""
    private val apiUrl = "https://flexible-hermit-allegedly.ngrok-free.app/server/api.php?action=verificar_codigo_reset"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp2) // Crear un layout similar al OtpActivity

        initViews()
        getIntentData()
        setupClickListeners()
    }

    private fun initViews() {
        etOtp1 = findViewById(R.id.etOtp1)
        etOtp2 = findViewById(R.id.etOtp2)
        etOtp3 = findViewById(R.id.etOtp3)
        etOtp4 = findViewById(R.id.etOtp4)
        etOtp5 = findViewById(R.id.etOtp5)
        etOtp6 = findViewById(R.id.etOtp6)
        btnValidar = findViewById(R.id.btnValidarOtp)
        btnReenviar = findViewById(R.id.btnReenviarOtp)
        btnCancelar = findViewById(R.id.btnCancelarOtp)
    }

    private fun getIntentData() {
        userId = intent.getIntExtra("user_id", -1)
        email = intent.getStringExtra("email") ?: ""
    }

    private fun setupClickListeners() {
        btnValidar.setOnClickListener {
            val codigo = getCodigoOtp()
            if (codigo.length == 6) {
                verificarCodigoRecuperacion(codigo)
            } else {
                Toast.makeText(this, "Ingrese el código completo", Toast.LENGTH_SHORT).show()
            }
        }

        btnReenviar.setOnClickListener {
            reenviarCodigoRecuperacion()
        }

        btnCancelar.setOnClickListener {
            finish()
        }
    }

    private fun getCodigoOtp(): String {
        return etOtp1.text.toString() +
                etOtp2.text.toString() +
                etOtp3.text.toString() +
                etOtp4.text.toString() +
                etOtp5.text.toString() +
                etOtp6.text.toString()
    }

    private fun verificarCodigoRecuperacion(codigo: String) {
        val requestData = JSONObject().apply {
            //put("action", "verificar_codigo_reset")
            put("user_id", userId)
            put("codigo", codigo)
        }

        val request = JsonObjectRequest(
            Request.Method.POST,
            apiUrl,
            requestData,
            { response ->
                try {
                    if (response.getBoolean("success")) {
                        Toast.makeText(this, "Código verificado", Toast.LENGTH_SHORT).show()

                        // Ir a pantalla de nueva contraseña
                        val intent = Intent(this, NewPasswordActivity::class.java)
                        intent.putExtra("user_id", userId)
                        intent.putExtra("reset_token", response.getJSONObject("data").getString("reset_token"))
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
                Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        )

        Volley.newRequestQueue(this).add(request)
    }

    private fun reenviarCodigoRecuperacion() {
        val requestData = JSONObject().apply {
            put("action", "reset_password")
            put("correo", email)
        }

        val request = JsonObjectRequest(
            Request.Method.POST,
            apiUrl,
            requestData,
            { response ->
                try {
                    if (response.getBoolean("success")) {
                        Toast.makeText(this, "Código reenviado", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, response.getString("message"), Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al reenviar", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        )

        Volley.newRequestQueue(this).add(request)
    }
}