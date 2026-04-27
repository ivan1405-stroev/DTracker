package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.repository.BattlesRepository

class ObserveBattleParticipantsUseCase(
    private val battlesRepository: BattlesRepository
) {
    operator fun invoke(battleId: String) = battlesRepository.observeBattleParticipants(battleId)
}
