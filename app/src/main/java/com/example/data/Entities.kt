package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "interests")
data class Interest(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val weight: Float = 0.5f, // 0.0 to 1.0 representation
    val isSelected: Boolean = false,
    val logoChar: String = "✨" // Emoji character for UI decoration
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val message: String,
    val type: String, // "SYNC" | "ENGAGE" | "FILTER" | "OPTIMIZE"
    val status: String // "SUCCESS" | "WARNING" | "RUNNING"
)

@Entity(tableName = "analytics_metrics")
data class AnalyticsMetric(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val personalizationScore: Float, // e.g. 78.4f
    val volumeProcessed: Int,
    val noiseReduced: Int
)
