package com.sahyadri.samrakshane.domain.repository

import com.sahyadri.samrakshane.domain.model.*
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for alert reports.
 * Follows Repository pattern – hides data source details from domain/UI layers.
 */
interface AlertRepository {

    /** Observe all reports for the current user (offline-first). */
    fun getReportsStream(): Flow<List<AlertReport>>

    /** Observe a single report by ID, with real-time status updates. */
    fun getReportByIdStream(id: String): Flow<AlertReport?>

    /** Submit a new report (saves locally, then queues for sync). */
    suspend fun submitReport(report: AlertReport): Result<String>

    /** Fetch reports from Firestore and update local DB. */
    suspend fun syncReports(): Result<Unit>

    /** Get all pending (unsynced) reports. */
    suspend fun getPendingReports(): List<AlertReport>

    /** Update a report's sync status locally. */
    suspend fun updateSyncStatus(id: String, status: SyncStatus)

    /** Delete a report by ID. */
    suspend fun deleteReport(id: String)

    /** Get nearby reports within [radiusKm] km. */
    suspend fun getNearbyReports(lat: Double, lng: Double, radiusKm: Double): List<AlertReport>
}

/**
 * Repository interface for authentication.
 */
interface AuthRepository {

    /** Current authenticated user, or null if not signed in. */
    val currentUser: User?

    /** Stream of auth state changes. */
    fun getAuthStateStream(): Flow<User?>

    /** Sign in with email and password. */
    suspend fun signInWithEmail(email: String, password: String): Result<User>

    /** Register a new account. */
    suspend fun signUpWithEmail(email: String, password: String, name: String): Result<User>

    /** Sign in with Google credential token. */
    suspend fun signInWithGoogle(idToken: String): Result<User>

    /** Send password reset email. */
    suspend fun sendPasswordReset(email: String): Result<Unit>

    /** Sign out. */
    suspend fun signOut()
}

/**
 * Repository interface for user profiles.
 */
interface UserRepository {

    /** Get the current user's profile. */
    suspend fun getUserProfile(uid: String): Result<User>

    /** Update user display name. */
    suspend fun updateProfile(name: String, photoUrl: String?): Result<Unit>

    /** Get user's total report count. */
    suspend fun getReportCount(uid: String): Result<Int>
}
