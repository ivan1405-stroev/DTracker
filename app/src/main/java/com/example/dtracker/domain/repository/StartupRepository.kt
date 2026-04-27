package com.example.dtracker.domain.repository

import com.example.dtracker.domain.model.AppStartupState
import kotlinx.coroutines.flow.Flow

interface StartupRepository {
    fun observeStartupState(): Flow<AppStartupState>
}
