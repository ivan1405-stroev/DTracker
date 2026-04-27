package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.BattleCommands
import com.example.dtracker.domain.model.BattleState
import com.example.dtracker.domain.repository.BattlesRepository

class SetNpcGroupInitiativeUseCase(
    private val battlesRepository: BattlesRepository
) {
    operator fun invoke(battleId: String, groupId: String, initiative: Int) {
        val state = BattleState(participants = battlesRepository.getBattleParticipants(battleId))
        val updated = BattleCommands.setNpcGroupInitiative(
            state = state,
            groupId = groupId,
            initiative = initiative
        )
        val sorted = BattleCommands.sortByInitiative(updated)
        battlesRepository.setBattleParticipants(battleId, sorted.participants)
    }
}
