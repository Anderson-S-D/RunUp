package com.example.runup.domain.model

data class DashboardSummary(
    val userName: String,
    val streak: StreakStatus,
    val recommendation: DailyRecommendation,
    val todaySummary: TrainingSummary
)
