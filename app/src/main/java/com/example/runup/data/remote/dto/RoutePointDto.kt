package com.example.runup.data.remote.dto

import com.example.runup.domain.model.LocationPoint
import com.google.firebase.Timestamp

data class RoutePointDto(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Double,
    val recordedAt: Timestamp
) {
    fun toMap(): Map<String, Any> = mapOf(
        FIELD_LATITUDE to latitude,
        FIELD_LONGITUDE to longitude,
        FIELD_ACCURACY to accuracyMeters,
        FIELD_RECORDED_AT to recordedAt
    )

    fun toDomain(): LocationPoint = LocationPoint(
        latitude = latitude,
        longitude = longitude,
        accuracyMeters = accuracyMeters,
        recordedAt = recordedAt.toInstant()
    )

    companion object {
        private const val FIELD_LATITUDE = "latitude"
        private const val FIELD_LONGITUDE = "longitude"
        private const val FIELD_ACCURACY = "accuracyMeters"
        private const val FIELD_RECORDED_AT = "recordedAt"

        fun fromDomain(point: LocationPoint): RoutePointDto = RoutePointDto(
            latitude = point.latitude,
            longitude = point.longitude,
            accuracyMeters = point.accuracyMeters,
            recordedAt = Timestamp(point.recordedAt)
        )

        fun fromMap(map: Map<*, *>): RoutePointDto? {
            val latitude = (map[FIELD_LATITUDE] as? Number)?.toDouble() ?: return null
            val longitude = (map[FIELD_LONGITUDE] as? Number)?.toDouble() ?: return null
            val accuracy = (map[FIELD_ACCURACY] as? Number)?.toDouble() ?: return null
            val recordedAt = map[FIELD_RECORDED_AT] as? Timestamp ?: return null
            return RoutePointDto(latitude, longitude, accuracy, recordedAt)
        }
    }
}
