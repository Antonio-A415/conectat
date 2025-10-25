package com.example.reto10.utils

object Constants {

    // URLs
    const val BASE_URL = "https://flexible-hermit-allegedly.ngrok-free.app/server/api.php"

    // Actions
    const val ACTION_LOGIN = "login"
    const val ACTION_REGISTRO = "registro"
    const val ACTION_VERIFICAR_CODIGO = "verificar_codigo"
    const val ACTION_REENVIAR_CODIGO = "reenviar_codigo"
    const val ACTION_VERIFICAR_SESION = "verificar_sesion"
    const val ACTION_LOGOUT = "logout"
    const val ACTION_RESET_PASSWORD = "reset_password"
    const val ACTION_VERIFICAR_CODIGO_RESET = "verificar_codigo_reset"
    const val ACTION_CAMBIAR_PASSWORD = "cambiar_password"

    // Shared Preferences
    const val PREF_USER_SESSION = "user_session"
    const val KEY_AUTH_TOKEN = "auth_token"
    const val KEY_USER_ID = "user_id"
    const val KEY_NICKNAME = "nickname"
    const val KEY_NOMBRE_USER = "nombre_user"
    const val KEY_RECORDARME = "recordarme"

    // Request Codes
    const val REQUEST_CODE_OTP = 1001
    const val REQUEST_CODE_PASSWORD_RESET = 1002

    // Timeouts
    const val NETWORK_TIMEOUT = 30000 // 30 segundos
    const val SESSION_TIMEOUT = 7 * 24 * 60 * 60 * 1000L // 7 días

    // Validation
    const val MIN_PASSWORD_LENGTH = 6
    const val MAX_PASSWORD_LENGTH = 50
    const val MIN_NICKNAME_LENGTH = 3
    const val MAX_NICKNAME_LENGTH = 20
}