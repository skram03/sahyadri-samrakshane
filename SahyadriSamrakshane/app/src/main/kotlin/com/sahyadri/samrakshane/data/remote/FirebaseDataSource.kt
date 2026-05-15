package com.sahyadri.samrakshane.data.remote

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.sahyadri.samrakshane.domain.model.AlertReport
import com.sahyadri.samrakshane.domain.model.AlertStatus
import com.sahyadri.samrakshane.domain.model.AlertType
import com.sahyadri.samrakshane.domain.model.AlertSeverity
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    companion object {
        const val COLLECTION_ALERTS = "alerts"
        const val COLLECTION_USERS = "users"
        const val STORAGE_ALERTS = "alert_images"
    }

    /**
     * Upload report image to Firebase Storage.
     * Returns the download URL.
     */
    suspend fun uploadImage(reportId: String, imagePath: String): Result<String> = runCatching {
        val file = File(imagePath)
        require(file.exists()) { "Image file not found: $imagePath" }

        val ref = storage.reference
            .child(STORAGE_ALERTS)
            .child("$reportId.jpg")

        ref.putFile(Uri.fromFile(file)).await()
        ref.downloadUrl.await().toString()
    }

    /**
     * Save alert report to Firestore.
     */
    suspend fun saveReport(report: AlertReport, imageUrl: String): Result<String> = runCatching {
        val data = hashMapOf(
            "id" to report.id,
            "userId" to report.userId,
            "alertType" to report.alertType.name,
            "description" to report.description,
            "latitude" to report.latitude,
            "longitude" to report.longitude,
            "locationAccuracy" to report.locationAccuracy,
            "imageUrl" to imageUrl,
            "timestamp" to report.timestamp,
            "status" to report.status.name,
            "severity" to report.severity.name,
            "aiSummary" to report.aiSummary,
            "aiRecommendation" to report.aiRecommendation
        )
        firestore.collection(COLLECTION_ALERTS)
            .document(report.id)
            .set(data)
            .await()
        report.id
    }

    /**
     * Fetch all reports for a user from Firestore.
     */
    suspend fun getReportsForUser(userId: String): Result<List<AlertReport>> = runCatching {
        val snapshot = firestore.collection(COLLECTION_ALERTS)
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(100)
            .get()
            .await()

        snapshot.documents.mapNotNull { doc ->
            try {
                AlertReport(
                    id = doc.getString("id") ?: doc.id,
                    userId = doc.getString("userId") ?: "",
                    alertType = AlertType.fromString(doc.getString("alertType") ?: ""),
                    description = doc.getString("description") ?: "",
                    latitude = doc.getDouble("latitude") ?: 0.0,
                    longitude = doc.getDouble("longitude") ?: 0.0,
                    locationAccuracy = (doc.getDouble("locationAccuracy") ?: 0.0).toFloat(),
                    imageUrl = doc.getString("imageUrl"),
                    timestamp = doc.getLong("timestamp") ?: 0L,
                    status = AlertStatus.fromString(doc.getString("status") ?: ""),
                    severity = AlertSeverity.fromString(doc.getString("severity") ?: ""),
                    aiSummary = doc.getString("aiSummary"),
                    aiRecommendation = doc.getString("aiRecommendation")
                )
            } catch (e: Exception) {
                Timber.e(e, "Error parsing report document ${doc.id}")
                null
            }
        }
    }

    /**
     * Save/update user profile in Firestore.
     */
    suspend fun saveUserProfile(
        uid: String,
        email: String,
        displayName: String,
        photoUrl: String?
    ): Result<Unit> = runCatching {
        val data = hashMapOf(
            "uid" to uid,
            "email" to email,
            "displayName" to displayName,
            "photoUrl" to photoUrl,
            "updatedAt" to System.currentTimeMillis()
        )
        firestore.collection(COLLECTION_USERS)
            .document(uid)
            .set(data)
            .await()
    }
}
