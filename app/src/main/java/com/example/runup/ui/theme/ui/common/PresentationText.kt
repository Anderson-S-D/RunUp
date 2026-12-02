package com.example.runup.ui.theme.ui.common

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

internal fun formatActivityDate(startedAt: Instant): String {
    val date = startedAt.atZone(ZoneId.systemDefault()).toLocalDate()
    val today = LocalDate.now()

    return when (date) {
        today -> "Hoy"
        today.minusDays(1) -> "Ayer"
        else -> date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US))
    }
}

internal fun HistoryPeriod.summaryTitle(): String = when (this) {
    HistoryPeriod.WEEK -> "Resumen semanal"
    HistoryPeriod.MONTH -> "Resumen mensual"
    HistoryPeriod.YEAR -> "Resumen anual"
}

internal fun DailyRecommendation.title(): String = when (this) {
    DailyRecommendation.ACTIVE_RECOVERY -> "Recuperación Activa"
    DailyRecommendation.GOAL_COMPLETED -> "Objetivo completado"
    DailyRecommendation.MAINTAIN_LOAD -> "Mantener carga"
    DailyRecommendation.INCREASE_LOAD -> "Aumentar carga"
}

internal fun DailyRecommendation.description(): String = when (this) {
    DailyRecommendation.ACTIVE_RECOVERY ->
        "Tu cuerpo necesita moverse suave. 45-60 min de actividad ligera."
    DailyRecommendation.GOAL_COMPLETED ->
        "Cumpliste tu objetivo de hoy. Descansa y recupérate para mañana."
    DailyRecommendation.MAINTAIN_LOAD ->
        "Mantén el ritmo actual para seguir construyendo tu resistencia."
    DailyRecommendation.INCREASE_LOAD ->
        "Tu cuerpo está listo para un poco más. Sube la intensidad con control."
}

internal fun DailyRecommendation.recoveryTitle(): String = when (this) {
    DailyRecommendation.ACTIVE_RECOVERY -> "Día de Recuperación"
    DailyRecommendation.GOAL_COMPLETED -> "Día completado"
    DailyRecommendation.MAINTAIN_LOAD -> "Día de mantenimiento"
    DailyRecommendation.INCREASE_LOAD -> "Día de progreso"
}

internal fun DailyRecommendation.recoveryDescription(): String = when (this) {
    DailyRecommendation.ACTIVE_RECOVERY ->
        "Hemos detectado alta carga física. Descansa o haz recuperación activa sin perder tu racha."
    DailyRecommendation.GOAL_COMPLETED ->
        "Ya completaste tu actividad de hoy. Tu racha está protegida."
    DailyRecommendation.MAINTAIN_LOAD ->
        "Sigue con una sesión moderada para mantener tu racha sin forzar el cuerpo."
    DailyRecommendation.INCREASE_LOAD ->
        "Tu carga está bajo control. Aprovecha para sumar una sesión un poco más exigente."
}

internal fun StreakState.headline(): String = when (this) {
    StreakState.INACTIVE -> "Inicia tu racha"
    StreakState.AT_RISK -> "Tu racha está en riesgo"
    StreakState.PROTECTED -> "Tu racha está a salvo"
    StreakState.COMPLETED_TODAY -> "Racha completada hoy"
}

internal fun AthleteLevel.label(): String = when (this) {
    AthleteLevel.BEGINNER -> "Principiante"
    AthleteLevel.CONSISTENT -> "Constante"
    AthleteLevel.ADVANCED -> "Avanzado"
    AthleteLevel.UNSTOPPABLE -> "Imparable"
}

internal fun FieldError.userMessage(): String = when (this) {
    FieldError.REQUIRED -> "Este campo es obligatorio."
    FieldError.INVALID_EMAIL -> "Introduce un correo electrónico válido."
    FieldError.TOO_SHORT -> "El valor es demasiado corto."
    FieldError.TOO_LONG -> "El valor es demasiado largo."
    FieldError.INVALID_NUMBER -> "Introduce un número válido."
    FieldError.OUT_OF_RANGE -> "El valor está fuera del rango permitido."
}
