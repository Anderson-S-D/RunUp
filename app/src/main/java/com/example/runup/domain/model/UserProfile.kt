package com.example.runup.domain.model

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val weightKg: Double,
    val activeRecoveryEnabled: Boolean
) {
    companion object {
        const val DEFAULT_WEIGHT_KG = 70.0
    }
}
