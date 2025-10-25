package com.example.reto10

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.button.MaterialButton
import org.json.JSONObject

class HomeActivity : AppCompatActivity() {

    private lateinit var tvBienvenida: TextView
    private lateinit var tvUserInfo: TextView
    private lateinit var btnLogout: MaterialButton
    private val apiUrl = "https://flexible-hermit-allegedly.ngrok-free.app/server/api.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        tvBienvenida = findViewById(R.id.tvBienvenida)
        tvUserInfo = findViewById(R.id.tvUserInfo)
        btnLogout = findViewById(R.id.btnLogout)

        loadUserData()
        //loadSession()

        btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun loadSession() {
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        val nickname = prefs.getString("nickname", null)
        val nombreUser = prefs.getString("nombre_user", null)
        val userId = prefs.getInt("user_id", -1)
        val isVerified = prefs.getBoolean("is_verified", false)

        if (nickname.isNullOrEmpty() || userId <= 0 || !isVerified) {
            // No hay sesión válida, redirigir al login
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }

        // Mostrar datos en pantalla
        tvBienvenida.text = "¡Hola, $nickname!"
        if (!nombreUser.isNullOrEmpty()) {
            tvUserInfo.text = "Bienvenido de vuelta, $nombreUser"
        }
    }


    private fun loadUserData() {
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        val nickname = prefs.getString("nickname", "Usuario")
        val nombreUser = prefs.getString("nombre_user", "")

        tvBienvenida.text = "¡Hola, $nickname!"
        if (!nombreUser.isNullOrEmpty()) {
            tvUserInfo.text = "Bienvenido de vuelta, $nombreUser"
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Cerrar Sesión")
            .setMessage("¿Deseas cerrar sesión?")
            .setPositiveButton("Sí") { _, _ -> logout() }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun logout() {
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        val token = prefs.getString("auth_token", "")

        if (!token.isNullOrEmpty()) {
            logoutFromServer(token)
        } else {
            //clearSessionAndRedirect()
            cerrarSesion()
        }
    }

    private fun logoutFromServer(token: String) {
        val request = object : StringRequest(
            Request.Method.POST,
            "$apiUrl?action=logout",
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    if (jsonResponse.getBoolean("success")) {
                        Toast.makeText(this, "Sesión cerrada correctamente", Toast.LENGTH_SHORT).show()
                    }
                } catch (_: Exception) {}
                clearSessionAndRedirect()
            },
            { _ -> clearSessionAndRedirect() }
        ) {
            override fun getHeaders(): MutableMap<String, String> {
                return hashMapOf("Authorization" to "Bearer $token")
            }
        }
        Volley.newRequestQueue(this).add(request)
    }

    private fun clearSessionAndRedirect() {
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        prefs.edit().clear().apply()

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    // También puedes agregar esta función para verificar el estado de la sesión en HomeActivity
    private fun verificarSesionEnHome() {
        try {
            val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
            val nickname = prefs.getString("nickname", "")
            val userId = prefs.getInt("user_id", 0)
            val recordarme = prefs.getBoolean("recordarme", false)
            val isVerified = prefs.getBoolean("is_verified", false)

            Log.d("HOME_SESSION", "=== ESTADO DE SESIÓN EN HOME ===")
            Log.d("HOME_SESSION", "Nickname: '$nickname'")
            Log.d("HOME_SESSION", "User ID: $userId")
            Log.d("HOME_SESSION", "Recordarme: $recordarme")
            Log.d("HOME_SESSION", "Verificado: $isVerified")

            // Si no hay datos válidos, redirigir al login
            if (nickname.isNullOrEmpty() || userId <= 0) {
                Log.w("HOME_SESSION", "⚠️ Datos de sesión incompletos, redirigiendo al login")
                Toast.makeText(this, "Sesión expirada", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, LoginActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
                finish()
            }
        } catch (e: Exception) {
            Log.e("HOME_SESSION", "❌ Error al verificar sesión en Home: ${e.message}")
        }
    }

    private fun cerrarSesion() {
        try {
            // Mostrar diálogo de confirmación
            val builder = androidx.appcompat.app.AlertDialog.Builder(this)
            builder.setTitle("Cerrar sesión")
            builder.setMessage("¿Estás seguro de que quieres cerrar la sesión?")

            builder.setPositiveButton("Sí, cerrar") { dialog, _ ->
                // Limpiar SharedPreferences
                val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
                val editor = prefs.edit()
                editor.clear()
                val cleared = editor.commit()

                if (cleared) {
                    Log.d("LOGOUT", "✅ Sesión cerrada exitosamente")
                    Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()

                    // Redirigir al LoginActivity
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                    finish()
                } else {
                    Log.e("LOGOUT", "❌ Error al cerrar sesión")
                    Toast.makeText(this, "Error al cerrar sesión", Toast.LENGTH_SHORT).show()
                }

                dialog.dismiss()
            }

            builder.setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }

            builder.show()

        } catch (e: Exception) {
            Log.e("LOGOUT", "❌ Excepción al cerrar sesión: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Error inesperado al cerrar sesión", Toast.LENGTH_SHORT).show()
        }
    }
}
