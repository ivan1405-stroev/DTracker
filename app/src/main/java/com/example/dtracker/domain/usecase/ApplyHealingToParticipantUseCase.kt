package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.BattleCommands
import com.example.dtracker.domain.model.BattleState
import com.example.dtracker.domain.repository.BattlesRepository

class ApplyHealingToParticipantUseCase(
    private val battlesRepository: BattlesRepository
) {
    operator fun invoke(battleId: String, participantId: String, amount: Int) {
        val state = BattleState(participants = battlesRepository.getBattleParticipants(battleId))
        val updated = BattleCommands.applyHealing(
            state = state,
            participantId = participantId,
            amount = amount
        )
        battlesRepository.setBattleParticipants(battleId, updated.participants)
    }
}
