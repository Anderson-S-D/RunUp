package com.example.runup.ui.theme.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.example.runup.domain.model.DailyRecommendation
import com.example.runup.domain.model.DashboardSummary
import com.example.runup.domain.model.LoadLevel
import com.example.runup.domain.model.StreakState
import com.example.runup.domain.model.StreakStatus
import com.example.runup.domain.model.TrainingLoad
import com.example.runup.domain.model.TrainingSummary
import com.example.runup.ui.theme.ui.common.description
import com.example.runup.ui.theme.ui.common.formatCalories
import com.example.runup.ui.theme.ui.common.formatDistanceKm
import com.example.runup.ui.theme.ui.common.formatDuration
import com.example.runup.ui.theme.ui.common.formatMetMinutes
import com.example.runup.ui.theme.ui.common.title
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DashboardUiState(
    val userName: String,
    val streakDays: Int,
    val recommendationTitle: String,
    val recommendationDescription: String,
    val distanceKm: String,
    val duration: String,
    val calories: String,
    val metMinutes: String
) {
    companion object {
        fun from(summary: DashboardSummary): DashboardUiState = DashboardUiState(
            userName = summary.userName,
            streakDays = summary.streak.currentDays,
            recommendationTitle = summary.recommendation.title(),
            recommendationDescription = summary.recommendation.description(),
            distanceKm = formatDistanceKm(summary.todaySummary.distanceMeters),
            duration = formatDuration(summary.todaySummary.durationSeconds),
            calories = formatCalories(summary.todaySummary.calories),
            metMinutes = formatMetMinutes(summary.todaySummary.metMinutes)
        )
    }
}

class DashboardViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState.from(previewSummary()))
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
}

private fun previewSummary(): DashboardSummary = DashboardSummary(
    userName = "Anderson",
    streak = StreakStatus(
        currentDays = 12,
        state = StreakState.PROTECTED,
        load = TrainingLoad(metMinutes = 320.0, level = LoadLevel.OPTIMAL)
    ),
    recommendation = DailyRecommendation.ACTIVE_RECOVERY,
    todaySummary = TrainingSummary(
        distanceMeters = 5_240.0,
        durationSeconds = 2_901L,
        calories = 412.0,
        metMinutes = 320.0
    )
)
