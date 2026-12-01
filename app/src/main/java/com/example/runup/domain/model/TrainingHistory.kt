package com.example.runup.domain.model

data class TrainingHistory(
    val period: HistoryPeriod,
    val summary: TrainingSummary,
    val activities: List<TrainingActivity>
)
