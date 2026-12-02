package com.example.runup.data.repository

import com.example.runup.data.remote.FirebaseCall
import com.example.runup.data.remote.dto.UserProfileDto
import com.example.runup.domain.model.AppError
import com.example.runup.domain.model.DataResult
import com.example.runup.domain.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class ProfileRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    suspend fun getProfile(): DataResult<UserProfile> {
        val userId = auth.currentUser?.uid ?: return DataResult.Failure(AppError.SessionExpired)
        return when (val result = FirebaseCall.execute { userDocument(userId).get().await() }) {
            is DataResult.Failure -> result
            is DataResult.Success -> parse(result.data, userId)
        }
    }

    suspend fun createProfile(profile: UserProfile): DataResult<Unit> = FirebaseCall.execute {
        val data = UserProfileDto.fromDomain(profile).toMap() +
            (UserProfileDto.FIELD_CREATED_AT to FieldValue.serverTimestamp())
        userDocument(profile.id).set(data).await()
        Unit
    }

    suspend fun updateSettings(
        weightKg: Double,
        activeRecoveryEnabled: Boolean
    ): DataResult<Unit> {
        val userId = auth.currentUser?.uid ?: return DataResult.Failure(AppError.SessionExpired)
        return FirebaseCall.execute {
            val data = mapOf(
                UserProfileDto.FIELD_WEIGHT_KG to weightKg,
                UserProfileDto.FIELD_ACTIVE_RECOVERY to activeRecoveryEnabled
            )
            userDocument(userId).set(data, SetOptions.merge()).await()
            Unit
        }
    }

    private fun parse(snapshot: DocumentSnapshot, userId: String): DataResult<UserProfile> {
        if (!snapshot.exists()) return DataResult.Failure(AppError.NotFound)
        val dto = UserProfileDto.fromSnapshot(snapshot)
            ?: return DataResult.Failure(AppError.InvalidData)
        return DataResult.Success(dto.toDomain(userId))
    }

    private fun userDocument(userId: String): DocumentReference =
        firestore.collection(USERS_COLLECTION).document(userId)

    companion object {
        const val USERS_COLLECTION = "users"
    }
}
