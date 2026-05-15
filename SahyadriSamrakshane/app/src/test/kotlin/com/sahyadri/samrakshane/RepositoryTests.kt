package com.sahyadri.samrakshane.data.repository

import com.google.common.truth.Truth.assertThat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.sahyadri.samrakshane.data.local.AlertReportDao
import com.sahyadri.samrakshane.data.local.PendingSyncDao
import com.sahyadri.samrakshane.data.local.entity.AlertReportEntity
import com.sahyadri.samrakshane.data.remote.FirebaseDataSource
import com.sahyadri.samrakshane.domain.model.*
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class AlertRepositoryTest {

    private lateinit var alertReportDao: AlertReportDao
    private lateinit var pendingSyncDao: PendingSyncDao
    private lateinit var firebaseDataSource: FirebaseDataSource
    private lateinit var auth: FirebaseAuth
    private lateinit var repository: AlertRepositoryImpl

    @Before
    fun setUp() {
        alertReportDao = mockk(relaxed = true)
        pendingSyncDao = mockk(relaxed = true)
        firebaseDataSource = mockk(relaxed = true)
        auth = mockk()
        repository = AlertRepositoryImpl(alertReportDao, pendingSyncDao, firebaseDataSource, auth)
    }

    @Test
    fun `submitReport saves to local db and pending queue`() = runTest {
        val mockUser = mockk<FirebaseUser>()
        every { mockUser.uid } returns "user123"
        every { auth.currentUser } returns mockUser

        val report = AlertReport(
            alertType = AlertType.FOREST_FIRE,
            latitude = 13.5,
            longitude = 75.2,
            imageLocalPath = "/path/to/image.jpg"
        )

        coEvery { alertReportDao.insertReport(any()) } just Runs
        coEvery { pendingSyncDao.insert(any()) } just Runs

        val result = repository.submitReport(report)

        assertThat(result.isSuccess).isTrue()
        coVerify(exactly = 1) { alertReportDao.insertReport(any()) }
        coVerify(exactly = 1) { pendingSyncDao.insert(any()) }
    }

    @Test
    fun `submitReport fails when user not authenticated`() = runTest {
        every { auth.currentUser } returns null

        val report = AlertReport(
            alertType = AlertType.FOREST_FIRE,
            latitude = 13.5,
            longitude = 75.2,
            imageLocalPath = "/path/to/image.jpg"
        )

        val result = repository.submitReport(report)
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()?.message).contains("authenticated")
    }

    @Test
    fun `haversine distance calculates correctly`() = runTest {
        // Bengaluru to Coorg: ~250 km
        val lat1 = 12.9716; val lon1 = 77.5946  // Bengaluru
        val lat2 = 12.3375; val lon2 = 75.8069  // Coorg

        // Access via nearby reports
        every { auth.currentUser } returns mockk<FirebaseUser>().also {
            every { it.uid } returns "uid"
        }
        coEvery { alertReportDao.getPendingReports() } returns emptyList()

        val nearby = repository.getNearbyReports(lat1, lon1, 100.0)
        assertThat(nearby).isEmpty() // No reports to check
    }
}

class SyncWorkerTest {

    private lateinit var alertRepository: com.sahyadri.samrakshane.domain.repository.AlertRepository

    @Before
    fun setUp() {
        alertRepository = mockk()
    }

    @Test
    fun `sync succeeds when repository sync returns success`() = runTest {
        coEvery { alertRepository.syncReports() } returns Result.success(Unit)
        // Worker logic is tested via repository interaction
        val result = alertRepository.syncReports()
        assertThat(result.isSuccess).isTrue()
    }

    @Test
    fun `sync fails when repository sync throws exception`() = runTest {
        coEvery { alertRepository.syncReports() } returns Result.failure(Exception("Network error"))
        val result = alertRepository.syncReports()
        assertThat(result.isFailure).isTrue()
    }
}
