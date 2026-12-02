package com.example.runup.data.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationFilterTest {

    private val filter = LocationFilter()

    @Test
    fun firstPointIsAlwaysAccepted() {
        val result = filter.evaluate(null, sample(4.65, -74.08, accuracy = 10f, timestamp = 0L))

        assertEquals(FilterResult.Accepted(0.0), result)
    }

    @Test
    fun lowAccuracyPointIsRejected() {
        val result = filter.evaluate(null, sample(4.65, -74.08, accuracy = 80f, timestamp = 0L))

        assertRejected(result, RejectReason.LOW_ACCURACY)
    }

    @Test
    fun jitterBelowAccuracyThresholdIsRejected() {
        val previous = sample(4.65, -74.08, accuracy = 20f, timestamp = 0L)
        // ~2,2 m de desplazamiento: dentro del ruido de una precisión de 20 m.
        val candidate = sample(4.65002, -74.08, accuracy = 20f, timestamp = 1_000L)

        assertRejected(filter.evaluate(previous, candidate), RejectReason.NO_MOVEMENT)
    }

    @Test
    fun realMovementIsAcceptedAndMeasured() {
        val previous = sample(4.65, -74.08, accuracy = 8f, timestamp = 0L)
        // ~11,1 m en 5 s ≈ 2,2 m/s: trote suave, movimiento real.
        val candidate = sample(4.6501, -74.08, accuracy = 8f, timestamp = 5_000L)

        val accepted = filter.evaluate(previous, candidate) as FilterResult.Accepted
        assertTrue(
            "distancia inesperada: ${accepted.distanceDeltaMeters}",
            accepted.distanceDeltaMeters in 10.0..12.5
        )
    }

    @Test
    fun implausibleJumpIsRejected() {
        val previous = sample(4.65, -74.08, accuracy = 8f, timestamp = 0L)
        // ~1,1 km en 1 s: salto de GPS, no una carrera.
        val candidate = sample(4.66, -74.08, accuracy = 8f, timestamp = 1_000L)

        assertRejected(filter.evaluate(previous, candidate), RejectReason.IMPLAUSIBLE_SPEED)
    }

    @Test
    fun duplicatedTimestampIsRejected() {
        val previous = sample(4.65, -74.08, accuracy = 8f, timestamp = 1_000L)
        val candidate = sample(4.6501, -74.08, accuracy = 8f, timestamp = 1_000L)

        assertRejected(filter.evaluate(previous, candidate), RejectReason.OUT_OF_ORDER)
    }

    private fun assertRejected(result: FilterResult, expected: RejectReason) {
        assertTrue("se esperaba rechazo por $expected pero fue $result", result is FilterResult.Rejected)
        assertEquals(expected, (result as FilterResult.Rejected).reason)
    }

    private fun sample(
        latitude: Double,
        longitude: Double,
        accuracy: Float,
        timestamp: Long
    ) = LocationSample(
        latitude = latitude,
        longitude = longitude,
        accuracyMeters = accuracy,
        timestampMillis = timestamp
    )
}
