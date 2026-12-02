package com.example.runup.ui.theme.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.runup.R
import com.example.runup.RunUpApplication
import com.example.runup.data.tracking.TrackingRepository
import com.example.runup.data.tracking.TrackingSnapshot
import com.example.runup.data.tracking.TrackingStatus
import com.example.runup.domain.model.AppError
import com.example.runup.domain.model.DataResult
import com.example.runup.domain.model.LocationPoint
import com.example.runup.domain.model.TrainingActivityDraft
import com.example.runup.domain.model.TrainingMetrics
import com.example.runup.domain.model.UserProfile
import com.example.runup.service.TrackingService
import com.example.runup.ui.theme.ui.common.ErrorMessages
import com.example.runup.ui.theme.ui.common.MetEstimator
import com.example.runup.ui.theme.ui.common.formatCalories
import com.example.runup.ui.theme.ui.common.formatDistanceKm
import com.example.runup.ui.theme.ui.common.formatDuration
import com.example.runup.ui.theme.ui.common.formatMet
import com.example.runup.ui.theme.ui.common.formatPace
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant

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
    val accuracyMeters: Double? = null,
    val route: List<LocationPoint> = emptyList(),
    val summary: TrackingSummaryUi? = null,
    val saveMessage: Int? = null,
    val isSaving: Boolean = false,
    val isSaveError: Boolean = false
)

class LiveTrackingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TrackingRepository.get(application)
    private val container = (application as RunUpApplication).container
    private val bodyWeightKg = MutableStateFlow(UserProfile.DEFAULT_WEIGHT_KG)
    private val saveStatus = MutableStateFlow<SaveStatus>(SaveStatus.Idle)
    private var savedSessionKey: String? = null

    val uiState = combine(
        repository.snapshot,
        repository.route,
        tickerFlow(),
        bodyWeightKg,
        saveStatus
    ) { snapshot, route, now, weightKg, status ->
        snapshot.toUiState(route, now, weightKg).withSaveStatus(status)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = repository.snapshot.value.toUiState(
            route = repository.route.value,
            now = System.currentTimeMillis(),
            weightKg = bodyWeightKg.value
        )
    )

    init {
        viewModelScope.launch { refreshBodyWeight() }
        viewModelScope.launch {
            repository.snapshot.collect { snapshot ->
                if (snapshot.status == TrackingStatus.FINISHED) saveFinishedSession(snapshot)
            }
        }
    }

    fun startTracking() {
        saveStatus.value = SaveStatus.Idle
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

    fun retrySave() {
        val snapshot = repository.snapshot.value
        val key = sessionKey(snapshot) ?: return
        if (snapshot.status != TrackingStatus.FINISHED || saveStatus.value == SaveStatus.Saving) return
        viewModelScope.launch { upload(snapshot, key) }
    }

    fun dismissSummary() {
        saveStatus.value = SaveStatus.Idle
        viewModelScope.launch { repository.resetToIdle() }
    }

    private fun saveFinishedSession(snapshot: TrackingSnapshot) {
        val key = sessionKey(snapshot) ?: return
        if (key == savedSessionKey) return
        savedSessionKey = key
        viewModelScope.launch { upload(snapshot, key) }
    }

    private suspend fun upload(snapshot: TrackingSnapshot, key: String) {
        saveStatus.value = SaveStatus.Saving
        val startedAt = snapshot.startedAtEpochMillis
        val endedAt = snapshot.endedAtEpochMillis
        val elapsedSeconds = if (endedAt != null) snapshot.elapsedMillis(endedAt) / 1_000 else 0L
        if (startedAt == null || elapsedSeconds <= 0) {
            saveStatus.value = SaveStatus.Failed(AppError.InvalidTrainingDates)
            return
        }
        val weightKg = refreshBodyWeight()
        val met = MetEstimator.met(speedKmh(snapshot.distanceMeters, elapsedSeconds))
        val draft = TrainingActivityDraft(
            startedAt = Instant.ofEpochMilli(startedAt),
            metrics = TrainingMetrics(
                distanceMeters = snapshot.distanceMeters,
                durationSeconds = elapsedSeconds,
                paceSecondsPerKm = paceSecondsPerKm(snapshot.distanceMeters, elapsedSeconds),
                met = met,
                calories = MetEstimator.calories(met, elapsedSeconds, weightKg)
            ),
            route = repository.route.value
        )
        val result = container.trainingRepository.saveActivity(key, draft)
        saveStatus.value = when {
            result is DataResult.Success -> SaveStatus.Saved
            result is DataResult.Failure && result.error == AppError.Timeout -> SaveStatus.Queued
            result is DataResult.Failure -> SaveStatus.Failed(result.error)
            else -> SaveStatus.Idle
        }
        notifySaveResult(key, draft.metrics)
    }

    private fun notifySaveResult(key: String, metrics: TrainingMetrics) {
        val synced = when (saveStatus.value) {
            SaveStatus.Saved -> true
            SaveStatus.Queued -> false
            else -> return
        }
        container.trainingNotifier.notifyActivitySaved(
            activityId = key,
            distanceKm = formatDistanceKm(metrics.distanceMeters),
            duration = formatDuration(metrics.durationSeconds),
            calories = formatCalories(metrics.calories),
            synced = synced
        )
    }

    private suspend fun refreshBodyWeight(): Double {
        val result = container.profileRepository.getProfile()
        if (result is DataResult.Success) bodyWeightKg.value = result.data.weightKg
        return bodyWeightKg.value
    }

    private fun sessionKey(snapshot: TrackingSnapshot): String? {
        val startedAt = snapshot.startedAtEpochMillis ?: return null
        val sessionId = snapshot.sessionId ?: return null
        return "session-$startedAt-$sessionId"
    }

    private sealed interface SaveStatus {
        data object Idle : SaveStatus
        data object Saving : SaveStatus
        data object Saved : SaveStatus
        data object Queued : SaveStatus
        data class Failed(val error: AppError) : SaveStatus
    }

    private fun LiveTrackingUiState.withSaveStatus(status: SaveStatus): LiveTrackingUiState =
        when (status) {
            SaveStatus.Idle -> this
            SaveStatus.Saving -> copy(saveMessage = R.string.tracking_save_saving, isSaving = true)
            SaveStatus.Saved -> copy(saveMessage = R.string.tracking_save_done)
            SaveStatus.Queued -> copy(saveMessage = R.string.tracking_save_queued)
            is SaveStatus.Failed -> copy(
                saveMessage = ErrorMessages.forError(status.error),
                isSaveError = true
            )
        }
}

private const val GPS_STALE_MILLIS = 10_000L
private const val MIN_DISTANCE_FOR_PACE_METERS = 30.0

private fun tickerFlow(): Flow<Long> = flow {
    while (true) {
        emit(System.currentTimeMillis())
        delay(1_000)
    }
}

private fun TrackingSnapshot.toUiState(
    route: List<LocationPoint>,
    now: Long,
    weightKg: Double
): LiveTrackingUiState {
    val elapsedSeconds = elapsedMillis(now) / 1_000
    val met = MetEstimator.met(speedKmh(distanceMeters, elapsedSeconds))
    val calories = MetEstimator.calories(met, elapsedSeconds, weightKg)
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
        accuracyMeters = lastAccuracyMeters,
        route = route,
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
