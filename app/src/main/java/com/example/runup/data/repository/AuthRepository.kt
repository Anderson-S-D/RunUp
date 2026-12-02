package com.example.runup.data.repository

import com.example.runup.data.remote.FirebaseCall
import com.example.runup.domain.model.AppError
import com.example.runup.domain.model.DataResult
import com.example.runup.domain.model.UserSession
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AuthRepository(private val auth: FirebaseAuth) {

    val currentUserId: String?
        get() = auth.currentUser?.uid

    suspend fun register(email: String, password: String): DataResult<UserSession> =
        FirebaseCall.execute { auth.createUserWithEmailAndPassword(email, password).await() }
            .toSession(email)

    suspend fun login(email: String, password: String): DataResult<UserSession> =
        FirebaseCall.execute { auth.signInWithEmailAndPassword(email, password).await() }
            .toSession(email)

    suspend fun deleteCurrentUser(): DataResult<Unit> {
        val user = auth.currentUser ?: return DataResult.Failure(AppError.SessionExpired)
        return FirebaseCall.execute {
            user.delete().await()
            Unit
        }
    }

    fun logout() {
        auth.signOut()
    }

    private fun DataResult<AuthResult>.toSession(email: String): DataResult<UserSession> =
        when (this) {
            is DataResult.Failure -> this
            is DataResult.Success -> {
                val user = data.user
                if (user == null) {
                    DataResult.Failure(AppError.SessionExpired)
                } else {
                    DataResult.Success(UserSession(user.uid, user.email ?: email))
                }
            }
        }
}
