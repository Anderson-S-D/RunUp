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
import com.example.runup.domain.model.DashboardSummary
import com.example.runup.domain.model.DataResult
import com.example.runup.domain.model.TrainingActivity
import com.example.runup.domain.model.UserProfile
import com.example.runup.ui.theme.ui.common.ErrorMessages
import com.example.runup.ui.theme.ui.common.TrainingInsights
import com.example.runup.ui.theme.ui.common.descriptionRes
import com.example.runup.ui.theme.ui.common.formatCalories
import com.example.runup.ui.theme.ui.common.formatDistanceKm
import com.example.runup.ui.theme.ui.common.formatDuration
import com.example.runup.ui.theme.ui.common.formatMetMinutes
import com.example.runup.ui.theme.ui.common.titleRes
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

data class DashboardUiState(
    val userName: String = "",
    val streakDays: Int = 0,
    @get:StringRes val recommendationTitleRes: Int = DailyRecommendation.INCREASE_LOAD.titleRes(),
    @get:StringRes val recommendationDescriptionRes: Int = DailyRecommendation.INCREASE_LOAD.descriptionRes(),
    val distanceKm: String = formatDistanceKm(0.0),
    val duration: String = formatDuration(0L),
    val calories: String = formatCalories(0.0),
    val metMinutes: String = formatMetMinutes(0.0),
    val isLoading: Boolean = true,
    @get:StringRes val errorMessage: Int? = null
) {
    companion object {
        fun from(summary: DashboardSummary): DashboardUiState = DashboardUiState(
            userName = summary.userName,
            streakDays = summary.streak.currentDays,
            recommendationTitleRes = summary.recommendation.titleRes(),
            recommendationDescriptionRes = summary.recommendation.descriptionRes(),
            distanceKm = formatDistanceKm(summary.todaySummary.distanceMeters),
            duration = formatDuration(summary.todaySummary.durationSeconds),
            calories = formatCalories(summary.todaySummary.calories),
            metMinutes = formatMetMinutes(summary.todaySummary.metMinutes),
            isLoading = false
        )
    }
}

class DashboardViewModel(
    private val profileRepository: ProfileRepository,
    private val trainingRepository: TrainingRepository,
    private val zone: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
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
                profile is DataResult.Success && activities is DataResult.Success ->
                    DashboardUiState.from(buildSummary(profile.data, activities.data))
                else -> _uiState.value
            }
        }
    }

    private fun failed(result: DataResult.Failure): DashboardUiState =
        _uiState.value.copy(isLoading = false, errorMessage = ErrorMessages.forError(result.error))

    private fun buildSummary(profile: UserProfile, activities: List<TrainingActivity>): DashboardSummary {
        val today = LocalDate.now(zone)
        val streak = TrainingInsights.streakStatus(activities, today, zone)
        return DashboardSummary(
            userName = profile.name,
            streak = streak,
            recommendation = TrainingInsights.recommendation(streak, profile.activeRecoveryEnabled),
            todaySummary = TrainingInsights.summarize(TrainingInsights.activitiesOn(activities, today, zone))
        )
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as RunUpApplication).container
                DashboardViewModel(container.profileRepository, container.trainingRepository)
            }
        }
    }
}
