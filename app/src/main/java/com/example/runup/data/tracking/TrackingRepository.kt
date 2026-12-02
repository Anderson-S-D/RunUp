package com.example.runup.data.tracking

import android.content.Context
import com.example.runup.data.local.TrackingDao
import com.example.runup.data.local.TrackingDatabase
import com.example.runup.data.local.TrackingPointEntity
import com.example.runup.data.local.TrackingSessionEntity
import com.example.runup.domain.model.LocationPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant

/**
 * Dueño del estado de la sesión de seguimiento.
 *
 * Escribe en Room en cada punto aceptado (para no perder la ruta si el proceso
 * muere) y expone el estado en vivo a la UI mediante [StateFlow].
 */
class TrackingRepository private constructor(
    private val dao: TrackingDao,
    private val scope: CoroutineScope
) {

    private val mutex = Mutex()

    private val _snapshot = MutableStateFlow(TrackingSnapshot())
    val snapshot: StateFlow<TrackingSnapshot> = _snapshot.asStateFlow()

    private val _route = MutableStateFlow<List<LocationPoint>>(emptyList())
    val route: StateFlow<List<LocationPoint>> = _route.asStateFlow()

    private var filter = LocationFilter()
    private var lastAccepted: LocationSample? = null
    private var activeSession: TrackingSessionEntity? = null

    init {
        scope.launch { restoreUnfinishedSession() }
    }

    private suspend fun restoreUnfinishedSession() = mutex.withLock {
        val session = dao.unfinishedSession() ?: return@withLock
        val points = dao.pointsBySession(session.id)

        activeSession = session
        _route.value = points.map { it.toDomain() }
        lastAccepted = points.lastOrNull()?.toSample()
        _snapshot.value = TrackingSnapshot(
            status = TrackingStatus.INTERRUPTED,
            sessionId = session.id,
            startedAtEpochMillis = session.startedAtEpochMillis,
            endedAtEpochMillis = session.endedAtEpochMillis,
            pausedAtEpochMillis = session.pausedAtEpochMillis,
            pausedTotalMillis = session.pausedTotalMillis,
            distanceMeters = session.distanceMeters,
            lastFixAtEpochMillis = points.lastOrNull()?.recordedAtEpochMillis,
            lastAccuracyMeters = points.lastOrNull()?.accuracyMeters
        )
    }

    /** Crea la fila de sesión antes de pedir el primer fix GPS. */
    suspend fun startSession(): Long = mutex.withLock {
        val current = _snapshot.value
        // Doble toque en "Iniciar": no crear una segunda sesión.
        if (current.status == TrackingStatus.RECORDING || current.status == TrackingStatus.PAUSED) {
            return@withLock current.sessionId ?: 0L
        }

        val now = System.currentTimeMillis()
        val entity = TrackingSessionEntity(
            startedAtEpochMillis = now,
            status = TrackingStatus.RECORDING.name
        )
        val id = dao.insertSession(entity)

        activeSession = entity.copy(id = id)
        filter = LocationFilter()
        lastAccepted = null
        _route.value = emptyList()
        _snapshot.value = TrackingSnapshot(
            status = TrackingStatus.RECORDING,
            sessionId = id,
            startedAtEpochMillis = now
        )
        id
    }

    /** Punto GPS crudo. Se filtra, se persiste y se publica si es válido. */
    suspend fun onLocation(sample: LocationSample) {
        mutex.withLock {
            _snapshot.update {
                it.copy(
                    lastFixAtEpochMillis = sample.timestampMillis,
                    lastAccuracyMeters = sample.accuracyMeters.toDouble()
                )
            }

            val session = activeSession ?: return@withLock
            if (_snapshot.value.status != TrackingStatus.RECORDING) return@withLock

            val accepted = filter.evaluate(lastAccepted, sample) as? FilterResult.Accepted
                ?: return@withLock

            val distance = session.distanceMeters + accepted.distanceDeltaMeters
            val updated = session.copy(distanceMeters = distance)
            activeSession = updated
            lastAccepted = sample

            dao.updateSession(updated)
            dao.insertPoint(
                TrackingPointEntity(
                    sessionId = session.id,
                    latitude = sample.latitude,
                    longitude = sample.longitude,
                    accuracyMeters = sample.accuracyMeters.toDouble(),
                    recordedAtEpochMillis = sample.timestampMillis,
                    elapsedMeters = distance
                )
            )

            _route.update { it + sample.toDomain() }
            _snapshot.update { it.copy(distanceMeters = distance) }
        }
    }

    suspend fun pause() = mutex.withLock {
        val session = activeSession ?: return@withLock
        val now = System.currentTimeMillis()
        val updated = session.copy(
            status = TrackingStatus.PAUSED.name,
            pausedAtEpochMillis = now
        )
        activeSession = updated
        dao.updateSession(updated)
        _snapshot.update {
            it.copy(status = TrackingStatus.PAUSED, pausedAtEpochMillis = now)
        }
    }

    suspend fun resume() = mutex.withLock {
        val session = activeSession ?: return@withLock
        val now = System.currentTimeMillis()
        val pausedFor = session.pausedAtEpochMillis?.let { (now - it).coerceAtLeast(0) } ?: 0
        val updated = session.copy(
            status = TrackingStatus.RECORDING.name,
            pausedAtEpochMillis = null,
            pausedTotalMillis = session.pausedTotalMillis + pausedFor
        )
        activeSession = updated
        dao.updateSession(updated)
        // El primer punto tras reanudar abre un tramo nuevo: si la persona se
        // movió con la app en pausa, ese desplazamiento no suma distancia.
        lastAccepted = null
        _snapshot.update {
            it.copy(
                status = TrackingStatus.RECORDING,
                pausedAtEpochMillis = null,
                pausedTotalMillis = updated.pausedTotalMillis
            )
        }
    }

    suspend fun finish() = mutex.withLock {
        val session = activeSession ?: return@withLock
        val now = System.currentTimeMillis()
        val pausedFor = session.pausedAtEpochMillis?.let { (now - it).coerceAtLeast(0) } ?: 0
        val updated = session.copy(
            status = TrackingStatus.FINISHED.name,
            endedAtEpochMillis = now,
            pausedAtEpochMillis = null,
            pausedTotalMillis = session.pausedTotalMillis + pausedFor
        )
        activeSession = null
        lastAccepted = null
        dao.updateSession(updated)
        _snapshot.update {
            it.copy(
                status = TrackingStatus.FINISHED,
                endedAtEpochMillis = now,
                pausedAtEpochMillis = null,
                pausedTotalMillis = updated.pausedTotalMillis
            )
        }
    }

    /** Retoma una sesión que quedó abierta tras cerrarse la app. */
    suspend fun resumeInterrupted() = mutex.withLock {
        val session = activeSession ?: return@withLock
        val now = System.currentTimeMillis()
        val pausedFor = session.pausedAtEpochMillis?.let { (now - it).coerceAtLeast(0) } ?: 0
        val updated = session.copy(
            status = TrackingStatus.RECORDING.name,
            pausedAtEpochMillis = null,
            pausedTotalMillis = session.pausedTotalMillis + pausedFor
        )
        activeSession = updated
        dao.updateSession(updated)
        lastAccepted = null
        _snapshot.update {
            it.copy(
                status = TrackingStatus.RECORDING,
                pausedAtEpochMillis = null,
                pausedTotalMillis = updated.pausedTotalMillis
            )
        }
    }

    /** Descarta la sesión interrumpida y sus puntos (cascade). */
    suspend fun discardInterrupted() = mutex.withLock {
        val sessionId = activeSession?.id ?: _snapshot.value.sessionId
        if (sessionId != null) dao.deleteSession(sessionId)
        activeSession = null
        filter = LocationFilter()
        lastAccepted = null
        _route.value = emptyList()
        _snapshot.value = TrackingSnapshot()
    }

    /** Vuelve a IDLE después de cerrar el resumen. */
    suspend fun resetToIdle() = mutex.withLock {
        if (_snapshot.value.status != TrackingStatus.FINISHED) return@withLock
        _route.value = emptyList()
        _snapshot.value = TrackingSnapshot()
    }

    companion object {

        @Volatile
        private var instance: TrackingRepository? = null

        fun get(context: Context): TrackingRepository =
            instance ?: synchronized(this) {
                instance ?: TrackingRepository(
                    dao = TrackingDatabase.get(context).trackingDao(),
                    scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
                ).also { instance = it }
            }
    }
}

private fun TrackingPointEntity.toDomain(): LocationPoint = LocationPoint(
    latitude = latitude,
    longitude = longitude,
    accuracyMeters = accuracyMeters,
    recordedAt = Instant.ofEpochMilli(recordedAtEpochMillis)
)

private fun TrackingPointEntity.toSample(): LocationSample = LocationSample(
    latitude = latitude,
    longitude = longitude,
    accuracyMeters = accuracyMeters.toFloat(),
    timestampMillis = recordedAtEpochMillis
)

private fun LocationSample.toDomain(): LocationPoint = LocationPoint(
    latitude = latitude,
    longitude = longitude,
    accuracyMeters = accuracyMeters.toDouble(),
    recordedAt = Instant.ofEpochMilli(timestampMillis)
)
