package com.example.runup.ui.theme.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.runup.R
import com.example.runup.RunUpApplication
import com.example.runup.data.repository.AuthRepository
import com.example.runup.data.repository.ProfileRepository
import com.example.runup.domain.model.AppError
import com.example.runup.domain.model.DataResult
import com.example.runup.domain.model.FormField
import com.example.runup.domain.model.UserProfile
import com.example.runup.ui.theme.ui.common.ErrorMessages
import com.example.runup.ui.theme.ui.common.FormValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.floor

data class ProfileUiState(
    val isLoading: Boolean = true,
    val isLoaded: Boolean = false,
    val name: String = "",
    val initial: String = "",
    val levelLabel: String? = null,
    val weightText: String = "",
    val weightError: Int? = null,
    val activeRecoveryEnabled: Boolean = false,
    val isSaving: Boolean = false,
    val message: Int? = null,
    val isErrorMessage: Boolean = false,
    val isLoggedOut: Boolean = false
)

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val validator: FormValidator
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, message = null, isErrorMessage = false) }
        viewModelScope.launch {
            when (val result = profileRepository.getProfile()) {
                is DataResult.Success -> showProfile(result.data)
                is DataResult.Failure -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = ErrorMessages.forError(result.error),
                        isErrorMessage = true
                    )
                }
            }
        }
    }

    fun onWeightChange(weightText: String) {
        _uiState.update { it.copy(weightText = weightText, weightError = null, message = null) }
    }

    fun onActiveRecoveryChange(enabled: Boolean) {
        _uiState.update { it.copy(activeRecoveryEnabled = enabled, message = null) }
    }

    fun save() {
        val current = _uiState.value
        if (current.isSaving || !current.isLoaded) return
        validator.validateWeight(current.weightText)?.let { error ->
            _uiState.update { it.copy(weightError = ErrorMessages.forField(FormField.WEIGHT, error)) }
            return
        }
        val weightKg = validator.parseWeight(current.weightText) ?: return
        _uiState.update { it.copy(isSaving = true, message = null) }
        viewModelScope.launch {
            val result = profileRepository.updateSettings(weightKg, current.activeRecoveryEnabled)
            _uiState.update {
                when {
                    result is DataResult.Success ->
                        it.copy(isSaving = false, message = R.string.profile_saved, isErrorMessage = false)
                    result is DataResult.Failure && result.error == AppError.Timeout ->
                        it.copy(isSaving = false, message = R.string.profile_saved_offline, isErrorMessage = false)
                    result is DataResult.Failure ->
                        it.copy(isSaving = false, message = ErrorMessages.forError(result.error), isErrorMessage = true)
                    else -> it.copy(isSaving = false)
                }
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.update { it.copy(isLoggedOut = true) }
    }

    private fun showProfile(profile: UserProfile) {
        _uiState.update {
            it.copy(
                isLoading = false,
                isLoaded = true,
                name = profile.name,
                initial = profile.name.trim().firstOrNull()?.uppercaseChar()?.toString().orEmpty(),
                weightText = formatWeight(profile.weightKg),
                activeRecoveryEnabled = profile.activeRecoveryEnabled
            )
        }
    }

    private fun formatWeight(weightKg: Double): String =
        if (weightKg == floor(weightKg)) weightKg.toLong().toString() else weightKg.toString()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as RunUpApplication).container
                ProfileViewModel(
                    container.authRepository,
                    container.profileRepository,
                    container.formValidator
                )
            }
        }
    }
}
