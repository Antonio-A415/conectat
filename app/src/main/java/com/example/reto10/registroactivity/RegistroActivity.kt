package com.example.reto10.registroactivity

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.reto10.OtpActivity
import com.example.reto10.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import org.json.JSONException
import org.json.JSONObject
import android.util.Patterns
import com.example.reto10.HomeActivity

class RegistroActivity : AppCompatActivity() {

    private lateinit var etNombre: TextInputEditText
    private lateinit var etNick: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etTelefono: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText
    private lateinit var btnRegistrar: MaterialButton
    private lateinit var btnCancelar: MaterialButton
    private lateinit var progressDialog: ProgressDialog

    private val apiUrl = "https://flexible-hermit-allegedly.ngrok-free.app/server/api.php?action=registro"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        etNombre = findViewById(R.id.etNombreCompleto)
        etNick = findViewById(R.id.etNickName)
        etEmail = findViewById(R.id.etEmail)
        etTelefono = findViewById(R.id.etTelefono)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnRegistrar = findViewById(R.id.btnRegistrar)
        btnCancelar = findViewById(R.id.btnCancelar)

        progressDialog = ProgressDialog(this).apply {
            setMessage("Registrando usuario...")
            setCancelable(false)
        }
    }

    private fun setupClickListeners() {
        btnRegistrar.setOnClickListener {
            registrarUsuario()
        }

        btnCancelar.setOnClickListener {
            finish()
        }
    }

    private fun registrarUsuario() {
        val nombre = etNombre.text.toString().trim()
        val nickname = etNick.text.toString().trim()
        val correo = etEmail.text.toString().trim()
        val telefono = etTelefono.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        // Validaciones
        if (!validateInputs(nombre, nickname, correo, password, confirmPassword)) {
            return
        }

        // JSON de envío
        val userData = JSONObject().apply {
            //put("action", "registro")
            put("nickname", nickname)
            put("nombre_user", nombre)
            put("password", password)
            put("correo", correo)

            if (telefono.isNotEmpty()) put("telefono", telefono)

            put("recordar_usuario", true)
        }

        Log.d("REGISTRO", "Datos a enviar: $userData")

        progressDialog.show()

        val request = object : JsonObjectRequest(
            Request.Method.POST,
            apiUrl,
            userData,
            { response ->
                progressDialog.dismiss()
                handleRegistroResponse(response)
            },
            { error ->
                progressDialog.dismiss()
                handleRegistroError(error)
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

    private fun validateInputs(nombre: String, nickname: String, correo: String,
                               password: String, confirmPassword: String): Boolean {

        if (nombre.isEmpty()) {
            etNombre.error = "El nombre es requerido"
            return false
        }

        if (nickname.isEmpty()) {
            etNick.error = "El nickname es requerido"
            return false
        }

        if (correo.isEmpty()) {
            etEmail.error = "El correo es requerido"
            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etEmail.error = "Formato de correo inválido"
            return false
        }

        if (password.isEmpty()) {
            etPassword.error = "La contraseña es requerida"
            return false
        }

        if (password.length < 6) {
            etPassword.error = "La contraseña debe tener al menos 6 caracteres"
            return false
        }

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.error = "Confirma tu contraseña"
            return false
        }

        if (password != confirmPassword) {
            etConfirmPassword.error = "Las contraseñas no coinciden"
            return false
        }

        return true
    }

    private fun handleRegistroResponse_2(response: JSONObject) {
        try {
            Log.d("REGISTRO_RESPONSE", "Respuesta: $response")

            val success = response.getBoolean("success")
            val message = response.optString("message")

            if (success) {
                // Registro exitoso
                val data = response.getJSONObject("data")

                // Guardar sesión SIEMPRE cuando el registro es exitoso
                saveSession(
                    token = data.optString("token", ""), // Usar token si está disponible
                    nickname = data.optString("nickname"),
                    nombreUser = data.optString("nombre_user"),
                    userId = data.optString("user_id").toIntOrNull() ?: 0,
                    recordarme = true
                )

                // Verificar si necesita OTP o puede ir directo a Home
                val verificationRequired = data.optBoolean("verification_required", false)

                if (verificationRequired) {
                    // Necesita verificación OTP
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, OtpActivity::class.java)
                    intent.putExtra("user_id", data.optString("user_id"))
                    intent.putExtra("nickname", data.optString("nickname"))
                    intent.putExtra("nombre_user", data.optString("nombre_user"))
                    startActivity(intent)
                    finish()
                } else {
                    // Puede ir directo a Home
                    Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    finish()
                }

            } else {
                // Registro fallido, pero verificar si hay redirección
                val data = response.optJSONObject("data")

                if (data != null && data.has("redirect")) {
                    when (data.getString("redirect")) {
                        "otp_activity" -> {
                            // Guardar sesión antes de ir a OTP
                            saveSession(
                                token = data.optString("token", ""),
                                nickname = data.optString("nickname"),
                                nombreUser = data.optString("nombre_user"),
                                userId = data.optString("user_id").toIntOrNull() ?: 0,
                                recordarme = true
                            )

                            val intent = Intent(this, OtpActivity::class.java)
                            intent.putExtra("user_id", data.optString("user_id"))
                            intent.putExtra("nickname", data.optString("nickname"))
                            intent.putExtra("nombre_user", data.optString("nombre_user"))
                            startActivity(intent)
                            finish()
                        }
                        "home_activity" -> {
                            // Guardar sesión antes de ir a Home
                            saveSession(
                                token = data.optString("token", ""),
                                nickname = data.optString("nickname"),
                                nombreUser = data.optString("nombre_user"),
                                userId = data.optString("user_id").toIntOrNull() ?: 0,
                                recordarme = true
                            )

                            val intent = Intent(this, HomeActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                    }
                } else {
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                }
            }

        } catch (e: JSONException) {
            e.printStackTrace()
            Toast.makeText(this, "Error procesando la respuesta", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleRegistroResponse(response: JSONObject) {
        try {
            Log.d("REGISTRO_RESPONSE", "Respuesta: $response")

            val success = response.getBoolean("success")
            val message = response.optString("message")

            if (success) {
                // ✅ REGISTRO EXITOSO - Usuario nuevo creado
                val data = response.getJSONObject("data")
                val verificationRequired = data.optBoolean("verification_required", false)

                // ✅ NO GUARDAR SESIÓN aún para usuarios nuevos
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

                if (verificationRequired) {
                    // Usuario nuevo necesita verificación - ir a OTP
                    val intent = Intent(this, OtpActivity::class.java)


                    //intent.putExtra("user_id", data.optString("user_id"))
                    intent.putExtra("user_id", data.optString("user_id").toIntOrNull() ?: -1)

                    intent.putExtra("nickname", data.optString("nickname"))
                    intent.putExtra("nombre_user", data.optString("nombre_user"))
                    intent.putExtra("tipo", "correo") // Especificar tipo de verificación
                    startActivity(intent)
                    finish()
                } else {
                    // Usuario nuevo pero no necesita verificación (caso raro) - ir a Home
                    saveSession(
                        token = data.optString("token", ""),
                        nickname = data.optString("nickname"),
                        nombreUser = data.optString("nombre_user"),
                        userId = data.optString("user_id").toIntOrNull() ?: 0,
                        recordarme = true
                    )
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    finish()
                }

            } else {
                // ✅ REGISTRO FALLIDO - Verificar redirecciones
                val data = response.optJSONObject("data")

                if (data != null && data.has("redirect")) {
                    when (data.getString("redirect")) {
                        "otp_activity" -> {
                            // Usuario existe pero no está verificado - ir a OTP
                            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                            val intent = Intent(this, OtpActivity::class.java)
                            //intent.putExtra("user_id", data.optString("user_id"))

                            intent.putExtra("user_id", data.optString("user_id").toIntOrNull() ?: -1)

                            intent.putExtra("nickname", data.optString("nickname"))
                            intent.putExtra("nombre_user", data.optString("nombre_user"))
                            intent.putExtra("tipo", "correo")
                            startActivity(intent)
                            finish()
                        }
                        "home_activity" -> {
                            // Usuario existe y está verificado - guardar sesión e ir a Home
                            saveSession(
                                token = data.optString("token", ""),
                                nickname = data.optString("nickname"),
                                nombreUser = data.optString("nombre_user"),
                                userId = data.optString("user_id").toIntOrNull() ?: 0,
                                recordarme = true
                            )
                            Toast.makeText(this, "Bienvenido de nuevo", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this, HomeActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                        "login_activity" -> {
                            // Usuario existe y está verificado - ir a login
                            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                            // Podrías ir a LoginActivity o mostrar un dialogo
                            finish() // Por ahora regresa al activity anterior
                        }
                    }
                } else {
                    // Error normal - mostrar mensaje
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                }
            }

        } catch (e: JSONException) {
            e.printStackTrace()
            Toast.makeText(this, "Error procesando la respuesta", Toast.LENGTH_SHORT).show()
        }
    }
    private fun handleRegistroError(error: com.android.volley.VolleyError) {
        Log.e("REGISTRO_ERROR", "Error: ${error.message}")
        Log.e("REGISTRO_ERROR", "Network Response: ${error.networkResponse?.statusCode}")

        try {
            val body = String(error.networkResponse?.data ?: ByteArray(0))
            Log.e("REGISTRO_ERROR", "Response body: $body")

            if (body.isNotEmpty()) {
                val jsonResponse = JSONObject(body)
                val message = jsonResponse.optString("message", "Error desconocido")

                // ✅ MANEJO MEJORADO para código 409 (usuario existe)
                if (error.networkResponse?.statusCode == 409) {
                    if (jsonResponse.has("data")) {
                        val data = jsonResponse.getJSONObject("data")
                        if (data.has("redirect")) {
                            when (data.getString("redirect")) {
                                "otp_activity" -> {
                                    // Usuario existe pero no verificado - ir a OTP SIN guardar sesión
                                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                                    val intent = Intent(this, OtpActivity::class.java)


                                    //intent.putExtra("user_id", data.optString("user_id"))
                                    intent.putExtra("user_id", data.optString("user_id").toIntOrNull() ?: -1)

                                    intent.putExtra("nickname", data.optString("nickname"))
                                    intent.putExtra("nombre_user", data.optString("nombre_user"))
                                    intent.putExtra("tipo", "correo")
                                    startActivity(intent)
                                    finish()
                                    return
                                }
                                "home_activity" -> {
                                    // Usuario existe y está verificado - guardar sesión
                                    saveSession(
                                        token = data.optString("token", ""),
                                        nickname = data.optString("nickname"),
                                        nombreUser = data.optString("nombre_user"),
                                        userId = data.optString("user_id").toIntOrNull() ?: 0,
                                        recordarme = true
                                    )
                                    Toast.makeText(this, "Bienvenido de nuevo", Toast.LENGTH_SHORT).show()
                                    val intent = Intent(this, HomeActivity::class.java)
                                    startActivity(intent)
                                    finish()
                                    return
                                }
                                "login_activity" -> {
                                    // Usuario existe y está verificado - ir a login
                                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                                    finish()
                                    return
                                }
                            }
                        }
                    }
                }

                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            } else {
                val message = when (error.networkResponse?.statusCode) {
                    400 -> "Datos inválidos"
                    409 -> "El usuario o correo ya están en uso"
                    500 -> "Error del servidor"
                    else -> "Error de conexión: ${error.networkResponse?.statusCode}"
                }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Ha sucedido algo inesperado, vuelva a intentarlo.", Toast.LENGTH_LONG).show()
        }
    }
    private fun handleRegistroError_2(error: com.android.volley.VolleyError) {
        Log.e("REGISTRO_ERROR", "Error: ${error.message}")
        Log.e("REGISTRO_ERROR", "Network Response: ${error.networkResponse?.statusCode}")

        try {
            val body = String(error.networkResponse?.data ?: ByteArray(0))
            Log.e("REGISTRO_ERROR", "Response body: $body")

            if (body.isNotEmpty()) {
                val jsonResponse = JSONObject(body)
                val message = jsonResponse.optString("message", "Error desconocido")

                // Si el código es 409 (conflicto), el usuario ya existe
                if (error.networkResponse?.statusCode == 409) {
                    if (jsonResponse.has("data")) {
                        val data = jsonResponse.getJSONObject("data")
                        if (data.has("redirect")) {
                            when (data.getString("redirect")) {
                                "otp_activity" -> {
                                    // Guardar sesión antes de ir a OTP
                                    saveSession(
                                        token = data.optString("token", ""),
                                        nickname = data.optString("nickname"),
                                        nombreUser = data.optString("nombre_user"),
                                        userId = data.optString("user_id").toIntOrNull() ?: 0,
                                        recordarme = true
                                    )

                                    val intent = Intent(this, OtpActivity::class.java)
                                    intent.putExtra("user_id", data.optString("user_id"))
                                    intent.putExtra("nickname", data.optString("nickname"))
                                    intent.putExtra("nombre_user", data.optString("nombre_user"))
                                    startActivity(intent)
                                    finish()
                                    return
                                }
                                "home_activity" -> {
                                    // Guardar sesión antes de ir a Home
                                    saveSession(
                                        token = data.optString("token", ""),
                                        nickname = data.optString("nickname"),
                                        nombreUser = data.optString("nombre_user"),
                                        userId = data.optString("user_id").toIntOrNull() ?: 0,
                                        recordarme = true
                                    )

                                    val intent = Intent(this, HomeActivity::class.java)
                                    startActivity(intent)
                                    finish()
                                    return
                                }
                            }
                        }
                    }
                }

                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            } else {
                val message = when (error.networkResponse?.statusCode) {
                    400 -> "Datos inválidos"
                    409 -> "El usuario o correo ya están en uso"
                    500 -> "Error del servidor"
                    else -> "Error de conexión: ${error.networkResponse?.statusCode}"
                }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Ha sucedido algo inesperado, vuelva a intentarlo.", Toast.LENGTH_LONG).show()
        }
    }

    // Función mejorada para guardar sesión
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

            // Usar commit() en lugar de apply() para asegurar que se guarde inmediatamente
            val saved = editor.commit()

            if (saved) {
                Log.d("SESSION", "Sesión guardada correctamente")
                Log.d("SESSION", "Token: $token, Nickname: $nickname, User ID: $userId")
            } else {
                Log.e("SESSION", "Error al guardar la sesión")
            }
        } catch (e: Exception) {
            Log.e("SESSION", "Excepción al guardar sesión: ${e.message}")
            e.printStackTrace()
        }
    }

    // Función adicional para verificar si la sesión se guardó
    private fun verificarSesionGuardada() {
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        val nickname = prefs.getString("nickname", "")
        val userId = prefs.getInt("user_id", 0)
        val recordarme = prefs.getBoolean("recordarme", false)

        Log.d("SESSION_CHECK", "Nickname guardado: $nickname")
        Log.d("SESSION_CHECK", "User ID guardado: $userId")
        Log.d("SESSION_CHECK", "Recordarme: $recordarme")
    }

    /*
    private fun handleRegistroResponse(response: JSONObject) {
        try {
            Log.d("REGISTRO_RESPONSE", "Respuesta: $response")

            val success = response.getBoolean("success")

            val message = response.optString("message")


            /*
            if (success) {
                val data = response.getJSONObject("data")
                val userId = data.getInt("user_id")

                val verified = data.optBoolean("verification_required", false)

                Log.e("VERIFICACION ESTAOD",verified.toString())

                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

                if (!verified){
                    val intent = Intent(this, OtpActivity::class.java)
                    intent.putExtra("user_id", userId)
                    intent.putExtra("tipo", "correo")
                    startActivity(intent)
                    finish()
                }else{
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    finish()
                }


            } else {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }

            */
            if (!success) {
                val data = response.optJSONObject("data")

                if (data != null && data.has("redirect")) {
                    when (data.getString("redirect")) {
                        "otp_activity" -> {
                            val intent = Intent(this, OtpActivity::class.java)
                            intent.putExtra("user_id", data.optString("user_id"))
                            intent.putExtra("nickname", data.optString("nickname"))
                            intent.putExtra("nombre_user", data.optString("nombre_user"))
                            startActivity(intent)
                        }
                        "home_activity" -> {

                            saveSession(
                                token = "", // Si no tienes token, deja vacío
                                nickname = data.optString("nickname"),
                                nombreUser = data.optString("nombre_user"),
                                userId = data.optString("user_id").toInt(),
                                recordarme = true
                            )



                            val intent = Intent(this, HomeActivity::class.java)

                            startActivity(intent)

                            finish()
                        }
                    }
                } else {
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show()
                val data = response.getJSONObject("data")
                val intent = Intent(this, OtpActivity::class.java)
                intent.putExtra("user_id", data.optString("user_id"))
                intent.putExtra("nickname", data.optString("nickname"))
                intent.putExtra("nombre_user", data.optString("nombre_user"))
                startActivity(intent)
            }

        } catch (e: JSONException) {
            e.printStackTrace()
            Toast.makeText(this, "Error procesando la respuesta", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleRegistroError(error: com.android.volley.VolleyError) {
        Log.e("REGISTRO_ERROR", "Error: ${error.message}")
        Log.e("REGISTRO_ERROR", "Network Response: ${error.networkResponse?.statusCode}")

        try {
            val body = String(error.networkResponse?.data ?: ByteArray(0))
            Log.e("REGISTRO_ERROR", "Response body: $body")

            if (body.isNotEmpty()) {
                val jsonResponse = JSONObject(body)
                val message = jsonResponse.optString("message", "Error desconocido")

                // Si el código es 409 (conflicto), significa que el usuario ya existe
                // pero podría necesitar verificación
                if (error.networkResponse?.statusCode == 409) {
                    if (jsonResponse.has("data")) {
                        val data = jsonResponse.getJSONObject("data")
                        if (data.has("redirect")) {
                            when (data.getString("redirect")) {
                                "otp_activity" -> {
                                    val intent = Intent(this, OtpActivity::class.java)
                                    intent.putExtra("user_id", data.optString("user_id"))
                                    intent.putExtra("nickname", data.optString("nickname"))
                                    intent.putExtra("nombre_user", data.optString("nombre_user"))
                                    startActivity(intent)
                                    finish()
                                }
                                "home_activity" -> {

                                    saveSession(
                                        token = "", // Si no tienes token, deja vacío
                                        nickname = data.optString("nickname"),
                                        nombreUser = data.optString("nombre_user"),
                                        userId = data.optString("user_id").toInt(),
                                        recordarme = true
                                    )


                                    val intent = Intent(this, HomeActivity::class.java)
                                    intent.putExtra("user_id", data.optString("user_id"))
                                    intent.putExtra("nickname", data.optString("nickname"))
                                    intent.putExtra("nombre_user", data.optString("nombre_user"))
                                    startActivity(intent)
                                    finish()
                                }
                            }
                            return
                        }
                    }
                }


                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            } else {
                val message = when (error.networkResponse?.statusCode) {
                    400 -> "Datos inválidos"
                    409 -> "El usuario o correo ya están en uso"
                    500 -> "Error del servidor"
                    200 -> "Usuario registrdo con éxito."
                    409 -> "Nickname ya en uso"
                    else -> "Error de conexión a internet: Respuesta (${error.networkResponse?.statusCode})"
                }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Ha sucedido algo inesperado, vuelva a intentarlo.", Toast.LENGTH_LONG).show()
            //finish()

        }
    }

    private fun saveSession(
        token: String,
        nickname: String,
        nombreUser: String,
        userId: Int,
        recordarme: Boolean
    ) {
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        prefs.edit()
            .putString("auth_token", token)
            .putString("nickname", nickname)
            .putString("nombre_user", nombreUser)
            .putInt("user_id", userId)
            .putBoolean("recordarme", recordarme)
            .apply()
    }

    */

}