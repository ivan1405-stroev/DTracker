package com.example.dtracker.data.storage

import com.example.dtracker.domain.model.AppStartupState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryStartupStorage {
    private val internalState = MutableStateFlow(AppStartupState())
    val state: StateFlow<AppStartupState> = internalState.asStateFlow()
}
