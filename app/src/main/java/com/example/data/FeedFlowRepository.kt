package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import java.util.concurrent.TimeUnit

class FeedFlowRepository(private val db: FeedFlowDatabase) {

    private val interestDao = db.interestDao()
    private val activityLogDao = db.activityLogDao()
    private val analyticsMetricDao = db.analyticsMetricDao()

    val interests: Flow<List<Interest>> = interestDao.getAllInterests()
    val metrics: Flow<List<AnalyticsMetric>> = analyticsMetricDao.getMetrics()
    
    fun getRecentLogs(limit: Int): Flow<List<ActivityLog>> = activityLogDao.getRecentLogs(limit)
    fun getAllLogs(): Flow<List<ActivityLog>> = activityLogDao.getAllLogs()

    suspend fun setInterestSelected(id: String, isSelected: Boolean) {
        interestDao.setInterestSelected(id, isSelected)
    }

    suspend fun setInterestWeight(id: String, weight: Float) {
        interestDao.setInterestWeight(id, weight)
    }

    suspend fun addLog(message: String, type: String, status: String) {
        activityLogDao.insertLog(ActivityLog(message = message, type = type, status = status))
    }

    suspend fun clearLogs() {
        activityLogDao.clearLogs()
    }

    suspend fun seedDatabaseIfEmpty() {
        // 1. Seed Interests
        val existingInterests = interests.first()
        if (existingInterests.isEmpty()) {
            val defaultInterests = listOf(
                Interest("ai", "AI & Machine Learning", "Technology", 0.85f, true, "🤖"),
                Interest("startups", "Startups & Venture", "Business", 0.75f, true, "🚀"),
                Interest("finance", "Personal Finance", "Finance", 0.50f, false, "💰"),
                Interest("fitness", "Fitness & Athletics", "Health", 0.60f, false, "💪"),
                Interest("travel", "Travel & Nomadic Life", "Lifestyle", 0.50f, false, "✈️"),
                Interest("gaming", "Gaming & Interactive Tech", "Creative", 0.40f, false, "🎮"),
                Interest("dev", "Software Architecture", "Technology", 0.70f, true, "💻"),
                Interest("crypto", "DeFi & Web3 Markets", "Finance", 0.30f, false, "🪙"),
                Interest("art", "Digital Art & Creative AI", "Creative", 0.50f, false, "🎨"),
                Interest("health", "Mental Focus & Longevity", "Health", 0.60f, false, "🧘")
            )
            interestDao.insertAll(defaultInterests)
        }

        // 2. Seed Metrics (7 days time series)
        val existingMetrics = metrics.first()
        if (existingMetrics.isEmpty()) {
            val now = System.currentTimeMillis()
            val dayMs = TimeUnit.DAYS.toMillis(1)
            val initialMetrics = listOf(
                AnalyticsMetric(timestamp = now - 6 * dayMs, personalizationScore = 48.0f, volumeProcessed = 120, noiseReduced = 35),
                AnalyticsMetric(timestamp = now - 5 * dayMs, personalizationScore = 55.4f, volumeProcessed = 230, noiseReduced = 72),
                AnalyticsMetric(timestamp = now - 4 * dayMs, personalizationScore = 63.8f, volumeProcessed = 310, noiseReduced = 118),
                AnalyticsMetric(timestamp = now - 3 * dayMs, personalizationScore = 72.1f, volumeProcessed = 440, noiseReduced = 192),
                AnalyticsMetric(timestamp = now - 2 * dayMs, personalizationScore = 80.5f, volumeProcessed = 560, noiseReduced = 281),
                AnalyticsMetric(timestamp = now - 1 * dayMs, personalizationScore = 86.2f, volumeProcessed = 690, noiseReduced = 374),
                AnalyticsMetric(timestamp = now, personalizationScore = 91.5f, volumeProcessed = 842, noiseReduced = 502)
            )
            for (m in initialMetrics) {
                analyticsMetricDao.insertMetric(m)
            }
        }

        // 3. Seed initial logs if empty
        val existingLogs = activityLogDao.getRecentLogs(1).first()
        if (existingLogs.isEmpty()) {
            activityLogDao.insertLog(ActivityLog(message = "FeedFlow personalization initialization complete.", type = "SYNC", status = "SUCCESS"))
            activityLogDao.insertLog(ActivityLog(message = "Connecting to Instagram background simulation...", type = "SYNC", status = "SUCCESS"))
            activityLogDao.insertLog(ActivityLog(message = "Refining AI content categories models.", type = "OPTIMIZE", status = "SUCCESS"))
            activityLogDao.insertLog(ActivityLog(message = "Filtering low relevance hashtag signatures.", type = "FILTER", status = "SUCCESS"))
        }
    }
}
