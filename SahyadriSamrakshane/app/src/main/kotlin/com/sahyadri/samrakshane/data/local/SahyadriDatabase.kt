package com.sahyadri.samrakshane.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sahyadri.samrakshane.data.local.entity.*

/**
 * Main Room database for Sahyadri Samrakshane.
 * Version history tracked for safe migrations.
 */
@Database(
    entities = [
        AlertReportEntity::class,
        PendingSyncEntity::class,
        UserEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class SahyadriDatabase : RoomDatabase() {

    abstract fun alertReportDao(): AlertReportDao
    abstract fun pendingSyncDao(): PendingSyncDao
    abstract fun userDao(): UserDao

    companion object {
        const val DATABASE_NAME = "sahyadri_db"
    }
}
