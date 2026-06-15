package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Interest::class, ActivityLog::class, AnalyticsMetric::class],
    version = 1,
    exportSchema = false
)
abstract class FeedFlowDatabase : RoomDatabase() {
    abstract fun interestDao(): InterestDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun analyticsMetricDao(): AnalyticsMetricDao

    companion object {
        @Volatile
        private var INSTANCE: FeedFlowDatabase? = null

        fun getDatabase(context: Context): FeedFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FeedFlowDatabase::class.java,
                    "feedflow_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
