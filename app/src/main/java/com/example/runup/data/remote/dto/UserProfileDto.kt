package com.example.runup.data.remote.dto

import com.example.runup.domain.model.UserProfile
import com.google.firebase.firestore.DocumentSnapshot

data class UserProfileDto(
    val name: String,
    val email: String,
    val weightKg: Double,
    val activeRecoveryEnabled: Boolean
) {
    fun toMap(): Map<String, Any> = mapOf(
        FIELD_NAME to name,
        FIELD_EMAIL to email,
        FIELD_WEIGHT_KG to weightKg,
        FIELD_ACTIVE_RECOVERY to activeRecoveryEnabled
    )

    fun toDomain(id: String): UserProfile = UserProfile(
        id = id,
        name = name,
        email = email,
        weightKg = weightKg,
        activeRecoveryEnabled = activeRecoveryEnabled
    )

    companion object {
        const val FIELD_NAME = "name"
        const val FIELD_EMAIL = "email"
        const val FIELD_WEIGHT_KG = "weightKg"
        const val FIELD_ACTIVE_RECOVERY = "activeRecoveryEnabled"
        const val FIELD_CREATED_AT = "createdAt"

        fun fromDomain(profile: UserProfile): UserProfileDto = UserProfileDto(
            name = profile.name,
            email = profile.email,
            weightKg = profile.weightKg,
            activeRecoveryEnabled = profile.activeRecoveryEnabled
        )

        fun fromSnapshot(snapshot: DocumentSnapshot): UserProfileDto? {
            val name = snapshot.get(FIELD_NAME) as? String ?: return null
            val email = snapshot.get(FIELD_EMAIL) as? String ?: return null
            val weightKg = (snapshot.get(FIELD_WEIGHT_KG) as? Number)?.toDouble() ?: return null
            val activeRecovery = snapshot.get(FIELD_ACTIVE_RECOVERY) as? Boolean ?: return null
            return UserProfileDto(name, email, weightKg, activeRecovery)
        }
    }
}
