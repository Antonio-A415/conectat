package com.example.reto10.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    companion object {
        private const val PREF_NAME = "user_session"
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_NICKNAME = "nickname"
        private const val KEY_NOMBRE_USER = "nombre_user"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_RECORDARME = "recordarme"
        private const val KEY_LOGIN_TIME = "login_time"
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveSession(token: String, nickname: String, nombreUser: String, userId: Int, recordarme: Boolean) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_NICKNAME, nickname)
            .putString(KEY_NOMBRE_USER, nombreUser)
            .putInt(KEY_USER_ID, userId)
            .putBoolean(KEY_RECORDARME, recordarme)
            .putLong(KEY_LOGIN_TIME, System.currentTimeMillis())
            .apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)
    fun getNickname(): String? = prefs.getString(KEY_NICKNAME, null)
    fun getNombreUser(): String? = prefs.getString(KEY_NOMBRE_USER, null)
    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)
    fun getRecordarme(): Boolean = prefs.getBoolean(KEY_RECORDARME, false)

    fun isLoggedIn(): Boolean = !getToken().isNullOrEmpty()

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    fun isSessionValid(): Boolean {
        val loginTime = prefs.getLong(KEY_LOGIN_TIME, 0)
        val currentTime = System.currentTimeMillis()
        val sessionDuration = 7 * 24 * 60 * 60 * 1000L // 7 días en milisegundos

        return (currentTime - loginTime) < sessionDuration
    }
}
