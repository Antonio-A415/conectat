package com.example.reto10.utils

import android.content.Context
import android.content.SharedPreferences

class Session(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    fun saveSession(
        token: String,
        nickname: String,
        nombreUser: String,
        userId: Int,
        recordarme: Boolean,
        isVerified: Boolean
    ) {
        prefs.edit().apply {
            putString("auth_token", token)
            putString("nickname", nickname)
            putString("nombre_user", nombreUser)
            putInt("user_id", userId)
            putBoolean("recordarme", recordarme)
            putBoolean("is_verified", isVerified)
            apply()
        }
    }

    fun isLoggedIn(): Boolean {
        val token = prefs.getString("auth_token", null)
        val userId = prefs.getInt("user_id", -1)
        val isVerified = prefs.getBoolean("is_verified", false)
        return !token.isNullOrEmpty() && userId > 0 && isVerified
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}
