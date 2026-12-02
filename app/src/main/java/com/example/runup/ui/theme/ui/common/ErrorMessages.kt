package com.example.runup.ui.theme.ui.common

import com.example.runup.R
import com.example.runup.domain.model.AppError
import com.example.runup.domain.model.FieldError
import com.example.runup.domain.model.FormField

object ErrorMessages {
    fun forField(field: FormField, error: FieldError): Int = when (error) {
        FieldError.REQUIRED -> R.string.error_required
        FieldError.INVALID_EMAIL -> R.string.error_invalid_email
        FieldError.TOO_SHORT -> when (field) {
            FormField.NAME -> R.string.error_name_too_short
            FormField.PASSWORD -> R.string.error_password_too_short
            else -> R.string.error_value_too_short
        }
        FieldError.TOO_LONG -> when (field) {
            FormField.NAME -> R.string.error_name_too_long
            FormField.EMAIL -> R.string.error_email_too_long
            FormField.PASSWORD -> R.string.error_password_too_long
            else -> R.string.error_value_too_long
        }
        FieldError.INVALID_NUMBER -> R.string.error_invalid_number
        FieldError.OUT_OF_RANGE -> when (field) {
            FormField.WEIGHT -> R.string.error_weight_out_of_range
            else -> R.string.error_value_out_of_range
        }
    }

    fun forError(error: AppError): Int = when (error) {
        AppError.NoConnection -> R.string.error_no_connection
        AppError.Timeout -> R.string.error_timeout
        AppError.InvalidCredentials -> R.string.error_invalid_credentials
        AppError.EmailAlreadyInUse -> R.string.error_email_in_use
        AppError.TooManyAttempts -> R.string.error_too_many_attempts
        AppError.SessionExpired -> R.string.error_session_expired
        AppError.PermissionDenied -> R.string.error_permission_denied
        AppError.NotFound -> R.string.error_not_found
        AppError.InvalidData -> R.string.error_invalid_data
        AppError.InvalidTrainingDates -> R.string.error_invalid_training
        is AppError.Validation -> R.string.error_check_fields
        is AppError.Server -> R.string.error_server
        is AppError.Unknown -> R.string.error_unknown
    }
}
