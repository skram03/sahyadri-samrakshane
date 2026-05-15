package com.sahyadri.samrakshane.ui.report

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadri.samrakshane.domain.model.*
import com.sahyadri.samrakshane.domain.usecase.SubmitReportUseCase
import com.sahyadri.samrakshane.services.AiAnalysisService
import com.sahyadri.samrakshane.services.LocationService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class ReportUiState(
    val selectedAlertType: AlertType? = null,
    val description: String = "",
    val capturedImageUri: Uri? = null,
    val capturedImagePath: String? = null,
    val location: LocationData? = null,
    val isFetchingLocation: Boolean = false,
    val isAnalyzingImage: Boolean = false,
    val isSubmitting: Boolean = false,
    val aiResult: AiAnalysisResult? = null,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val step: ReportStep = ReportStep.SELECT_TYPE
)

enum class ReportStep { SELECT_TYPE, CAPTURE_PHOTO, REVIEW_SUBMIT }

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val submitReportUseCase: SubmitReportUseCase,
    private val locationService: LocationService,
    private val aiAnalysisService: AiAnalysisService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    fun selectAlertType(type: AlertType) {
        _uiState.update { it.copy(selectedAlertType = type, step = ReportStep.CAPTURE_PHOTO) }
    }

    fun onDescriptionChanged(text: String) {
        _uiState.update { it.copy(description = text) }
    }

    fun onImageCaptured(uri: Uri, filePath: String) {
        _uiState.update { it.copy(capturedImageUri = uri, capturedImagePath = filePath, step = ReportStep.REVIEW_SUBMIT) }
        fetchLocation()
        analyzeImage(filePath)
    }

    private fun fetchLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingLocation = true) }
            try {
                val location = locationService.getCurrentLocation()
                _uiState.update { it.copy(location = location, isFetchingLocation = false) }
            } catch (e: Exception) {
                Timber.e(e, "Failed to fetch location")
                _uiState.update { it.copy(isFetchingLocation = false, errorMessage = "Could not fetch GPS location. Please enable location services.") }
            }
        }
    }

    private fun analyzeImage(path: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingImage = true) }
            val result = aiAnalysisService.analyzeImage(path)
            _uiState.update { state ->
                state.copy(
                    isAnalyzingImage = false,
                    aiResult = result,
                    // Auto-suggest alert type if not matching
                    selectedAlertType = result.detectedType ?: state.selectedAlertType
                )
            }
        }
    }

    fun retryLocation() = fetchLocation()

    fun submitReport() {
        val state = _uiState.value
        if (state.capturedImagePath == null) {
            _uiState.update { it.copy(errorMessage = "Please capture a photo first") }
            return
        }
        val location = state.location ?: run {
            _uiState.update { it.copy(errorMessage = "GPS location is required. Please wait or retry.") }
            return
        }
        val alertType = state.selectedAlertType ?: run {
            _uiState.update { it.copy(errorMessage = "Please select an alert type") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val report = AlertReport(
                alertType = alertType,
                description = state.description,
                latitude = location.latitude,
                longitude = location.longitude,
                locationAccuracy = location.accuracy,
                imageLocalPath = state.capturedImagePath,
                severity = state.aiResult?.severity ?: AlertSeverity.MEDIUM,
                aiSummary = state.aiResult?.summary,
                aiRecommendation = state.aiResult?.recommendation
            )
            submitReportUseCase(report)
                .onSuccess { _uiState.update { it.copy(isSubmitting = false, isSuccess = true) } }
                .onFailure { e -> _uiState.update { it.copy(isSubmitting = false, errorMessage = e.message ?: "Failed to submit report") } }
        }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }
    fun goBack() = _uiState.update { state ->
        when (state.step) {
            ReportStep.CAPTURE_PHOTO -> state.copy(step = ReportStep.SELECT_TYPE)
            ReportStep.REVIEW_SUBMIT -> state.copy(step = ReportStep.CAPTURE_PHOTO)
            else -> state
        }
    }
}
