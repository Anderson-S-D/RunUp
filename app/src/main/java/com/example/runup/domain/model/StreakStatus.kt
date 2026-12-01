package com.example.runup.domain.model

data class StreakStatus(
    val currentDays: Int,
    val state: StreakState,
    val load: TrainingLoad
)
