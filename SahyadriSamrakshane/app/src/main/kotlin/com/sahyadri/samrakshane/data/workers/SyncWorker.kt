package com.sahyadri.samrakshane.data.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.sahyadri.samrakshane.domain.repository.AlertRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * WorkManager worker that syncs pending offline reports to Firebase.
 * Triggered automatically when network connectivity is restored.
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val alertRepository: AlertRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Timber.d("SyncWorker: starting sync")
        return try {
            alertRepository.syncReports().fold(
                onSuccess = {
                    Timber.d("SyncWorker: sync completed successfully")
                    Result.success()
                },
                onFailure = { error ->
                    Timber.e(error, "SyncWorker: sync failed")
                    if (runAttemptCount < MAX_RETRIES) Result.retry()
                    else Result.failure()
                }
            )
        } catch (e: Exception) {
            Timber.e(e, "SyncWorker: unexpected error")
            if (runAttemptCount < MAX_RETRIES) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val WORK_NAME = "sahyadri_sync_work"
        const val PERIODIC_WORK_NAME = "sahyadri_periodic_sync"
        private const val MAX_RETRIES = 3

        /**
         * One-time sync triggered when network becomes available.
         */
        fun buildOneTimeRequest(): OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .build()

        /**
         * Periodic sync every 15 minutes when on network (background keep-alive).
         */
        fun buildPeriodicRequest(): PeriodicWorkRequest =
            PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()
    }
}
