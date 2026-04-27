package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.BattleCommands
import com.example.dtracker.domain.model.BattleState
import com.example.dtracker.domain.repository.BattlesRepository

class SortBattleParticipantsByInitiativeUseCase(
    private val battlesRepository: BattlesRepository
) {
    operator fun invoke(battleId: String) {
        val state = BattleState(participants = battlesRepository.getBattleParticipants(battleId))
        val sorted = BattleCommands.sortByInitiative(state = state)
        battlesRepository.setBattleParticipants(battleId, sorted.participants)
    }
}
