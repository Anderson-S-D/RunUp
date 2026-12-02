package com.example.runup.ui.theme.ui.viewmodels

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.runup.RunUpApplication
import com.example.runup.data.repository.ProfileRepository
import com.example.runup.data.repository.TrainingRepository
import com.example.runup.domain.model.DailyRecommendation
import com.example.runup.domain.model.DataResult
import com.example.runup.domain.model.StreakState
import com.example.runup.domain.model.StreakStatus
import com.example.runup.ui.theme.ui.common.ErrorMessages
import com.example.runup.ui.theme.ui.common.TrainingInsights
import com.example.runup.ui.theme.ui.common.headlineRes
import com.example.runup.ui.theme.ui.common.recoveryDescriptionRes
import com.example.runup.ui.theme.ui.common.recoveryTitleRes
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

data class StreaksUiState(
    val streakDays: Int = 0,
    @get:StringRes val headlineRes: Int = StreakState.INACTIVE.headlineRes(),
    @get:StringRes val recoveryTitleRes: Int = DailyRecommendation.INCREASE_LOAD.recoveryTitleRes(),
    @get:StringRes val recoveryDescriptionRes: Int = DailyRecommendation.INCREASE_LOAD.recoveryDescriptionRes(),
    val loadProgress: Float = 0f,
    val isLoading: Boolean = true,
    @get:StringRes val errorMessage: Int? = null
) {
    companion object {
        fun from(
            streak: StreakStatus,
            recommendation: DailyRecommendation,
            loadProgress: Float
        ): StreaksUiState = StreaksUiState(
            streakDays = streak.currentDays,
            headlineRes = streak.state.headlineRes(),
            recoveryTitleRes = recommendation.recoveryTitleRes(),
            recoveryDescriptionRes = recommendation.recoveryDescriptionRes(),
            loadProgress = loadProgress.coerceIn(0f, 1f),
            isLoading = false
        )
    }
}

class StreaksViewModel(
    private val profileRepository: ProfileRepository,
    private val trainingRepository: TrainingRepository,
    private val zone: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val _uiState = MutableStateFlow(StreaksUiState())
    val uiState: StateFlow<StreaksUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    fun refresh() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = null) }
            val profileCall = async { profileRepository.getProfile() }
            val activitiesCall = async { trainingRepository.getActivities() }
            val profile = profileCall.await()
            val activities = activitiesCall.await()
            _uiState.value = when {
                profile is DataResult.Failure -> failed(profile)
                activities is DataResult.Failure -> failed(activities)
                profile is DataResult.Success && activities is DataResult.Success -> {
                    val streak = TrainingInsights.streakStatus(activities.data, LocalDate.now(zone), zone)
                    StreaksUiState.from(
                        streak = streak,
                        recommendation = TrainingInsights.recommendation(streak, profile.data.activeRecoveryEnabled),
                        loadProgress = TrainingInsights.loadProgress(streak.load)
                    )
                }
                else -> _uiState.value
            }
        }
    }

    private fun failed(result: DataResult.Failure): StreaksUiState =
        _uiState.value.copy(isLoading = false, errorMessage = ErrorMessages.forError(result.error))

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as RunUpApplication).container
                StreaksViewModel(container.profileRepository, container.trainingRepository)
            }
        }
    }
}
