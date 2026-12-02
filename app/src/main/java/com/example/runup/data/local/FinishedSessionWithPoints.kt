package com.example.runup.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class FinishedSessionWithPoints(
    @Embedded val session: TrackingSessionEntity,
    @Relation(parentColumn = "id", entityColumn = "sessionId")
    val points: List<TrackingPointEntity>
)
