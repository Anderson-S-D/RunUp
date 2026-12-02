package com.example.runup.ui.theme.ui.common

import androidx.annotation.StringRes
import com.example.runup.R
import com.example.runup.domain.model.AthleteLevel
import com.example.runup.domain.model.DailyRecommendation
import com.example.runup.domain.model.FieldError
import com.example.runup.domain.model.HistoryPeriod
import com.example.runup.domain.model.StreakState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToLong

internal fun formatDistanceKm(meters: Double): String =
    String.format(Locale.US, "%.2f", meters / 1_000.0)

internal fun formatDuration(totalSeconds: Long): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    val hours = safeSeconds / 3_600
    val minutes = (safeSeconds % 3_600) / 60
    val seconds = safeSeconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

internal fun formatPace(secondsPerKm: Double?): String {
    if (secondsPerKm == null || secondsPerKm <= 0.0) return "--:--"

    val totalSeconds = secondsPerKm.roundToLong()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%d:%02d", minutes, seconds)
}

internal fun formatCalories(calories: Double): String =
    String.format(Locale.US, "%.0f", calories)

internal fun formatMet(met: Double): String =
    String.format(Locale.US, "%.1f", met)

internal fun formatMetMinutes(metMinutes: Double): String =
    String.format(Locale.US, "%.0f", metMinutes)

@StringRes
internal fun activityDateLabelRes(startedAt: Instant): Int? {
    val date = startedAt.atZone(ZoneId.systemDefault()).toLocalDate()
    val today = LocalDate.now()

    return when (date) {
        today -> R.string.date_today
        today.minusDays(1) -> R.string.date_yesterday
        else -> null
    }
}

internal fun formatActivityDate(startedAt: Instant): String {
    val date = startedAt.atZone(ZoneId.systemDefault()).toLocalDate()
    return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US))
}

@StringRes
internal fun HistoryPeriod.summaryTitleRes(): Int = when (this) {
    HistoryPeriod.WEEK -> R.string.history_summary_week
    HistoryPeriod.MONTH -> R.string.history_summary_month
    HistoryPeriod.YEAR -> R.string.history_summary_year
}

@StringRes
internal fun DailyRecommendation.titleRes(): Int = when (this) {
    DailyRecommendation.ACTIVE_RECOVERY -> R.string.recommendation_active_recovery_title
    DailyRecommendation.GOAL_COMPLETED -> R.string.recommendation_goal_completed_title
    DailyRecommendation.MAINTAIN_LOAD -> R.string.recommendation_maintain_load_title
    DailyRecommendation.INCREASE_LOAD -> R.string.recommendation_increase_load_title
}

@StringRes
internal fun DailyRecommendation.descriptionRes(): Int = when (this) {
    DailyRecommendation.ACTIVE_RECOVERY -> R.string.recommendation_active_recovery_description
    DailyRecommendation.GOAL_COMPLETED -> R.string.recommendation_goal_completed_description
    DailyRecommendation.MAINTAIN_LOAD -> R.string.recommendation_maintain_load_description
    DailyRecommendation.INCREASE_LOAD -> R.string.recommendation_increase_load_description
}

@StringRes
internal fun DailyRecommendation.recoveryTitleRes(): Int = when (this) {
    DailyRecommendation.ACTIVE_RECOVERY -> R.string.recovery_active_title
    DailyRecommendation.GOAL_COMPLETED -> R.string.recovery_goal_completed_title
    DailyRecommendation.MAINTAIN_LOAD -> R.string.recovery_maintain_load_title
    DailyRecommendation.INCREASE_LOAD -> R.string.recovery_increase_load_title
}

@StringRes
internal fun DailyRecommendation.recoveryDescriptionRes(): Int = when (this) {
    DailyRecommendation.ACTIVE_RECOVERY -> R.string.recovery_active_description
    DailyRecommendation.GOAL_COMPLETED -> R.string.recovery_goal_completed_description
    DailyRecommendation.MAINTAIN_LOAD -> R.string.recovery_maintain_load_description
    DailyRecommendation.INCREASE_LOAD -> R.string.recovery_increase_load_description
}

@StringRes
internal fun StreakState.headlineRes(): Int = when (this) {
    StreakState.INACTIVE -> R.string.streak_headline_inactive
    StreakState.AT_RISK -> R.string.streak_headline_at_risk
    StreakState.PROTECTED -> R.string.streak_headline_protected
    StreakState.COMPLETED_TODAY -> R.string.streak_headline_completed_today
}

@StringRes
internal fun AthleteLevel.labelRes(): Int = when (this) {
    AthleteLevel.BEGINNER -> R.string.athlete_level_beginner
    AthleteLevel.CONSISTENT -> R.string.athlete_level_consistent
    AthleteLevel.ADVANCED -> R.string.athlete_level_advanced
    AthleteLevel.UNSTOPPABLE -> R.string.athlete_level_unstoppable
}

@StringRes
internal fun FieldError.userMessageRes(): Int = when (this) {
    FieldError.REQUIRED -> R.string.error_required
    FieldError.INVALID_EMAIL -> R.string.error_invalid_email
    FieldError.TOO_SHORT -> R.string.error_value_too_short
    FieldError.TOO_LONG -> R.string.error_value_too_long
    FieldError.INVALID_NUMBER -> R.string.error_invalid_number
    FieldError.OUT_OF_RANGE -> R.string.error_value_out_of_range
}
