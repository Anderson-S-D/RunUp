package com.example.runup.ui.theme.ui.common

import com.example.runup.domain.model.DailyRecommendation
import com.example.runup.domain.model.LoadLevel
import com.example.runup.domain.model.StreakState
import com.example.runup.domain.model.StreakStatus
import com.example.runup.domain.model.TrainingActivity
import com.example.runup.domain.model.TrainingLoad
import com.example.runup.domain.model.TrainingSummary
import java.time.LocalDate
import java.time.ZoneId

object TrainingInsights {

    const val LOW_WEEKLY_MET_MINUTES = 500.0
    const val HIGH_WEEKLY_MET_MINUTES = 1_000.0
    const val LOAD_SCALE_MET_MINUTES = 1_500.0
    const val LOAD_WINDOW_DAYS = 7L

    fun summarize(activities: List<TrainingActivity>): TrainingSummary = TrainingSummary(
        distanceMeters = activities.sumOf { it.metrics.distanceMeters },
        durationSeconds = activities.sumOf { it.metrics.durationSeconds },
        calories = activities.sumOf { it.metrics.calories },
        metMinutes = activities.sumOf { it.metMinutes() }
    )

    fun activitiesOn(activities: List<TrainingActivity>, date: LocalDate, zone: ZoneId): List<TrainingActivity> =
        activities.filter { it.localDate(zone) == date }

    fun streakDays(activities: List<TrainingActivity>, today: LocalDate, zone: ZoneId): Int {
        val activeDays = activities.map { it.localDate(zone) }.toSet()
        var day = when {
            today in activeDays -> today
            today.minusDays(1) in activeDays -> today.minusDays(1)
            else -> return 0
        }
        var count = 0
        while (day in activeDays) {
            count++
            day = day.minusDays(1)
        }
        return count
    }

    fun weeklyLoad(activities: List<TrainingActivity>, today: LocalDate, zone: ZoneId): TrainingLoad {
        val from = today.minusDays(LOAD_WINDOW_DAYS - 1)
        val metMinutes = activities
            .filter { it.localDate(zone) in from..today }
            .sumOf { it.metMinutes() }
        return TrainingLoad(metMinutes = metMinutes, level = levelFor(metMinutes))
    }

    fun levelFor(weeklyMetMinutes: Double): LoadLevel = when {
        weeklyMetMinutes < LOW_WEEKLY_MET_MINUTES -> LoadLevel.LOW
        weeklyMetMinutes > HIGH_WEEKLY_MET_MINUTES -> LoadLevel.HIGH
        else -> LoadLevel.OPTIMAL
    }

    fun streakStatus(activities: List<TrainingActivity>, today: LocalDate, zone: ZoneId): StreakStatus {
        val days = streakDays(activities, today, zone)
        val activeToday = activities.any { it.localDate(zone) == today }
        val state = when {
            days == 0 -> StreakState.INACTIVE
            activeToday -> StreakState.COMPLETED_TODAY
            else -> StreakState.AT_RISK
        }
        return StreakStatus(currentDays = days, state = state, load = weeklyLoad(activities, today, zone))
    }

    fun recommendation(streak: StreakStatus, activeRecoveryEnabled: Boolean): DailyRecommendation = when {
        streak.state == StreakState.COMPLETED_TODAY -> DailyRecommendation.GOAL_COMPLETED
        streak.load.level == LoadLevel.HIGH && activeRecoveryEnabled -> DailyRecommendation.ACTIVE_RECOVERY
        streak.load.level == LoadLevel.LOW -> DailyRecommendation.INCREASE_LOAD
        else -> DailyRecommendation.MAINTAIN_LOAD
    }

    fun loadProgress(load: TrainingLoad): Float =
        (load.metMinutes / LOAD_SCALE_MET_MINUTES).toFloat().coerceIn(0f, 1f)

    private fun TrainingActivity.metMinutes(): Double = metrics.met * metrics.durationSeconds / 60.0

    private fun TrainingActivity.localDate(zone: ZoneId): LocalDate = startedAt.atZone(zone).toLocalDate()
}
