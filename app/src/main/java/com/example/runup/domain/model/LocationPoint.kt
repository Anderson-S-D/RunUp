package com.example.runup.domain.model

import java.time.Instant

data class LocationPoint(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Double,
    val recordedAt: Instant
)
