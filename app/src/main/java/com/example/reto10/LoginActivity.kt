package com.example.reto10

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.reto10.registroactivity.RegistroActivity
import com.google.android.material.textfield.TextInputEditText
import org.json.JSONException
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmailTelefono: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var chkRecordarme: CheckBox
    private lateinit var btnIniciarSesion: Button
    private lateinit var btnOlvidePassword: Button
    private lateinit var btnCancelar: Button
    private lateinit var tvCrearCuenta: TextView

    private val apiUrl = "https://flexible-hermit-allegedly.ngrok-free.app/server/api.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListeners()

        // ✅ SOLO verificar si hay sesión activa al iniciar
        verificarSesionExistente()
    }

    private fun initViews() {
        etEmailTelefono = findViewById(R.id.etEmailTelefono)
        etPassword = findViewById(R.id.etPassword)
        chkRecordarme = findViewById(R.id.chkRecordarme)
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)
        btnOlvidePassword = findViewById(R.id.btnOlvidePassword)
        btnCancelar = findViewById(R.id.btnCancelar)
        tvCrearCuenta = findViewById(R.id.tvCrearCuenta)
    }

    private fun setupClickListeners() {
        btnIniciarSesion.setOnClickListener {
            val login = etEmailTelefono.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (validateInput(login, password)) {
                loginUsuario(login, password)
            }
        }

        btnCancelar.setOnClickListener { finish() }

        tvCrearCuenta.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        btnOlvidePassword.setOnClickListener {
            startActivity(Intent(this, RecoverPasswordActivity::class.java))
        }
    }

    private fun validateInput(login: String, password: String): Boolean {
        return when {
            login.isEmpty() -> {
                etEmailTelefono.error = "Ingresa tu email o nickname"
                false
            }
            password.isEmpty() -> {
                etPassword.error = "Ingresa tu contraseña"
                false
            }
            password.length < 6 -> {
                etPassword.error = "La contraseña debe tener al menos 6 caracteres"
                false
            }
            else -> true
        }
    }

    // ✅ FUNCIÓN CORREGIDA - Solo verifica sesión existente
    private fun verificarSesionExistente_2() {
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        val recordarme = prefs.getBoolean("recordarme", false)
        val nickname = prefs.getString("nickname", "")
        val userId = prefs.getInt("user_id", 0)
        val token = prefs.getString("auth_token", "")

        Log.d("SESSION_CHECK", "=== VERIFICANDO SESIÓN EN LOGIN ===")
        Log.d("SESSION_CHECK", "Recordarme: $recordarme")
        Log.d("SESSION_CHECK", "Nickname: '$nickname'")
        Log.d("SESSION_CHECK", "User ID: $userId")
        Log.d("SESSION_CHECK", "Token: '$token'")

        if (recordarme && !nickname.isNullOrEmpty() && userId > 0) {
            // ✅ HAY SESIÓN ACTIVA - Ir directo a Home
            Log.d("SESSION", "✅ Sesión activa encontrada, redirigiendo a Home")
            Toast.makeText(this, "Bienvenido de vuelta, $nickname", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, HomeActivity::class.java)
            intent.putExtra("user_id", userId)
            intent.putExtra("nickname", nickname)
            startActivity(intent)
            finish()
        } else {
            // ✅ NO HAY SESIÓN - Quedarse en LoginActivity (no hacer nada)
            Log.d("SESSION", "❌ No hay sesión activa, mostrando pantalla de login")
            Log.d("SESSION", "Razón: recordarme=$recordarme, nickname='$nickname', userId=$userId")

            // No hacer nada, simplemente mostrar la pantalla de login
            // La UI ya está inicializada
        }
    }

    private fun loginUsuario(login: String, password: String) {
        btnIniciarSesion.isEnabled = false
        btnIniciarSesion.text = "Iniciando sesión..."

        val loginData = JSONObject().apply {
            put("login", login)
            put("password", password)
        }

        val request = object : JsonObjectRequest(
            Request.Method.POST,
            "$apiUrl?action=login",
            loginData,
            { response ->
                enableLoginButton()
                handleLoginResponse(response)
            },
            { error ->
                enableLoginButton()
                Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_LONG).show()
                Log.e("LOGIN_ERROR", "Error: ${error.message}")
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> {
                return hashMapOf("Content-Type" to "application/json")
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun enableLoginButton() {
        btnIniciarSesion.isEnabled = true
        btnIniciarSesion.text = "Iniciar Sesión"
    }

    /*
    private fun handleLoginResponse(response: JSONObject) {
        try {
            if (response.getBoolean("success")) {
                val data = response.getJSONObject("data")
                val token = data.getString("token")
                val nickname = data.getString("nickname")
                val nombreUser = data.getString("nombre_user")
                val userId = data.getInt("user_id")

                // 🔹 Guardar sesión en SharedPreferences
                saveSession(token, nickname, nombreUser, userId, chkRecordarme.isChecked)

                Toast.makeText(this, "¡Bienvenido $nickname!", Toast.LENGTH_SHORT).show()
                navigateToHome()
            } else {
                val message = response.getString("message")
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
        } catch (e: JSONException) {
            e.printStackTrace()
            Toast.makeText(this, "Error al procesar la respuesta", Toast.LENGTH_SHORT).show()
        }
    }

    */

    private fun handleLoginResponse(response: JSONObject) {
        try {
            Log.d("LOGIN_RESPONSE", "Respuesta: $response")

            val success = response.getBoolean("success")
            val message = response.optString("message", "")

            if (success) {
                // Login exitoso
                val data = response.getJSONObject("data")
                val token = data.optString("token", "")
                val nickname = data.getString("nickname")
                val nombreUser = data.getString("nombre_user")
                val userId = data.getInt("user_id")

                // Verificar si el usuario está verificado
                val isVerified = data.optBoolean("is_verified", true) // Por defecto true si no viene el campo
                val verificationType = data.optString("verification_type", "") // "email", "sms", etc.

                Log.d("LOGIN_VERIFY", "Usuario verificado: $isVerified")
                Log.d("LOGIN_VERIFY", "Tipo de verificación: $verificationType")

                if (!isVerified) {
                    // Usuario no verificado - enviar a OTP
                    Log.d("LOGIN_VERIFY", "Usuario no verificado, redirigiendo a OTP")
                    Toast.makeText(this, "Por favor verifica tu cuenta", Toast.LENGTH_SHORT).show()

                    // Guardar sesión parcial (sin marcar como completamente logueado)
                    savePartialSession(token, nickname, nombreUser, userId)

                    // Ir a pantalla de verificación
                    val intent = Intent(this, OtpActivity::class.java)
                    intent.putExtra("user_id", userId.toString())
                    intent.putExtra("nickname", nickname)
                    intent.putExtra("nombre_user", nombreUser)
                    intent.putExtra("tipo", verificationType.ifEmpty { "correo" }) // Default a correo
                    intent.putExtra("from_login", true) // Indicar que viene del login
                    startActivity(intent)
                    finish()
                } else {
                    // Usuario verificado - login completo
                    Log.d("LOGIN_VERIFY", "Usuario verificado, login completo")

                    // Guardar sesión completa
                    saveSession(token, nickname, nombreUser, userId, chkRecordarme.isChecked)

                    Toast.makeText(this, "¡Bienvenido $nickname!", Toast.LENGTH_SHORT).show()
                    navigateToHome()
                }

            } else {
                // Login fallido, pero verificar si necesita verificación
                val data = response.optJSONObject("data")

                if (data != null && data.has("redirect")) {
                    when (data.getString("redirect")) {
                        "otp_activity" -> {
                            // Credenciales correctas pero necesita verificación
                            Log.d("LOGIN_VERIFY", "Credenciales correctas, pero necesita verificación")
                            Toast.makeText(this, message.ifEmpty { "Por favor verifica tu cuenta" }, Toast.LENGTH_SHORT).show()

                            // Guardar sesión parcial
                            savePartialSession(
                                token = data.optString("token", ""),
                                nickname = data.optString("nickname", ""),
                                nombreUser = data.optString("nombre_user", ""),
                                userId = data.optString("user_id", "0").toIntOrNull() ?: 0
                            )

                            val intent = Intent(this, OtpActivity::class.java)
                            intent.putExtra("user_id", data.optString("user_id"))
                            intent.putExtra("nickname", data.optString("nickname"))
                            intent.putExtra("nombre_user", data.optString("nombre_user"))
                            intent.putExtra("tipo", data.optString("verification_type", "correo"))
                            intent.putExtra("from_login", true)
                            startActivity(intent)
                            finish()
                        }
                        "home_activity" -> {
                            // Login directo a Home (usuario ya verificado)
                            saveSession(
                                token = data.optString("token", ""),
                                nickname = data.optString("nickname", ""),
                                nombreUser = data.optString("nombre_user", ""),
                                userId = data.optString("user_id", "0").toIntOrNull() ?: 0,
                                recordarme = chkRecordarme.isChecked
                            )

                            Toast.makeText(this, "¡Bienvenido!", Toast.LENGTH_SHORT).show()
                            navigateToHome()
                        }
                        else -> {
                            // Otros casos de redirección
                            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                        }
                    }
                } else {
                    // Error normal de login (credenciales incorrectas, etc.)
                    Toast.makeText(this, message.ifEmpty { "Credenciales incorrectas" }, Toast.LENGTH_LONG).show()
                }
            }

        } catch (e: JSONException) {
            e.printStackTrace()
            Log.e("LOGIN_ERROR", "Error parsing JSON: ${e.message}")
            Toast.makeText(this, "Error al procesar la respuesta", Toast.LENGTH_SHORT).show()
        }
    }


    private fun saveSession(
        token: String,
        nickname: String,
        nombreUser: String,
        userId: Int,
        recordarme: Boolean
    ) {
        try {
            val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
            val editor = prefs.edit()

            editor.putString("auth_token", token)
            editor.putString("nickname", nickname)
            editor.putString("nombre_user", nombreUser)
            editor.putInt("user_id", userId)
            editor.putBoolean("recordarme", recordarme)

            val saved = editor.commit()

            if (saved) {
                Log.d("SESSION", "✅ Sesión guardada correctamente desde Login")
                Log.d("SESSION", "Token: $token, Nickname: $nickname, User ID: $userId, Recordarme: $recordarme")
            } else {
                Log.e("SESSION", "❌ Error al guardar la sesión desde Login")
            }
        } catch (e: Exception) {
            Log.e("SESSION", "❌ Excepción al guardar sesión: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }

    // ✅ Método para limpiar sesión (usar en logout)
    fun limpiarSesion() {
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        prefs.edit().clear().commit()
        Log.d("SESSION", "✅ Sesión limpiada")
    }

    // Función para guardar sesión parcial (usuario logueado pero no verificado)
    private fun savePartialSession(
        token: String,
        nickname: String,
        nombreUser: String,
        userId: Int
    ) {
        try {
            val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
            val editor = prefs.edit()

            editor.putString("auth_token", token)
            editor.putString("nickname", nickname)
            editor.putString("nombre_user", nombreUser)
            editor.putInt("user_id", userId)
            editor.putBoolean("recordarme", false) // No recordar hasta que esté verificado
            editor.putBoolean("is_verified", false) // Marcar como no verificado

            val saved = editor.commit()

            if (saved) {
                Log.d("SESSION", "✅ Sesión parcial guardada (pendiente verificación)")
                Log.d("SESSION", "Nickname: $nickname, User ID: $userId")
            } else {
                Log.e("SESSION", "❌ Error al guardar sesión parcial")
            }
        } catch (e: Exception) {
            Log.e("SESSION", "❌ Excepción al guardar sesión parcial: ${e.message}")
            e.printStackTrace()
        }
    }

    // Función para actualizar la sesión después de verificar OTP
    fun completeVerification() {
        try {
            val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
            val editor = prefs.edit()

            editor.putBoolean("is_verified", true) // Marcar como verificado
            editor.putBoolean("recordarme", true) // Ahora sí recordar

            val saved = editor.commit()

            if (saved) {
                Log.d("SESSION", "✅ Verificación completada, sesión actualizada")
            }
        } catch (e: Exception) {
            Log.e("SESSION", "❌ Error al completar verificación: ${e.message}")
        }
    }

    // Actualizar la función de verificación de sesión existente
    private fun verificarSesionExistente_3() {
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        val recordarme = prefs.getBoolean("recordarme", false)
        val nickname = prefs.getString("nickname", "")
        val userId = prefs.getInt("user_id", 0)
        val token = prefs.getString("auth_token", "")
        val isVerified = prefs.getBoolean("is_verified", true) // Por defecto true para sesiones antiguas

        Log.d("SESSION_CHECK", "=== VERIFICANDO SESIÓN EN LOGIN ===")
        Log.d("SESSION_CHECK", "Recordarme: $recordarme")
        Log.d("SESSION_CHECK", "Nickname: '$nickname'")
        Log.d("SESSION_CHECK", "User ID: $userId")
        Log.d("SESSION_CHECK", "Token: '$token'")
        Log.d("SESSION_CHECK", "Verificado: $isVerified")

        if (recordarme && !nickname.isNullOrEmpty() && userId > 0 && isVerified) {
            // Sesión completa y verificada - Ir directo a Home
            Log.d("SESSION", "✅ Sesión activa y verificada encontrada, redirigiendo a Home")
            Toast.makeText(this, "Bienvenido de vuelta, $nickname", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, HomeActivity::class.java)
            intent.putExtra("user_id", userId)
            intent.putExtra("nickname", nickname)
            startActivity(intent)
            finish()
        } else if (!nickname.isNullOrEmpty() && userId > 0 && !isVerified) {
            // Usuario logueado pero no verificado - Ir a OTP
            Log.d("SESSION", "⚠️ Usuario logueado pero no verificado, redirigiendo a OTP")

            val intent = Intent(this, OtpActivity::class.java)
            intent.putExtra("user_id", userId.toString())
            intent.putExtra("nickname", nickname)
            intent.putExtra("from_login", true)
            startActivity(intent)
            finish()
        } else {
            // No hay sesión válida - Quedarse en LoginActivity
            Log.d("SESSION", "❌ No hay sesión válida, mostrando pantalla de login")
            Log.d("SESSION", "Razón: recordarme=$recordarme, nickname='$nickname', userId=$userId, verified=$isVerified")
        }
    }

    private fun verificarSesionExistente() {
        try {
            val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
            val recordarme = prefs.getBoolean("recordarme", false)
            val nickname = prefs.getString("nickname", "")
            val userId = prefs.getInt("user_id", 0)
            val token = prefs.getString("auth_token", "")
            val isVerified = prefs.getBoolean("is_verified", true) // Por defecto true para sesiones antiguas

            Log.d("SESSION_CHECK", "=== VERIFICANDO SESIÓN EN LOGIN ===")
            Log.d("SESSION_CHECK", "Recordarme: $recordarme")
            Log.d("SESSION_CHECK", "Nickname: '$nickname'")
            Log.d("SESSION_CHECK", "User ID: $userId")
            Log.d("SESSION_CHECK", "Token: '$token'")
            Log.d("SESSION_CHECK", "Verificado: $isVerified")

            // ✅ CONDICIÓN CORREGIDA: Verificar que TODOS los datos estén presentes
            val sesionCompleta = recordarme &&
                    !nickname.isNullOrEmpty() &&
                    userId > 0 &&
                    isVerified &&
                    !token.isNullOrEmpty()

            if (sesionCompleta) {
                // ✅ SESIÓN COMPLETA Y VÁLIDA - Ir directo a Home
                Log.d("SESSION", "✅ Sesión completa encontrada, redirigiendo a Home")
                Toast.makeText(this, "Bienvenido de vuelta, $nickname", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, HomeActivity::class.java)
                intent.putExtra("user_id", userId)
                intent.putExtra("nickname", nickname)
                intent.putExtra("nombre_user", prefs.getString("nombre_user", ""))

                // Limpiar el stack para evitar regresar al login
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)

                startActivity(intent)
                finish()
            } else if (!nickname.isNullOrEmpty() && userId > 0 && !isVerified) {
                // ✅ USUARIO LOGUEADO PERO NO VERIFICADO - Ir a OTP
                Log.d("SESSION", "⚠️ Usuario logueado pero no verificado, redirigiendo a OTP")

                val intent = Intent(this, OtpActivity::class.java)
                intent.putExtra("user_id", userId)
                intent.putExtra("nickname", nickname)
                intent.putExtra("nombre_user", prefs.getString("nombre_user", ""))
                intent.putExtra("tipo", "correo")
                intent.putExtra("from_login", true)

                startActivity(intent)
                finish()
            } else {
                // ✅ NO HAY SESIÓN VÁLIDA O ESTÁ INCOMPLETA - Quedarse en Login
                Log.d("SESSION", "❌ No hay sesión válida, mostrando pantalla de login")
                Log.d("SESSION", "Razón: recordarme=$recordarme, nickname='$nickname', userId=$userId, verified=$isVerified, token='${token?.take(10)}...'")

                // Si había datos incompletos, limpiarlos para evitar confusión
                if (userId > 0 && (!recordarme || nickname.isNullOrEmpty() || !isVerified)) {
                    Log.d("SESSION", "🧹 Limpiando sesión incompleta")
                    limpiarSesion()
                }
            }
        } catch (e: Exception) {
            Log.e("SESSION_CHECK", "❌ Error al verificar sesión: ${e.message}")
            e.printStackTrace()
            // En caso de error, limpiar sesión para evitar bucles
            limpiarSesion()
        }

        fun limpiarSesion() {
            try {
                val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
                val editor = prefs.edit()
                editor.clear()
                val cleared = editor.commit() // Usar commit para asegurar que se borre inmediatamente

                if (cleared) {
                    Log.d("SESSION", "✅ Sesión limpiada exitosamente")
                } else {
                    Log.e("SESSION", "❌ Error al limpiar sesión")
                }
            } catch (e: Exception) {
                Log.e("SESSION", "❌ Excepción al limpiar sesión: ${e.message}")
            }
        }
    }
}