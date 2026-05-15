package com.sahyadri.samrakshane.data.local.entity

import androidx.room.*
import com.sahyadri.samrakshane.domain.model.*
import kotlinx.coroutines.flow.Flow

// ─── Entities ────────────────────────────────────────────────────────────────

@Entity(tableName = "alert_reports")
data class AlertReportEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val alertType: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val locationAccuracy: Float,
    val imageLocalPath: String?,
    val imageUrl: String?,
    val timestamp: Long,
    val status: String,
    val severity: String,
    val aiSummary: String?,
    val aiRecommendation: String?,
    val syncStatus: String
)

@Entity(tableName = "pending_sync")
data class PendingSyncEntity(
    @PrimaryKey val reportId: String,
    val retryCount: Int = 0,
    val lastAttempt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String?,
    val reportsCount: Int,
    val joinedAt: Long
)

// ─── Mappers ─────────────────────────────────────────────────────────────────

fun AlertReportEntity.toDomain(): AlertReport = AlertReport(
    id = id,
    userId = userId,
    alertType = AlertType.fromString(alertType),
    description = description,
    latitude = latitude,
    longitude = longitude,
    locationAccuracy = locationAccuracy,
    imageLocalPath = imageLocalPath,
    imageUrl = imageUrl,
    timestamp = timestamp,
    status = AlertStatus.fromString(status),
    severity = AlertSeverity.fromString(severity),
    aiSummary = aiSummary,
    aiRecommendation = aiRecommendation,
    syncStatus = SyncStatus.valueOf(syncStatus)
)

fun AlertReport.toEntity(): AlertReportEntity = AlertReportEntity(
    id = id,
    userId = userId,
    alertType = alertType.name,
    description = description,
    latitude = latitude,
    longitude = longitude,
    locationAccuracy = locationAccuracy,
    imageLocalPath = imageLocalPath,
    imageUrl = imageUrl,
    timestamp = timestamp,
    status = status.name,
    severity = severity.name,
    aiSummary = aiSummary,
    aiRecommendation = aiRecommendation,
    syncStatus = syncStatus.name
)

fun UserEntity.toDomain(): User = User(
    uid = uid,
    email = email,
    displayName = displayName,
    photoUrl = photoUrl,
    reportsCount = reportsCount,
    joinedAt = joinedAt
)

fun User.toEntity(): UserEntity = UserEntity(
    uid = uid,
    email = email,
    displayName = displayName,
    photoUrl = photoUrl,
    reportsCount = reportsCount,
    joinedAt = joinedAt
)

// ─── DAOs ─────────────────────────────────────────────────────────────────────

@Dao
interface AlertReportDao {

    @Query("SELECT * FROM alert_reports ORDER BY timestamp DESC")
    fun getAllReportsStream(): Flow<List<AlertReportEntity>>

    @Query("SELECT * FROM alert_reports WHERE id = :id")
    fun getReportByIdStream(id: String): Flow<AlertReportEntity?>

    @Query("SELECT * FROM alert_reports WHERE syncStatus = 'PENDING' OR syncStatus = 'FAILED'")
    suspend fun getPendingReports(): List<AlertReportEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: AlertReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReports(reports: List<AlertReportEntity>)

    @Query("UPDATE alert_reports SET syncStatus = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: String, status: String)

    @Query("UPDATE alert_reports SET imageUrl = :url, syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun updateImageUrlAndSync(id: String, url: String)

    @Query("UPDATE alert_reports SET status = :status WHERE id = :id")
    suspend fun updateAlertStatus(id: String, status: String)

    @Delete
    suspend fun deleteReport(report: AlertReportEntity)

    @Query("DELETE FROM alert_reports WHERE id = :id")
    suspend fun deleteReportById(id: String)

    @Query("SELECT COUNT(*) FROM alert_reports WHERE userId = :userId")
    suspend fun getReportCountForUser(userId: String): Int
}

@Dao
interface PendingSyncDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PendingSyncEntity)

    @Query("SELECT * FROM pending_sync ORDER BY createdAt ASC")
    suspend fun getAllPending(): List<PendingSyncEntity>

    @Query("DELETE FROM pending_sync WHERE reportId = :reportId")
    suspend fun delete(reportId: String)

    @Query("UPDATE pending_sync SET retryCount = retryCount + 1, lastAttempt = :time WHERE reportId = :reportId")
    suspend fun incrementRetry(reportId: String, time: Long = System.currentTimeMillis())

    @Query("SELECT COUNT(*) FROM pending_sync")
    fun getPendingCount(): Flow<Int>
}

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE uid = :uid")
    suspend fun getUserById(uid: String): UserEntity?

    @Query("DELETE FROM users")
    suspend fun clearAll()
}
