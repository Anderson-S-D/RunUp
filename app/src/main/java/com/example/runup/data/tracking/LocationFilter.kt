package com.example.runup.data.tracking

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Punto GPS tal como llega del sistema, antes de cualquier filtro. */
data class LocationSample(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val timestampMillis: Long
)

data class FilterConfig(
    /** Por encima de esta precisión el punto se descarta (metros de radio). */
    val maxAccuracyMeters: Float = 50f,
    /** Desplazamiento mínimo para considerar que hubo movimiento real. */
    val minDistanceMeters: Double = 3.0,
    /**
     * Fracción de la precisión reportada que se exige como desplazamiento.
     * Con precisión de 20 m, un salto de 4 m no es movimiento: es ruido.
     */
    val accuracyDistanceFactor: Double = 0.5,
    /** Velocidad implícita máxima aceptable (m/s). 12 m/s ≈ 43 km/h. */
    val maxSpeedMetersPerSecond: Double = 12.0
)

sealed interface FilterResult {
    data class Accepted(val distanceDeltaMeters: Double) : FilterResult
    data class Rejected(val reason: RejectReason) : FilterResult
}

enum class RejectReason {
    LOW_ACCURACY,
    NO_MOVEMENT,
    IMPLAUSIBLE_SPEED,
    OUT_OF_ORDER
}

/**
 * Filtro de calidad GPS. Descarta ruido y saltos sin suavizar la posición:
 * los puntos aceptados se guardan tal cual, para no borrar curvas reales.
 */
class LocationFilter(private val config: FilterConfig = FilterConfig()) {

    fun evaluate(previous: LocationSample?, candidate: LocationSample): FilterResult {
        if (candidate.accuracyMeters <= 0f || candidate.accuracyMeters > config.maxAccuracyMeters) {
            return FilterResult.Rejected(RejectReason.LOW_ACCURACY)
        }

        val reference = previous ?: return FilterResult.Accepted(0.0)

        val deltaMillis = candidate.timestampMillis - reference.timestampMillis
        if (deltaMillis <= 0L) return FilterResult.Rejected(RejectReason.OUT_OF_ORDER)

        val distance = Geo.distanceMeters(reference, candidate)
        val speed = distance / (deltaMillis / 1000.0)
        if (speed > config.maxSpeedMetersPerSecond) {
            return FilterResult.Rejected(RejectReason.IMPLAUSIBLE_SPEED)
        }

        val threshold = max(
            config.minDistanceMeters,
            candidate.accuracyMeters * config.accuracyDistanceFactor
        )
        if (distance < threshold) return FilterResult.Rejected(RejectReason.NO_MOVEMENT)

        return FilterResult.Accepted(distance)
    }
}

object Geo {

    private const val EARTH_RADIUS_METERS = 6_371_000.0

    /** Distancia ortodrómica (haversine) en metros. */
    fun distanceMeters(from: LocationSample, to: LocationSample): Double {
        val lat1 = Math.toRadians(from.latitude)
        val lat2 = Math.toRadians(to.latitude)
        val deltaLat = Math.toRadians(to.latitude - from.latitude)
        val deltaLon = Math.toRadians(to.longitude - from.longitude)

        val a = sin(deltaLat / 2).pow(2) +
            cos(lat1) * cos(lat2) * sin(deltaLon / 2).pow(2)

        return 2 * EARTH_RADIUS_METERS * asin(sqrt(a.coerceIn(0.0, 1.0)))
    }
}
