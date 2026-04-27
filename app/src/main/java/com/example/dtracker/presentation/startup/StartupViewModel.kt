package com.example.dtracker.presentation.startup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dtracker.domain.usecase.ObserveStartupStateUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class StartupViewModel(
    observeStartupStateUseCase: ObserveStartupStateUseCase
) : ViewModel() {
    val uiState: StateFlow<StartupUiState> = observeStartupStateUseCase()
        .map { domainState ->
            StartupUiState(
                title = domainState.title,
                isLoading = !domainState.isReady
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StartupUiState(isLoading = true)
        )
}
