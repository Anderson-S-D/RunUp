package com.example.runup.ui.theme.ui.common

import com.example.runup.domain.model.FieldError

class FormValidator {
    fun validateName(name: String): FieldError? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> FieldError.REQUIRED
            trimmed.length < MIN_NAME_LENGTH -> FieldError.TOO_SHORT
            trimmed.length > MAX_NAME_LENGTH -> FieldError.TOO_LONG
            else -> null
        }
    }

    fun validateEmail(email: String): FieldError? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> FieldError.REQUIRED
            trimmed.length > MAX_EMAIL_LENGTH -> FieldError.TOO_LONG
            !EMAIL_PATTERN.matches(trimmed) -> FieldError.INVALID_EMAIL
            else -> null
        }
    }

    fun validateNewPassword(password: String): FieldError? = when {
        password.isBlank() -> FieldError.REQUIRED
        password.length < MIN_PASSWORD_LENGTH -> FieldError.TOO_SHORT
        password.length > MAX_PASSWORD_LENGTH -> FieldError.TOO_LONG
        else -> null
    }

    fun validateExistingPassword(password: String): FieldError? =
        if (password.isEmpty()) FieldError.REQUIRED else null

    fun validateWeight(weight: String): FieldError? {
        if (weight.isBlank()) return FieldError.REQUIRED
        val weightKg = parseWeight(weight) ?: return FieldError.INVALID_NUMBER
        return if (weightKg in MIN_WEIGHT_KG..MAX_WEIGHT_KG) null else FieldError.OUT_OF_RANGE
    }

    fun parseWeight(weight: String): Double? {
        val trimmed = weight.trim()
        if (!WEIGHT_PATTERN.matches(trimmed)) return null
        return trimmed.replace(',', '.').toDoubleOrNull()
    }

    companion object {
        const val MIN_NAME_LENGTH = 2
        const val MAX_NAME_LENGTH = 60
        const val MAX_EMAIL_LENGTH = 254
        const val MIN_PASSWORD_LENGTH = 6
        const val MAX_PASSWORD_LENGTH = 128
        const val MIN_WEIGHT_KG = 30.0
        const val MAX_WEIGHT_KG = 300.0
        private val EMAIL_PATTERN =
            Regex("[A-Za-z0-9._%+-]+@([A-Za-z0-9]+(-+[A-Za-z0-9]+)*\\.)+[A-Za-z]{2,}")
        private val WEIGHT_PATTERN = Regex("[0-9]+([.,][0-9]+)?")
    }
}
