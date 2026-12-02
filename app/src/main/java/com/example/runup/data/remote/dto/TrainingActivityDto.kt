package com.example.runup.data.remote.dto

import com.example.runup.domain.model.TrainingActivity
import com.example.runup.domain.model.TrainingActivityDraft
import com.example.runup.domain.model.TrainingMetrics
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class TrainingActivityDto(
    val startedAt: Timestamp,
    val durationSeconds: Long,
    val distanceMeters: Double,
    val paceSecondsPerKm: Double?,
    val met: Double,
    val calories: Double,
    val route: List<RoutePointDto>
) {
    fun toMap(): Map<String, Any?> = mapOf(
        FIELD_STARTED_AT to startedAt,
        FIELD_DURATION to durationSeconds,
        FIELD_DISTANCE to distanceMeters,
        FIELD_PACE to paceSecondsPerKm,
        FIELD_MET to met,
        FIELD_CALORIES to calories,
        FIELD_ROUTE to route.map(RoutePointDto::toMap)
    )

    fun toDomain(id: String): TrainingActivity = TrainingActivity(
        id = id,
        startedAt = startedAt.toInstant(),
        metrics = TrainingMetrics(
            distanceMeters = distanceMeters,
            durationSeconds = durationSeconds,
            paceSecondsPerKm = paceSecondsPerKm,
            met = met,
            calories = calories
        ),
        route = route.map(RoutePointDto::toDomain)
    )

    companion object {
        const val FIELD_STARTED_AT = "startedAt"
        private const val FIELD_DURATION = "durationSeconds"
        private const val FIELD_DISTANCE = "distanceMeters"
        private const val FIELD_PACE = "paceSecondsPerKm"
        private const val FIELD_MET = "met"
        private const val FIELD_CALORIES = "calories"
        private const val FIELD_ROUTE = "route"

        fun fromDraft(draft: TrainingActivityDraft): TrainingActivityDto = TrainingActivityDto(
            startedAt = Timestamp(draft.startedAt),
            durationSeconds = draft.metrics.durationSeconds,
            distanceMeters = draft.metrics.distanceMeters,
            paceSecondsPerKm = draft.metrics.paceSecondsPerKm,
            met = draft.metrics.met,
            calories = draft.metrics.calories,
            route = draft.route.map(RoutePointDto::fromDomain)
        )

        fun fromSnapshot(snapshot: DocumentSnapshot): TrainingActivityDto? {
            val startedAt = snapshot.get(FIELD_STARTED_AT) as? Timestamp ?: return null
            val duration = (snapshot.get(FIELD_DURATION) as? Number)?.toLong() ?: return null
            val distance = (snapshot.get(FIELD_DISTANCE) as? Number)?.toDouble() ?: return null
            val paceValue = snapshot.get(FIELD_PACE)
            val pace = (paceValue as? Number)?.toDouble()
            if (paceValue != null && pace == null) return null
            val met = (snapshot.get(FIELD_MET) as? Number)?.toDouble() ?: return null
            val calories = (snapshot.get(FIELD_CALORIES) as? Number)?.toDouble() ?: return null
            val rawRoute = snapshot.get(FIELD_ROUTE) as? List<*> ?: return null
            val route = rawRoute.map { item ->
                (item as? Map<*, *>)?.let(RoutePointDto::fromMap) ?: return null
            }
            return TrainingActivityDto(startedAt, duration, distance, pace, met, calories, route)
        }
    }
}
