package com.sahyadri.samrakshane.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.sahyadri.samrakshane.domain.model.*
import com.sahyadri.samrakshane.domain.repository.AlertRepository
import com.sahyadri.samrakshane.domain.repository.AuthRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class SubmitReportUseCaseTest {

    private lateinit var alertRepository: AlertRepository
    private lateinit var submitReportUseCase: SubmitReportUseCase

    @Before
    fun setUp() {
        alertRepository = mockk()
        submitReportUseCase = SubmitReportUseCase(alertRepository)
    }

    @Test
    fun `submit fails when no image is provided`() = runTest {
        val report = AlertReport(
            alertType = AlertType.FOREST_FIRE,
            latitude = 13.0,
            longitude = 75.0,
            imageLocalPath = null,
            imageUrl = null
        )
        val result = submitReportUseCase(report)
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()?.message).contains("Photo evidence")
    }

    @Test
    fun `submit fails when no GPS location`() = runTest {
        val report = AlertReport(
            alertType = AlertType.FOREST_FIRE,
            latitude = 0.0,
            longitude = 0.0,
            imageLocalPath = "/path/to/image.jpg"
        )
        val result = submitReportUseCase(report)
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()?.message).contains("GPS location")
    }

    @Test
    fun `submit succeeds with valid report`() = runTest {
        val report = AlertReport(
            alertType = AlertType.FOREST_FIRE,
            latitude = 13.5,
            longitude = 75.2,
            imageLocalPath = "/path/to/image.jpg"
        )
        coEvery { alertRepository.submitReport(report) } returns Result.success(report.id)

        val result = submitReportUseCase(report)
        assertThat(result.isSuccess).isTrue()
        coVerify(exactly = 1) { alertRepository.submitReport(report) }
    }
}

class SignUpUseCaseTest {

    private lateinit var authRepository: AuthRepository
    private lateinit var signUpUseCase: SignUpWithEmailUseCase

    @Before
    fun setUp() {
        authRepository = mockk()
        signUpUseCase = SignUpWithEmailUseCase(authRepository)
    }

    @Test
    fun `sign up fails with invalid email`() = runTest {
        val result = signUpUseCase("notanemail", "password123", "Test User")
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()?.message).contains("Invalid email")
    }

    @Test
    fun `sign up fails with short password`() = runTest {
        val result = signUpUseCase("user@test.com", "12345", "Test User")
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()?.message).contains("6 characters")
    }

    @Test
    fun `sign up fails with empty name`() = runTest {
        val result = signUpUseCase("user@test.com", "password123", "")
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()?.message).contains("Name")
    }

    @Test
    fun `sign up succeeds with valid credentials`() = runTest {
        val user = User("uid123", "user@test.com", "Test User")
        coEvery { authRepository.signUpWithEmail(any(), any(), any()) } returns Result.success(user)

        val result = signUpUseCase("user@test.com", "password123", "Test User")
        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()?.email).isEqualTo("user@test.com")
    }
}

class AlertTypeTest {

    @Test
    fun `fromString returns correct type`() {
        assertThat(AlertType.fromString("FOREST_FIRE")).isEqualTo(AlertType.FOREST_FIRE)
        assertThat(AlertType.fromString("LANDSLIDE")).isEqualTo(AlertType.LANDSLIDE)
        assertThat(AlertType.fromString("WILDLIFE_SIGHTING")).isEqualTo(AlertType.WILDLIFE_SIGHTING)
    }

    @Test
    fun `fromString returns default for unknown value`() {
        assertThat(AlertType.fromString("UNKNOWN_TYPE")).isEqualTo(AlertType.FOREST_FIRE)
    }
}

class AlertStatusTest {

    @Test
    fun `status ordering is correct`() {
        val statuses = AlertStatus.values()
        assertThat(statuses[0]).isEqualTo(AlertStatus.REPORTED)
        assertThat(statuses[1]).isEqualTo(AlertStatus.VERIFIED)
        assertThat(statuses[2]).isEqualTo(AlertStatus.TEAM_DISPATCHED)
        assertThat(statuses[3]).isEqualTo(AlertStatus.RESOLVED)
    }

    @Test
    fun `every status has a non-empty display name`() {
        AlertStatus.values().forEach { status ->
            assertThat(status.displayName).isNotEmpty()
        }
    }

    @Test
    fun `every status has a valid hex color`() {
        AlertStatus.values().forEach { status ->
            assertThat(status.colorHex).startsWith("#")
            assertThat(status.colorHex).hasLength(7)
        }
    }
}
