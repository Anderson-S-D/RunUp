package com.example.runup.ui.theme.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.runup.data.tracking.TrackingRepository
import com.example.runup.data.tracking.TrackingSnapshot
import com.example.runup.data.tracking.TrackingStatus
import com.example.runup.domain.model.LocationPoint
import com.example.runup.service.TrackingService
import com.example.runup.ui.theme.ui.common.formatCalories
import com.example.runup.ui.theme.ui.common.formatDistanceKm
import com.example.runup.ui.theme.ui.common.formatDuration
import com.example.runup.ui.theme.ui.common.formatMet
import com.example.runup.ui.theme.ui.common.formatPace
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale


data class RoutePoint(
    val latitude: Double,
    val longitude: Double
)

data class TrackingSummaryUi(
    val distanceKm: String,
    val duration: String,
    val pace: String,
    val calories: String
)

data class LiveTrackingUiState(
    val status: TrackingStatus = TrackingStatus.IDLE,
    val elapsedTime: String = "00:00:00",
    val distanceKm: String = "0.00",
    val pace: String = "--:--",
    val calories: String = "0",
    val met: String = "0.0",
    val gpsActive: Boolean = false,
    val accuracyLabel: String? = null,
    val route: List<RoutePoint> = emptyList(),
    val summary: TrackingSummaryUi? = null
)


class LiveTrackingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TrackingRepository.get(application)

    val uiState = combine(
        repository.snapshot,
        repository.route,
        tickerFlow()
    ) { snapshot, route, now ->
        snapshot.toUiState(route, now)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = repository.snapshot.value.toUiState(
            route = repository.route.value,
            now = System.currentTimeMillis()
        )
    )

    fun startTracking() {
        viewModelScope.launch {
            if (repository.snapshot.value.status == TrackingStatus.IDLE) {
                repository.startSession()
            }
            TrackingService.start(getApplication())
        }
    }

    fun pauseTracking() {
        viewModelScope.launch { repository.pause() }
    }

    fun resumeTracking() {
        viewModelScope.launch {
            repository.resume()
            TrackingService.start(getApplication())
        }
    }

    fun finishTracking() {
        viewModelScope.launch { repository.finish() }
    }

    fun resumeInterrupted() {
        viewModelScope.launch {
            repository.resumeInterrupted()
            TrackingService.start(getApplication())
        }
    }

    fun discardInterrupted() {
        viewModelScope.launch { repository.discardInterrupted() }
    }

    fun dismissSummary() {
        viewModelScope.launch { repository.resetToIdle() }
    }
}

private const val GPS_STALE_MILLIS = 10_000L
private const val MIN_DISTANCE_FOR_PACE_METERS = 30.0
private const val DEFAULT_BODY_WEIGHT_KG = 70.0

private fun tickerFlow(): Flow<Long> = flow {
    while (true) {
        emit(System.currentTimeMillis())
        delay(1_000)
    }
}

private fun TrackingSnapshot.toUiState(
    route: List<LocationPoint>,
    now: Long
): LiveTrackingUiState {
    val elapsedSeconds = elapsedMillis(now) / 1_000
    val met = MetEstimator.met(speedKmh(distanceMeters, elapsedSeconds))
    val calories = MetEstimator.calories(met, elapsedSeconds)
    val pace = paceSecondsPerKm(distanceMeters, elapsedSeconds)

    val gpsActive = status == TrackingStatus.RECORDING &&
        lastFixAtEpochMillis != null &&
        now - lastFixAtEpochMillis < GPS_STALE_MILLIS

    val summary = if (status == TrackingStatus.FINISHED) {
        TrackingSummaryUi(
            distanceKm = formatDistanceKm(distanceMeters),
            duration = formatDuration(elapsedSeconds),
            pace = formatPace(pace),
            calories = formatCalories(calories)
        )
    } else {
        null
    }

    return LiveTrackingUiState(
        status = status,
        elapsedTime = formatDuration(elapsedSeconds),
        distanceKm = formatDistanceKm(distanceMeters),
        pace = formatPace(pace),
        calories = formatCalories(calories),
        met = formatMet(met),
        gpsActive = gpsActive,
        accuracyLabel = lastAccuracyMeters?.let { String.format(Locale.US, "±%.0f m", it) },
        route = route.map { RoutePoint(it.latitude, it.longitude) },
        summary = summary
    )
}

private fun paceSecondsPerKm(distanceMeters: Double, elapsedSeconds: Long): Double? {
    if (distanceMeters < MIN_DISTANCE_FOR_PACE_METERS || elapsedSeconds <= 0) return null
    return elapsedSeconds / (distanceMeters / 1_000.0)
}

private fun speedKmh(distanceMeters: Double, elapsedSeconds: Long): Double {
    if (elapsedSeconds <= 0) return 0.0
    return (distanceMeters / 1_000.0) / (elapsedSeconds / 3_600.0)
}


private object MetEstimator {

    fun met(speedKmh: Double): Double = when {
        speedKmh <= 0.5 -> 0.0
        speedKmh < 5.5 -> 3.5
        speedKmh < 7.5 -> 6.5
        speedKmh < 9.5 -> 8.3
        speedKmh < 11.5 -> 10.0
        speedKmh < 13.0 -> 11.0
        else -> 11.8
    }

    fun calories(met: Double, elapsedSeconds: Long): Double =
        met * 3.5 * DEFAULT_BODY_WEIGHT_KG / 200.0 * (elapsedSeconds / 60.0)
}
