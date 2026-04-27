package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.BattleParticipant
import com.example.dtracker.domain.model.BattleParticipantSourceType
import com.example.dtracker.domain.repository.BattlesRepository
import com.example.dtracker.domain.repository.NpcsRepository

class AddManualNpcToBattleUseCase(
    private val battlesRepository: BattlesRepository,
    private val npcsRepository: NpcsRepository
) {
    operator fun invoke(battleId: String, name: String) {
        require(name.isNotBlank()) { "NPC name must not be blank" }
        val npc = npcsRepository.createNpc(
            name = name,
            armorClass = 10,
            hitPoints = 0,
            strength = 10,
            dexterity = 10,
            constitution = 10,
            intelligence = 10,
            wisdom = 10,
            charisma = 10
        )
        battlesRepository.addParticipantToBattle(
            battleId = battleId,
            participant = BattleParticipant(
                id = npc.id,
                sourceType = BattleParticipantSourceType.NPC,
                sourceId = npc.id,
                name = npc.name,
                dexterity = npc.dexterity,
                maxHp = npc.hitPoints,
                currentHp = npc.hitPoints,
                tempHp = 0,
                initiative = null
            )
        )
    }
}
