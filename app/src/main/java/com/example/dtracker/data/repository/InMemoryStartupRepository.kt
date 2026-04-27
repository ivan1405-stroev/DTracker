package com.example.dtracker.data.repository

import com.example.dtracker.data.storage.InMemoryStartupStorage
import com.example.dtracker.domain.model.AppStartupState
import com.example.dtracker.domain.repository.StartupRepository
import kotlinx.coroutines.flow.Flow

class InMemoryStartupRepository(
    private val storage: InMemoryStartupStorage
) : StartupRepository {
    override fun observeStartupState(): Flow<AppStartupState> = storage.state
}
