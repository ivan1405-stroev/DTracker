package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.BattleCommands
import com.example.dtracker.domain.model.BattleState
import com.example.dtracker.domain.repository.BattlesRepository

class CreateNpcGroupInBattleUseCase(
    private val battlesRepository: BattlesRepository
) {
    operator fun invoke(
        battleId: String,
        npcParticipantIds: Set<String>,
        groupId: String,
        groupName: String
    ) {
        val state = BattleState(participants = battlesRepository.getBattleParticipants(battleId))
        val grouped = BattleCommands.createNpcGroup(
            state = state,
            npcParticipantIds = npcParticipantIds,
            groupId = groupId,
            groupName = groupName
        )
        val sorted = BattleCommands.sortByInitiative(grouped)
        battlesRepository.setBattleParticipants(battleId, sorted.participants)
    }
}
