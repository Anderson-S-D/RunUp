package com.example.runup.domain.model

sealed interface AppError {
    data object NoConnection : AppError
    data object Timeout : AppError
    data object InvalidCredentials : AppError
    data object EmailAlreadyInUse : AppError
    data object TooManyAttempts : AppError
    data object SessionExpired : AppError
    data object PermissionDenied : AppError
    data object NotFound : AppError
    data object InvalidData : AppError
    data object InvalidTrainingDates : AppError
    data class Validation(val fields: Map<FormField, FieldError>) : AppError
    data class Server(val code: Int, val message: String?) : AppError
    data class Unknown(val message: String?) : AppError
}
