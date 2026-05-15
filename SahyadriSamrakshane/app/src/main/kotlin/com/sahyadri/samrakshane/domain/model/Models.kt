package com.sahyadri.samrakshane.domain.model

import java.util.UUID

/**
 * Domain model representing an environmental alert report.
 */
data class AlertReport(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val alertType: AlertType,
    val description: String = "",
    val latitude: Double,
    val longitude: Double,
    val locationAccuracy: Float = 0f,
    val imageLocalPath: String? = null,
    val imageUrl: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val status: AlertStatus = AlertStatus.REPORTED,
    val severity: AlertSeverity = AlertSeverity.MEDIUM,
    val aiSummary: String? = null,
    val aiRecommendation: String? = null,
    val syncStatus: SyncStatus = SyncStatus.PENDING
)

/**
 * Types of environmental alerts users can report.
 */
enum class AlertType(val displayName: String, val emoji: String, val colorHex: String) {
    FOREST_FIRE("Forest Fire", "🔥", "#FF5722"),
    LANDSLIDE("Landslide", "⛰️", "#795548"),
    ILLEGAL_TREE_CUTTING("Illegal Tree Cutting", "🌳", "#4CAF50"),
    WILDLIFE_SIGHTING("Wildlife Sighting", "🐘", "#FF9800");

    companion object {
        fun fromString(value: String): AlertType =
            values().firstOrNull { it.name == value } ?: FOREST_FIRE
    }
}

/**
 * Status lifecycle of an alert report.
 */
enum class AlertStatus(val displayName: String, val colorHex: String) {
    REPORTED("Reported", "#2196F3"),
    VERIFIED("Verified", "#9C27B0"),
    TEAM_DISPATCHED("Team Dispatched", "#FF9800"),
    RESOLVED("Resolved", "#4CAF50");

    companion object {
        fun fromString(value: String): AlertStatus =
            values().firstOrNull { it.name == value } ?: REPORTED
    }
}

/**
 * AI-predicted severity level.
 */
enum class AlertSeverity(val displayName: String, val colorHex: String) {
    LOW("Low", "#4CAF50"),
    MEDIUM("Medium", "#FF9800"),
    HIGH("High", "#F44336");

    companion object {
        fun fromString(value: String): AlertSeverity =
            values().firstOrNull { it.name == value } ?: MEDIUM
    }
}

/**
 * Sync state of a report with Firebase.
 */
enum class SyncStatus {
    PENDING,    // Not yet synced
    SYNCING,    // Currently uploading
    SYNCED,     // Successfully uploaded
    FAILED      // Upload failed, will retry
}

/**
 * Domain model for authenticated user.
 */
data class User(
    val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String? = null,
    val reportsCount: Int = 0,
    val joinedAt: Long = System.currentTimeMillis()
)

/**
 * Domain model for GPS location data.
 */
data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Domain model for status timeline events.
 */
data class StatusEvent(
    val status: AlertStatus,
    val timestamp: Long,
    val note: String? = null
)

/**
 * AI analysis result for an image.
 */
data class AiAnalysisResult(
    val detectedType: AlertType?,
    val confidence: Float,
    val summary: String,
    val recommendation: String,
    val severity: AlertSeverity
)
