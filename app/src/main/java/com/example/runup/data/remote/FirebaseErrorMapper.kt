package com.example.runup.data.remote

import com.example.runup.domain.model.AppError
import com.example.runup.domain.model.FieldError
import com.example.runup.domain.model.FormField
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException

object FirebaseErrorMapper {
    fun map(throwable: Throwable): AppError = when (throwable) {
        is FirebaseNetworkException -> AppError.NoConnection
        is FirebaseTooManyRequestsException -> AppError.TooManyAttempts
        is FirebaseAuthWeakPasswordException ->
            AppError.Validation(mapOf(FormField.PASSWORD to FieldError.TOO_SHORT))
        is FirebaseAuthUserCollisionException -> AppError.EmailAlreadyInUse
        is FirebaseAuthRecentLoginRequiredException -> AppError.SessionExpired
        is FirebaseAuthInvalidUserException -> AppError.InvalidCredentials
        is FirebaseAuthInvalidCredentialsException -> AppError.InvalidCredentials
        is FirebaseAuthException -> AppError.Unknown(throwable.errorCode)
        is FirebaseFirestoreException -> mapFirestore(throwable)
        else -> AppError.Unknown(throwable.message)
    }

    private fun mapFirestore(exception: FirebaseFirestoreException): AppError =
        when (exception.code) {
            FirebaseFirestoreException.Code.UNAVAILABLE -> AppError.NoConnection
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> AppError.Timeout
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> AppError.PermissionDenied
            FirebaseFirestoreException.Code.UNAUTHENTICATED -> AppError.SessionExpired
            FirebaseFirestoreException.Code.NOT_FOUND -> AppError.NotFound
            FirebaseFirestoreException.Code.INVALID_ARGUMENT -> AppError.InvalidData
            else -> AppError.Server(exception.code.value(), exception.message)
        }
}
