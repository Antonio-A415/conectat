package com.example.reto10

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.button.MaterialButton
import org.json.JSONObject

class OtpActivity : AppCompatActivity() {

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
    private var tipo: String = "correo"
    private val apiUrl = "https://flexible-hermit-allegedly.ngrok-free.app/server/api.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp)

        initViews()
        getIntentData()
        setupClickListeners()

        Log.d("OTP_ACTIVITY", "Iniciado con userId: $userId, tipo: $tipo")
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
        tipo = intent.getStringExtra("tipo") ?: "correo"

        if (userId == -1) {
            Log.e("OTP_ACTIVITY", "No se recibió user_id válido")
            Toast.makeText(this, "Error: No se pudo obtener información del usuario", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun setupClickListeners() {
        btnValidar.setOnClickListener {
            val codigo = getCodigoOtp()
            if (codigo.length == 6) {
                verificarCodigo(userId, codigo, tipo)
            } else {
                Toast.makeText(this, "Ingrese el código completo de 6 dígitos", Toast.LENGTH_SHORT).show()
            }
        }

        btnReenviar.setOnClickListener {
            reenviarCodigo(userId, tipo)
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

    private fun verificarCodigo(userId: Int, codigo: String, tipo: String) {
        btnValidar.isEnabled = false
        btnValidar.text = "Verificando..."

        val requestData = JSONObject().apply {
            put("user_id", userId)
            put("codigo", codigo)
            put("tipo", tipo)
        }

        Log.d("OTP_VERIFY", "Enviando datos: $requestData")

        val request = object : JsonObjectRequest(
            Request.Method.POST,
            apiUrl+"?action=verificar_codigo",
            requestData,
            { response ->
                enableValidateButton()
                Log.d("OTP_VERIFY", "Respuesta: $response")
                handleVerifyResponse(response)
            },
            { error ->
                enableValidateButton()
                Log.e("OTP_VERIFY", "Error: ${error.message}")
                Log.e("OTP_VERIFY", "Network Response: ${error.networkResponse?.statusCode}")

                try {
                    val body = String(error.networkResponse?.data ?: ByteArray(0))
                    Log.e("OTP_VERIFY", "Error body: $body")

                    if (body.isNotEmpty()) {
                        val jsonResponse = JSONObject(body)
                        val message = jsonResponse.optString("message", "Error desconocido")
                        Toast.makeText(this@OtpActivity, message, Toast.LENGTH_LONG).show()
                    } else {
                        val message = when (error.networkResponse?.statusCode) {
                            400 -> "Código inválido o expirado"
                            404 -> "Usuario no encontrado"
                            429 -> "Demasiados intentos. Espera un momento"
                            else -> "Error de conexión (${error.networkResponse?.statusCode})"
                        }
                        Toast.makeText(this@OtpActivity, message, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@OtpActivity, "Error de conexión. Intenta de nuevo", Toast.LENGTH_LONG).show()
                }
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

    private fun handleVerifyResponse(response: JSONObject) {
        try {
            if (response.getBoolean("success")) {
                Toast.makeText(this, "Verificación exitosa", Toast.LENGTH_SHORT).show()

                val data = response.getJSONObject("data")
                val token = data.optString("token", "")
                val nickname = data.optString("nickname", "")
                val nombreUser = data.optString("nombre_user", "")
                val userIdFromResponse = data.optInt("user_id", userId)

                // Mostrar diálogo preguntando si quiere guardar la sesión
                val builder = androidx.appcompat.app.AlertDialog.Builder(this)
                builder.setTitle("Aviso, inicie sesión")
                builder.setMessage("De esta guardaremos su sesión activa :)")

                builder.setPositiveButton("Vale") { dialog, _ ->
                    // ✅ GUARDAR SESIÓN COMPLETA CON RECORDARME = TRUE
                    saveCompleteSession(token, nickname, nombreUser, userIdFromResponse, true)
                    dialog.dismiss()
                    //navigateToHome(nickname, nombreUser)
                    val intent = Intent(this, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                }

                /*
                builder.setNegativeButton("No, solo esta vez") { dialog, _ ->
                    // ✅ GUARDAR SESIÓN TEMPORAL SIN RECORDARME
                    saveCompleteSession(token, nickname, nombreUser, userIdFromResponse, false)
                    dialog.dismiss()
                    navigateToHome(nickname, nombreUser)
                }
                */

                builder.setCancelable(false)
                builder.show()

            } else {
                val message = response.getString("message")
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error al procesar respuesta", Toast.LENGTH_LONG).show()
        }
    }

    // ✅ FUNCIÓN MEJORADA PARA GUARDAR SESIÓN COMPLETA
    private fun saveCompleteSession(
        token: String,
        nickname: String,
        nombreUser: String,
        userId: Int,
        recordarme: Boolean
    ) {
        try {
            val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
            val editor = prefs.edit()

            // Guardar todos los datos de sesión
            editor.putString("auth_token", token)
            editor.putString("nickname", nickname)
            editor.putString("nombre_user", nombreUser)
            editor.putInt("user_id", userId)
            editor.putBoolean("recordarme", recordarme)
            editor.putBoolean("is_verified", true)  // Usuario ya verificado

            // Usar commit() para asegurar que se guarde inmediatamente
            val saved = editor.commit()

            if (saved) {
                Log.d("SESSION_OTP", "✅ Sesión guardada exitosamente desde OTP")
                Log.d("SESSION_OTP", "Token: $token")
                Log.d("SESSION_OTP", "Nickname: $nickname")
                Log.d("SESSION_OTP", "User ID: $userId")
                Log.d("SESSION_OTP", "Recordarme: $recordarme")
                Log.d("SESSION_OTP", "Verificado: true")

                // Verificar que se guardó correctamente
                verificarSesionGuardada()
            } else {
                Log.e("SESSION_OTP", "❌ Error al guardar la sesión desde OTP")
                Toast.makeText(this, "Advertencia: No se pudo guardar la sesión", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e("SESSION_OTP", "❌ Excepción al guardar sesión desde OTP: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Error al guardar sesión", Toast.LENGTH_SHORT).show()
        }
    }

    // ✅ FUNCIÓN PARA VERIFICAR QUE LA SESIÓN SE GUARDÓ CORRECTAMENTE
    private fun verificarSesionGuardada() {
        try {
            val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
            val nickname = prefs.getString("nickname", "")
            val userId = prefs.getInt("user_id", 0)
            val recordarme = prefs.getBoolean("recordarme", false)
            val isVerified = prefs.getBoolean("is_verified", false)
            val token = prefs.getString("auth_token", "")

            Log.d("SESSION_VERIFY", "=== VERIFICACIÓN POST-GUARDADO ===")
            Log.d("SESSION_VERIFY", "Nickname guardado: '$nickname'")
            Log.d("SESSION_VERIFY", "User ID guardado: $userId")
            Log.d("SESSION_VERIFY", "Recordarme guardado: $recordarme")
            Log.d("SESSION_VERIFY", "Verificado guardado: $isVerified")
            Log.d("SESSION_VERIFY", "Token guardado: '$token'")
        } catch (e: Exception) {
            Log.e("SESSION_VERIFY", "Error al verificar sesión guardada: ${e.message}")
        }
    }

    // ✅ FUNCIÓN MEJORADA PARA NAVEGAR A HOME
    private fun navigateToHome(nickname: String, nombreUser: String) {
        val intent = Intent(this, HomeActivity::class.java)
        intent.putExtra("nickname", nickname)
        intent.putExtra("nombre_user", nombreUser)
        intent.putExtra("user_id", userId)

        // Limpiar el stack de actividades para evitar regresar a OTP
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)

        startActivity(intent)
        finish()
    }

    private fun enableValidateButton() {
        btnValidar.isEnabled = true
        btnValidar.text = "Validar código"
    }

    private fun reenviarCodigo(userId: Int, tipo: String) {
        btnReenviar.isEnabled = false
        btnReenviar.text = "Reenviando..."

        val requestData = JSONObject().apply {
            put("user_id", userId)
            put("tipo", tipo)
        }

        Log.d("OTP_RESEND", "Enviando datos: $requestData")

        val request = object : JsonObjectRequest(
            Request.Method.POST,
            apiUrl+"?action=reenviar_codigo",
            requestData,
            { response ->
                enableResendButton()
                Log.d("OTP_RESEND", "Respuesta: $response")

                try {
                    if (response.getBoolean("success")) {
                        Toast.makeText(this, "Código reenviado exitosamente", Toast.LENGTH_SHORT).show()
                        clearOtpFields()
                    } else {
                        val message = response.getString("message")
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al procesar respuesta", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                enableResendButton()
                Log.e("OTP_RESEND", "Error: ${error.message}")
                Log.e("OTP_RESEND", "Network Response: ${error.networkResponse?.statusCode}")

                try {
                    val body = String(error.networkResponse?.data ?: ByteArray(0))
                    Log.e("OTP_RESEND", "Error body: $body")

                    if (body.isNotEmpty()) {
                        val jsonResponse = JSONObject(body)
                        val message = jsonResponse.optString("message", "Error al reenviar código")
                        Toast.makeText(this@OtpActivity, message, Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this@OtpActivity, "Error al reenviar código", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@OtpActivity, "Error al reenviar código", Toast.LENGTH_LONG).show()
                }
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

    private fun enableResendButton() {
        btnReenviar.isEnabled = true
        btnReenviar.text = "Reenviar código"
    }

    private fun clearOtpFields() {
        etOtp1.text.clear()
        etOtp2.text.clear()
        etOtp3.text.clear()
        etOtp4.text.clear()
        etOtp5.text.clear()
        etOtp6.text.clear()
        etOtp1.requestFocus()
    }
}