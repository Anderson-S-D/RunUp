package com.example.runup.data.tracking

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnchorRecoveryTest {

    @Test
    fun reanchorsAfterRequiredConsistentRejections() {
        val recovery = AnchorRecovery(requiredSamples = 3)

        assertFalse(recovery.onSpeedRejected(sample(4.71100, timestamp = 0L)))
        assertFalse(recovery.onSpeedRejected(sample(4.71104, timestamp = 1_500L)))
        assertTrue(recovery.onSpeedRejected(sample(4.71108, timestamp = 3_000L)))
    }

    @Test
    fun stationaryRejectionsCountAsConsistent() {
        val recovery = AnchorRecovery(requiredSamples = 3)

        assertFalse(recovery.onSpeedRejected(sample(4.711, timestamp = 0L)))
        assertFalse(recovery.onSpeedRejected(sample(4.711, timestamp = 1_000L)))
        assertTrue(recovery.onSpeedRejected(sample(4.711, timestamp = 2_000L)))
    }

    @Test
    fun scatteredGlitchesDoNotReanchor() {
        val recovery = AnchorRecovery(requiredSamples = 3)

        assertFalse(recovery.onSpeedRejected(sample(4.70, timestamp = 0L)))
        assertFalse(recovery.onSpeedRejected(sample(4.75, timestamp = 1_000L)))
        assertFalse(recovery.onSpeedRejected(sample(4.70, timestamp = 2_000L)))
        assertFalse(recovery.onSpeedRejected(sample(4.75, timestamp = 3_000L)))
    }

    @Test
    fun outOfOrderSampleRestartsTheCount() {
        val recovery = AnchorRecovery(requiredSamples = 3)

        assertFalse(recovery.onSpeedRejected(sample(4.711, timestamp = 2_000L)))
        assertFalse(recovery.onSpeedRejected(sample(4.711, timestamp = 1_000L)))
        assertFalse(recovery.onSpeedRejected(sample(4.711, timestamp = 3_000L)))
        assertTrue(recovery.onSpeedRejected(sample(4.711, timestamp = 4_000L)))
    }

    @Test
    fun resetClearsProgress() {
        val recovery = AnchorRecovery(requiredSamples = 2)

        assertFalse(recovery.onSpeedRejected(sample(4.711, timestamp = 0L)))
        recovery.reset()
        assertFalse(recovery.onSpeedRejected(sample(4.711, timestamp = 1_000L)))
        assertTrue(recovery.onSpeedRejected(sample(4.711, timestamp = 2_000L)))
    }

    @Test
    fun countStartsAgainAfterReanchoring() {
        val recovery = AnchorRecovery(requiredSamples = 2)

        assertFalse(recovery.onSpeedRejected(sample(4.711, timestamp = 0L)))
        assertTrue(recovery.onSpeedRejected(sample(4.711, timestamp = 1_000L)))
        assertFalse(recovery.onSpeedRejected(sample(4.711, timestamp = 2_000L)))
    }

    private fun sample(latitude: Double, timestamp: Long) = LocationSample(
        latitude = latitude,
        longitude = -74.0721,
        accuracyMeters = 5f,
        timestampMillis = timestamp
    )
}
