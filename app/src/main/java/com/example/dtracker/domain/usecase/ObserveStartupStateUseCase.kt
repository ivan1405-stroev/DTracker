package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.AppStartupState
import com.example.dtracker.domain.repository.StartupRepository
import kotlinx.coroutines.flow.Flow

class ObserveStartupStateUseCase(
    private val startupRepository: StartupRepository
) {
    operator fun invoke(): Flow<AppStartupState> = startupRepository.observeStartupState()
}
