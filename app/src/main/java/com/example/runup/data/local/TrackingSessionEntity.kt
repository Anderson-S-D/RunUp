package com.example.runup.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Sesión de entrenamiento. Se crea al pulsar "Iniciar" y se actualiza en cada
 * punto aceptado, de modo que sobreviva a que se cierre la app.
 */
@Entity(tableName = "tracking_sessions")
data class TrackingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAtEpochMillis: Long,
    val endedAtEpochMillis: Long? = null,
    /** RECORDING, PAUSED o FINISHED (ver TrackingStatus). */
    val status: String,
    val distanceMeters: Double = 0.0,
    val pausedAtEpochMillis: Long? = null,
    val pausedTotalMillis: Long = 0
)
