package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.Battle
import com.example.dtracker.domain.repository.BattlesRepository
import kotlinx.coroutines.flow.Flow

class ObserveBattlesUseCase(
    private val battlesRepository: BattlesRepository
) {
    operator fun invoke(): Flow<List<Battle>> = battlesRepository.observeBattles()
}
