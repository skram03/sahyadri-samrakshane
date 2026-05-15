package com.sahyadri.samrakshane.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import com.sahyadri.samrakshane.data.local.UserDao
import com.sahyadri.samrakshane.data.local.entity.toEntity
import com.sahyadri.samrakshane.data.remote.FirebaseDataSource
import com.sahyadri.samrakshane.domain.model.User
import com.sahyadri.samrakshane.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val userDao: UserDao,
    private val firebaseDataSource: FirebaseDataSource
) : AuthRepository {

    override val currentUser: User?
        get() = firebaseAuth.currentUser?.let { fbUser ->
            User(
                uid = fbUser.uid,
                email = fbUser.email ?: "",
                displayName = fbUser.displayName ?: "Eco Warrior",
                photoUrl = fbUser.photoUrl?.toString()
            )
        }

    override fun getAuthStateStream(): Flow<User?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(
                auth.currentUser?.let { fbUser ->
                    User(
                        uid = fbUser.uid,
                        email = fbUser.email ?: "",
                        displayName = fbUser.displayName ?: "Eco Warrior",
                        photoUrl = fbUser.photoUrl?.toString()
                    )
                }
            )
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override suspend fun signInWithEmail(email: String, password: String): Result<User> =
        runCatching {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val fbUser = result.user ?: throw IllegalStateException("Sign-in failed")
            val user = User(
                uid = fbUser.uid,
                email = fbUser.email ?: "",
                displayName = fbUser.displayName ?: "Eco Warrior",
                photoUrl = fbUser.photoUrl?.toString()
            )
            cacheUser(user)
            user
        }

    override suspend fun signUpWithEmail(
        email: String, password: String, name: String
    ): Result<User> = runCatching {
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        val fbUser = result.user ?: throw IllegalStateException("Sign-up failed")

        // Update display name
        fbUser.updateProfile(userProfileChangeRequest { displayName = name }).await()

        val user = User(uid = fbUser.uid, email = email, displayName = name)
        cacheUser(user)
        // Save to Firestore
        firebaseDataSource.saveUserProfile(fbUser.uid, email, name, null)
        user
    }

    override suspend fun signInWithGoogle(idToken: String): Result<User> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = firebaseAuth.signInWithCredential(credential).await()
        val fbUser = result.user ?: throw IllegalStateException("Google sign-in failed")
        val user = User(
            uid = fbUser.uid,
            email = fbUser.email ?: "",
            displayName = fbUser.displayName ?: "Eco Warrior",
            photoUrl = fbUser.photoUrl?.toString()
        )
        cacheUser(user)
        firebaseDataSource.saveUserProfile(
            fbUser.uid, fbUser.email ?: "", fbUser.displayName ?: "", fbUser.photoUrl?.toString()
        )
        user
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        firebaseAuth.sendPasswordResetEmail(email).await()
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
        userDao.clearAll()
        Timber.d("User signed out and local cache cleared")
    }

    private suspend fun cacheUser(user: User) {
        userDao.insertUser(user.toEntity())
    }
}
