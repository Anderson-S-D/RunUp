package com.example.runup.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TrackingSessionEntity::class, TrackingPointEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TrackingDatabase : RoomDatabase() {

    abstract fun trackingDao(): TrackingDao

    companion object {
        private const val DATABASE_NAME = "runup-tracking.db"

        @Volatile
        private var instance: TrackingDatabase? = null

        fun get(context: Context): TrackingDatabase =
            instance ?: synchronized(this) {
                instance ?: Room
                    .databaseBuilder(
                        context.applicationContext,
                        TrackingDatabase::class.java,
                        DATABASE_NAME
                    )
                    .build()
                    .also { instance = it }
            }
    }
}
