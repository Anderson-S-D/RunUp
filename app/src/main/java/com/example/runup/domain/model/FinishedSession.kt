package com.example.runup.domain.model

import java.time.Instant

data class FinishedSession(
    val id: Long,
    val startedAt: Instant,
    val endedAt: Instant,
    val distanceMeters: Double,
    val durationSeconds: Long,
    val route: List<LocationPoint>
)
