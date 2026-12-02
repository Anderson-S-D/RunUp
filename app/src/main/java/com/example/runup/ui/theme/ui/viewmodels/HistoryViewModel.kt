package com.example.runup.ui.theme.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.example.runup.domain.model.HistoryPeriod
import com.example.runup.domain.model.TrainingActivity
import com.example.runup.domain.model.TrainingHistory
import com.example.runup.domain.model.TrainingMetrics
import com.example.runup.domain.model.TrainingSummary
import com.example.runup.ui.theme.ui.common.formatActivityDate
import com.example.runup.ui.theme.ui.common.formatCalories
import com.example.runup.ui.theme.ui.common.formatDistanceKm
import com.example.runup.ui.theme.ui.common.formatDuration
import com.example.runup.ui.theme.ui.common.summaryTitle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.Instant

data class HistoryActivityUi(
    val id: String,
    val dateLabel: String,
    val distanceKm: String,
    val duration: String,
    val calories: String
)

data class HistoryUiState(
    val selectedPeriod: HistoryPeriod,
    val summaryTitle: String,
    val distanceKm: String,
    val duration: String,
    val activities: List<HistoryActivityUi>
) {
    companion object {
        fun from(history: TrainingHistory): HistoryUiState = HistoryUiState(
            selectedPeriod = history.period,
            summaryTitle = history.period.summaryTitle(),
            distanceKm = formatDistanceKm(history.summary.distanceMeters),
            duration = formatDuration(history.summary.durationSeconds),
            activities = history.activities.map(TrainingActivity::toUi)
        )
    }
}

class HistoryViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState.from(previewHistory()))
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    fun onPeriodSelected(period: HistoryPeriod) {

        _uiState.update { current ->
            current.copy(
                selectedPeriod = period,
                summaryTitle = period.summaryTitle()
            )
        }
    }
}

private fun TrainingActivity.toUi(): HistoryActivityUi = HistoryActivityUi(
    id = id,
    dateLabel = formatActivityDate(startedAt),
    distanceKm = formatDistanceKm(metrics.distanceMeters),
    duration = formatDuration(metrics.durationSeconds),
    calories = formatCalories(metrics.calories)
)

private fun previewHistory(): TrainingHistory {
    val activity = TrainingActivity(
        id = "preview-activity",
        startedAt = Instant.now(),
        metrics = TrainingMetrics(
            distanceMeters = 5_240.0,
            durationSeconds = 2_901L,
            paceSecondsPerKm = 553.6,
            met = 8.6,
            calories = 412.0
        ),
        route = emptyList()
    )

    return TrainingHistory(
        period = HistoryPeriod.WEEK,
        summary = TrainingSummary(
            distanceMeters = 32_450.0,
            durationSeconds = 15_675L,
            calories = 2_900.0,
            metMinutes = 2_200.0
        ),
        activities = listOf(activity)
    )
}
