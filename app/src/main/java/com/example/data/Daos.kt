package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InterestDao {
    @Query("SELECT * FROM interests ORDER BY category ASC, name ASC")
    fun getAllInterests(): Flow<List<Interest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(interests: List<Interest>)

    @Update
    suspend fun updateInterest(interest: Interest)

    @Query("UPDATE interests SET isSelected = :isSelected WHERE id = :id")
    suspend fun setInterestSelected(id: String, isSelected: Boolean)

    @Query("UPDATE interests SET weight = :weight WHERE id = :id")
    suspend fun setInterestWeight(id: String, weight: Float)
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentLogs(limit: Int): Flow<List<ActivityLog>>

    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<ActivityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActivityLog)

    @Query("DELETE FROM activity_logs")
    suspend fun clearLogs()
}

@Dao
interface AnalyticsMetricDao {
    @Query("SELECT * FROM analytics_metrics ORDER BY timestamp ASC")
    fun getMetrics(): Flow<List<AnalyticsMetric>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetric(metric: AnalyticsMetric)

    @Query("DELETE FROM analytics_metrics")
    suspend fun clearMetrics()
}
