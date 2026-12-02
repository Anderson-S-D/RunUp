package com.example.runup.ui.theme.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.runup.RunUpApplication
import com.example.runup.data.repository.AuthRepository
import com.example.runup.domain.model.DataResult
import com.example.runup.domain.model.FormField
import com.example.runup.ui.theme.ui.common.ErrorMessages
import com.example.runup.ui.theme.ui.common.FormValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: Int? = null,
    val passwordError: Int? = null,
    val errorMessage: Int? = null,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val validator: FormValidator
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null, errorMessage = null) }
    }

    fun login() {
        val current = _uiState.value
        if (current.isLoading) return
        val emailError = validator.validateEmail(current.email)
        val passwordError = validator.validateExistingPassword(current.password)
        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError?.let { error -> ErrorMessages.forField(FormField.EMAIL, error) },
                    passwordError = passwordError?.let { error -> ErrorMessages.forField(FormField.PASSWORD, error) }
                )
            }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = authRepository.login(current.email.trim(), current.password)) {
                is DataResult.Success -> _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
                is DataResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = ErrorMessages.forError(result.error))
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as RunUpApplication).container
                LoginViewModel(container.authRepository, container.formValidator)
            }
        }
    }
}
