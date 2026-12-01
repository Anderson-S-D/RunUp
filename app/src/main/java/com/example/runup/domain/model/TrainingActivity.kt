package com.example.runup.domain.model

import java.time.Instant

data class TrainingActivity(
    val id: String,
    val startedAt: Instant,
    val metrics: TrainingMetrics,
    val route: List<LocationPoint>
)
