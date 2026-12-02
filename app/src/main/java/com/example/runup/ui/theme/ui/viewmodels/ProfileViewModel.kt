package com.example.runup.ui.theme.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.example.runup.domain.model.AthleteLevel
import com.example.runup.domain.model.FieldError
import com.example.runup.domain.model.ProfileSummary
import com.example.runup.domain.model.UserProfile
import com.example.runup.ui.theme.ui.common.label
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ProfileUiState(
    val name: String,
    val initial: String,
    val levelLabel: String,
    val weightText: String,
    val weightError: FieldError?,
    val activeRecoveryEnabled: Boolean
) {
    companion object {
        fun from(summary: ProfileSummary): ProfileUiState {
            val name = summary.profile.name
            return ProfileUiState(
                name = name,
                initial = name.trim().firstOrNull()?.uppercaseChar()?.toString().orEmpty(),
                levelLabel = summary.level.label(),
                weightText = summary.profile.weightKg.toString(),
                weightError = null,
                activeRecoveryEnabled = summary.profile.activeRecoveryEnabled
            )
        }
    }
}

class ProfileViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState.from(previewProfileSummary()))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun onWeightChange(weightText: String) {
        _uiState.update { current ->
            current.copy(
                weightText = weightText,
                weightError = validateWeight(weightText)
            )
        }
    }

    fun onActiveRecoveryChange(enabled: Boolean) {
        _uiState.update { it.copy(activeRecoveryEnabled = enabled) }
    }
}

private fun validateWeight(weightText: String): FieldError? {
    if (weightText.isBlank()) return FieldError.REQUIRED

    val weight = weightText.toDoubleOrNull() ?: return FieldError.INVALID_NUMBER
    if (weight <= 0.0 || weight > 500.0) return FieldError.OUT_OF_RANGE

    return null
}

private fun previewProfileSummary(): ProfileSummary = ProfileSummary(
    profile = UserProfile(
        id = "preview-user",
        name = "Anderson Sanchez",
        email = "anderson@runup.app",
        weightKg = UserProfile.DEFAULT_WEIGHT_KG,
        activeRecoveryEnabled = false
    ),
    level = AthleteLevel.UNSTOPPABLE
)
