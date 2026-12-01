package com.example.runup.domain.model

data class TrainingMetrics(
    val distanceMeters: Double,
    val durationSeconds: Long,
    val paceSecondsPerKm: Double?,
    val met: Double,
    val calories: Double
)
