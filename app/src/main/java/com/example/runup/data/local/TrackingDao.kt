package com.example.runup.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackingDao {

    @Insert
    suspend fun insertSession(session: TrackingSessionEntity): Long

    @Update
    suspend fun updateSession(session: TrackingSessionEntity)

    @Insert
    suspend fun insertPoint(point: TrackingPointEntity): Long

    @Query("SELECT * FROM tracking_sessions WHERE id = :sessionId")
    suspend fun sessionById(sessionId: Long): TrackingSessionEntity?

    /**
     * Sesión que quedó sin finalizar (app cerrada, proceso muerto o batería).
     * Las finalizadas no son candidatas a recuperación.
     */
    @Query(
        "SELECT * FROM tracking_sessions WHERE status != 'FINISHED' " +
            "ORDER BY startedAtEpochMillis DESC LIMIT 1"
    )
    suspend fun unfinishedSession(): TrackingSessionEntity?

    @Query("SELECT * FROM tracking_points WHERE sessionId = :sessionId ORDER BY recordedAtEpochMillis ASC")
    suspend fun pointsBySession(sessionId: Long): List<TrackingPointEntity>

    @Query("SELECT * FROM tracking_sessions WHERE status = 'FINISHED' ORDER BY startedAtEpochMillis DESC")
    suspend fun finishedSessions(): List<TrackingSessionEntity>

    @Transaction
    @Query("SELECT * FROM tracking_sessions WHERE status = 'FINISHED' ORDER BY startedAtEpochMillis DESC")
    fun observeFinishedSessionsWithPoints(): Flow<List<FinishedSessionWithPoints>>

    @Query("DELETE FROM tracking_points WHERE sessionId = :sessionId")
    suspend fun deletePointsBySession(sessionId: Long)

    @Query("DELETE FROM tracking_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)
}
