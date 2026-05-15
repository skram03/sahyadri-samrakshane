package com.sahyadri.samrakshane.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.storage.FirebaseStorage
import com.sahyadri.samrakshane.data.local.AlertReportDao
import com.sahyadri.samrakshane.data.local.PendingSyncDao
import com.sahyadri.samrakshane.data.local.SahyadriDatabase
import com.sahyadri.samrakshane.data.local.UserDao
import com.sahyadri.samrakshane.data.remote.FirebaseDataSource
import com.sahyadri.samrakshane.data.repository.AlertRepositoryImpl
import com.sahyadri.samrakshane.data.repository.AuthRepositoryImpl
import com.sahyadri.samrakshane.domain.repository.AlertRepository
import com.sahyadri.samrakshane.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// ─── Database Module ──────────────────────────────────────────────────────────

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SahyadriDatabase =
        Room.databaseBuilder(
            context,
            SahyadriDatabase::class.java,
            SahyadriDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration() // Replace with proper migrations in production
            .build()

    @Provides
    fun provideAlertReportDao(db: SahyadriDatabase): AlertReportDao = db.alertReportDao()

    @Provides
    fun providePendingSyncDao(db: SahyadriDatabase): PendingSyncDao = db.pendingSyncDao()

    @Provides
    fun provideUserDao(db: SahyadriDatabase): UserDao = db.userDao()
}

// ─── Firebase Module ──────────────────────────────────────────────────────────

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance().also { db ->
        // Enable offline persistence for offline-first support
        db.firestoreSettings = firestoreSettings {
            isPersistenceEnabled = true
            cacheSizeBytes = 100L * 1024 * 1024 // 100 MB cache
        }
    }

    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage = FirebaseStorage.getInstance()
}

// ─── Repository Bindings ──────────────────────────────────────────────────────

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAlertRepository(impl: AlertRepositoryImpl): AlertRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}
