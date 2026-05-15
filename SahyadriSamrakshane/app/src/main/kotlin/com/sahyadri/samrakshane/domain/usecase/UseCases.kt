package com.sahyadri.samrakshane.domain.usecase

import com.sahyadri.samrakshane.domain.model.*
import com.sahyadri.samrakshane.domain.repository.AlertRepository
import com.sahyadri.samrakshane.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

// ─── Authentication Use Cases ────────────────────────────────────────────────

class SignInWithEmailUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<User> =
        authRepository.signInWithEmail(email, password)
}

class SignUpWithEmailUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String, name: String): Result<User> {
        if (email.isBlank() || !email.contains("@")) return Result.failure(
            IllegalArgumentException("Invalid email address")
        )
        if (password.length < 6) return Result.failure(
            IllegalArgumentException("Password must be at least 6 characters")
        )
        if (name.isBlank()) return Result.failure(
            IllegalArgumentException("Name cannot be empty")
        )
        return authRepository.signUpWithEmail(email, password, name)
    }
}

class SignInWithGoogleUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(idToken: String): Result<User> =
        authRepository.signInWithGoogle(idToken)
}

class SendPasswordResetUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String): Result<Unit> =
        authRepository.sendPasswordReset(email)
}

class SignOutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke() = authRepository.signOut()
}

class GetAuthStateUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<User?> = authRepository.getAuthStateStream()
}

// ─── Report Use Cases ────────────────────────────────────────────────────────

class SubmitReportUseCase @Inject constructor(
    private val alertRepository: AlertRepository
) {
    suspend operator fun invoke(report: AlertReport): Result<String> {
        // Validation
        if (report.imageLocalPath == null && report.imageUrl == null) {
            return Result.failure(IllegalArgumentException("Photo evidence is required"))
        }
        if (report.latitude == 0.0 && report.longitude == 0.0) {
            return Result.failure(IllegalArgumentException("GPS location is required"))
        }
        return alertRepository.submitReport(report)
    }
}

class GetReportsStreamUseCase @Inject constructor(
    private val alertRepository: AlertRepository
) {
    operator fun invoke(): Flow<List<AlertReport>> = alertRepository.getReportsStream()
}

class GetReportByIdUseCase @Inject constructor(
    private val alertRepository: AlertRepository
) {
    operator fun invoke(id: String): Flow<AlertReport?> =
        alertRepository.getReportByIdStream(id)
}

class SyncReportsUseCase @Inject constructor(
    private val alertRepository: AlertRepository
) {
    suspend operator fun invoke(): Result<Unit> = alertRepository.syncReports()
}

class GetNearbyReportsUseCase @Inject constructor(
    private val alertRepository: AlertRepository
) {
    suspend operator fun invoke(lat: Double, lng: Double, radiusKm: Double = 50.0): List<AlertReport> =
        alertRepository.getNearbyReports(lat, lng, radiusKm)
}
