package com.example.reto10.utils

import android.util.Patterns
import java.util.regex.Pattern

object ValidationUtils {

    fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isValidPassword(password: String): Boolean {
        // Al menos 6 caracteres, con al menos una letra y un número
        return password.length >= 6 &&
                password.any { it.isLetter() } &&
                password.any { it.isDigit() }
    }

    fun isValidNickname(nickname: String): Boolean {
        // Solo letras, números y guiones bajos, 3-20 caracteres
        val pattern = Pattern.compile("^[a-zA-Z0-9_]{3,20}$")
        return pattern.matcher(nickname).matches()
    }

    fun isValidPhone(phone: String): Boolean {
        // Formato internacional básico
        val cleanPhone = phone.replace(Regex("[^\\d+]"), "")
        return cleanPhone.length in 10..15 && (cleanPhone.startsWith("+") || cleanPhone.length == 10)
    }

    fun formatPhone(phone: String): String {
        val cleanPhone = phone.replace(Regex("[^\\d+]"), "")
        return if (!cleanPhone.startsWith("+") && cleanPhone.length == 10) {
            "+52$cleanPhone" // Agregar código de país México
        } else {
            cleanPhone
        }
    }

    fun getPasswordStrength(password: String): PasswordStrength {
        return when {
            password.length < 6 -> PasswordStrength.WEAK
            password.length >= 8 &&
                    password.any { it.isUpperCase() } &&
                    password.any { it.isLowerCase() } &&
                    password.any { it.isDigit() } &&
                    password.any { !it.isLetterOrDigit() } -> PasswordStrength.STRONG
            password.length >= 6 &&
                    password.any { it.isLetter() } &&
                    password.any { it.isDigit() } -> PasswordStrength.MEDIUM
            else -> PasswordStrength.WEAK
        }
    }

    enum class PasswordStrength {
        WEAK, MEDIUM, STRONG
    }
}