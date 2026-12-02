package com.example.runup.ui.theme.ui.common

import com.example.runup.domain.model.DailyRecommendation
import com.example.runup.domain.model.LoadLevel
import com.example.runup.domain.model.StreakState
import com.example.runup.domain.model.StreakStatus
import com.example.runup.domain.model.TrainingActivity
import com.example.runup.domain.model.TrainingLoad
import com.example.runup.domain.model.TrainingMetrics
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class TrainingInsightsTest {

    private val zone = ZoneId.of("America/Bogota")
    private val today = LocalDate.of(2026, 12, 2)

    @Test
    fun summarizeAddsAllMetrics() {
        val summary = TrainingInsights.summarize(
            listOf(
                activity(today, distance = 1_000.0, seconds = 600, met = 8.0, calories = 80.0),
                activity(today, distance = 2_500.0, seconds = 900, met = 6.0, calories = 100.0)
            )
        )

        assertEquals(3_500.0, summary.distanceMeters, 0.001)
        assertEquals(1_500L, summary.durationSeconds)
        assertEquals(180.0, summary.calories, 0.001)
        assertEquals(170.0, summary.metMinutes, 0.001)
    }

    @Test
    fun summarizeOfNothingIsZero() {
        val summary = TrainingInsights.summarize(emptyList())

        assertEquals(0.0, summary.distanceMeters, 0.0)
        assertEquals(0L, summary.durationSeconds)
    }

    @Test
    fun activitiesOnUsesTheLocalDayNotUtc() {
        val lateNight = activity(today, time = LocalTime.of(22, 30))

        assertEquals(listOf(lateNight), TrainingInsights.activitiesOn(listOf(lateNight), today, zone))
        assertEquals(emptyList<TrainingActivity>(), TrainingInsights.activitiesOn(listOf(lateNight), today.plusDays(1), zone))
    }

    @Test
    fun streakCountsConsecutiveDaysEndingToday() {
        val activities = listOf(
            activity(today),
            activity(today),
            activity(today.minusDays(1)),
            activity(today.minusDays(2)),
            activity(today.minusDays(4))
        )

        assertEquals(3, TrainingInsights.streakDays(activities, today, zone))
    }

    @Test
    fun streakStillCountsWhenLastActivityWasYesterday() {
        val activities = listOf(activity(today.minusDays(1)), activity(today.minusDays(2)))

        assertEquals(2, TrainingInsights.streakDays(activities, today, zone))
    }

    @Test
    fun streakIsBrokenAfterAMissedDay() {
        val activities = listOf(activity(today.minusDays(2)), activity(today.minusDays(3)))

        assertEquals(0, TrainingInsights.streakDays(activities, today, zone))
    }

    @Test
    fun weeklyLoadOnlyCountsTheLastSevenDays() {
        val activities = listOf(
            activity(today, seconds = 600, met = 10.0),
            activity(today.minusDays(6), seconds = 600, met = 10.0),
            activity(today.minusDays(7), seconds = 600, met = 10.0)
        )

        assertEquals(200.0, TrainingInsights.weeklyLoad(activities, today, zone).metMinutes, 0.001)
    }

    @Test
    fun loadLevelLimits() {
        assertEquals(LoadLevel.LOW, TrainingInsights.levelFor(499.9))
        assertEquals(LoadLevel.OPTIMAL, TrainingInsights.levelFor(500.0))
        assertEquals(LoadLevel.OPTIMAL, TrainingInsights.levelFor(1_000.0))
        assertEquals(LoadLevel.HIGH, TrainingInsights.levelFor(1_000.1))
    }

    @Test
    fun streakStateDependsOnToday() {
        assertEquals(StreakState.INACTIVE, TrainingInsights.streakStatus(emptyList(), today, zone).state)
        assertEquals(
            StreakState.COMPLETED_TODAY,
            TrainingInsights.streakStatus(listOf(activity(today)), today, zone).state
        )
        assertEquals(
            StreakState.AT_RISK,
            TrainingInsights.streakStatus(listOf(activity(today.minusDays(1))), today, zone).state
        )
    }

    @Test
    fun recommendationFollowsStateLoadAndSetting() {
        assertEquals(
            DailyRecommendation.GOAL_COMPLETED,
            TrainingInsights.recommendation(streak(StreakState.COMPLETED_TODAY, LoadLevel.HIGH), activeRecoveryEnabled = true)
        )
        assertEquals(
            DailyRecommendation.ACTIVE_RECOVERY,
            TrainingInsights.recommendation(streak(StreakState.AT_RISK, LoadLevel.HIGH), activeRecoveryEnabled = true)
        )
        assertEquals(
            DailyRecommendation.MAINTAIN_LOAD,
            TrainingInsights.recommendation(streak(StreakState.AT_RISK, LoadLevel.HIGH), activeRecoveryEnabled = false)
        )
        assertEquals(
            DailyRecommendation.INCREASE_LOAD,
            TrainingInsights.recommendation(streak(StreakState.INACTIVE, LoadLevel.LOW), activeRecoveryEnabled = true)
        )
        assertEquals(
            DailyRecommendation.MAINTAIN_LOAD,
            TrainingInsights.recommendation(streak(StreakState.AT_RISK, LoadLevel.OPTIMAL), activeRecoveryEnabled = true)
        )
    }

    @Test
    fun loadProgressIsClamped() {
        assertEquals(0f, TrainingInsights.loadProgress(TrainingLoad(0.0, LoadLevel.LOW)), 0f)
        assertEquals(0.5f, TrainingInsights.loadProgress(TrainingLoad(750.0, LoadLevel.OPTIMAL)), 0.0001f)
        assertEquals(1f, TrainingInsights.loadProgress(TrainingLoad(5_000.0, LoadLevel.HIGH)), 0f)
    }

    private fun streak(state: StreakState, level: LoadLevel) =
        StreakStatus(currentDays = 1, state = state, load = TrainingLoad(metMinutes = 0.0, level = level))

    private fun activity(
        date: LocalDate,
        time: LocalTime = LocalTime.NOON,
        distance: Double = 1_000.0,
        seconds: Long = 600L,
        met: Double = 6.5,
        calories: Double = 50.0
    ) = TrainingActivity(
        id = "$date-$time-$distance",
        startedAt = date.atTime(time).atZone(zone).toInstant(),
        metrics = TrainingMetrics(
            distanceMeters = distance,
            durationSeconds = seconds,
            paceSecondsPerKm = null,
            met = met,
            calories = calories
        ),
        route = emptyList()
    )
}
