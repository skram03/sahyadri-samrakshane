package com.sahyadri.samrakshane.ui.auth.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadri.samrakshane.domain.usecase.GetAuthStateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val getAuthStateUseCase: GetAuthStateUseCase
) : ViewModel() {

    enum class AuthState { LOADING, AUTHENTICATED, UNAUTHENTICATED }

    private val _authState = MutableStateFlow(AuthState.LOADING)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        viewModelScope.launch {
            getAuthStateUseCase()
                .take(1)
                .collect { user ->
                    _authState.value = if (user != null)
                        AuthState.AUTHENTICATED
                    else
                        AuthState.UNAUTHENTICATED
                }
        }
    }
}
