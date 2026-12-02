package com.example.runup.ui.theme.ui.viewmodels

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.runup.RunUpApplication
import com.example.runup.data.tracking.TrackingRepository
import com.example.runup.domain.model.DataResult
import com.example.runup.domain.model.FinishedSession
import com.example.runup.domain.model.HistoryPeriod
import com.example.runup.domain.model.LocationPoint
import com.example.runup.domain.model.UserProfile
import com.example.runup.ui.theme.ui.common.MetEstimator
import com.example.runup.ui.theme.ui.common.activityDateLabelRes
import com.example.runup.ui.theme.ui.common.formatActivityDate
import com.example.runup.ui.theme.ui.common.formatCalories
import com.example.runup.ui.theme.ui.common.formatDistanceKm
import com.example.runup.ui.theme.ui.common.formatDuration
import com.example.runup.ui.theme.ui.common.summaryTitleRes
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
    val isLoading: Boolean = false
) {
    companion object {
        fun from(
            period: HistoryPeriod,
            sessions: List<FinishedSession>,
            weightKg: Double,
            isLoading: Boolean = false
        ): HistoryUiState = HistoryUiState(
            selectedPeriod = period,
            summaryTitleRes = period.summaryTitleRes(),
            distanceKm = formatDistanceKm(sessions.sumOf { it.distanceMeters }),
            duration = formatDuration(sessions.sumOf { it.durationSeconds }),
            activities = sessions.map { it.toUi(weightKg) },
            isLoading = isLoading
        )
    }
}

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val trackingRepository = TrackingRepository.get(application)
    private val container = (application as RunUpApplication).container
    private val selectedPeriod = MutableStateFlow(HistoryPeriod.WEEK)
    private val bodyWeightKg = MutableStateFlow(UserProfile.DEFAULT_WEIGHT_KG)

    val uiState: StateFlow<HistoryUiState> = combine(
        trackingRepository.finishedSessions,
        selectedPeriod,
        bodyWeightKg
    ) { sessions, period, weightKg ->
        val now = Instant.now()
        val filtered = sessions.filter { session ->
            session.startedAt >= period.startInstant(now) && session.startedAt <= now
        }
        HistoryUiState.from(period, filtered, weightKg)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState.from(
            period = selectedPeriod.value,
            sessions = emptyList(),
            weightKg = UserProfile.DEFAULT_WEIGHT_KG,
            isLoading = true
        )
    )

    init {
        viewModelScope.launch {
            val result = container.profileRepository.getProfile()
            if (result is DataResult.Success) bodyWeightKg.value = result.data.weightKg
        }
    }

    fun onPeriodSelected(period: HistoryPeriod) {
        selectedPeriod.value = period
    }
}

private fun FinishedSession.toUi(weightKg: Double): HistoryActivityUi = HistoryActivityUi(
    id = id.toString(),
    dateLabelRes = activityDateLabelRes(startedAt),
    dateLabel = formatActivityDate(startedAt),
    route = route,
    distanceKm = formatDistanceKm(distanceMeters),
    duration = formatDuration(durationSeconds),
    calories = formatCalories(
        MetEstimator.caloriesForSession(distanceMeters, durationSeconds, weightKg)
    )
)

private fun HistoryPeriod.startInstant(now: Instant): Instant {
    val zone = ZoneId.systemDefault()
    val days = when (this) {
        HistoryPeriod.WEEK -> 6L
        HistoryPeriod.MONTH -> 29L
        HistoryPeriod.YEAR -> 364L
    }
    return now.atZone(zone).toLocalDate().minusDays(days).atStartOfDay(zone).toInstant()
}
