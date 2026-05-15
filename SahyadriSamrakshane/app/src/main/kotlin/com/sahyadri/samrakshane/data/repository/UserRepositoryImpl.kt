package com.sahyadri.samrakshane.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.sahyadri.samrakshane.data.local.AlertReportDao
import com.sahyadri.samrakshane.data.local.UserDao
import com.sahyadri.samrakshane.domain.model.User
import com.sahyadri.samrakshane.domain.repository.UserRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val userDao: UserDao,
    private val alertReportDao: AlertReportDao
) : UserRepository {

    override suspend fun getUserProfile(uid: String): Result<User> = runCatching {
        // Try local cache first
        userDao.getUserById(uid)?.let { entity ->
            return Result.success(
                User(
                    uid = entity.uid,
                    email = entity.email,
                    displayName = entity.displayName,
                    photoUrl = entity.photoUrl,
                    reportsCount = entity.reportsCount,
                    joinedAt = entity.joinedAt
                )
            )
        }
        // Fallback to Firebase Auth
        val fbUser = firebaseAuth.currentUser
            ?: throw IllegalStateException("No authenticated user")
        User(
            uid = fbUser.uid,
            email = fbUser.email ?: "",
            displayName = fbUser.displayName ?: "Eco Warrior",
            photoUrl = fbUser.photoUrl?.toString()
        )
    }

    override suspend fun updateProfile(name: String, photoUrl: String?): Result<Unit> =
        runCatching {
            val fbUser = firebaseAuth.currentUser
                ?: throw IllegalStateException("No authenticated user")

            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .apply { photoUrl?.let { setPhotoUri(android.net.Uri.parse(it)) } }
                .build()

            fbUser.updateProfile(profileUpdates).await()
        }

    override suspend fun getReportCount(uid: String): Result<Int> = runCatching {
        alertReportDao.getReportCountForUser(uid)
    }
}
