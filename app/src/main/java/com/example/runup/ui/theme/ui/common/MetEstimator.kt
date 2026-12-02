package com.example.runup.ui.theme.ui.common

internal object MetEstimator {

    fun met(speedKmh: Double): Double = when {
        speedKmh <= 0.5 -> 0.0
        speedKmh < 5.5 -> 3.5
        speedKmh < 7.5 -> 6.5
        speedKmh < 9.5 -> 8.3
        speedKmh < 11.5 -> 10.0
        speedKmh < 13.0 -> 11.0
        else -> 11.8
    }

    fun calories(met: Double, elapsedSeconds: Long, weightKg: Double): Double =
        met * 3.5 * weightKg / 200.0 * (elapsedSeconds / 60.0)

    fun caloriesForSession(distanceMeters: Double, elapsedSeconds: Long, weightKg: Double): Double {
        val speedKmh = if (elapsedSeconds <= 0) 0.0 else {
            (distanceMeters / 1_000.0) / (elapsedSeconds / 3_600.0)
        }
        return calories(met(speedKmh), elapsedSeconds, weightKg)
    }
}
