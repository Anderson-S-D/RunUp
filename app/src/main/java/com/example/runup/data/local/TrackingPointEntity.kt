package com.example.runup.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Punto GPS aceptado por el filtro. `elapsedMeters` es la distancia acumulada
 * de la sesión en ese punto, para no recalcularla al recuperar una sesión.
 */
@Entity(
    tableName = "tracking_points",
    foreignKeys = [
        ForeignKey(
            entity = TrackingSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class TrackingPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Double,
    val recordedAtEpochMillis: Long,
    val elapsedMeters: Double
)
