package com.example.runup.ui.theme.ui.viewmodels

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.runup.RunUpApplication
import com.example.runup.data.repository.TrainingRepository
import com.example.runup.domain.model.DataResult
import com.example.runup.domain.model.HistoryPeriod
import com.example.runup.domain.model.LocationPoint
import com.example.runup.domain.model.TrainingActivity
import com.example.runup.domain.model.TrainingHistory
import com.example.runup.ui.theme.ui.common.ErrorMessages
import com.example.runup.ui.theme.ui.common.TrainingInsights
import com.example.runup.ui.theme.ui.common.activityDateLabelRes
import com.example.runup.ui.theme.ui.common.formatActivityDate
import com.example.runup.ui.theme.ui.common.formatCalories
import com.example.runup.ui.theme.ui.common.formatDistanceKm
import com.example.runup.ui.theme.ui.common.formatDuration
import com.example.runup.ui.theme.ui.common.summaryTitleRes
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

data class HistoryActivityUi(
    val id: String,
    @get:StringRes val dateLabelRes: Int?,
    val dateLabel: String,
    val route: List<LocationPoint>,
    val distanceKm: String,
    val duration: String,
    val calories: String
)

data class HistoryUiState(
    val selectedPeriod: HistoryPeriod,
    @get:StringRes val summaryTitleRes: Int,
    val distanceKm: String,
    val duration: String,
    val activities: List<HistoryActivityUi>,
    val isLoading: Boolean = false,
    @get:StringRes val errorMessage: Int? = null
) {
    companion object {
        fun from(
            history: TrainingHistory,
            isLoading: Boolean = false,
            @StringRes errorMessage: Int? = null
        ): HistoryUiState = HistoryUiState(
            selectedPeriod = history.period,
            summaryTitleRes = history.period.summaryTitleRes(),
            distanceKm = formatDistanceKm(history.summary.distanceMeters),
            duration = formatDuration(history.summary.durationSeconds),
            activities = history.activities.map(TrainingActivity::toUi),
            isLoading = isLoading,
            errorMessage = errorMessage
        )
    }
}

class HistoryViewModel(
    private val trainingRepository: TrainingRepository,
    private val zone: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val activities = MutableStateFlow<List<TrainingActivity>>(emptyList())
    private val selectedPeriod = MutableStateFlow(HistoryPeriod.WEEK)
    private val loadStatus = MutableStateFlow(LoadStatus())
    private var loadJob: Job? = null

    val uiState: StateFlow<HistoryUiState> = combine(
        activities,
        selectedPeriod,
        loadStatus
    ) { allActivities, period, status ->
        HistoryUiState.from(
            history = buildHistory(allActivities, period),
            isLoading = status.isLoading && !status.hasLoaded,
            errorMessage = status.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState.from(
            history = buildHistory(emptyList(), selectedPeriod.value),
            isLoading = true
        )
    )

    fun refresh() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            loadStatus.value = loadStatus.value.copy(isLoading = true, errorMessage = null)
            when (val result = trainingRepository.getActivities()) {
                is DataResult.Success -> {
                    activities.value = result.data
                    loadStatus.value = LoadStatus(isLoading = false, hasLoaded = true)
                }
                is DataResult.Failure -> loadStatus.value = loadStatus.value.copy(
                    isLoading = false,
                    errorMessage = ErrorMessages.forError(result.error)
                )
            }
        }
    }

    fun onPeriodSelected(period: HistoryPeriod) {
        selectedPeriod.value = period
    }

    private fun buildHistory(allActivities: List<TrainingActivity>, period: HistoryPeriod): TrainingHistory {
        val now = Instant.now()
        val from = period.startInstant(now, zone)
        val filtered = allActivities.filter { it.startedAt >= from && it.startedAt <= now }
        return TrainingHistory(
            period = period,
            summary = TrainingInsights.summarize(filtered),
            activities = filtered
        )
    }

    private data class LoadStatus(
        val isLoading: Boolean = false,
        val hasLoaded: Boolean = false,
        @StringRes val errorMessage: Int? = null
    )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as RunUpApplication
                HistoryViewModel(application.container.trainingRepository)
            }
        }
    }
}

private fun TrainingActivity.toUi(): HistoryActivityUi = HistoryActivityUi(
    id = id,
    dateLabelRes = activityDateLabelRes(startedAt),
    dateLabel = formatActivityDate(startedAt),
    route = route,
    distanceKm = formatDistanceKm(metrics.distanceMeters),
    duration = formatDuration(metrics.durationSeconds),
    calories = formatCalories(metrics.calories)
)

private fun HistoryPeriod.startInstant(now: Instant, zone: ZoneId): Instant {
    val days = when (this) {
        HistoryPeriod.WEEK -> 6L
        HistoryPeriod.MONTH -> 29L
        HistoryPeriod.YEAR -> 364L
    }
    return now.atZone(zone).toLocalDate().minusDays(days).atStartOfDay(zone).toInstant()
}
