package com.sahyadri.samrakshane.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadri.samrakshane.domain.model.AlertReport
import com.sahyadri.samrakshane.domain.model.User
import com.sahyadri.samrakshane.domain.repository.AuthRepository
import com.sahyadri.samrakshane.domain.usecase.GetReportsStreamUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class HomeUiState(
    val user: User? = null,
    val recentReports: List<AlertReport> = emptyList(),
    val isLoading: Boolean = true,
    val pendingCount: Int = 0
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getReportsStream: GetReportsStreamUseCase
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        getReportsStream(),
        flowOf(authRepository.currentUser)
    ) { reports, user ->
        HomeUiState(
            user = user,
            recentReports = reports.take(5),
            isLoading = false,
            pendingCount = reports.count { it.syncStatus.name == "PENDING" }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )
}
