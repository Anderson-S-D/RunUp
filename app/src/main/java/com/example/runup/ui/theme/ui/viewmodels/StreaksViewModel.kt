package com.example.runup.ui.theme.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.example.runup.domain.model.DailyRecommendation
import com.example.runup.domain.model.LoadLevel
import com.example.runup.domain.model.StreakState
import com.example.runup.domain.model.StreakStatus
import com.example.runup.domain.model.TrainingLoad
import com.example.runup.ui.theme.ui.common.headline
import com.example.runup.ui.theme.ui.common.recoveryDescription
import com.example.runup.ui.theme.ui.common.recoveryTitle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class StreaksUiState(
    val headline: String,
    val recoveryTitle: String,
    val recoveryDescription: String,
    val loadProgress: Float
) {
    companion object {
        fun from(
            streak: StreakStatus,
            recommendation: DailyRecommendation,
            loadProgress: Float
        ): StreaksUiState = StreaksUiState(
            headline = streak.state.headline(),
            recoveryTitle = recommendation.recoveryTitle(),
            recoveryDescription = recommendation.recoveryDescription(),
            loadProgress = loadProgress.coerceIn(0f, 1f)
        )
    }
}

class StreaksViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        StreaksUiState.from(
            streak = previewStreak(),
            recommendation = DailyRecommendation.ACTIVE_RECOVERY,
            loadProgress = 0.7f
        )
    )
    val uiState: StateFlow<StreaksUiState> = _uiState.asStateFlow()
}

private fun previewStreak(): StreakStatus = StreakStatus(
    currentDays = 12,
    state = StreakState.PROTECTED,
    load = TrainingLoad(metMinutes = 320.0, level = LoadLevel.HIGH)
)
