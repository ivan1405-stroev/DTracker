package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.BattleCommands
import com.example.dtracker.domain.model.BattleState
import com.example.dtracker.domain.repository.BattlesRepository

class SetManualInitiativeUseCase(
    private val battlesRepository: BattlesRepository
) {
    operator fun invoke(battleId: String, participantId: String, initiative: Int) {
        val state = BattleState(participants = battlesRepository.getBattleParticipants(battleId))
        val updated = BattleCommands.setManualInitiative(
            state = state,
            participantId = participantId,
            initiative = initiative
        )
        battlesRepository.setBattleParticipants(battleId, updated.participants)
    }
}
