package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.BattleCommands
import com.example.dtracker.domain.model.BattleState
import com.example.dtracker.domain.repository.BattlesRepository
import kotlin.random.Random

class RollInitiativeUseCase(
    private val battlesRepository: BattlesRepository
) {
    operator fun invoke(battleId: String, participantId: String) {
        val state = BattleState(participants = battlesRepository.getBattleParticipants(battleId))
        val updated = BattleCommands.rollInitiative(
            state = state,
            participantId = participantId,
            d20 = { Random.nextInt(1, 21) }
        )
        battlesRepository.setBattleParticipants(battleId, updated.participants)
    }
}
