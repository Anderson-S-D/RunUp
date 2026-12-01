package com.example.runup.domain.model

import java.time.Instant

data class TrainingActivityDraft(
    val startedAt: Instant,
    val metrics: TrainingMetrics,
    val route: List<LocationPoint>
)
