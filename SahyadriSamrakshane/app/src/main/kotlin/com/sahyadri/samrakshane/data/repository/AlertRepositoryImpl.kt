package com.sahyadri.samrakshane.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.sahyadri.samrakshane.data.local.AlertReportDao
import com.sahyadri.samrakshane.data.local.PendingSyncDao
import com.sahyadri.samrakshane.data.local.entity.*
import com.sahyadri.samrakshane.data.remote.FirebaseDataSource
import com.sahyadri.samrakshane.domain.model.*
import com.sahyadri.samrakshane.domain.repository.AlertRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

@Singleton
class AlertRepositoryImpl @Inject constructor(
    private val alertReportDao: AlertReportDao,
    private val pendingSyncDao: PendingSyncDao,
    private val firebaseDataSource: FirebaseDataSource,
    private val auth: FirebaseAuth
) : AlertRepository {

    override fun getReportsStream(): Flow<List<AlertReport>> =
        alertReportDao.getAllReportsStream().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getReportByIdStream(id: String): Flow<AlertReport?> =
        alertReportDao.getReportByIdStream(id).map { it?.toDomain() }

    override suspend fun submitReport(report: AlertReport): Result<String> = runCatching {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("User not authenticated")
        val reportWithUser = report.copy(userId = uid, syncStatus = SyncStatus.PENDING)

        // 1. Save to local Room DB immediately (offline-first)
        alertReportDao.insertReport(reportWithUser.toEntity())

        // 2. Add to pending sync queue
        pendingSyncDao.insert(PendingSyncEntity(reportId = reportWithUser.id))

        Timber.d("Report saved locally: ${reportWithUser.id}")
        reportWithUser.id
    }

    override suspend fun syncReports(): Result<Unit> = runCatching {
        val pending = pendingSyncDao.getAllPending()
        Timber.d("Syncing ${pending.size} pending reports")

        val pendingEntities = alertReportDao.getPendingReports()
        for (entity in pendingEntities) {
            try {
                val report = entity.toDomain()
                alertReportDao.updateSyncStatus(report.id, SyncStatus.SYNCING.name)

                // Upload image if local path available
                val imageUrl = if (!report.imageLocalPath.isNullOrEmpty()) {
                    firebaseDataSource.uploadImage(report.id, report.imageLocalPath).getOrThrow()
                } else {
                    report.imageUrl ?: ""
                }

                // Save to Firestore
                firebaseDataSource.saveReport(report, imageUrl).getOrThrow()

                // Update local DB
                alertReportDao.updateImageUrlAndSync(report.id, imageUrl)
                pendingSyncDao.delete(report.id)

                Timber.d("Report synced: ${report.id}")
            } catch (e: Exception) {
                Timber.e(e, "Failed to sync report: ${entity.id}")
                alertReportDao.updateSyncStatus(entity.id, SyncStatus.FAILED.name)
                pendingSyncDao.incrementRetry(entity.id)
            }
        }
    }

    override suspend fun getPendingReports(): List<AlertReport> =
        alertReportDao.getPendingReports().map { it.toDomain() }

    override suspend fun updateSyncStatus(id: String, status: SyncStatus) {
        alertReportDao.updateSyncStatus(id, status.name)
    }

    override suspend fun deleteReport(id: String) {
        alertReportDao.deleteReportById(id)
        pendingSyncDao.delete(id)
    }

    /**
     * Returns reports within [radiusKm] km using Haversine formula.
     */
    override suspend fun getNearbyReports(
        lat: Double,
        lng: Double,
        radiusKm: Double
    ): List<AlertReport> {
        val all = alertReportDao.getPendingReports().map { it.toDomain() }
        return all.filter { report ->
            haversineDistance(lat, lng, report.latitude, report.longitude) <= radiusKm
        }
    }

    private fun haversineDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val R = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)
        return R * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}
