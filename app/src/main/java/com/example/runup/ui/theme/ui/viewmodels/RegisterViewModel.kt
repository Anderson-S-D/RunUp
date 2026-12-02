package com.example.runup.ui.theme.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.runup.RunUpApplication
import com.example.runup.data.repository.AuthRepository
import com.example.runup.data.repository.ProfileRepository
import com.example.runup.domain.model.AppError
import com.example.runup.domain.model.DataResult
import com.example.runup.domain.model.FieldError
import com.example.runup.domain.model.FormField
import com.example.runup.domain.model.UserProfile
import com.example.runup.domain.model.UserSession
import com.example.runup.ui.theme.ui.common.ErrorMessages
import com.example.runup.ui.theme.ui.common.FormValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val nameError: Int? = null,
    val emailError: Int? = null,
    val passwordError: Int? = null,
    val errorMessage: Int? = null,
    val isLoading: Boolean = false,
    val isRegistered: Boolean = false
)

class RegisterViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val validator: FormValidator
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name, nameError = null, errorMessage = null) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null, errorMessage = null) }
    }

    fun register() {
        val current = _uiState.value
        if (current.isLoading) return
        val errors = buildMap<FormField, FieldError> {
            validator.validateName(current.name)?.let { put(FormField.NAME, it) }
            validator.validateEmail(current.email)?.let { put(FormField.EMAIL, it) }
            validator.validateNewPassword(current.password)?.let { put(FormField.PASSWORD, it) }
        }
        if (errors.isNotEmpty()) {
            showFieldErrors(errors)
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val registration = authRepository.register(current.email.trim(), current.password)
            when (registration) {
                is DataResult.Failure -> showFailure(registration.error)
                is DataResult.Success -> createProfile(current.name.trim(), registration.data)
            }
        }
    }

    private suspend fun createProfile(name: String, session: UserSession) {
        val profile = UserProfile(
            id = session.userId,
            name = name,
            email = session.email,
            weightKg = UserProfile.DEFAULT_WEIGHT_KG,
            activeRecoveryEnabled = false
        )
        val result = profileRepository.createProfile(profile)
        if (result is DataResult.Failure && result.error != AppError.Timeout) {
            authRepository.deleteCurrentUser()
            authRepository.logout()
            showFailure(result.error)
            return
        }
        _uiState.update { it.copy(isLoading = false, isRegistered = true) }
    }

    private fun showFailure(error: AppError) {
        if (error is AppError.Validation) {
            _uiState.update { it.copy(isLoading = false) }
            showFieldErrors(error.fields)
            return
        }
        _uiState.update { it.copy(isLoading = false, errorMessage = ErrorMessages.forError(error)) }
    }

    private fun showFieldErrors(errors: Map<FormField, FieldError>) {
        _uiState.update {
            it.copy(
                nameError = errors[FormField.NAME]?.let { error -> ErrorMessages.forField(FormField.NAME, error) },
                emailError = errors[FormField.EMAIL]?.let { error -> ErrorMessages.forField(FormField.EMAIL, error) },
                passwordError = errors[FormField.PASSWORD]?.let { error -> ErrorMessages.forField(FormField.PASSWORD, error) }
            )
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as RunUpApplication).container
                RegisterViewModel(
                    container.authRepository,
                    container.profileRepository,
                    container.formValidator
                )
            }
        }
    }
}
